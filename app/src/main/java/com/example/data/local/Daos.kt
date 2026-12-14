package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface IncomeDao {
    @Query("SELECT * FROM incomes ORDER BY dateMillis DESC, id DESC")
    fun observeAll(): Flow<List<IncomeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: IncomeEntity): Long

    @Update
    suspend fun update(item: IncomeEntity)

    @Delete
    suspend fun delete(item: IncomeEntity)

    @Query("DELETE FROM incomes")
    suspend fun deleteAll()
}

@Dao
interface EnvelopeDao {
    @Query("SELECT * FROM budget_envelopes ORDER BY sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<BudgetEnvelopeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: BudgetEnvelopeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<BudgetEnvelopeEntity>): List<Long>

    @Update
    suspend fun update(item: BudgetEnvelopeEntity)

    @Delete
    suspend fun delete(item: BudgetEnvelopeEntity)

    @Query("DELETE FROM budget_envelopes")
    suspend fun deleteAll()
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY dateMillis DESC, id DESC")
    fun observeAll(): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ExpenseEntity): Long

    @Update
    suspend fun update(item: ExpenseEntity)

    @Delete
    suspend fun delete(item: ExpenseEntity)

    @Query("DELETE FROM expenses")
    suspend fun deleteAll()
}

@Dao
interface HouseholdItemDao {
    @Query("SELECT * FROM household_items ORDER BY CASE stockStatus WHEN 'OUT' THEN 0 WHEN 'LOW' THEN 1 ELSE 2 END, name ASC")
    fun observeAll(): Flow<List<HouseholdItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: HouseholdItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<HouseholdItemEntity>)

    @Update
    suspend fun update(item: HouseholdItemEntity)

    @Delete
    suspend fun delete(item: HouseholdItemEntity)

    @Query("DELETE FROM household_items")
    suspend fun deleteAll()
}

@Dao
interface ShoppingListDao {
    @Query("SELECT * FROM shopping_items ORDER BY isChecked ASC, id DESC")
    fun observeAll(): Flow<List<ShoppingListItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ShoppingListItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ShoppingListItemEntity>)

    @Update
    suspend fun update(item: ShoppingListItemEntity)

    @Delete
    suspend fun delete(item: ShoppingListItemEntity)

    @Query("DELETE FROM shopping_items WHERE isChecked = 1")
    suspend fun deleteChecked()

    @Query("DELETE FROM shopping_items")
    suspend fun deleteAll()
}

@Dao
interface SavingsGoalDao {
    @Query("SELECT * FROM savings_goals ORDER BY id ASC")
    fun observeAll(): Flow<List<SavingsGoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: SavingsGoalEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SavingsGoalEntity>)

    @Update
    suspend fun update(item: SavingsGoalEntity)

    @Delete
    suspend fun delete(item: SavingsGoalEntity)

    @Query("DELETE FROM savings_goals")
    suspend fun deleteAll()
}
