package com.d2s.emoney.repository

import com.d2s.emoney.model.Category
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface CategoryRepository : JpaRepository<Category, Long> {
    // Returns user's custom categories AND global system categories (user IS NULL)
    @Query("SELECT c FROM Category c WHERE c.user.id = :userId OR c.user IS NULL")
    fun findAllAccessible(userId: Long): List<Category>
}
