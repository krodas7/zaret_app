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
import coil.compose.AsyncImage
import com.example.telecomtechnologies.data.model.Transaction
import com.example.telecomtechnologies.data.model.TransactionType
import com.example.telecomtechnologies.data.model.User
import com.example.telecomtechnologies.data.model.UserRole
import com.example.telecomtechnologies.ui.viewmodel.TransactionHistoryViewModel
import com.example.telecomtechnologies.util.ExportHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistoryScreen(
    user: User,
    onNavigateBack: () -> Unit,
    viewModel: TransactionHistoryViewModel = viewModel()
) {
    val transactions by viewModel.transactions.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showExportDialog by remember { mutableStateOf(false) }
    var isExporting by remember { mutableStateOf(false) }

    LaunchedEffect(user.id) {
        viewModel.loadTransactions(user.id, user.role == UserRole.COORDINATOR)
    }

    // Dialog de exportación
    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Exportar Mi Reporte") },
            text = { Text("Seleccione el formato para exportar su reporte personal") },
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
                                        } else {
                                            Toast.makeText(context, "Error al generar reporte", Toast.LENGTH_SHORT).show()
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
                            isExporting = true
                            scope.launch {
                                withContext(Dispatchers.IO) {
                                    val file = ExportHelper.exportToPDF(context, user, transactions)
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
                title = { Text("Historial de Transacciones") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showExportDialog = true },
                        enabled = transactions.isNotEmpty() && !isExporting
                    ) {
                        Icon(Icons.Default.Share, "Exportar mi reporte")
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
        } else if (transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("No hay transacciones registradas")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                items(transactions) { transaction ->
                    TransactionDetailCard(
                        transaction = transaction,
                        showUserName = user.role == UserRole.COORDINATOR
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun TransactionDetailCard(
    transaction: Transaction,
    showUserName: Boolean
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = { expanded = !expanded }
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
                        TransactionType.DEPOSIT -> "Depósito"
                        TransactionType.EXPENSE -> transaction.expenseType?.displayName ?: "Gasto"
                        TransactionType.BALANCE_FORWARD -> "Balance Inicial"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (showUserName) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = transaction.userName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dateFormat.format(Date(transaction.timestamp)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (transaction.invoiceNumber.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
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
            }
            Text(
                text = when (transaction.type) {
                    TransactionType.DEPOSIT -> "+${currencyFormat.format(transaction.amount)}"
                    TransactionType.EXPENSE -> "-${currencyFormat.format(transaction.amount)}"
                    TransactionType.BALANCE_FORWARD -> currencyFormat.format(transaction.amount)
                },
                style = MaterialTheme.typography.titleLarge,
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

