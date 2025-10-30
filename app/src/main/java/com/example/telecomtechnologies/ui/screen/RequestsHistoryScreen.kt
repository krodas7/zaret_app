package com.example.telecomtechnologies.ui.screen

import androidx.compose.foundation.clickable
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
import com.example.telecomtechnologies.data.model.User
import com.example.telecomtechnologies.data.repository.RequestRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestsHistoryScreen(
    user: User,
    onNavigateBack: () -> Unit,
    onOpenDetail: (Request) -> Unit
) {
    var requests by remember { mutableStateOf<List<Request>>(emptyList()) }
    val repo = remember { RequestRepository() }

    LaunchedEffect(user.id) {
        requests = if (user.role.name == "COORDINATOR") repo.getAllRequests() else repo.getRequestsByUser(user.id)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Historial de Solicitudes") },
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
                Text("Sin solicitudes")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                items(requests) { req ->
                    Card(Modifier.fillMaxWidth().clickable { onOpenDetail(req) }) {
                        Column(Modifier.padding(16.dp)) {
                            Text(req.title.ifBlank { "Solicitud" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text("Estado: ${req.status}")
                            Text("Monto: $${req.amount}")
                            if (req.vehicleLabel.isNotBlank()) Text("Vehículo: ${req.vehicleLabel}")
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}


