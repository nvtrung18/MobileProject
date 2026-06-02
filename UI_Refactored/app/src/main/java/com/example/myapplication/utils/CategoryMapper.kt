package com.example.myapplication.utils

import com.example.myapplication.data.network.model.CategoryResponse
import com.example.myapplication.ui.components.CategoryInfo
import com.example.myapplication.ui.components.defaultCategories
import java.text.Normalizer

object CategoryMapper {
    private val aliases = mapOf(
        "Food & Drink" to listOf("food", "drink", "an", "uong", "com", "pho", "bun", "cafe", "tra sua", "restaurant", "dining"),
        "Transport" to listOf("transport", "di lai", "xe", "xang", "grab", "taxi", "bus", "tau", "ve xe"),
        "Shopping" to listOf("shopping", "mua sam", "mua", "laptop", "may tinh", "dien thoai", "ao", "quan", "giay", "shopee", "tiki", "lazada"),
        "Entertainment" to listOf("entertainment", "giai tri", "phim", "game", "karaoke", "du lich", "choi"),
        "Health" to listOf("health", "y te", "thuoc", "benh", "kham", "vien phi", "hospital", "medical"),
        "Bills & Utilities" to listOf("bills", "utilities", "hoa don", "dien", "nuoc", "internet", "wifi", "cuoc", "tien phong", "tien nha", "thue nha", "nha tro", "phong tro", "gas"),
        "Education" to listOf("education", "giao duc", "hoc", "hoc phi", "sach", "khoa hoc"),
        "Salary" to listOf("salary", "luong", "tien luong", "nhan luong"),
        "Freelance" to listOf("freelance", "lam them", "du an", "job", "viec ngoai"),
        "Investment" to listOf("investment", "dau tu", "co phieu", "lai", "crypto", "chung khoan"),
        "Gift" to listOf("gift", "qua", "duoc tang", "tang", "mung tuoi"),
        "Other" to listOf("other", "khac")
    )

    fun findApiCategory(
        categories: List<CategoryResponse>,
        requestedName: String?,
        note: String?,
        type: String
    ): CategoryResponse? {
        val targetType = type.uppercase()
        val searchable = normalize("${requestedName.orEmpty()} ${note.orEmpty()}")
        val typedCategories = categories.filter { it.type.equals(targetType, ignoreCase = true) }

        directMatch(typedCategories, requestedName)?.let { return it }

        aliases.forEach { (canonicalName, words) ->
            if (words.any { searchable.contains(it) }) {
                typedCategories.find { it.name.equals(canonicalName, ignoreCase = true) }?.let { return it }
            }
        }

        return typedCategories.find { normalize(it.name) == "other" }
            ?: typedCategories.firstOrNull()
    }

    fun findDisplayCategory(name: String?, note: String?, type: String): CategoryInfo {
        val searchable = normalize("${name.orEmpty()} ${note.orEmpty()}")
        aliases.forEach { (canonicalName, words) ->
            if (words.any { searchable.contains(it) } || searchable.contains(normalize(canonicalName))) {
                defaultCategories.find { normalize(it.name) == normalize(toVietnameseName(canonicalName)) }?.let { return it }
            }
        }
        val isExpense = type.equals("EXPENSE", ignoreCase = true)
        return defaultCategories.find { it.isExpense == isExpense && normalize(it.name) == "khac" }
            ?: defaultCategories.last()
    }

    fun normalize(value: String): String =
        Normalizer.normalize(value.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .replace('đ', 'd')

    private fun directMatch(categories: List<CategoryResponse>, requestedName: String?): CategoryResponse? {
        val requested = normalize(requestedName.orEmpty())
        if (requested.isBlank()) return null
        return categories.find { category ->
            val apiName = normalize(category.name)
            val viName = normalize(toVietnameseName(category.name))
            apiName == requested || viName == requested || requested.contains(apiName) || requested.contains(viName)
        }
    }

    private fun toVietnameseName(name: String): String = when (name.lowercase()) {
        "food & drink" -> "Ăn uống"
        "transport" -> "Đi lại"
        "shopping" -> "Mua sắm"
        "entertainment" -> "Giải trí"
        "health" -> "Y tế"
        "bills & utilities" -> "Hóa đơn"
        "education" -> "Giáo dục"
        "salary" -> "Lương"
        "freelance" -> "Freelance"
        "investment" -> "Đầu tư"
        "gift" -> "Quà tặng"
        "other" -> "Khác"
        else -> name
    }
}
