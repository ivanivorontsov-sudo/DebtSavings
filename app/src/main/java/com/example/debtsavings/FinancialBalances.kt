package com.example.debtsavings

/**
 * Итоги главного экрана. Свободные деньги не смешиваются с проводками по кредитам.
 * Долг считается по реальным остаткам кредита, а не суммированием строк журнала.
 */
object FinancialBalances {
    fun savings(transactions: List<Transaction>): Double =
        transactions.asSequence()
            .filter { it.creditId == null }
            .sumOf { it.amount }

    fun totalDebt(credits: List<Credit>): Double =
        credits.sumOf { it.principal + it.accruedInterest + it.accruedFees }
            .coerceAtLeast(0.0)

    fun signedDebt(credits: List<Credit>): Double = -totalDebt(credits)
}
