package com.example.debtsavings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit

class DailyInterestTest {
    @Test
    fun dailyInterestIncreasesAggregateDebtAndPersistsIt() {
        val prefs = FakeSharedPreferences()
        val today = DailyInterest.startOfMoscowDay(System.currentTimeMillis())
        val credit = Credit(
            id = "daily",
            name = "Ежедневные проценты",
            rate = 36.5,
            termMonths = 12,
            monthlyPayment = 0.0,
            principal = 10000.0,
            lastInterestDate = today - TimeUnit.DAYS.toMillis(1)
        )
        val credits = mutableListOf(credit)
        val transactions = mutableListOf<Transaction>()

        assertTrue(DailyInterest.applyIfNeeded(prefs, transactions, credits, today))

        assertEquals(10010.0, FinancialBalances.totalDebt(credits), 0.001)
        assertEquals(-10.0, transactions.single().amount, 0.001)

        val restored = mutableListOf<Credit>()
        Persistence.loadCredits(prefs, restored)
        assertEquals(10010.0, FinancialBalances.totalDebt(restored), 0.001)
    }

    @Test
    fun scheduledAutoPaymentReducesAggregateDebt() {
        val prefs = FakeSharedPreferences()
        val today = DailyInterest.startOfMoscowDay(System.currentTimeMillis())
        val credit = Credit(
            id = "auto",
            name = "Автоотметка платежа",
            rate = 0.0,
            termMonths = 12,
            monthlyPayment = 300.0,
            principal = 1000.0,
            lastInterestDate = today,
            accruedInterest = 100.0,
            accruedFees = 20.0,
            nextMinPaymentDue = today,
            autoApplyMinPayment = true,
            paymentDay = 1
        )
        val credits = mutableListOf(credit)
        val transactions = mutableListOf<Transaction>()
        val before = FinancialBalances.totalDebt(credits)

        assertTrue(DailyInterest.applyIfNeeded(prefs, transactions, credits, today))

        assertEquals(1120.0, before, 0.001)
        assertEquals(820.0, FinancialBalances.totalDebt(credits), 0.001)
        assertEquals(300.0, transactions.single().amount, 0.001)
        assertEquals("auto", transactions.single().creditId)
    }
}
