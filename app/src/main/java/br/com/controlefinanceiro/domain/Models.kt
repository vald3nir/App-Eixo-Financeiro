package br.com.controlefinanceiro.domain

import java.time.LocalDate
import java.time.YearMonth

enum class PaymentMethod(val label: String) {
    PIX("Pix"),
    CASH("Dinheiro"),
    CARD("Cartão"),
}

/**
 * Gasto avulso. Sem [dueDate] é um gasto já pago na data [date].
 * Com [dueDate] é uma conta avulsa, que fica em aberto até [paid] ser verdadeiro.
 * Valores monetários são sempre em centavos, para evitar erros de arredondamento.
 */
data class Expense(
    val id: Long = 0,
    val description: String,
    val amountCents: Long,
    val date: LocalDate,
    val paymentMethod: PaymentMethod?,
    val dueDate: LocalDate? = null,
    val paid: Boolean = dueDate == null,
) {
    /** Data que define em qual mês o gasto entra no relatório. */
    val referenceDate: LocalDate get() = dueDate ?: date
}

/** Conta recorrente: vence todo mês, a partir de [firstDueDate], até [endMonth] (inclusive). */
data class FixedBill(
    val id: Long = 0,
    val name: String,
    val amountCents: Long,
    val firstDueDate: LocalDate,
    val endMonth: YearMonth? = null,
) {
    /** Vencimento no mês informado, ou null se a conta não vale para ele. */
    fun dueDateIn(month: YearMonth): LocalDate? {
        if (month < YearMonth.from(firstDueDate)) return null
        if (endMonth != null && month > endMonth) return null
        // Dia 31 em um mês de 30 dias (ou fevereiro) vence no último dia do mês.
        return month.atDay(minOf(firstDueDate.dayOfMonth, month.lengthOfMonth()))
    }
}

data class FixedBillPayment(val billId: Long, val month: YearMonth)

data class Income(
    val id: Long = 0,
    val source: String,
    val amountCents: Long,
    val expectedDate: LocalDate,
)
