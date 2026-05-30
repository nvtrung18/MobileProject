package com.d2s.emoney.service

import com.d2s.emoney.model.Notification
import com.d2s.emoney.repository.NotificationRepository
import com.d2s.emoney.repository.SavingsGoalRepository
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Component
class SavingsGoalScheduler(
    private val savingsGoalRepository: SavingsGoalRepository,
    private val notificationRepository: NotificationRepository
) {
    private val log = LoggerFactory.getLogger(SavingsGoalScheduler::class.java)

    // Runs daily at 9:00 AM
    @Scheduled(cron = "0 0 9 * * ?")
    @Transactional
    fun checkSavingsGoalDeadlines() {
        log.info("Starting daily savings goal deadline check...")
        val activeGoals = savingsGoalRepository.findAllByIsCompletedFalse()
        val today = LocalDate.now()

        for (goal in activeGoals) {
            val deadline = goal.deadline
            if (deadline.isBefore(today)) continue

            val daysRemaining = ChronoUnit.DAYS.between(today, deadline)
            if (daysRemaining == 7L || daysRemaining == 3L || daysRemaining == 1L) {
                val title = "Nhắc nhở tích lũy mục tiêu: ${goal.name} (còn $daysRemaining ngày)"
                val remainingAmount = goal.targetAmount.subtract(goal.savedAmount)
                val message = "Mục tiêu '${goal.name}' còn $daysRemaining ngày là đến hạn chót ($deadline). Hãy tích lũy thêm ${remainingAmount.toLong()}đ để hoàn thành mục tiêu."

                // Ensure we don't duplicate notifications
                if (!notificationRepository.existsByUserIdAndTypeAndTitle(goal.user.id, "GOAL", title)) {
                    notificationRepository.save(
                        Notification(
                            user = goal.user,
                            title = title,
                            message = message,
                            type = "GOAL",
                            readStatus = false
                        )
                    )
                    log.info("Generated GOAL notification for user ${goal.user.id} and goal '${goal.name}' (remaining: $daysRemaining days)")
                }
            }
        }
    }
}
