package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "incomes")
data class IncomeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val sourceCategory: String,
    val isRecurring: Boolean,
    val dateMillis: Long,
    val note: String = ""
)

@Entity(tableName = "budget_envelopes")
data class BudgetEnvelopeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val allocatedAmount: Double,
    val iconKey: String,
    val colorHex: Long,
    val sortOrder: Int = 0
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val envelopeId: Long,
    val dateMillis: Long,
    val paymentMethod: String,
    val note: String = ""
)

@Entity(tableName = "household_items")
data class HouseholdItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val quantityLabel: String,
    val stockStatus: String, // IN_STOCK, LOW, OUT
    val estimatedPrice: Double,
    val isMonthlyEssential: Boolean = true
)

@Entity(tableName = "shopping_items")
data class ShoppingListItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val quantityLabel: String,
    val estimatedPrice: Double,
    val actualPrice: Double? = null,
    val isChecked: Boolean = false,
    val linkedHouseholdItemId: Long? = null,
    val monthKey: String
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val targetAmount: Double,
    val savedAmount: Double,
    val targetDateMillis: Long? = null,
    val iconKey: String,
    val colorHex: Long
)
