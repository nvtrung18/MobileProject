package com.example.myapplication.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),
    val categoryId: String,
    val amount: Long,
    val name: String = ""
)
