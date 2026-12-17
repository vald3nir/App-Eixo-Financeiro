package br.com.controlefinanceiro.ui.income

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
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
import br.com.controlefinanceiro.domain.Income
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
fun IncomeScreen(viewModel: IncomeViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showForm by rememberSaveable { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Income?>(null) }

    MonthlyListScreen(
        title = "Fontes de renda",
        month = state.month,
        onPrevious = viewModel::previousMonth,
        onNext = viewModel::nextMonth,
        onAdd = { showForm = true },
        isEmpty = state.incomes.isEmpty(),
        emptyText = "Nenhuma receita neste mês.",
    ) {
        items(state.incomes, key = { it.id }) { income ->
            ListItem(
                headlineContent = { Text(income.source) },
                supportingContent = { Text("Previsto para ${income.expectedDate.formatted()}") },
                trailingContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(Money.format(income.amountCents))
                        IconButton(onClick = { toDelete = income }) { Icon(Icons.Default.Delete, "Excluir") }
                    }
                },
            )
            HorizontalDivider()
        }
    }

    if (showForm) {
        IncomeForm(
            onSave = {
                viewModel.add(it)
                showForm = false
            },
            onDismiss = { showForm = false },
        )
    }

    toDelete?.let { income ->
        ConfirmDialog(
            title = "Excluir receita?",
            text = "${income.source} (${Money.format(income.amountCents)})",
            confirmLabel = "Excluir",
            onConfirm = {
                viewModel.delete(income.id)
                toDelete = null
            },
            onDismiss = { toDelete = null },
        )
    }
}

@Composable
private fun IncomeForm(onSave: (Income) -> Unit, onDismiss: () -> Unit) {
    var source by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(LocalDate.now()) }
    val cents = Money.parse(amount)

    FormSheet(
        title = "Nova receita",
        canSave = cents != null && source.isNotBlank(),
        onSave = { onSave(Income(source = source.trim(), amountCents = cents!!, expectedDate = date)) },
        onDismiss = onDismiss,
    ) {
        TextInput(source, { source = it }, "Tipo/origem (ex.: Salário)")
        AmountInput(amount) { amount = it }
        DateInput("Recebimento previsto", date) { date = it }
    }
}
