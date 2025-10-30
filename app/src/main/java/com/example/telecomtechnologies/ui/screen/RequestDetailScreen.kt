package com.example.telecomtechnologies.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.telecomtechnologies.data.model.Request

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestDetailScreen(
    request: Request,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de Solicitud") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(request.title.ifBlank { "Solicitud" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Solicitante: ${request.userName}")
            Text("Estado: ${request.status}")
            Text("Monto: $${request.amount}")
            if (request.vehicleLabel.isNotBlank()) Text("Vehículo: ${request.vehicleLabel}")
            if (request.description.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(request.description)
            }

            if (request.photoUrls.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text("Fotografías", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                request.photoUrls.forEach { url ->
                    Card(Modifier.fillMaxWidth()) {
                        SubcomposeAsyncImage(
                            model = url,
                            contentDescription = null,
                            loading = { Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } },
                            error = { Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) { Text("Error al cargar") } },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            if (request.quotationUrl.isNotBlank()) {
                Spacer(Modifier.height(16.dp))
                Text("Cotización", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Card(Modifier.fillMaxWidth()) {
                    SubcomposeAsyncImage(
                        model = request.quotationUrl,
                        contentDescription = null,
                        loading = { Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } },
                        error = { Box(Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) { Text("Adjunto") } },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp)
                    )
                }
            }
        }
    }
}


