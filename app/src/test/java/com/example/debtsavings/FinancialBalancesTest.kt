package com.example.debtsavings

import org.junit.Assert.assertEquals
import org.junit.Test

class FinancialBalancesTest {
    @Test
    fun savingsIgnoreCreditJournalEntries() {
        val transactions = listOf(
            Transaction("cash-in", 500.0, 1L, "Пополнение"),
            Transaction("credit-interest", -12.5, 2L, "Проценты", "credit-1"),
            Transaction("cash-out", -75.0, 3L, "Списание")
        )

        assertEquals(425.0, FinancialBalances.savings(transactions), 0.001)
    }

    @Test
    fun totalDebtIncludesPrincipalInterestAndFeesForEveryCredit() {
        val credits = listOf(
            credit("one", principal = 117000.0, interest = 125.5, fees = 30.0),
            credit("two", principal = 14600.0, interest = 10.0, fees = 4.5)
        )

        assertEquals(131770.0, FinancialBalances.totalDebt(credits), 0.001)
        assertEquals(-131770.0, FinancialBalances.signedDebt(credits), 0.001)
    }

    @Test
    fun emptyDebtIsZero() {
        assertEquals(0.0, FinancialBalances.signedDebt(emptyList()), 0.001)
    }

    private fun credit(
        id: String,
        principal: Double,
        interest: Double,
        fees: Double
    ) = Credit(
        id = id,
        name = id,
        rate = 0.0,
        termMonths = 12,
        monthlyPayment = 0.0,
        principal = principal,
        lastInterestDate = 1L,
        accruedInterest = interest,
        accruedFees = fees
    )
}
