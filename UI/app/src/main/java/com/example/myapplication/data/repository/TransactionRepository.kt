package com.example.myapplication.data.repository

import com.example.myapplication.data.local.dao.TransactionDao
import com.example.myapplication.data.local.entity.CategoryEntity
import com.example.myapplication.data.local.entity.TransactionEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow

/**
 * Repository quản lý giao dịch và danh mục.
 * Giả lập độ trễ mạng bằng delay() để test giao diện.
 */
class TransactionRepository(private val transactionDao: TransactionDao) {

    // Lấy tất cả giao dịch với độ trễ giả lập 1 giây
    fun getAllTransactions(): Flow<List<TransactionEntity>> {
        return transactionDao.getAllTransactions()
    }

    // Thêm giao dịch mới (giả lập delay)
    suspend fun addTransaction(transaction: TransactionEntity) {
        delay(1000) // Giả lập mạng
        transactionDao.insertTransaction(transaction)
    }

    // Xóa giao dịch (giả lập delay)
    suspend fun deleteTransaction(transaction: TransactionEntity) {
        delay(500)
        transactionDao.deleteTransaction(transaction)
    }

    // Danh mục
    fun getAllCategories(): Flow<List<CategoryEntity>> {
        return transactionDao.getAllCategories()
    }

    suspend fun seedCategories(categories: List<CategoryEntity>) {
        transactionDao.insertCategories(categories)
    }
}
