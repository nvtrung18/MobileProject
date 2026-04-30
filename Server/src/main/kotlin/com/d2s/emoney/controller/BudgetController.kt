package com.d2s.emoney.controller

import com.d2s.emoney.dto.ApiResponse
import com.d2s.emoney.dto.budget.*
import com.d2s.emoney.security.currentUser
import com.d2s.emoney.service.BudgetService
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/budgets")
@Tag(name = "Budgets")
class BudgetController(private val budgetService: BudgetService) {

    @GetMapping
    fun list(
        @RequestParam(required = false) month: Short?,
        @RequestParam(required = false) year: Short?
    ) = ResponseEntity.ok(ApiResponse.success(budgetService.list(currentUser().id, month, year)))

    @PostMapping
    fun create(@Valid @RequestBody request: BudgetRequest): ResponseEntity<ApiResponse<BudgetResponse>> =
        ResponseEntity.status(201).body(ApiResponse.success(budgetService.create(currentUser().id, request)))

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody request: BudgetRequest) =
        ResponseEntity.ok(ApiResponse.success(budgetService.update(currentUser().id, id, request)))

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<ApiResponse<Unit>> {
        budgetService.delete(currentUser().id, id)
        return ResponseEntity.ok(ApiResponse.success(Unit, "Budget deleted"))
    }

    @GetMapping("/{id}/status")
    fun status(@PathVariable id: Long) =
        ResponseEntity.ok(ApiResponse.success(budgetService.getStatus(currentUser().id, id)))
}
