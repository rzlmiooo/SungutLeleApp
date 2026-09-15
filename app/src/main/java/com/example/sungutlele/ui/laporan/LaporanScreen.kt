package com.example.sungutlele.ui.laporan

import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sungutlele.data.model.DetailReportData
import com.example.sungutlele.data.model.SimpleReportData
import com.example.sungutlele.data.model.TransactionItem
import com.example.sungutlele.ui.theme.ExpenseRed
import com.example.sungutlele.ui.theme.IncomeGreen
import java.text.NumberFormat
import java.util.Locale

private enum class ReportPeriod(val label: String) {
    DAILY("Harian"),
    WEEKLY("Mingguan"),
    MONTHLY("Bulanan"),
    YEARLY("Tahunan"),
    CUSTOM("Kustom"),
}

private enum class ReportMode(val label: String) {
    SIMPLE("Ringkasan"),
    DETAIL("Detail"),
}

@Composable
fun LaporanScreen(
    viewModel: LaporanViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedPeriod by remember { mutableStateOf(ReportPeriod.MONTHLY) }
    var selectedModeIndex by remember { mutableIntStateOf(0) }
    val modes = ReportMode.entries
    val context = LocalContext.current

    // Load data when mode changes
    LaunchedEffect(selectedModeIndex) {
        when (modes[selectedModeIndex]) {
            ReportMode.SIMPLE -> viewModel.loadSimpleReport()
            ReportMode.DETAIL -> viewModel.loadDetailReport()
        }
    }

    // Show toast on error
    LaunchedEffect(uiState) {
        if (uiState is LaporanUiState.Error) {
            Toast.makeText(context, (uiState as LaporanUiState.Error).message, Toast.LENGTH_LONG).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text(
            text = "Laporan",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Period selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ReportPeriod.entries.forEach { period ->
                FilterChip(
                    selected = selectedPeriod == period,
                    onClick = { selectedPeriod = period },
                    label = {
                        Text(text = period.label, style = MaterialTheme.typography.labelLarge)
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Mode toggle
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            modes.forEachIndexed { index, mode ->
                SegmentedButton(
                    selected = selectedModeIndex == index,
                    onClick = { selectedModeIndex = index },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                ) {
                    Text(text = mode.label, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Content
        when (val state = uiState) {
            is LaporanUiState.Loading -> {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is LaporanUiState.SimpleLoaded -> SimpleReportContent(state.data)
            is LaporanUiState.DetailLoaded -> DetailReportContent(state.data)
            is LaporanUiState.Error -> {
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun SimpleReportContent(data: SimpleReportData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = data.period,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(20.dp))
            SummaryRow(label = "Uang Masuk", value = formatRupiah(data.total_input), color = IncomeGreen)
            Spacer(modifier = Modifier.height(12.dp))
            SummaryRow(label = "Uang Keluar", value = formatRupiah(data.total_output), color = ExpenseRed)
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))
            SummaryRow(
                label = "Saldo",
                value = formatRupiah(data.balance),
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun DetailReportContent(data: DetailReportData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
        ) {
            // Table header
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("Tanggal", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Keterangan", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.5f))
                Text("Masuk", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                Text("Keluar", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()

            if (data.items.isEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Belum ada data transaksi.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            } else {
                data.items.forEach { item ->
                    TransactionRow(item)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            // Totals
            SummaryRow(label = "Total Masuk", value = formatRupiah(data.total_input), color = IncomeGreen)
            Spacer(modifier = Modifier.height(8.dp))
            SummaryRow(label = "Total Keluar", value = formatRupiah(data.total_output), color = ExpenseRed)
            Spacer(modifier = Modifier.height(8.dp))
            SummaryRow(
                label = "Saldo",
                value = formatRupiah(data.balance),
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun TransactionRow(item: TransactionItem) {
    Spacer(modifier = Modifier.height(8.dp))
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = item.date,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = item.description,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1.5f),
        )
        Text(
            text = if (item.transaction_type == "income") formatRupiah(item.amount) else "",
            style = MaterialTheme.typography.bodyMedium,
            color = IncomeGreen,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End,
        )
        Text(
            text = if (item.transaction_type == "expense") formatRupiah(item.amount) else "",
            style = MaterialTheme.typography.bodyMedium,
            color = ExpenseRed,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color,
        )
    }
}

private fun formatRupiah(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
    return "Rp${formatter.format(amount)}"
}
