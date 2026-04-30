package com.d2s.emoney.controller

import com.d2s.emoney.dto.ApiResponse
import com.d2s.emoney.dto.goal.*
import com.d2s.emoney.security.currentUser
import com.d2s.emoney.service.SavingsGoalService
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/goals")
@Tag(name = "Savings Goals")
class SavingsGoalController(private val savingsGoalService: SavingsGoalService) {

    @GetMapping
    fun list() = ResponseEntity.ok(ApiResponse.success(savingsGoalService.list(currentUser().id)))

    @PostMapping
    fun create(@Valid @RequestBody request: SavingsGoalRequest): ResponseEntity<ApiResponse<SavingsGoalResponse>> =
        ResponseEntity.status(201).body(ApiResponse.success(savingsGoalService.create(currentUser().id, request)))

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody request: SavingsGoalRequest) =
        ResponseEntity.ok(ApiResponse.success(savingsGoalService.update(currentUser().id, id, request)))

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<ApiResponse<Unit>> {
        savingsGoalService.delete(currentUser().id, id)
        return ResponseEntity.ok(ApiResponse.success(Unit, "Goal deleted"))
    }

    @PatchMapping("/{id}/contribute")
    fun contribute(@PathVariable id: Long, @Valid @RequestBody request: ContributeRequest) =
        ResponseEntity.ok(ApiResponse.success(savingsGoalService.contribute(currentUser().id, id, request)))
}
