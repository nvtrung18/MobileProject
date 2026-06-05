package com.example.ui_emoney.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui_emoney.ui.theme.CatEducation
import com.example.ui_emoney.ui.theme.CatElectric
import com.example.ui_emoney.ui.theme.CatEntertain
import com.example.ui_emoney.ui.theme.CatFood
import com.example.ui_emoney.ui.theme.CatHealth
import com.example.ui_emoney.ui.theme.CatInvestment
import com.example.ui_emoney.ui.theme.CatOther
import com.example.ui_emoney.ui.theme.CatShopping
import com.example.ui_emoney.ui.theme.CatTransport
import com.example.ui_emoney.ui.theme.Income

data class CategoryInfo(
    val id: String,
    val name: String,
    val icon: ImageVector,
    val color: Color,
    val isExpense: Boolean = true
)

val defaultCategories = listOf(
    CategoryInfo("1", "Ăn uống", Icons.Default.LocalDining, CatFood, true),
    CategoryInfo("2", "Đi lại", Icons.Default.DirectionsCar, CatTransport, true),
    CategoryInfo("3", "Mua sắm", Icons.Default.ShoppingBag, CatShopping, true),
    CategoryInfo("4", "Giải trí", Icons.Default.SportsEsports, CatEntertain, true),
    CategoryInfo("5", "Y tế", Icons.Default.MedicalServices, CatHealth, true),
    CategoryInfo("6", "Hóa đơn", Icons.Default.ReceiptLong, CatElectric, true),
    CategoryInfo("7", "Giáo dục", Icons.Default.School, CatEducation, true),
    CategoryInfo("8", "Lương", Icons.Default.AttachMoney, Income, false),
    CategoryInfo("9", "Freelance", Icons.Default.Work, CatShopping, false),
    CategoryInfo("10", "Đầu tư", Icons.Default.TrendingUp, CatInvestment, false),
    CategoryInfo("11", "Quà tặng", Icons.Default.CardGiftcard, CatEntertain, false),
    CategoryInfo("12", "Khác", Icons.Default.Category, CatOther, true)
)

data class SavingPreset(
    val name: String,
    val icon: ImageVector
)

val savingPresets = listOf(
    SavingPreset("mua nhà", Icons.Default.Home),
    SavingPreset("mua xe", Icons.Default.DirectionsCar),
    SavingPreset("du lịch", Icons.Default.Flight),
    SavingPreset("khẩn cấp", Icons.Default.Emergency),
    SavingPreset("đám cưới", Icons.Default.CardGiftcard),
    SavingPreset("học tập", Icons.Default.School)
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
