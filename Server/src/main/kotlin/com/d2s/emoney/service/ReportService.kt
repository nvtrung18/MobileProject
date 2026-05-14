package com.d2s.emoney.service

import com.d2s.emoney.repository.TransactionRepository
import com.d2s.emoney.security.currentUser
import com.lowagie.text.*
import com.lowagie.text.pdf.PdfPTable
import com.lowagie.text.pdf.PdfWriter
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import java.io.ByteArrayOutputStream
import java.time.format.DateTimeFormatter

@Service
class ReportService(private val transactionRepository: TransactionRepository) {

    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    fun exportTransactionsToExcel(): ByteArray {
        val userId = currentUser().id
        // Fetch all transactions for the user (limit to 5000 for safety)
        val transactions = transactionRepository.findFiltered(
            userId, null, null, null, null,
            PageRequest.of(0, 5000, Sort.by(Sort.Direction.DESC, "transactionDate"))
        ).content

        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Transactions")
        
        // Header
        val headerRow = sheet.createRow(0)
        listOf("Date", "Category", "Type", "Amount", "Note").forEachIndexed { i, title ->
            headerRow.createCell(i).setCellValue(title)
        }

        // Data
        transactions.forEachIndexed { index, tx ->
            val row = sheet.createRow(index + 1)
            row.createCell(0).setCellValue(tx.transactionDate.format(dateFormatter))
            row.createCell(1).setCellValue(tx.category?.name ?: "N/A")
            row.createCell(2).setCellValue(tx.type)
            row.createCell(3).setCellValue(tx.amount.toDouble())
            row.createCell(4).setCellValue(tx.note ?: "")
        }

        val out = ByteArrayOutputStream()
        workbook.write(out)
        workbook.close()
        return out.toByteArray()
    }

    fun exportTransactionsToPdf(): ByteArray {
        val userId = currentUser().id
        val transactions = transactionRepository.findFiltered(
            userId, null, null, null, null,
            PageRequest.of(0, 5000, Sort.by(Sort.Direction.DESC, "transactionDate"))
        ).content

        val out = ByteArrayOutputStream()
        val document = Document(PageSize.A4)
        PdfWriter.getInstance(document, out)
        
        document.open()
        document.add(Paragraph("E-Money Transaction Report").apply { 
            alignment = Element.ALIGN_CENTER
            spacingAfter = 20f
        })

        val table = PdfPTable(5).apply { widthPercentage = 100f }
        listOf("Date", "Category", "Type", "Amount", "Note").forEach { table.addCell(it) }

        transactions.forEach { tx ->
            table.addCell(tx.transactionDate.format(dateFormatter))
            table.addCell(tx.category?.name ?: "N/A")
            table.addCell(tx.type)
            table.addCell(tx.amount.toPlainString())
            table.addCell(tx.note ?: "")
        }

        document.add(table)
        document.close()
        return out.toByteArray()
    }
}
