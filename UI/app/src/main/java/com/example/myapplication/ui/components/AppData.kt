package com.example.myapplication.ui.components

import androidx.compose.ui.graphics.Color
import com.example.myapplication.ui.theme.CatEducation
import com.example.myapplication.ui.theme.CatElectric
import com.example.myapplication.ui.theme.CatEntertain
import com.example.myapplication.ui.theme.CatFood
import com.example.myapplication.ui.theme.CatHealth
import com.example.myapplication.ui.theme.CatInvestment
import com.example.myapplication.ui.theme.CatOther
import com.example.myapplication.ui.theme.CatShopping
import com.example.myapplication.ui.theme.CatTransport
import com.example.myapplication.ui.theme.Income

data class CategoryInfo(
    val id: String,
    val name: String,
    val emoji: String,
    val color: Color,
    val isExpense: Boolean = true
)

val defaultCategories = listOf(
    CategoryInfo("1", "Ăn uống", "🍜", CatFood, true),
    CategoryInfo("2", "Đi lại", "🚗", CatTransport, true),
    CategoryInfo("3", "Mua sắm", "🛍️", CatShopping, true),
    CategoryInfo("4", "Giải trí", "🎮", CatEntertain, true),
    CategoryInfo("5", "Y tế", "🏥", CatHealth, true),
    CategoryInfo("6", "Hóa đơn", "💡", CatElectric, true),
    CategoryInfo("7", "Giáo dục", "📚", CatEducation, true),
    CategoryInfo("8", "Lương", "💰", Income, false),
    CategoryInfo("9", "Freelance", "💼", CatShopping, false),
    CategoryInfo("10", "Đầu tư", "📈", CatInvestment, false),
    CategoryInfo("11", "Quà tặng", "🎁", CatEntertain, false),
    CategoryInfo("12", "Khác", "📌", CatOther, true)
)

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

fun formatAmount(amountVnd: Long, currency: String = "VND"): String {
    val rate = 25000.0
    val converted = if (currency == "USD") amountVnd / rate else amountVnd.toDouble()
    val symbol = if (currency == "USD") "$" else "đ"
    val amt = converted.toLong()
    return when {
        amt >= 1_000_000_000 -> String.format("%.1fB %s", converted / 1_000_000_000, symbol)
        amt >= 1_000_000 -> String.format("%.1fM %s", converted / 1_000_000, symbol)
        amt >= 1_000 -> String.format("%.1fK %s", converted / 1_000, symbol)
        else -> if (currency == "VND") String.format("%,d đ", amt).replace(',', '.') else String.format("$%.2f", converted)
    }
}

fun formatAmountFull(amountVnd: Long, currency: String = "VND"): String {
    val rate = 25000.0
    val converted = if (currency == "USD") amountVnd / rate else amountVnd.toDouble()
    return if (currency == "USD") {
        String.format("$%,.2f", converted)
    } else {
        val formatted = String.format("%,d", amountVnd).replace(',', '.')
        "$formatted đ"
    }
}
