package br.com.controlefinanceiro.ui.fixed

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.controlefinanceiro.domain.FixedBill
import br.com.controlefinanceiro.domain.Money
import br.com.controlefinanceiro.ui.components.AmountInput
import br.com.controlefinanceiro.ui.components.ConfirmDialog
import br.com.controlefinanceiro.ui.components.DateInput
import br.com.controlefinanceiro.ui.components.FormSheet
import br.com.controlefinanceiro.ui.components.MonthlyListScreen
import br.com.controlefinanceiro.ui.components.TextInput
import br.com.controlefinanceiro.ui.components.formatted
import java.time.LocalDate

@Composable
fun FixedBillsScreen(viewModel: FixedBillsViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showForm by rememberSaveable { mutableStateOf(false) }
    var toRemove by remember { mutableStateOf<FixedBill?>(null) }

    MonthlyListScreen(
        title = "Contas fixas",
        month = state.month,
        onPrevious = viewModel::previousMonth,
        onNext = viewModel::nextMonth,
        onAdd = { showForm = true },
        isEmpty = state.items.isEmpty(),
        emptyText = "Nenhuma conta fixa neste mês.",
    ) {
        items(state.items, key = { it.bill.id }) { item ->
            ListItem(
                leadingContent = {
                    Checkbox(checked = item.paid, onCheckedChange = { viewModel.setPaid(item.bill.id, it) })
                },
                headlineContent = { Text(item.bill.name) },
                supportingContent = {
                    Text("Venc. ${item.dueDate.formatted()} · ${if (item.paid) "Paga" else "Em aberto"}")
                },
                trailingContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(Money.format(item.bill.amountCents))
                        IconButton(onClick = { toRemove = item.bill }) {
                            Icon(Icons.Default.Delete, "Remover")
                        }
                    }
                },
            )
            HorizontalDivider()
        }
    }

    if (showForm) {
        FixedBillForm(
            onSave = {
                viewModel.add(it)
                showForm = false
            },
            onDismiss = { showForm = false },
        )
    }

    toRemove?.let { bill ->
        ConfirmDialog(
            title = "Remover ${bill.name}?",
            text = "A conta deixa de existir a partir do mês exibido. Meses anteriores são mantidos.",
            confirmLabel = "Remover",
            onConfirm = {
                viewModel.remove(bill)
                toRemove = null
            },
            onDismiss = { toRemove = null },
        )
    }
}

@Composable
private fun FixedBillForm(onSave: (FixedBill) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var dueDate by rememberSaveable { mutableStateOf(LocalDate.now()) }
    val cents = Money.parse(amount)

    FormSheet(
        title = "Nova conta fixa",
        canSave = cents != null && name.isNotBlank(),
        onSave = { onSave(FixedBill(name = name.trim(), amountCents = cents!!, firstDueDate = dueDate)) },
        onDismiss = onDismiss,
    ) {
        TextInput(name, { name = it }, "Nome/tipo (ex.: Aluguel)")
        AmountInput(amount) { amount = it }
        DateInput("Primeiro vencimento", dueDate) { dueDate = it }
        Text("Repete todo mês no mesmo dia.")
    }
}
