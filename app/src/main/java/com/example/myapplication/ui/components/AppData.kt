package com.example.myapplication.ui.components

import androidx.compose.ui.graphics.Color
import com.example.myapplication.ui.theme.*

// Data class đại diện cho danh mục
data class CategoryInfo(
    val id: String,
    val name: String,
    val emoji: String,
    val color: Color,
    val isExpense: Boolean = true
)

// Danh sách danh mục mặc định
val defaultCategories = listOf(
    CategoryInfo("1", "Ăn uống", "🍜", CatFood, true),
    CategoryInfo("2", "Đi lại", "🚗", CatTransport, true),
    CategoryInfo("3", "Mua sắm", "🛍️", CatShopping, true),
    CategoryInfo("4", "Y tế", "💊", CatHealth, true),
    CategoryInfo("5", "Giải trí", "🎬", CatEntertain, true),
    CategoryInfo("6", "Giáo dục", "📚", CatEducation, true),
    CategoryInfo("7", "Nhà ở", "🏠", CatHome, true),
    CategoryInfo("8", "Điện nước", "💡", CatElectric, true),
    CategoryInfo("9", "Đầu tư", "📈", CatInvestment, false),
    CategoryInfo("10", "Khác", "📌", CatOther, true)
)

// Saving goal presets
data class SavingPreset(
    val name: String,
    val emoji: String
)

val savingPresets = listOf(
    SavingPreset("mua nhà", "🏠"),
    SavingPreset("mua xe", "🚗"),
    SavingPreset("du lịch", "✈️"),
    SavingPreset("khẩn cấp", "🆘"),
    SavingPreset("đám cưới", "💍"),
    SavingPreset("học tập", "🎓")
)

// Format tiền Việt Nam
fun formatVND(amount: Long): String {
    return when {
        amount >= 1_000_000_000 -> "${amount / 1_000_000_000}B đ"
        amount >= 1_000_000 -> {
            val m = amount / 1_000_000
            val r = (amount % 1_000_000) / 100_000
            if (r > 0) "${m}.${r}M đ" else "${m}M đ"
        }
        amount >= 1_000 -> "${amount / 1_000}K đ"
        else -> "${amount} đ"
    }
}

fun formatVNDFull(amount: Long): String {
    val formatted = String.format("%,d", amount).replace(',', '.')
    return "$formatted đ"
}