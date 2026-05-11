package com.example.myapplication.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val emoji: String,
    val colorValue: ULong, // Store Color.value directly
    val isExpense: Boolean
)
