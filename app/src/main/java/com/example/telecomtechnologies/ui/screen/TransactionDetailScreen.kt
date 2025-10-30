package com.example.telecomtechnologies.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import com.example.telecomtechnologies.data.model.Transaction
import com.example.telecomtechnologies.data.model.TransactionType
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailScreen(
    transaction: Transaction,
    onNavigateBack: () -> Unit
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    
    // Debug
    LaunchedEffect(Unit) {
        println("🖼️ DEBUG: TransactionDetailScreen abierta")
        println("🖼️ DEBUG: Transaction ID: ${transaction.id}")
        println("🖼️ DEBUG: Receipt URL: ${transaction.receiptUrl}")
        println("🖼️ DEBUG: Odometer URL: ${transaction.odometerUrl}")
        println("🖼️ DEBUG: Receipt URL está blank: ${transaction.receiptUrl.isBlank()}")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de Transacción") },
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Header Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = when (transaction.type) {
                        TransactionType.DEPOSIT -> MaterialTheme.colorScheme.primaryContainer
                        TransactionType.EXPENSE -> MaterialTheme.colorScheme.errorContainer
                        TransactionType.BALANCE_FORWARD -> MaterialTheme.colorScheme.tertiaryContainer
                    }
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = when (transaction.type) {
                            TransactionType.DEPOSIT -> "💰 DEPÓSITO"
                            TransactionType.EXPENSE -> "💸 GASTO"
                            TransactionType.BALANCE_FORWARD -> "📊 BALANCE INICIAL"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = when (transaction.type) {
                            TransactionType.DEPOSIT -> MaterialTheme.colorScheme.primary
                            TransactionType.EXPENSE -> MaterialTheme.colorScheme.error
                            TransactionType.BALANCE_FORWARD -> MaterialTheme.colorScheme.tertiary
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when (transaction.type) {
                            TransactionType.DEPOSIT -> "+${currencyFormat.format(transaction.amount)}"
                            TransactionType.EXPENSE -> "-${currencyFormat.format(transaction.amount)}"
                            TransactionType.BALANCE_FORWARD -> currencyFormat.format(transaction.amount)
                        },
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dateFormat.format(Date(transaction.timestamp)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Information Card
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Información",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Usuario
                    InfoRow("Usuario", transaction.userName)
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Tipo/Categoría
                    if (transaction.type == TransactionType.EXPENSE && transaction.expenseType != null) {
                        InfoRow("Categoría", transaction.expenseType.displayName)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    
                    // Número de transferencia/factura
                    if (transaction.invoiceNumber.isNotBlank()) {
                        val label = when (transaction.type) {
                            TransactionType.DEPOSIT -> "Número de Transferencia"
                            TransactionType.BALANCE_FORWARD -> "Referencia"
                            TransactionType.EXPENSE -> "Número de Factura"
                        }
                        InfoRow(label, transaction.invoiceNumber)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    
                    // Descripción
                    if (transaction.description.isNotBlank()) {
                        InfoRow("Descripción", transaction.description)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    
                    // ID de transacción
                    InfoRow("ID", transaction.id.take(8))
                }
            }

            // Comprobante/Factura
            if (transaction.receiptUrl.isNotBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = when (transaction.type) {
                                TransactionType.DEPOSIT -> "Comprobante de Transferencia"
                                TransactionType.EXPENSE -> "Factura / Comprobante"
                                TransactionType.BALANCE_FORWARD -> "Documento"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            val normalizedReceiptUrl = normalizeFirebaseDownloadUrl(transaction.receiptUrl)
                            SubcomposeAsyncImage(
                                model = normalizedReceiptUrl,
                                contentDescription = "Comprobante",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 200.dp, max = 400.dp),
                                contentScale = ContentScale.Fit,
                                loading = {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator()
                                    }
                                },
                                error = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(MaterialTheme.colorScheme.errorContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(
                                                Icons.Default.Info,
                                                "Error",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(48.dp)
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                "Error al cargar imagen",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                "URL: ${normalizedReceiptUrl.take(50)}...",
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Foto de Kilometraje (solo para combustible)
            if (transaction.odometerUrl.isNotBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Foto de Kilometraje",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            val normalizedOdometerUrl = normalizeFirebaseDownloadUrl(transaction.odometerUrl)
                            SubcomposeAsyncImage(
                                model = normalizedOdometerUrl,
                                contentDescription = "Kilometraje",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 200.dp, max = 400.dp),
                                contentScale = ContentScale.Fit,
                                loading = {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator()
                                    }
                                },
                                error = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(MaterialTheme.colorScheme.errorContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(
                                                Icons.Default.Info,
                                                "Error",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(48.dp)
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                "Error al cargar imagen",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

// Asegura que la ruta del objeto en URLs de Firebase Storage esté URL-encoded entre "/o/" y "?"
private fun normalizeFirebaseDownloadUrl(url: String): String {
    if (url.isBlank()) return url
    val oIndex = url.indexOf("/o/")
    if (oIndex == -1) return url
    val queryIndex = url.indexOf('?', startIndex = oIndex)
    if (queryIndex == -1) return url
    val prefix = url.substring(0, oIndex + 3)
    val objectPath = url.substring(oIndex + 3, queryIndex)
    val suffix = url.substring(queryIndex)
    // Si ya contiene %2F asumimos que ya está codificado
    if (objectPath.contains("%2F")) return url
    val encodedPath = java.net.URLEncoder.encode(objectPath, "UTF-8")
    return prefix + encodedPath + suffix
}

