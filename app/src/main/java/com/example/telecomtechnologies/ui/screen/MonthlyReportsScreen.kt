package com.example.telecomtechnologies.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.telecomtechnologies.data.model.MonthlyPeriod
import com.example.telecomtechnologies.data.model.Transaction
import com.example.telecomtechnologies.data.model.TransactionType
import com.example.telecomtechnologies.data.model.User
import com.example.telecomtechnologies.ui.viewmodel.CloseState
import com.example.telecomtechnologies.ui.viewmodel.MonthlyReportsViewModel
import com.example.telecomtechnologies.util.ExportHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyReportsScreen(
    user: User,
    onNavigateBack: () -> Unit,
    viewModel: MonthlyReportsViewModel = viewModel()
) {
    val periods by viewModel.periods.collectAsState()
    val selectedPeriod by viewModel.selectedPeriod.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val closeState by viewModel.closeState.collectAsState()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showExportDialog by remember { mutableStateOf(false) }
    var showCloseDialog by remember { mutableStateOf(false) }
    var selectedPeriodStr by remember { mutableStateOf<String?>(null) }
    var isExporting by remember { mutableStateOf(false) }

    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)

    LaunchedEffect(user.id) {
        viewModel.loadPeriods(user.id)
    }

    LaunchedEffect(closeState) {
        when (closeState) {
            is CloseState.Success -> {
                Toast.makeText(context, "Mes cerrado exitosamente", Toast.LENGTH_SHORT).show()
                viewModel.resetCloseState()
                showCloseDialog = false
            }
            is CloseState.Error -> {
                Toast.makeText(context, (closeState as CloseState.Error).message, Toast.LENGTH_LONG).show()
                viewModel.resetCloseState()
            }
            else -> {}
        }
    }

    // Dialog de confirmación de cierre
    if (showCloseDialog) {
        AlertDialog(
            onDismissRequest = { showCloseDialog = false },
            icon = { Icon(Icons.Default.Lock, null) },
            title = { Text("Cerrar Mes Actual") },
            text = {
                Column {
                    Text("¿Estás seguro que deseas cerrar el mes actual?")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Esto creará un cierre y transferirá el balance al siguiente mes.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Balance actual: ${currencyFormat.format(user.balance)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.closeCurrentMonth(user.id, user.name)
                    },
                    enabled = closeState !is CloseState.Loading
                ) {
                    if (closeState is CloseState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Confirmar Cierre")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showCloseDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Dialog de exportación
    if (showExportDialog && selectedPeriodStr != null) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Exportar Reporte del Mes") },
            text = { Text("Seleccione el formato para exportar") },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            showExportDialog = false
                            isExporting = true
                            scope.launch {
                                withContext(Dispatchers.IO) {
                                    val file = ExportHelper.exportToCSV(context, user, transactions)
                                    withContext(Dispatchers.Main) {
                                        isExporting = false
                                        if (file != null) {
                                            ExportHelper.shareFile(context, file, "text/csv")
                                            Toast.makeText(context, "Reporte CSV generado", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            }
                        }
                    ) {
                        Text("CSV")
                    }
                    Button(
                        onClick = {
                            showExportDialog = false
                            isExporting = true
                            scope.launch {
                                withContext(Dispatchers.IO) {
                                    val file = ExportHelper.exportToPDF(context, user, transactions)
                                    withContext(Dispatchers.Main) {
                                        isExporting = false
                                        if (file != null) {
                                            ExportHelper.shareFile(context, file, "application/pdf")
                                            Toast.makeText(context, "Reporte PDF generado", Toast.LENGTH_SHORT).show()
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
                title = { Text("Reportes Mensuales") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Botón de cierre del mes actual (SOLO COORDINADORES)
            if (user.role == com.example.telecomtechnologies.data.model.UserRole.COORDINATOR) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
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
                                text = "Cierre de Mes",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Finaliza el periodo actual y transfiere el balance de todos los trabajadores al siguiente mes",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Button(
                            onClick = { showCloseDialog = true }
                        ) {
                            Icon(Icons.Default.Lock, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Cerrar Mes")
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Periodos Anteriores",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (periods.isEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("No hay periodos cerrados aún")
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Haz tu primer cierre de mes para empezar",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(periods) { period ->
                        PeriodCard(
                            period = period,
                            onClick = {
                                selectedPeriodStr = period.period
                                viewModel.loadPeriodTransactions(user.id, period.period)
                            },
                            onExport = {
                                selectedPeriodStr = period.period
                                viewModel.loadPeriodTransactions(user.id, period.period)
                                showExportDialog = true
                            }
                        )
                    }
                }
            }

            // Mostrar transacciones del periodo seleccionado
            if (selectedPeriodStr != null && transactions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = "Transacciones - ${selectedPeriod?.getDisplayName() ?: selectedPeriodStr}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(transactions) { transaction ->
                        TransactionSummaryCard(transaction)
                    }
                }
            }
        }
    }
}

@Composable
fun PeriodCard(
    period: MonthlyPeriod,
    onClick: () -> Unit,
    onExport: () -> Unit
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = period.getDisplayName(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${period.transactionCount} transacciones",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                IconButton(onClick = onExport) {
                    Icon(Icons.Default.Share, "Exportar")
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Balance Inicial",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = currencyFormat.format(period.openingBalance),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Balance Final",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = currencyFormat.format(period.closingBalance),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (period.closingBalance >= 0)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.error
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Depositado",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = currencyFormat.format(period.totalDeposits),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Gastado",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = currencyFormat.format(period.totalExpenses),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun TransactionSummaryCard(transaction: Transaction) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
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
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = dateFormat.format(Date(transaction.timestamp)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (transaction.invoiceNumber.isNotBlank()) {
                    val label = when (transaction.type) {
                        TransactionType.DEPOSIT -> "No. Transf"
                        TransactionType.BALANCE_FORWARD -> "Referencia"
                        else -> "Factura"
                    }
                    Text(
                        text = "$label: ${transaction.invoiceNumber}",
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
}

