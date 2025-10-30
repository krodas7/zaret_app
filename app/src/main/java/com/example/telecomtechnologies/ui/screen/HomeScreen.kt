package com.example.telecomtechnologies.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.telecomtechnologies.data.model.Transaction
import com.example.telecomtechnologies.data.model.TransactionType
import com.example.telecomtechnologies.data.model.User
import com.example.telecomtechnologies.data.model.UserRole
import com.example.telecomtechnologies.ui.viewmodel.HomeViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    user: User,
    onNavigateToDeposit: () -> Unit,
    onNavigateToExpense: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToMonthlyReports: () -> Unit,
    onNavigateToVehicles: () -> Unit,
    onNavigateToRequestCreate: () -> Unit,
    onNavigateToRequestsList: () -> Unit,
    onNavigateToWorkerDetail: (String) -> Unit,
    onSignOut: () -> Unit,
    onNavigateToReports: () -> Unit,
    onOpenDrawer: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val currentUser by viewModel.user.collectAsState()
    val recentTransactions by viewModel.recentTransactions.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val teamLeaders by viewModel.teamLeaders.collectAsState()
    val pendingCount by viewModel.pendingRequestsCount.collectAsState()

    LaunchedEffect(user.id) {
        viewModel.loadUserData(user.id)
    }

    val displayUser = currentUser ?: user
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inicio") },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Abrir menú")
                    }
                },
                actions = {
                    if ((currentUser ?: user).role == UserRole.COORDINATOR) {
                        BadgedBox(
                            badge = {
                                if (pendingCount > 0) {
                                    Badge { Text(pendingCount.toString()) }
                                }
                            }
                        ) {
                            IconButton(onClick = onNavigateToRequestsList) {
                                Icon(Icons.Default.Notifications, "Solicitudes")
                            }
                        }
                    }
                    IconButton(onClick = onNavigateToHistory) {
                        Icon(Icons.Default.Info, "Historial")
                    }
                    IconButton(onClick = onSignOut) {
                        Icon(Icons.Default.ExitToApp, "Cerrar sesión")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            item {
                // User Info Card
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
                            text = "Bienvenido, ${displayUser.name}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = when (displayUser.role) {
                                UserRole.COORDINATOR -> "Coordinador"
                                UserRole.TEAM_LEADER -> "Team Leader"
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }

            // Balance Card (only for Team Leaders)
            if (displayUser.role == UserRole.TEAM_LEADER) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (displayUser.balance < 30)
                                MaterialTheme.colorScheme.errorContainer
                            else
                                MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Balance Actual",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = currencyFormat.format(displayUser.balance),
                                style = MaterialTheme.typography.displayMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (displayUser.balance < 30)
                                    MaterialTheme.colorScheme.error
                                else
                                    MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            if (displayUser.balance < 30) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "⚠️ Balance bajo",
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }

            // Action Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (displayUser.role == UserRole.COORDINATOR) {
                        Button(
                            onClick = onNavigateToDeposit,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Depositar")
                        }
                    } else {
                        Button(
                            onClick = onNavigateToExpense,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Registrar Gasto")
                        }
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(8.dp)) }
            
            // Botón de Reportes de Campo (Team Leader)
            if (displayUser.role == UserRole.TEAM_LEADER) {
                item {
                    OutlinedButton(
                        onClick = onNavigateToReports,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reportes de Campo")
                    }
                }
                item { Spacer(modifier = Modifier.height(8.dp)) }
            }

            // Botón de Reportes Mensuales
            item {
                OutlinedButton(
                    onClick = onNavigateToMonthlyReports,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Info, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reportes Mensuales y Cierres")
                }
            }

            // Botones exclusivos de coordinador
            if (displayUser.role == UserRole.COORDINATOR) {
                item { Spacer(modifier = Modifier.height(8.dp)) }
                item {
                    OutlinedButton(
                        onClick = onNavigateToVehicles,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Vehículos y Asignaciones")
                    }
                }
                // Se elimina el botón redundante de solicitudes
            } else {
                // Botón de crear solicitud (solo Team Leader)
                item { Spacer(modifier = Modifier.height(8.dp)) }
                item {
                    OutlinedButton(
                        onClick = onNavigateToRequestCreate,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Nueva Solicitud (extraordinario)")
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }

            // Team Leaders Section (Only for Coordinators)
            if (displayUser.role == UserRole.COORDINATOR && teamLeaders.isNotEmpty()) {
                item {
                    Text(
                        text = "Trabajadores (${teamLeaders.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                item { Spacer(modifier = Modifier.height(8.dp)) }
                
                items(teamLeaders) { worker ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onNavigateToWorkerDetail(worker.id) }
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
                                    text = worker.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = worker.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = currencyFormat.format(worker.balance),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (worker.balance < 30)
                                        MaterialTheme.colorScheme.error
                                    else
                                        MaterialTheme.colorScheme.primary
                                )
                                if (worker.balance < 30) {
                                    Text(
                                        text = "⚠️ Bajo",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }

            // Recent Transactions
            item {
                Text(
                    text = if (displayUser.role == UserRole.COORDINATOR) 
                        "Depósitos Realizados Recientemente" 
                    else 
                        "Transacciones Recientes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }

            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (recentTransactions.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (displayUser.role == UserRole.COORDINATOR)
                                    "No has realizado depósitos aún"
                                else
                                    "No hay transacciones aún"
                            )
                        }
                    }
                }
            } else {
                items(recentTransactions) { transaction ->
                    TransactionItem(transaction = transaction)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun TransactionItem(
    transaction: Transaction,
    onClick: () -> Unit = {}
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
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

