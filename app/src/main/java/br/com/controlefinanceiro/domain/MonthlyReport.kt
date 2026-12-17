package br.com.controlefinanceiro.domain

import java.time.YearMonth

data class MonthlyReport(
    val month: YearMonth,
    val incomeCents: Long,
    val oneOffCents: Long,
    val fixedCents: Long,
) {
    val expenseCents: Long get() = oneOffCents + fixedCents
    val balanceCents: Long get() = incomeCents - expenseCents

    companion object {
        fun of(
            month: YearMonth,
            incomes: List<Income>,
            expenses: List<Expense>,
            fixedBills: List<FixedBill>,
        ) = MonthlyReport(
            month = month,
            incomeCents = incomes
                .filter { YearMonth.from(it.expectedDate) == month }
                .sumOf { it.amountCents },
            oneOffCents = expenses
                .filter { YearMonth.from(it.referenceDate) == month }
                .sumOf { it.amountCents },
            fixedCents = fixedBills
                .filter { it.dueDateIn(month) != null }
                .sumOf { it.amountCents },
        )
    }
}
