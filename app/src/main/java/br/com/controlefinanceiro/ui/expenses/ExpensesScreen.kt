package br.com.controlefinanceiro.ui.expenses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.controlefinanceiro.domain.Expense
import br.com.controlefinanceiro.domain.Money
import br.com.controlefinanceiro.domain.PaymentMethod
import br.com.controlefinanceiro.ui.components.AmountInput
import br.com.controlefinanceiro.ui.components.ConfirmDialog
import br.com.controlefinanceiro.ui.components.DateInput
import br.com.controlefinanceiro.ui.components.FormSheet
import br.com.controlefinanceiro.ui.components.MonthlyListScreen
import br.com.controlefinanceiro.ui.components.TextInput
import br.com.controlefinanceiro.ui.components.formatted
import java.time.LocalDate

@Composable
fun ExpensesScreen(viewModel: ExpensesViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showForm by rememberSaveable { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Expense?>(null) }
    var toPay by remember { mutableStateOf<Expense?>(null) }

    MonthlyListScreen(
        title = "Gastos avulsos",
        month = state.month,
        onPrevious = viewModel::previousMonth,
        onNext = viewModel::nextMonth,
        onAdd = { showForm = true },
        isEmpty = state.expenses.isEmpty(),
        emptyText = "Nenhum gasto neste mês.",
    ) {
        items(state.expenses, key = { it.id }) { expense ->
            ExpenseRow(
                expense = expense,
                onPay = { toPay = expense },
                onReopen = { viewModel.setPaid(expense.id, null) },
                onDelete = { toDelete = expense },
            )
            HorizontalDivider()
        }
    }

    if (showForm) {
        ExpenseForm(
            onSave = {
                viewModel.add(it)
                showForm = false
            },
            onDismiss = { showForm = false },
        )
    }

    toDelete?.let { expense ->
        ConfirmDialog(
            title = "Excluir gasto?",
            text = "${expense.description} (${Money.format(expense.amountCents)})",
            confirmLabel = "Excluir",
            onConfirm = {
                viewModel.delete(expense.id)
                toDelete = null
            },
            onDismiss = { toDelete = null },
        )
    }

    toPay?.let { expense ->
        AlertDialog(
            onDismissRequest = { toPay = null },
            title = { Text("Como foi pago?") },
            text = {
                Column {
                    PaymentMethod.entries.forEach { method ->
                        TextButton(onClick = {
                            viewModel.setPaid(expense.id, method)
                            toPay = null
                        }) { Text(method.label) }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { toPay = null }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun ExpenseRow(expense: Expense, onPay: () -> Unit, onReopen: () -> Unit, onDelete: () -> Unit) {
    val details = when {
        expense.dueDate == null -> "${expense.date.formatted()} · ${expense.paymentMethod?.label}"
        expense.paid -> "Venc. ${expense.dueDate.formatted()} · Paga (${expense.paymentMethod?.label})"
        else -> "Venc. ${expense.dueDate.formatted()} · Em aberto"
    }
    ListItem(
        headlineContent = { Text(expense.description) },
        supportingContent = {
            Column {
                Text(details)
                if (expense.dueDate != null) {
                    TextButton(onClick = if (expense.paid) onReopen else onPay) {
                        Text(if (expense.paid) "Reabrir" else "Marcar como paga")
                    }
                }
            }
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(Money.format(expense.amountCents))
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Excluir") }
            }
        },
    )
}

@Composable
private fun ExpenseForm(onSave: (Expense) -> Unit, onDismiss: () -> Unit) {
    var isBill by rememberSaveable { mutableStateOf(false) }
    var amount by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var method by rememberSaveable { mutableStateOf(PaymentMethod.PIX) }
    var date by rememberSaveable { mutableStateOf(LocalDate.now()) }

    val cents = Money.parse(amount)

    FormSheet(
        title = "Novo gasto",
        canSave = cents != null && (!isBill || description.isNotBlank()),
        onSave = {
            val today = LocalDate.now()
            onSave(
                Expense(
                    description = description.trim().ifEmpty { "Gasto avulso" },
                    amountCents = cents!!,
                    date = if (isBill) today else date,
                    paymentMethod = if (isBill) null else method,
                    dueDate = date.takeIf { isBill },
                ),
            )
        },
        onDismiss = onDismiss,
    ) {
        AmountInput(amount) { amount = it }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(checked = isBill, onCheckedChange = { isBill = it })
            Text("Conta com vencimento", Modifier.padding(start = 12.dp))
        }
        if (!isBill) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PaymentMethod.entries.forEach {
                    FilterChip(selected = method == it, onClick = { method = it }, label = { Text(it.label) })
                }
            }
        }
        TextInput(description, { description = it }, if (isBill) "Descrição" else "Descrição (opcional)")
        DateInput(if (isBill) "Vencimento" else "Data", date) { date = it }
    }
}
