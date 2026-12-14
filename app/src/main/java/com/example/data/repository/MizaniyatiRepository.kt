package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.BudgetEnvelopeEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.HouseholdItemEntity
import com.example.data.local.IncomeEntity
import com.example.data.local.MizaniyatiDatabase
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.ShoppingListItemEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MizaniyatiRepository(private val db: MizaniyatiDatabase) {

    private val incomeDao = db.incomeDao()
    private val envelopeDao = db.envelopeDao()
    private val expenseDao = db.expenseDao()
    private val householdItemDao = db.householdItemDao()
    private val shoppingListDao = db.shoppingListDao()
    private val savingsGoalDao = db.savingsGoalDao()

    val incomesFlow: Flow<List<IncomeEntity>> = incomeDao.observeAll()
    val envelopesFlow: Flow<List<BudgetEnvelopeEntity>> = envelopeDao.observeAll()
    val expensesFlow: Flow<List<ExpenseEntity>> = expenseDao.observeAll()
    val householdItemsFlow: Flow<List<HouseholdItemEntity>> = householdItemDao.observeAll()
    val shoppingItemsFlow: Flow<List<ShoppingListItemEntity>> = shoppingListDao.observeAll()
    val savingsGoalsFlow: Flow<List<SavingsGoalEntity>> = savingsGoalDao.observeAll()

    suspend fun addIncome(income: IncomeEntity) = incomeDao.insert(income)
    suspend fun updateIncome(income: IncomeEntity) = incomeDao.update(income)
    suspend fun deleteIncome(income: IncomeEntity) = incomeDao.delete(income)

    suspend fun addEnvelope(envelope: BudgetEnvelopeEntity) = envelopeDao.insert(envelope)
    suspend fun updateEnvelope(envelope: BudgetEnvelopeEntity) = envelopeDao.update(envelope)
    suspend fun deleteEnvelope(envelope: BudgetEnvelopeEntity) = envelopeDao.delete(envelope)

    suspend fun addExpense(expense: ExpenseEntity) = expenseDao.insert(expense)
    suspend fun updateExpense(expense: ExpenseEntity) = expenseDao.update(expense)
    suspend fun deleteExpense(expense: ExpenseEntity) = expenseDao.delete(expense)

    suspend fun addHouseholdItem(item: HouseholdItemEntity) = householdItemDao.insert(item)
    suspend fun updateHouseholdItem(item: HouseholdItemEntity) = householdItemDao.update(item)
    suspend fun deleteHouseholdItem(item: HouseholdItemEntity) = householdItemDao.delete(item)

    suspend fun addShoppingItem(item: ShoppingListItemEntity) = shoppingListDao.insert(item)
    suspend fun updateShoppingItem(item: ShoppingListItemEntity) = shoppingListDao.update(item)
    suspend fun deleteShoppingItem(item: ShoppingListItemEntity) = shoppingListDao.delete(item)

    suspend fun addSavingsGoal(goal: SavingsGoalEntity) = savingsGoalDao.insert(goal)
    suspend fun updateSavingsGoal(goal: SavingsGoalEntity) = savingsGoalDao.update(goal)
    suspend fun deleteSavingsGoal(goal: SavingsGoalEntity) = savingsGoalDao.delete(goal)

    suspend fun contributeToGoal(goal: SavingsGoalEntity, amount: Double) {
        if (amount <= 0.0) return
        savingsGoalDao.update(goal.copy(savedAmount = goal.savedAmount + amount))
    }

    suspend fun sendHouseholdItemToShoppingList(item: HouseholdItemEntity) {
        val currentMonthKey = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
        shoppingListDao.insert(
            ShoppingListItemEntity(
                name = item.name,
                category = item.category,
                quantityLabel = item.quantityLabel,
                estimatedPrice = item.estimatedPrice,
                isChecked = false,
                linkedHouseholdItemId = item.id,
                monthKey = currentMonthKey
            )
        )
    }

    suspend fun checkoutCheckedShoppingItems(
        checkedItems: List<ShoppingListItemEntity>,
        targetEnvelopeId: Long,
        paymentMethod: String
    ) {
        if (checkedItems.isEmpty()) return
        val total = checkedItems.sumOf { it.actualPrice ?: it.estimatedPrice }
        val summaryTitle = if (checkedItems.size == 1) {
            checkedItems.first().name
        } else {
            "Monthly Shopping (${checkedItems.size} items)"
        }
        val notes = checkedItems.joinToString(", ") { it.name }
        db.withTransaction {
            expenseDao.insert(
                ExpenseEntity(
                    title = summaryTitle,
                    amount = total,
                    envelopeId = targetEnvelopeId,
                    dateMillis = System.currentTimeMillis(),
                    paymentMethod = paymentMethod,
                    note = notes
                )
            )
            val householdItems = householdItemDao.observeAll().first().associateBy { it.id }
            checkedItems.forEach { shoppingItem ->
                shoppingItem.linkedHouseholdItemId?.let { linkedId ->
                    householdItems[linkedId]?.let { hh ->
                        householdItemDao.update(hh.copy(stockStatus = "IN_STOCK"))
                    }
                }
            }
            shoppingListDao.deleteChecked()
        }
    }

    suspend fun clearAllData() {
        db.withTransaction {
            expenseDao.deleteAll()
            incomeDao.deleteAll()
            envelopeDao.deleteAll()
            householdItemDao.deleteAll()
            shoppingListDao.deleteAll()
            savingsGoalDao.deleteAll()
        }
    }

    suspend fun seedStarterData(initialMonthlySalary: Double? = null) {
        db.withTransaction {
            expenseDao.deleteAll()
            incomeDao.deleteAll()
            envelopeDao.deleteAll()
            householdItemDao.deleteAll()
            shoppingListDao.deleteAll()
            savingsGoalDao.deleteAll()

            val now = System.currentTimeMillis()
            val cal = Calendar.getInstance()
            val monthKey = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())

            val salary = initialMonthlySalary?.takeIf { it > 0 } ?: 9500.0
            incomeDao.insert(
                IncomeEntity(
                    title = "Primary Salary",
                    amount = salary,
                    sourceCategory = "Salary",
                    isRecurring = true,
                    dateMillis = daysAgo(now, 12),
                    note = "Monthly household deposit"
                )
            )
            incomeDao.insert(
                IncomeEntity(
                    title = "Weekend Consulting",
                    amount = (salary * 0.16).toInt().toDouble(),
                    sourceCategory = "Freelance",
                    isRecurring = false,
                    dateMillis = daysAgo(now, 4),
                    note = "Side project milestone"
                )
            )

            val scale = salary / 9500.0
            val envelopeIds = envelopeDao.insertAll(
                listOf(
                    BudgetEnvelopeEntity(
                        name = "Groceries & Pantry",
                        allocatedAmount = (2600 * scale).toInt().toDouble(),
                        iconKey = "groceries",
                        colorHex = 0xFF0D6E52,
                        sortOrder = 0
                    ),
                    BudgetEnvelopeEntity(
                        name = "Rent & Housing",
                        allocatedAmount = (3200 * scale).toInt().toDouble(),
                        iconKey = "home",
                        colorHex = 0xFF255B73,
                        sortOrder = 1
                    ),
                    BudgetEnvelopeEntity(
                        name = "Bills & Utilities",
                        allocatedAmount = (850 * scale).toInt().toDouble(),
                        iconKey = "bolt",
                        colorHex = 0xFFB56D1B,
                        sortOrder = 2
                    ),
                    BudgetEnvelopeEntity(
                        name = "Transport & Fuel",
                        allocatedAmount = (750 * scale).toInt().toDouble(),
                        iconKey = "car",
                        colorHex = 0xFF4F5D75,
                        sortOrder = 3
                    ),
                    BudgetEnvelopeEntity(
                        name = "Family & Dining",
                        allocatedAmount = (900 * scale).toInt().toDouble(),
                        iconKey = "restaurant",
                        colorHex = 0xFFA44A3F,
                        sortOrder = 4
                    ),
                    BudgetEnvelopeEntity(
                        name = "Health & Care",
                        allocatedAmount = (600 * scale).toInt().toDouble(),
                        iconKey = "health",
                        colorHex = 0xFF5D7052,
                        sortOrder = 5
                    )
                )
            )

            val groceriesId = envelopeIds[0]
            val housingId = envelopeIds[1]
            val billsId = envelopeIds[2]
            val transportId = envelopeIds[3]
            val diningId = envelopeIds[4]

            expenseDao.insert(
                ExpenseEntity(
                    title = "Monthly Apartment Rent",
                    amount = (3200 * scale).toInt().toDouble(),
                    envelopeId = housingId,
                    dateMillis = daysAgo(now, 10),
                    paymentMethod = "Bank Transfer",
                    note = "Auto-transfer for month"
                )
            )
            expenseDao.insert(
                ExpenseEntity(
                    title = "Fresh Market & Vegetables",
                    amount = (420 * scale).toInt().toDouble(),
                    envelopeId = groceriesId,
                    dateMillis = daysAgo(now, 6),
                    paymentMethod = "Cash",
                    note = "Weekly produce haul"
                )
            )
            expenseDao.insert(
                ExpenseEntity(
                    title = "Supermarket Pantry Restock",
                    amount = (680 * scale).toInt().toDouble(),
                    envelopeId = groceriesId,
                    dateMillis = daysAgo(now, 2),
                    paymentMethod = "Card",
                    note = "Grains, dairy & olive oil"
                )
            )
            expenseDao.insert(
                ExpenseEntity(
                    title = "Fiber Internet & Electricity",
                    amount = (540 * scale).toInt().toDouble(),
                    envelopeId = billsId,
                    dateMillis = daysAgo(now, 5),
                    paymentMethod = "Card",
                    note = "Monthly utility bill"
                )
            )
            expenseDao.insert(
                ExpenseEntity(
                    title = "Fuel & Tram Pass",
                    amount = (310 * scale).toInt().toDouble(),
                    envelopeId = transportId,
                    dateMillis = daysAgo(now, 3),
                    paymentMethod = "Cash",
                    note = "Commute recharge"
                )
            )
            expenseDao.insert(
                ExpenseEntity(
                    title = "Friday Family Dinner",
                    amount = (290 * scale).toInt().toDouble(),
                    envelopeId = diningId,
                    dateMillis = daysAgo(now, 1),
                    paymentMethod = "Card",
                    note = "Dinner together"
                )
            )

            householdItemDao.insertAll(
                listOf(
                    HouseholdItemEntity(
                        name = "Extra Virgin Olive Oil",
                        category = "Pantry",
                        quantityLabel = "2 L bottle",
                        stockStatus = "LOW",
                        estimatedPrice = 165.0
                    ),
                    HouseholdItemEntity(
                        name = "Laundry Detergent",
                        category = "Cleaning",
                        quantityLabel = "3 L jug",
                        stockStatus = "OUT",
                        estimatedPrice = 95.0
                    ),
                    HouseholdItemEntity(
                        name = "Whole Grain Flour & Semolina",
                        category = "Pantry",
                        quantityLabel = "5 kg bag",
                        stockStatus = "IN_STOCK",
                        estimatedPrice = 60.0
                    ),
                    HouseholdItemEntity(
                        name = "Dishwashing Liquid",
                        category = "Cleaning",
                        quantityLabel = "1 L bottle",
                        stockStatus = "LOW",
                        estimatedPrice = 32.0
                    ),
                    HouseholdItemEntity(
                        name = "Roasted Coffee & Mint Tea",
                        category = "Pantry",
                        quantityLabel = "500 g",
                        stockStatus = "IN_STOCK",
                        estimatedPrice = 75.0
                    ),
                    HouseholdItemEntity(
                        name = "Bathroom Paper & Tissues",
                        category = "Personal Care",
                        quantityLabel = "12 pack",
                        stockStatus = "OUT",
                        estimatedPrice = 54.0
                    )
                )
            )

            shoppingListDao.insertAll(
                listOf(
                    ShoppingListItemEntity(
                        name = "Laundry Detergent",
                        category = "Cleaning",
                        quantityLabel = "3 L jug",
                        estimatedPrice = 95.0,
                        isChecked = false,
                        monthKey = monthKey
                    ),
                    ShoppingListItemEntity(
                        name = "Extra Virgin Olive Oil",
                        category = "Pantry",
                        quantityLabel = "2 L bottle",
                        estimatedPrice = 165.0,
                        isChecked = false,
                        monthKey = monthKey
                    ),
                    ShoppingListItemEntity(
                        name = "Seasonal Fruits & Citrus",
                        category = "Produce",
                        quantityLabel = "4 kg",
                        estimatedPrice = 65.0,
                        isChecked = true,
                        actualPrice = 60.0,
                        monthKey = monthKey
                    ),
                    ShoppingListItemEntity(
                        name = "Free-Range Eggs & Milk",
                        category = "Dairy",
                        quantityLabel = "30 pack + 4 L",
                        estimatedPrice = 88.0,
                        isChecked = false,
                        monthKey = monthKey
                    )
                )
            )

            savingsGoalDao.insertAll(
                listOf(
                    SavingsGoalEntity(
                        title = "Emergency Cushion",
                        targetAmount = 25000.0,
                        savedAmount = 14200.0,
                        targetDateMillis = monthsAhead(cal, 6),
                        iconKey = "shield",
                        colorHex = 0xFF0D6E52
                    ),
                    SavingsGoalEntity(
                        title = "Family Holiday Trip",
                        targetAmount = 12000.0,
                        savedAmount = 5400.0,
                        targetDateMillis = monthsAhead(cal, 4),
                        iconKey = "flight",
                        colorHex = 0xFF255B73
                    ),
                    SavingsGoalEntity(
                        title = "Solar Kitchen Upgrade",
                        targetAmount = 6500.0,
                        savedAmount = 4900.0,
                        targetDateMillis = monthsAhead(cal, 2),
                        iconKey = "home",
                        colorHex = 0xFFB56D1B
                    )
                )
            )
        }
    }

    suspend fun buildExportCsv(): String {
        val incomes = incomesFlow.first()
        val envelopes = envelopesFlow.first().associateBy { it.id }
        val expenses = expensesFlow.first()
        val goals = savingsGoalsFlow.first()
        val df = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        return buildString {
            appendLine("TYPE,DATE,TITLE,CATEGORY_OR_ENVELOPE,AMOUNT,NOTES")
            incomes.forEach {
                appendLine("INCOME,${df.format(Date(it.dateMillis))},\"${it.title.replace("\"", "'")}\",\"${it.sourceCategory}\",${it.amount},\"${it.note.replace("\"", "'")}\"")
            }
            expenses.forEach {
                val envName = envelopes[it.envelopeId]?.name ?: "Unassigned"
                appendLine("EXPENSE,${df.format(Date(it.dateMillis))},\"${it.title.replace("\"", "'")}\",\"$envName\",-${it.amount},\"${it.note.replace("\"", "'")}\"")
            }
            goals.forEach {
                appendLine("SAVINGS_GOAL,,\"${it.title.replace("\"", "'")}\",Target:${it.targetAmount},${it.savedAmount},")
            }
        }
    }

    private fun daysAgo(now: Long, days: Int): Long = now - days * 86_400_000L

    private fun monthsAhead(base: Calendar, months: Int): Long {
        val copy = base.clone() as Calendar
        copy.add(Calendar.MONTH, months)
        return copy.timeInMillis
    }
}
