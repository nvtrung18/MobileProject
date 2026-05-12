package com.d2s.emoney.controller

import com.d2s.emoney.dto.ApiResponse
import com.d2s.emoney.dto.transaction.*
import com.d2s.emoney.security.currentUser
import com.d2s.emoney.service.TransactionService
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDate

@RestController
@RequestMapping("/api/transactions")
@Tag(name = "Transactions")
class TransactionController(private val transactionService: TransactionService) {

    @GetMapping
    fun list(
        @RequestParam(required = false) categoryId: Long?,
        @RequestParam(required = false) type: String?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) startDate: LocalDate?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) endDate: LocalDate?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ) = ResponseEntity.ok(
        ApiResponse.success(
            transactionService.list(
                currentUser().id, categoryId, type, startDate, endDate,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "transactionDate", "id"))
            )
        )
    )

    @PostMapping
    fun create(@Valid @RequestBody request: TransactionRequest): ResponseEntity<ApiResponse<TransactionResponse>> =
        ResponseEntity.status(201).body(ApiResponse.success(transactionService.create(currentUser().id, request)))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long) =
        ResponseEntity.ok(ApiResponse.success(transactionService.getById(currentUser().id, id)))

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody request: TransactionRequest) =
        ResponseEntity.ok(ApiResponse.success(transactionService.update(currentUser().id, id, request)))

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<ApiResponse<Unit>> {
        transactionService.delete(currentUser().id, id)
        return ResponseEntity.ok(ApiResponse.success(Unit, "Transaction deleted"))
    }

    @GetMapping("/summary")
    fun summary(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) startDate: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) endDate: LocalDate
    ) = ResponseEntity.ok(ApiResponse.success(transactionService.getSummary(currentUser().id, startDate, endDate)))
}
