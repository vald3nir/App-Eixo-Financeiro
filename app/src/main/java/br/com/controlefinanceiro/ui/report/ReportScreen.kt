package br.com.controlefinanceiro.ui.report

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.controlefinanceiro.domain.Money
import br.com.controlefinanceiro.domain.MonthlyReport
import br.com.controlefinanceiro.ui.components.MonthSelector

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(viewModel: ReportViewModel) {
    val report by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text("Entradas x Saídas") }) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()),
        ) {
            MonthSelector(report.month, viewModel::previousMonth, viewModel::nextMonth)
            ReportCard(report)
        }
    }
}

@Composable
private fun ReportCard(report: MonthlyReport) {
    val largest = maxOf(report.incomeCents, report.expenseCents, 1L).toFloat()

    Card(Modifier.fillMaxWidth().padding(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Line("Entradas", report.incomeCents)
            Bar(report.incomeCents / largest, MaterialTheme.colorScheme.primary)
            Line("Saídas", report.expenseCents)
            Bar(report.expenseCents / largest, MaterialTheme.colorScheme.error)
            Line("  Gastos avulsos", report.oneOffCents)
            Line("  Contas fixas", report.fixedCents)
            HorizontalDivider()
            Line(
                label = "Saldo previsto",
                cents = report.balanceCents,
                color = if (report.balanceCents < 0) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                },
            )
        }
    }
}

@Composable
private fun Line(label: String, cents: Long, color: Color = Color.Unspecified) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = color)
        Text(Money.format(cents), color = color, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun Bar(fraction: Float, color: Color) {
    LinearProgressIndicator(
        progress = { fraction },
        color = color,
        modifier = Modifier.fillMaxWidth().height(10.dp),
    )
}
