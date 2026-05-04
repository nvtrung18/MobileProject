package com.d2s.emoney.controller

import com.d2s.emoney.dto.ApiResponse
import com.d2s.emoney.security.currentUser
import com.d2s.emoney.service.StatisticsService
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDate

@RestController
@RequestMapping("/api/statistics")
@Tag(name = "Statistics")
class StatisticsController(private val statisticsService: StatisticsService) {

    @GetMapping("/dashboard")
    fun dashboard() =
        ResponseEntity.ok(ApiResponse.success(statisticsService.getDashboard(currentUser().id)))

    @GetMapping("/monthly")
    fun monthly(@RequestParam(defaultValue = "#{T(java.time.LocalDate).now().year}") year: Int) =
        ResponseEntity.ok(ApiResponse.success(statisticsService.getMonthlySummary(currentUser().id, year)))

    @GetMapping("/by-category")
    fun byCategory(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) startDate: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) endDate: LocalDate
    ) = ResponseEntity.ok(ApiResponse.success(statisticsService.getCategoryBreakdown(currentUser().id, startDate, endDate)))
}
