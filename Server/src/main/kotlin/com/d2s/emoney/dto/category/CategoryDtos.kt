package com.d2s.emoney.dto.category

import com.d2s.emoney.model.Category
import jakarta.validation.constraints.NotBlank

data class CategoryRequest(
    @field:NotBlank val name: String,
    @field:NotBlank val type: String,   // INCOME | EXPENSE
    val color: String? = null,
    val icon: String? = null
)

data class CategoryResponse(
    val id: Long,
    val name: String,
    val type: String,
    val color: String?,
    val icon: String?,
    val isGlobal: Boolean
) {
    companion object {
        fun from(c: Category) = CategoryResponse(
            id = c.id,
            name = c.name,
            type = c.type,
            color = c.color,
            icon = c.icon,
            isGlobal = c.user == null
        )
    }
}
