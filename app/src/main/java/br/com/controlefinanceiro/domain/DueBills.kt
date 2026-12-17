package br.com.controlefinanceiro.domain

import java.time.LocalDate
import java.time.YearMonth

data class DueBill(
    /** Identifica a ocorrência, para não notificar duas vezes. */
    val key: String,
    val name: String,
    val amountCents: Long,
    val dueDate: LocalDate,
)

/**
 * Contas em aberto que vencem amanhã. As que vencem hoje também entram, para cobrir
 * um aviso atrasado pelo sistema ou uma conta cadastrada em cima da hora.
 */
fun billsToNotify(
    today: LocalDate,
    expenses: List<Expense>,
    fixedBills: List<FixedBill>,
    payments: List<FixedBillPayment>,
): List<DueBill> {
    val window = today..today.plusDays(1)

    val oneOff = expenses.mapNotNull { expense ->
        val due = expense.dueDate ?: return@mapNotNull null
        if (expense.paid || due !in window) return@mapNotNull null
        DueBill("avulsa:${expense.id}:$due", expense.description, expense.amountCents, due)
    }

    // A janela pode cruzar a virada do mês.
    val months = setOf(YearMonth.from(window.start), YearMonth.from(window.endInclusive))
    val fixed = fixedBills.flatMap { bill ->
        months.mapNotNull { month ->
            val due = bill.dueDateIn(month) ?: return@mapNotNull null
            if (due !in window || FixedBillPayment(bill.id, month) in payments) return@mapNotNull null
            DueBill("fixa:${bill.id}:$due", bill.name, bill.amountCents, due)
        }
    }

    return (oneOff + fixed).sortedBy { it.dueDate }
}
