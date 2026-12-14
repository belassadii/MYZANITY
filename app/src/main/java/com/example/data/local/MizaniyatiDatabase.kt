package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        IncomeEntity::class,
        BudgetEnvelopeEntity::class,
        ExpenseEntity::class,
        HouseholdItemEntity::class,
        ShoppingListItemEntity::class,
        SavingsGoalEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MizaniyatiDatabase : RoomDatabase() {
    abstract fun incomeDao(): IncomeDao
    abstract fun envelopeDao(): EnvelopeDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun householdItemDao(): HouseholdItemDao
    abstract fun shoppingListDao(): ShoppingListDao
    abstract fun savingsGoalDao(): SavingsGoalDao

    companion object {
        @Volatile
        private var INSTANCE: MizaniyatiDatabase? = null

        fun getInstance(context: Context): MizaniyatiDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MizaniyatiDatabase::class.java,
                    "mizaniyati_offline.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
