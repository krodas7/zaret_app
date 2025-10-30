package com.example.telecomtechnologies.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.telecomtechnologies.data.model.Request
import com.example.telecomtechnologies.ui.viewmodel.CoordinatorRequestsViewModel
import kotlinx.coroutines.launch
import com.example.telecomtechnologies.util.PrefillBus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestsListScreen(
    onNavigateBack: () -> Unit,
    onApproveNavigateToDeposit: (Request) -> Unit,
    viewModel: CoordinatorRequestsViewModel = viewModel()
) {
    val requests by viewModel.requests.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { viewModel.load() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Solicitudes Pendientes") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (requests.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("No hay solicitudes pendientes")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                items(requests) { req ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(req.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text("Solicitante: ${req.userName}")
                            if (req.description.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(req.description)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("Monto: $${req.amount}")
                            if (req.vehicleLabel.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text("Vehículo: ${req.vehicleLabel}")
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = {
                                    scope.launch {
                                        viewModel.reject(req.id)
                                        viewModel.load()
                                    }
                                }) { Text("Rechazar") }
                                Button(onClick = {
                                    scope.launch {
                                        viewModel.approve(req.id)
                                        PrefillBus.set(req.userId, req.userName, req.amount, req.title.ifBlank { req.description })
                                        onApproveNavigateToDeposit(req)
                                    }
                                }) { Text("Aprobar y Depositar") }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}


