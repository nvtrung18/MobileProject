package com.d2s.emoney.service

import com.d2s.emoney.dto.category.*
import com.d2s.emoney.exception.ResourceNotFoundException
import com.d2s.emoney.model.Category
import com.d2s.emoney.repository.CategoryRepository
import com.d2s.emoney.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class CategoryService(
    private val categoryRepository: CategoryRepository,
    private val userRepository: UserRepository
) {
    fun list(userId: Long): List<CategoryResponse> =
        categoryRepository.findAllAccessible(userId).map { CategoryResponse.from(it) }

    fun create(userId: Long, request: CategoryRequest): CategoryResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { ResourceNotFoundException("User not found") }
        val category = Category(
            user = user,
            name = request.name,
            type = request.type,
            color = request.color,
            icon = request.icon
        )
        return CategoryResponse.from(categoryRepository.save(category))
    }

    fun update(userId: Long, id: Long, request: CategoryRequest): CategoryResponse {
        val category = findOwned(userId, id)
        category.name = request.name
        category.type = request.type
        category.color = request.color
        category.icon = request.icon
        return CategoryResponse.from(categoryRepository.save(category))
    }

    fun delete(userId: Long, id: Long) {
        val category = findOwned(userId, id)
        categoryRepository.delete(category)
    }

    private fun findOwned(userId: Long, id: Long): Category {
        val cat = categoryRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Category not found") }
        if (cat.user?.id != userId)
            throw ResourceNotFoundException("Category not found")
        return cat
    }
}
