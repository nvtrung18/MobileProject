package com.example.ui_emoney.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui_emoney.data.network.model.CategoryResponse
import com.example.ui_emoney.ui.components.CategoryIconStyle
import com.example.ui_emoney.ui.theme.*

object CategoryIconResolver {

    fun resolveCategoryStyle(category: CategoryResponse): CategoryIconStyle {
        val color = parseColor(category.color) ?: colorForName(category.name)
        val icon = iconFromKey(category.icon) ?: iconForName(category.name)
        return CategoryIconStyle(
            icon = icon,
            iconColor = color,
            containerColor = color.copy(alpha = 0.14f)
        )
    }

    fun resolveStyleForName(name: String?): CategoryIconStyle {
        val color = colorForName(name)
        return CategoryIconStyle(
            icon = iconForName(name),
            iconColor = color,
            containerColor = color.copy(alpha = 0.14f)
        )
    }

    fun iconFromKey(key: String?): ImageVector? {
        if (key.isNullOrBlank()) return null
        return when (key.lowercase().trim()) {
            "restaurant", "local_dining", "food" -> Icons.Default.Restaurant
            "directions_car", "transport", "car" -> Icons.Default.DirectionsCar
            "shopping_bag", "shopping" -> Icons.Default.ShoppingBag
            "movie", "entertainment", "sports_esports" -> Icons.Default.SportsEsports
            "local_hospital", "health", "medical_services" -> Icons.Default.MedicalServices
            "receipt", "receipt_long", "bill" -> Icons.Default.ReceiptLong
            "school", "education" -> Icons.Default.School
            "work", "salary" -> Icons.Default.Work
            "laptop", "freelance" -> Icons.Default.Laptop
            "trending_up", "investment" -> Icons.Default.TrendingUp
            "card_giftcard", "gift" -> Icons.Default.CardGiftcard
            "more_horiz", "other", "category" -> Icons.Default.MoreHoriz
            "home", "housing" -> Icons.Default.Home
            "attach_money", "income" -> Icons.Default.AttachMoney
            "savings" -> Icons.Default.Savings
            "flight", "travel" -> Icons.Default.Flight
            "favorite", "wedding" -> Icons.Default.Favorite
            else -> null
        }
    }

    fun iconForName(name: String?): ImageVector = when {
        name == null -> Icons.Default.Payment
        name.contains("Ăn") || name.contains("Food", ignoreCase = true) ||
            name.contains("Drink", ignoreCase = true) -> Icons.Default.Restaurant
        name.contains("Đi lại") || name.contains("Transport", ignoreCase = true) ||
            name.contains("Xe", ignoreCase = true) -> Icons.Default.DirectionsCar
        name.contains("Mua sắm") || name.contains("Shopping", ignoreCase = true) -> Icons.Default.ShoppingBag
        name.contains("Nhà") || name.contains("Home", ignoreCase = true) -> Icons.Default.Home
        name.contains("Lương") || name.contains("Salary", ignoreCase = true) ||
            name.contains("Thu nhập") -> Icons.Default.AttachMoney
        name.contains("Hóa đơn") || name.contains("Bill", ignoreCase = true) ||
            name.contains("Điện", ignoreCase = true) -> Icons.Default.ReceiptLong
        name.contains("Y tế") || name.contains("Health", ignoreCase = true) -> Icons.Default.MedicalServices
        name.contains("Giải trí") || name.contains("Entertain", ignoreCase = true) -> Icons.Default.SportsEsports
        name.contains("Giáo dục") || name.contains("Education", ignoreCase = true) -> Icons.Default.School
        name.contains("Freelance", ignoreCase = true) -> Icons.Default.Work
        name.contains("Đầu tư") || name.contains("Investment", ignoreCase = true) -> Icons.Default.TrendingUp
        name.contains("Quà") || name.contains("Gift", ignoreCase = true) -> Icons.Default.CardGiftcard
        name.contains("Tiết kiệm") || name.contains("Saving", ignoreCase = true) -> Icons.Default.Savings
        name.contains("Du lịch") || name.contains("Travel", ignoreCase = true) -> Icons.Default.Flight
        else -> Icons.Default.Category
    }

    fun colorForName(name: String?): Color {
        val normalized = name.orEmpty()
        return when {
            normalized.contains("Ăn") || normalized.contains("Food", ignoreCase = true) ||
                normalized.contains("Drink", ignoreCase = true) -> CatFood
            normalized.contains("Đi") || normalized.contains("Transport", ignoreCase = true) ||
                normalized.contains("Xe", ignoreCase = true) -> CatTransport
            normalized.contains("Mua") || normalized.contains("Shopping", ignoreCase = true) -> CatShopping
            normalized.contains("Nhà") || normalized.contains("Home", ignoreCase = true) -> CatHome
            normalized.contains("Lương") || normalized.contains("Salary", ignoreCase = true) ||
                normalized.contains("Income", ignoreCase = true) -> Income
            normalized.contains("Hóa") || normalized.contains("Bill", ignoreCase = true) ||
                normalized.contains("Điện", ignoreCase = true) -> CatElectric
            normalized.contains("Y tế") || normalized.contains("Health", ignoreCase = true) -> CatHealth
            normalized.contains("Giải") || normalized.contains("Entertain", ignoreCase = true) -> CatEntertain
            normalized.contains("Giáo") || normalized.contains("Education", ignoreCase = true) -> CatEducation
            normalized.contains("Đầu tư") || normalized.contains("Investment", ignoreCase = true) -> CatInvestment
            normalized.contains("Quà") || normalized.contains("Gift", ignoreCase = true) -> CatEntertain
            normalized.contains("Freelance", ignoreCase = true) -> CatShopping
            else -> Primary
        }
    }

    private fun parseColor(hex: String?): Color? {
        if (hex.isNullOrBlank()) return null
        val cleaned = hex.trim().removePrefix("#")
        return try {
            when (cleaned.length) {
                6 -> Color(0xFF000000 or cleaned.toLong(16))
                8 -> Color(cleaned.toLong(16))
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }
}
