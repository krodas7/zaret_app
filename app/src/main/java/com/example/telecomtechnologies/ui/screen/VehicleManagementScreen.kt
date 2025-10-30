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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.telecomtechnologies.data.model.User
import com.example.telecomtechnologies.data.model.Vehicle
import com.example.telecomtechnologies.ui.viewmodel.VehicleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleManagementScreen(
    user: User,
    onNavigateBack: () -> Unit,
    viewModel: VehicleViewModel = viewModel()
) {
    val vehicles by viewModel.vehicles.collectAsState()
    val teamLeaders by viewModel.teamLeaders.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val assignments by viewModel.assignments.collectAsState()
    val stats by viewModel.vehicleStats.collectAsState()
    val message by viewModel.message.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadData()
    }

    var brand by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var line by remember { mutableStateOf("") }
    var plate by remember { mutableStateOf("") }
    var mileage by remember { mutableStateOf("") }

    var selectedVehicleId by remember { mutableStateOf("") }
    var selectedUserId by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Vehículos") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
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
                if (message.isNotBlank()) {
                    Text(message, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))
                }
            }

            item {
                Text("Agregar vehículo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text("Marca") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("Modelo") }, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = line, onValueChange = { line = it }, label = { Text("Línea") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = plate, onValueChange = { plate = it }, label = { Text("Placa") }, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = mileage,
                    onValueChange = { mileage = it },
                    label = { Text("Kilometraje") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        viewModel.addVehicle(
                            brand = brand,
                            model = model,
                            line = line,
                            plate = plate,
                            mileage = mileage.toLongOrNull() ?: 0L,
                            createdBy = user.id
                        )
                        brand = ""; model = ""; line = ""; plate = ""; mileage = ""
                    },
                    enabled = !isLoading
                ) { Text("Agregar") }
                Spacer(Modifier.height(24.dp))
            }

            item {
                Text("Asignar vehículo a técnico", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VehicleDropdown(
                        vehicles = vehicles,
                        selectedId = selectedVehicleId,
                        onSelected = { selectedVehicleId = it },
                        modifier = Modifier.weight(1f)
                    )
                    UserDropdown(
                        users = teamLeaders,
                        selectedId = selectedUserId,
                        onSelected = { selectedUserId = it },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { viewModel.assignVehicle(selectedVehicleId, selectedUserId) },
                    enabled = selectedVehicleId.isNotBlank() && selectedUserId.isNotBlank() && !isLoading
                ) { Text("Asignar") }
                Spacer(Modifier.height(24.dp))
            }

            item {
                Text("Vehículos registrados (${vehicles.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
            }
            items(vehicles) { v ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("${v.brand} ${v.model} - ${v.plate}", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("Línea: ${v.line}")
                        Text("Km: ${v.mileage}")
                        val s = stats[v.id]
                        if (s != null && s.samples > 0) {
                            Spacer(Modifier.height(6.dp))
                            Text("Promedios (${s.samples} muestras):")
                            Text("$ / km: ${"%.2f".format(s.avgCostPerKm)}")
                            Text("km / lt: ${"%.2f".format(s.avgKmPerLiter)}")
                            Text("$ / lt: ${"%.2f".format(s.avgCostPerLiter)}")
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            item {
                Spacer(Modifier.height(24.dp))
                Text("Asignaciones vigentes (${assignments.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
            }
            items(assignments) { a ->
                Card(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("${a.vehicle.brand} ${a.vehicle.model} - ${a.vehicle.plate}", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text("Técnico: ${a.user.name}")
                        }
                        OutlinedButton(
                            onClick = { viewModel.unassignVehicle(a.vehicle.id, a.user.id) },
                            enabled = !isLoading
                        ) { Text("Finalizar") }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VehicleDropdown(
    vehicles: List<Vehicle>,
    selectedId: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = vehicles.firstOrNull { it.id == selectedId }?.let { "${it.brand} ${it.model} - ${it.plate}" } ?: "Seleccione vehículo"
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }, modifier = modifier) {
        OutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            readOnly = true,
            label = { Text("Vehículo") },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            vehicles.forEach { v ->
                DropdownMenuItem(text = { Text("${v.brand} ${v.model} - ${v.plate}") }, onClick = {
                    onSelected(v.id); expanded = false
                })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UserDropdown(
    users: List<User>,
    selectedId: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = users.firstOrNull { it.id == selectedId }?.name ?: "Seleccione técnico"
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }, modifier = modifier) {
        OutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            readOnly = true,
            label = { Text("Técnico") },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            users.forEach { u ->
                DropdownMenuItem(text = { Text(u.name) }, onClick = {
                    onSelected(u.id); expanded = false
                })
            }
        }
    }
}


