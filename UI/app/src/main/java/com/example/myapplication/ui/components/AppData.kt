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

// Format tiền tệ linh hoạt
fun formatAmount(amountVnd: Long, currency: String = "VND"): String {
    val rate = 25000.0
    val converted = if (currency == "USD") amountVnd / rate else amountVnd.toDouble()
    val symbol = if (currency == "USD") "$" else "₫"
    val amt = converted.toLong()
    return when {
        amt >= 1_000_000_000 -> String.format("%.1fB %s", converted / 1_000_000_000, symbol)
        amt >= 1_000_000 -> String.format("%.1fM %s", converted / 1_000_000, symbol)
        amt >= 1_000 -> String.format("%.1fK %s", converted / 1_000, symbol)
        else -> if (currency == "VND") String.format("%,d ₫", amt) else String.format("$%.2f", converted)
    }
}

fun formatAmountFull(amountVnd: Long, currency: String = "VND"): String {
    val rate = 25000.0
    val converted = if (currency == "USD") amountVnd / rate else amountVnd.toDouble()
    return if (currency == "USD") {
        String.format("$%,.2f", converted)
    } else {
        val formatted = String.format("%,d", amountVnd).replace(',', '.')
        "$formatted ₫"
    }
}
