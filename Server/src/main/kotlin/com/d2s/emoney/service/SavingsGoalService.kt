package com.d2s.emoney.service

import com.d2s.emoney.dto.goal.*
import com.d2s.emoney.exception.BadRequestException
import com.d2s.emoney.exception.ResourceNotFoundException
import com.d2s.emoney.model.SavingsGoal
import com.d2s.emoney.repository.SavingsGoalRepository
import com.d2s.emoney.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.OffsetDateTime

@Service
@Transactional
class SavingsGoalService(
    private val savingsGoalRepository: SavingsGoalRepository,
    private val userRepository: UserRepository
) {
    fun list(userId: Long): List<SavingsGoalResponse> =
        savingsGoalRepository.findAllByUserId(userId).map { SavingsGoalResponse.from(it) }

    fun create(userId: Long, request: SavingsGoalRequest): SavingsGoalResponse {
        val user = userRepository.findById(userId).orElseThrow { ResourceNotFoundException("User not found") }
        val goal = savingsGoalRepository.save(
            SavingsGoal(user = user, name = request.name, targetAmount = request.targetAmount, deadline = request.deadline)
        )
        return SavingsGoalResponse.from(goal)
    }

    fun update(userId: Long, id: Long, request: SavingsGoalRequest): SavingsGoalResponse {
        val goal = findOwned(userId, id)
        goal.name = request.name
        goal.targetAmount = request.targetAmount
        goal.deadline = request.deadline
        goal.updatedAt = OffsetDateTime.now()
        
        // Update completion status in case target amount changed
        if (goal.savedAmount >= goal.targetAmount) {
            goal.isCompleted = true
            goal.savedAmount = goal.targetAmount // cap at target
        } else {
            goal.isCompleted = false
        }
        return SavingsGoalResponse.from(savingsGoalRepository.save(goal))
    }

    fun delete(userId: Long, id: Long) = savingsGoalRepository.delete(findOwned(userId, id))

    fun contribute(userId: Long, id: Long, request: ContributeRequest): SavingsGoalResponse {
        val goal = findOwned(userId, id)
        
        val newAmount = goal.savedAmount + request.amount
        if (newAmount < BigDecimal.ZERO) {
            throw BadRequestException("Cannot withdraw more than current saved amount")
        }
        
        goal.savedAmount = newAmount
        goal.updatedAt = OffsetDateTime.now()
        
        // Update completion status
        if (goal.savedAmount >= goal.targetAmount) {
            goal.isCompleted = true
            goal.savedAmount = goal.targetAmount // cap at target
        } else {
            goal.isCompleted = false
        }
        
        return SavingsGoalResponse.from(savingsGoalRepository.save(goal))
    }

    private fun findOwned(userId: Long, id: Long): SavingsGoal {
        val g = savingsGoalRepository.findById(id).orElseThrow { ResourceNotFoundException("Goal not found") }
        if (g.user.id != userId) throw ResourceNotFoundException("Goal not found")
        return g
    }
}
