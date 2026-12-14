package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.MizaniyatiDatabase
import com.example.data.repository.MizaniyatiRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    private lateinit var database: MizaniyatiDatabase
    private lateinit var repository: MizaniyatiRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, MizaniyatiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = MizaniyatiRepository(database)
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun `read app name string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Mizaniyati", appName)
    }

    @Test
    fun `starter data seeds offline envelopes and shopping checkout logs expense`() = runTest {
        repository.seedStarterData(10000.0)
        val envelopes = repository.envelopesFlow.first()
        val shoppingBefore = repository.shoppingItemsFlow.first()
        assertTrue(envelopes.isNotEmpty())
        assertTrue(shoppingBefore.any { it.isChecked })

        val checked = shoppingBefore.filter { it.isChecked }
        val expensesBeforeCount = repository.expensesFlow.first().size
        repository.checkoutCheckedShoppingItems(
            checkedItems = checked,
            targetEnvelopeId = envelopes.first().id,
            paymentMethod = "Card"
        )
        val expensesAfter = repository.expensesFlow.first()
        val shoppingAfter = repository.shoppingItemsFlow.first()
        assertEquals(expensesBeforeCount + 1, expensesAfter.size)
        assertTrue(shoppingAfter.none { it.isChecked })
    }
}
