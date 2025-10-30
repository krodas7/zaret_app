package com.example.telecomtechnologies.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.telecomtechnologies.data.model.User
import com.example.telecomtechnologies.data.model.Vehicle
import com.example.telecomtechnologies.data.repository.VehicleRepository
import com.example.telecomtechnologies.ui.viewmodel.RequestCreateState
import com.example.telecomtechnologies.ui.viewmodel.RequestCreateViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestCreateScreen(
    user: User,
    onNavigateBack: () -> Unit,
    viewModel: RequestCreateViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var vehicles by remember { mutableStateOf<List<Vehicle>>(emptyList()) }
    var selectedVehicleId by remember { mutableStateOf("") }
    var selectedVehicleLabel by remember { mutableStateOf("Sin vehículo") }
    var linkToVehicle by remember { mutableStateOf(false) }
    var expandedVehicle by remember { mutableStateOf(false) }

    var photos by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var quotation by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        photos = uris.take(4)
    }
    val quotationPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        quotation = uri
    }

    LaunchedEffect(user.id) {
        vehicles = VehicleRepository().getVehiclesForUser(user.id)
    }

    LaunchedEffect(state) {
        if (state is RequestCreateState.Success) {
            onNavigateBack()
            viewModel.reset()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nueva Solicitud") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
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
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Descripción") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Monto solicitado") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal))

            Spacer(Modifier.height(12.dp))
            // Opción para asociar a un vehículo (opcional)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Asociar a un vehículo (opcional)")
                Switch(checked = linkToVehicle, onCheckedChange = {
                    linkToVehicle = it
                    if (!it) { selectedVehicleId = ""; selectedVehicleLabel = "Sin vehículo" }
                })
            }

            if (linkToVehicle) {
                ExposedDropdownMenuBox(expanded = expandedVehicle, onExpandedChange = { expandedVehicle = it }) {
                    OutlinedTextField(
                        value = selectedVehicleLabel,
                        onValueChange = {}, readOnly = true,
                        label = { Text("Vehículo") }, modifier = Modifier.menuAnchor().fillMaxWidth(),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedVehicle) }
                    )
                    ExposedDropdownMenu(expanded = expandedVehicle, onDismissRequest = { expandedVehicle = false }) {
                        DropdownMenuItem(text = { Text("Carro rentado") }, onClick = {
                            selectedVehicleId = ""; selectedVehicleLabel = "Carro rentado"; expandedVehicle = false
                        })
                        vehicles.forEach { v ->
                            val lbl = "${v.brand} ${v.model} - ${v.plate}"
                            DropdownMenuItem(text = { Text(lbl) }, onClick = {
                                selectedVehicleId = v.id; selectedVehicleLabel = lbl; expandedVehicle = false
                            })
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { photoPicker.launch("image/*") }) { Text("Adjuntar fotos (máx. 4)") }
                OutlinedButton(onClick = { quotationPicker.launch("*/*") }) { Text("Adjuntar cotización") }
            }
            if (photos.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                LazyRow { items(photos.size) { idx -> Text("Foto ${idx + 1}", modifier = Modifier.padding(end = 8.dp)) } }
            }
            if (quotation != null) {
                Spacer(Modifier.height(8.dp))
                Text("Cotización adjunta ✓")
            }

            Spacer(Modifier.height(16.dp))
            if (state is RequestCreateState.Loading) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else {
                Button(
                    onClick = {
                        val amt = amount.toDoubleOrNull() ?: 0.0
                        if (title.isNotBlank() && amt > 0) {
                            viewModel.submit(
                                userId = user.id,
                                userName = user.name,
                                title = title,
                                description = description,
                                amount = amt,
                                vehicleId = if (linkToVehicle) selectedVehicleId else "",
                                vehicleLabel = if (linkToVehicle) selectedVehicleLabel else "",
                                photoUris = photos,
                                quotationUri = quotation
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = title.isNotBlank() && (amount.toDoubleOrNull() ?: 0.0) > 0 && photos.isNotEmpty()
                ) { Text("Enviar Solicitud") }
            }
        }
    }
}


