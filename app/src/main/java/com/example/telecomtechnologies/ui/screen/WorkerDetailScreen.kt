package com.example.telecomtechnologies.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.telecomtechnologies.data.model.Transaction
import com.example.telecomtechnologies.data.model.TransactionType
import com.example.telecomtechnologies.ui.viewmodel.WorkerDetailViewModel
import com.example.telecomtechnologies.util.ExportHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerDetailScreen(
    workerId: String,
    onNavigateBack: () -> Unit,
    onNavigateToTransactionDetail: (Transaction) -> Unit,
    viewModel: WorkerDetailViewModel = viewModel()
) {
    val worker by viewModel.worker.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showExportDialog by remember { mutableStateOf(false) }
    var isExporting by remember { mutableStateOf(false) }

    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    LaunchedEffect(workerId) {
        viewModel.loadWorkerData(workerId)
    }

    // Dialog de exportación
    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Exportar Reporte") },
            text = { Text("Seleccione el formato para exportar el reporte") },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            showExportDialog = false
                            worker?.let { w ->
                                isExporting = true
                                scope.launch {
                                    withContext(Dispatchers.IO) {
                                        val file = ExportHelper.exportToCSV(context, w, transactions)
                                        withContext(Dispatchers.Main) {
                                            isExporting = false
                                            if (file != null) {
                                                ExportHelper.shareFile(context, file, "text/csv")
                                                Toast.makeText(context, "Reporte CSV generado", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "Error al generar reporte", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    ) {
                        Text("CSV (Excel)")
                    }
                    Button(
                        onClick = {
                            showExportDialog = false
                            worker?.let { w ->
                                isExporting = true
                                scope.launch {
                                    withContext(Dispatchers.IO) {
                                        val file = ExportHelper.exportToPDF(context, w, transactions)
                                        withContext(Dispatchers.Main) {
                                            isExporting = false
                                            if (file != null) {
                                                ExportHelper.shareFile(context, file, "application/pdf")
                                                Toast.makeText(context, "Reporte PDF generado", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "Error al generar reporte", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    ) {
                        Text("PDF")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Trabajador") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showExportDialog = true },
                        enabled = worker != null && transactions.isNotEmpty() && !isExporting
                    ) {
                        Icon(Icons.Default.Share, "Exportar reporte")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                // Worker Info Card
                item {
                    worker?.let { w ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = w.name,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = w.email,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Divider()
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Balance Actual",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = currencyFormat.format(w.balance),
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (w.balance < 30)
                                                MaterialTheme.colorScheme.error
                                            else
                                                MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    if (w.balance < 30) {
                                        Card(
                                            colors = CardDefaults.cardColors(
                                                containerColor = MaterialTheme.colorScheme.errorContainer
                                            )
                                        ) {
                                            Text(
                                                text = "⚠️ Balance Bajo",
                                                modifier = Modifier.padding(8.dp),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }

                // Statistics
                item {
                    worker?.let {
                        val deposits = transactions.filter { it.type == TransactionType.DEPOSIT }
                        val expenses = transactions.filter { it.type == TransactionType.EXPENSE }
                        val totalDeposits = deposits.sumOf { it.amount }
                        val totalExpenses = expenses.sumOf { it.amount }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Card(
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Total Depositado",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                    Text(
                                        text = currencyFormat.format(totalDeposits),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Card(
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Total Gastado",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                    Text(
                                        text = currencyFormat.format(totalExpenses),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }

                // Transactions List
                item {
                    Text(
                        text = "Historial de Movimientos (${transactions.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }

                if (transactions.isEmpty()) {
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No hay transacciones aún")
                            }
                        }
                    }
                } else {
                    items(transactions) { transaction ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onNavigateToTransactionDetail(transaction) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = when (transaction.type) {
                                            TransactionType.DEPOSIT -> "💰 Depósito"
                                            TransactionType.EXPENSE -> "💸 ${transaction.expenseType?.displayName ?: "Gasto"}"
                                            TransactionType.BALANCE_FORWARD -> "📊 Balance Inicial"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = dateFormat.format(Date(transaction.timestamp)),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (transaction.invoiceNumber.isNotBlank()) {
                                        val label = when (transaction.type) {
                                            TransactionType.DEPOSIT -> "No. Transferencia"
                                            TransactionType.BALANCE_FORWARD -> "Referencia"
                                            TransactionType.EXPENSE -> "Factura"
                                        }
                                        Text(
                                            text = "$label: ${transaction.invoiceNumber}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (transaction.description.isNotBlank()) {
                                        Text(
                                            text = transaction.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    text = when (transaction.type) {
                                        TransactionType.DEPOSIT -> "+${currencyFormat.format(transaction.amount)}"
                                        TransactionType.EXPENSE -> "-${currencyFormat.format(transaction.amount)}"
                                        TransactionType.BALANCE_FORWARD -> currencyFormat.format(transaction.amount)
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = when (transaction.type) {
                                        TransactionType.DEPOSIT -> MaterialTheme.colorScheme.primary
                                        TransactionType.EXPENSE -> MaterialTheme.colorScheme.error
                                        TransactionType.BALANCE_FORWARD -> MaterialTheme.colorScheme.tertiary
                                    }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

