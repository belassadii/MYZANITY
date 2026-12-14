package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BudgetEnvelopeEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.HouseholdItemEntity
import com.example.data.local.IncomeEntity
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.ShoppingListItemEntity
import com.example.data.local.ThemeMode
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.MizaniyatiRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class EnvelopeSummary(
    val envelope: BudgetEnvelopeEntity,
    val spent: Double,
    val transactionCount: Int
) {
    val remaining: Double get() = envelope.allocatedAmount - spent
    val progressRatio: Float
        get() = if (envelope.allocatedAmount > 0) (spent / envelope.allocatedAmount).toFloat() else 0f
}

data class MizaniyatiUiState(
    val isLoading: Boolean = true,
    val preferences: UserPreferences = UserPreferences(),
    val incomes: List<IncomeEntity> = emptyList(),
    val envelopes: List<BudgetEnvelopeEntity> = emptyList(),
    val envelopeSummaries: List<EnvelopeSummary> = emptyList(),
    val expenses: List<ExpenseEntity> = emptyList(),
    val householdItems: List<HouseholdItemEntity> = emptyList(),
    val shoppingItems: List<ShoppingListItemEntity> = emptyList(),
    val savingsGoals: List<SavingsGoalEntity> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalAllocated: Double = 0.0,
    val totalSpent: Double = 0.0,
    val totalSaved: Double = 0.0,
    val shoppingEstimatedTotal: Double = 0.0,
    val shoppingCheckedCount: Int = 0
) {
    val unallocatedIncome: Double get() = totalIncome - totalAllocated
    val remainingBudget: Double get() = totalIncome - totalSpent
    val lowOrOutHouseholdCount: Int get() = householdItems.count { it.stockStatus != "IN_STOCK" }
}

class MizaniyatiViewModel(
    private val repository: MizaniyatiRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val coreDataFlow = combine(
        preferencesRepository.preferencesFlow,
        repository.incomesFlow,
        repository.envelopesFlow,
        repository.expensesFlow
    ) { prefs, incomes, envelopes, expenses ->
        CoreDataBundle(prefs, incomes, envelopes, expenses)
    }

    private val planningDataFlow = combine(
        repository.householdItemsFlow,
        repository.shoppingItemsFlow,
        repository.savingsGoalsFlow
    ) { household, shopping, goals ->
        PlanningDataBundle(household, shopping, goals)
    }

    val uiState: StateFlow<MizaniyatiUiState> = combine(
        coreDataFlow,
        planningDataFlow
    ) { core, planning ->
        val expensesByEnvelope = core.expenses.groupBy { it.envelopeId }
        val summaries = core.envelopes.map { env ->
            val list = expensesByEnvelope[env.id].orEmpty()
            EnvelopeSummary(
                envelope = env,
                spent = list.sumOf { it.amount },
                transactionCount = list.size
            )
        }
        val totalIncome = core.incomes.sumOf { it.amount }
        val totalAllocated = core.envelopes.sumOf { it.allocatedAmount }
        val totalSpent = core.expenses.sumOf { it.amount }
        val totalSaved = planning.goals.sumOf { it.savedAmount }

        MizaniyatiUiState(
            isLoading = false,
            preferences = core.prefs,
            incomes = core.incomes,
            envelopes = core.envelopes,
            envelopeSummaries = summaries,
            expenses = core.expenses,
            householdItems = planning.household,
            shoppingItems = planning.shopping,
            savingsGoals = planning.goals,
            totalIncome = totalIncome,
            totalAllocated = totalAllocated,
            totalSpent = totalSpent,
            totalSaved = totalSaved,
            shoppingEstimatedTotal = planning.shopping.sumOf { it.actualPrice ?: it.estimatedPrice },
            shoppingCheckedCount = planning.shopping.count { it.isChecked }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MizaniyatiUiState()
    )

    fun completeOnboarding(
        userName: String,
        currencyCode: String,
        initialMonthlyIncome: Double?,
        loadStarterTemplate: Boolean
    ) {
        viewModelScope.launch {
            if (loadStarterTemplate) {
                repository.seedStarterData(initialMonthlyIncome)
            } else if (initialMonthlyIncome != null && initialMonthlyIncome > 0) {
                repository.addIncome(
                    IncomeEntity(
                        title = "Monthly Income",
                        amount = initialMonthlyIncome,
                        sourceCategory = "Salary",
                        isRecurring = true,
                        dateMillis = System.currentTimeMillis(),
                        note = "Initial setup"
                    )
                )
            }
            preferencesRepository.completeOnboarding(userName, currencyCode)
        }
    }

    fun reopenOnboarding() {
        viewModelScope.launch {
            preferencesRepository.setOnboardingCompleted(false)
        }
    }

    fun updateUserName(name: String) {
        viewModelScope.launch { preferencesRepository.updateUserName(name) }
    }

    fun updateCurrency(code: String) {
        viewModelScope.launch { preferencesRepository.updateCurrencyCode(code) }
    }

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.updateThemeMode(mode) }
    }

    fun updateBudgetCycleStartDay(day: Int) {
        viewModelScope.launch { preferencesRepository.updateBudgetCycleStartDay(day) }
    }

    fun addIncome(
        title: String,
        amount: Double,
        sourceCategory: String,
        isRecurring: Boolean,
        note: String
    ) {
        viewModelScope.launch {
            repository.addIncome(
                IncomeEntity(
                    title = title.trim(),
                    amount = amount,
                    sourceCategory = sourceCategory,
                    isRecurring = isRecurring,
                    dateMillis = System.currentTimeMillis(),
                    note = note.trim()
                )
            )
        }
    }

    fun deleteIncome(income: IncomeEntity) {
        viewModelScope.launch { repository.deleteIncome(income) }
    }

    fun saveEnvelope(
        existing: BudgetEnvelopeEntity? = null,
        name: String,
        allocatedAmount: Double,
        iconKey: String,
        colorHex: Long
    ) {
        viewModelScope.launch {
            if (existing == null) {
                repository.addEnvelope(
                    BudgetEnvelopeEntity(
                        name = name.trim(),
                        allocatedAmount = allocatedAmount,
                        iconKey = iconKey,
                        colorHex = colorHex,
                        sortOrder = uiState.value.envelopes.size
                    )
                )
            } else {
                repository.updateEnvelope(
                    existing.copy(
                        name = name.trim(),
                        allocatedAmount = allocatedAmount,
                        iconKey = iconKey,
                        colorHex = colorHex
                    )
                )
            }
        }
    }

    fun deleteEnvelope(envelope: BudgetEnvelopeEntity) {
        viewModelScope.launch { repository.deleteEnvelope(envelope) }
    }

    fun addExpense(
        title: String,
        amount: Double,
        envelopeId: Long,
        dateMillis: Long,
        paymentMethod: String,
        note: String
    ) {
        viewModelScope.launch {
            repository.addExpense(
                ExpenseEntity(
                    title = title.trim(),
                    amount = amount,
                    envelopeId = envelopeId,
                    dateMillis = dateMillis,
                    paymentMethod = paymentMethod,
                    note = note.trim()
                )
            )
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch { repository.deleteExpense(expense) }
    }

    fun saveHouseholdItem(
        existing: HouseholdItemEntity? = null,
        name: String,
        category: String,
        quantityLabel: String,
        stockStatus: String,
        estimatedPrice: Double,
        isMonthlyEssential: Boolean
    ) {
        viewModelScope.launch {
            if (existing == null) {
                repository.addHouseholdItem(
                    HouseholdItemEntity(
                        name = name.trim(),
                        category = category,
                        quantityLabel = quantityLabel.trim(),
                        stockStatus = stockStatus,
                        estimatedPrice = estimatedPrice,
                        isMonthlyEssential = isMonthlyEssential
                    )
                )
            } else {
                repository.updateHouseholdItem(
                    existing.copy(
                        name = name.trim(),
                        category = category,
                        quantityLabel = quantityLabel.trim(),
                        stockStatus = stockStatus,
                        estimatedPrice = estimatedPrice,
                        isMonthlyEssential = isMonthlyEssential
                    )
                )
            }
        }
    }

    fun cycleStockStatus(item: HouseholdItemEntity) {
        val next = when (item.stockStatus) {
            "IN_STOCK" -> "LOW"
            "LOW" -> "OUT"
            else -> "IN_STOCK"
        }
        viewModelScope.launch { repository.updateHouseholdItem(item.copy(stockStatus = next)) }
    }

    fun sendToShoppingList(item: HouseholdItemEntity) {
        viewModelScope.launch { repository.sendHouseholdItemToShoppingList(item) }
    }

    fun deleteHouseholdItem(item: HouseholdItemEntity) {
        viewModelScope.launch { repository.deleteHouseholdItem(item) }
    }

    fun addShoppingItem(
        name: String,
        category: String,
        quantityLabel: String,
        estimatedPrice: Double
    ) {
        val monthKey = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
        viewModelScope.launch {
            repository.addShoppingItem(
                ShoppingListItemEntity(
                    name = name.trim(),
                    category = category,
                    quantityLabel = quantityLabel.trim().ifBlank { "1 unit" },
                    estimatedPrice = estimatedPrice,
                    isChecked = false,
                    monthKey = monthKey
                )
            )
        }
    }

    fun toggleShoppingItemChecked(item: ShoppingListItemEntity) {
        viewModelScope.launch {
            repository.updateShoppingItem(item.copy(isChecked = !item.isChecked))
        }
    }

    fun updateShoppingItemPrice(item: ShoppingListItemEntity, actualPrice: Double) {
        viewModelScope.launch {
            repository.updateShoppingItem(item.copy(actualPrice = actualPrice))
        }
    }

    fun deleteShoppingItem(item: ShoppingListItemEntity) {
        viewModelScope.launch { repository.deleteShoppingItem(item) }
    }

    fun checkoutCheckedShoppingItems(targetEnvelopeId: Long, paymentMethod: String) {
        val checked = uiState.value.shoppingItems.filter { it.isChecked }
        viewModelScope.launch {
            repository.checkoutCheckedShoppingItems(checked, targetEnvelopeId, paymentMethod)
        }
    }

    fun saveSavingsGoal(
        existing: SavingsGoalEntity? = null,
        title: String,
        targetAmount: Double,
        savedAmount: Double,
        iconKey: String,
        colorHex: Long
    ) {
        viewModelScope.launch {
            if (existing == null) {
                repository.addSavingsGoal(
                    SavingsGoalEntity(
                        title = title.trim(),
                        targetAmount = targetAmount,
                        savedAmount = savedAmount,
                        iconKey = iconKey,
                        colorHex = colorHex
                    )
                )
            } else {
                repository.updateSavingsGoal(
                    existing.copy(
                        title = title.trim(),
                        targetAmount = targetAmount,
                        savedAmount = savedAmount,
                        iconKey = iconKey,
                        colorHex = colorHex
                    )
                )
            }
        }
    }

    fun contributeToGoal(goal: SavingsGoalEntity, amount: Double) {
        viewModelScope.launch { repository.contributeToGoal(goal, amount) }
    }

    fun deleteSavingsGoal(goal: SavingsGoalEntity) {
        viewModelScope.launch { repository.deleteSavingsGoal(goal) }
    }

    fun resetDemoData() {
        viewModelScope.launch { repository.seedStarterData() }
    }

    fun clearAllData() {
        viewModelScope.launch { repository.clearAllData() }
    }

    suspend fun generateExportCsv(): String = repository.buildExportCsv()

    private data class CoreDataBundle(
        val prefs: UserPreferences,
        val incomes: List<IncomeEntity>,
        val envelopes: List<BudgetEnvelopeEntity>,
        val expenses: List<ExpenseEntity>
    )

    private data class PlanningDataBundle(
        val household: List<HouseholdItemEntity>,
        val shopping: List<ShoppingListItemEntity>,
        val goals: List<SavingsGoalEntity>
    )

    class Factory(
        private val repository: MizaniyatiRepository,
        private val preferencesRepository: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MizaniyatiViewModel(repository, preferencesRepository) as T
        }
    }
}
