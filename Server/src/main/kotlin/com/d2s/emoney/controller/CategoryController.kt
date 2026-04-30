package com.d2s.emoney.controller

import com.d2s.emoney.dto.ApiResponse
import com.d2s.emoney.dto.category.*
import com.d2s.emoney.security.currentUser
import com.d2s.emoney.service.CategoryService
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/categories")
@Tag(name = "Categories")
class CategoryController(private val categoryService: CategoryService) {

    @GetMapping
    fun list() = ResponseEntity.ok(ApiResponse.success(categoryService.list(currentUser().id)))

    @PostMapping
    fun create(@Valid @RequestBody request: CategoryRequest): ResponseEntity<ApiResponse<CategoryResponse>> =
        ResponseEntity.status(201).body(ApiResponse.success(categoryService.create(currentUser().id, request)))

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody request: CategoryRequest) =
        ResponseEntity.ok(ApiResponse.success(categoryService.update(currentUser().id, id, request)))

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<ApiResponse<Unit>> {
        categoryService.delete(currentUser().id, id)
        return ResponseEntity.ok(ApiResponse.success(Unit, "Category deleted"))
    }
}
