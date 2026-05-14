package com.d2s.emoney.controller

import com.d2s.emoney.service.ReportService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.core.io.InputStreamResource
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.io.ByteArrayInputStream

@RestController
@RequestMapping("/api/Reports")
@Tag(name = "Reports")
class ReportController(private val reportService: ReportService) {

    @GetMapping("/exportexcel")
    @Operation(summary = "Export transactions to Excel")
    fun exportExcel(): ResponseEntity<InputStreamResource> {
        val bytes = reportService.exportTransactionsToExcel()
        val resource = InputStreamResource(ByteArrayInputStream(bytes))
        
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=report.xlsx")
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(resource)
    }

    @GetMapping("/export-pdf")
    @Operation(summary = "Export transactions to PDF")
    fun exportPdf(): ResponseEntity<InputStreamResource> {
        val bytes = reportService.exportTransactionsToPdf()
        val resource = InputStreamResource(ByteArrayInputStream(bytes))

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=report.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(resource)
    }
}
