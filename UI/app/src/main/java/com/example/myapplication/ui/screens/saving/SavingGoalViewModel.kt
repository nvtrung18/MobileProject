package com.example.myapplication.ui.screens.saving

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.entity.SavingGoalEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SavingGoalViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val savingGoalDao = db.savingGoalDao()

    val goals: StateFlow<List<SavingGoalItem>> = savingGoalDao.getAllSavingGoals()
        .map { entities ->
            entities.map { e ->
                SavingGoalItem(
                    id = e.id,
                    title = e.title,
                    emoji = e.emoji,
                    targetAmount = e.targetAmount,
                    currentAmount = e.currentAmount,
                    deadline = e.deadline
                )
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addGoal(title: String, emoji: String, target: Long, deadline: String?) {
        viewModelScope.launch {
            delay(500)
            savingGoalDao.insertSavingGoal(
                SavingGoalEntity(
                    title = title,
                    emoji = emoji,
                    targetAmount = target,
                    deadline = deadline
                )
            )
        }
    }

    fun updateAmount(goalId: String, delta: Long, isAdd: Boolean) {
        viewModelScope.launch {
            delay(300)
            val currentGoals = goals.value
            val goal = currentGoals.find { it.id == goalId } ?: return@launch
            val newAmount = if (isAdd) goal.currentAmount + delta
            else (goal.currentAmount - delta).coerceAtLeast(0)
            
            savingGoalDao.insertSavingGoal(
                SavingGoalEntity(
                    id = goal.id,
                    title = goal.title,
                    emoji = goal.emoji,
                    targetAmount = goal.targetAmount,
                    currentAmount = newAmount,
                    deadline = goal.deadline
                )
            )
        }
    }

    fun deleteGoal(goalId: String) {
        viewModelScope.launch {
            delay(500)
            val goal = goals.value.find { it.id == goalId } ?: return@launch
            savingGoalDao.deleteSavingGoal(
                SavingGoalEntity(
                    id = goal.id,
                    title = goal.title,
                    emoji = goal.emoji,
                    targetAmount = goal.targetAmount,
                    currentAmount = goal.currentAmount,
                    deadline = goal.deadline
                )
            )
        }
    }
}
