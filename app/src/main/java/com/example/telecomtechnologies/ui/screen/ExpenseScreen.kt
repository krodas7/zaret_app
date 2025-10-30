package com.example.telecomtechnologies.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.telecomtechnologies.data.model.ExpenseType
import com.example.telecomtechnologies.data.model.User
import com.example.telecomtechnologies.data.model.Vehicle
import com.example.telecomtechnologies.data.repository.VehicleRepository
import com.example.telecomtechnologies.ui.viewmodel.ExpenseState
import com.example.telecomtechnologies.ui.viewmodel.ExpenseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseScreen(
    user: User,
    onNavigateBack: () -> Unit,
    viewModel: ExpenseViewModel = viewModel()
) {
    var selectedExpenseType by remember { mutableStateOf(ExpenseType.FUEL) }
    var amount by remember { mutableStateOf("") }
    var invoiceNumber by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var receiptUri by remember { mutableStateOf<Uri?>(null) }
    var odometerUri by remember { mutableStateOf<Uri?>(null) }
    var expandedExpenseType by remember { mutableStateOf(false) }
    var vehicles by remember { mutableStateOf<List<Vehicle>>(emptyList()) }
    var selectedVehicleLabel by remember { mutableStateOf("") }
    var selectedVehicleId by remember { mutableStateOf("") }
    var odometerReading by remember { mutableStateOf("") }
    var fuelLiters by remember { mutableStateOf("") }
    var expandedVehicle by remember { mutableStateOf(false) }

    val expenseState by viewModel.expenseState.collectAsState()

    val receiptPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        receiptUri = uri
    }

    val odometerPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        odometerUri = uri
    }

    LaunchedEffect(expenseState) {
        when (expenseState) {
            is ExpenseState.Success -> {
                onNavigateBack()
                viewModel.resetState()
            }
            else -> {}
        }
    }

    // Cargar vehículos asignados al usuario cuando abre la pantalla
    LaunchedEffect(user.id) {
        val repo = VehicleRepository()
        vehicles = repo.getVehiclesForUser(user.id)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registrar Gasto") },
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
                .verticalScroll(rememberScrollState())
                .imePadding()
        ) {
            Text(
                text = "Ingrese los detalles del gasto",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Expense Type Selector
            ExposedDropdownMenuBox(
                expanded = expandedExpenseType,
                onExpandedChange = { expandedExpenseType = it }
            ) {
                OutlinedTextField(
                    value = selectedExpenseType.displayName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo de Gasto") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedExpenseType) }
                )
                ExposedDropdownMenu(
                    expanded = expandedExpenseType,
                    onDismissRequest = { expandedExpenseType = false }
                ) {
                    ExpenseType.values().forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type.displayName) },
                            onClick = {
                                selectedExpenseType = type
                                expandedExpenseType = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Amount Field
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Cantidad") },
                placeholder = { Text("0.00") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                prefix = { Text("$") },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Invoice Number
            OutlinedTextField(
                value = invoiceNumber,
                onValueChange = { invoiceNumber = it },
                label = { Text("Número de Factura") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Description
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción (Opcional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Receipt Picker
            OutlinedButton(
                onClick = { receiptPickerLauncher.launch("image/*") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (receiptUri != null) "Factura seleccionada ✓"
                    else "Adjuntar foto de factura"
                )
            }

            // Odometer Picker (only for fuel expenses)
            if (selectedExpenseType == ExpenseType.FUEL) {
                Spacer(modifier = Modifier.height(16.dp))
                // Selector de vehículo
                ExposedDropdownMenuBox(
                    expanded = expandedVehicle,
                    onExpandedChange = { expandedVehicle = it }
                ) {
                    val display = if (selectedVehicleLabel.isBlank()) "Seleccionar vehículo" else selectedVehicleLabel
                    OutlinedTextField(
                        value = display,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Vehículo") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedVehicle) }
                    )
                    ExposedDropdownMenu(
                        expanded = expandedVehicle,
                        onDismissRequest = { expandedVehicle = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Carro rentado") },
                            onClick = {
                                selectedVehicleLabel = "Carro rentado"
                                selectedVehicleId = ""
                                expandedVehicle = false
                            }
                        )
                        vehicles.forEach { v ->
                            val label = "${v.brand} ${v.model} ${v.plate}".trim()
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    selectedVehicleLabel = label
                                    selectedVehicleId = v.id
                                    expandedVehicle = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                // Lectura de odómetro (km)
                OutlinedTextField(
                    value = odometerReading,
                    onValueChange = { odometerReading = it },
                    label = { Text("Kilometraje (km)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))
                // Litros
                OutlinedTextField(
                    value = fuelLiters,
                    onValueChange = { fuelLiters = it },
                    label = { Text("Litros") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { odometerPickerLauncher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (odometerUri != null) "Kilometraje seleccionado ✓"
                        else "Adjuntar foto de kilometraje"
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Submit Button
            if (expenseState is ExpenseState.Loading) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Button(
                    onClick = {
                        receiptUri?.let { uri ->
                            val amountValue = amount.toDoubleOrNull()
                            if (amountValue != null && amountValue > 0) {
                                viewModel.createExpense(
                                    userId = user.id,
                                    userName = user.name,
                                    amount = amountValue,
                                    expenseType = selectedExpenseType,
                                    invoiceNumber = invoiceNumber,
                                    description = description,
                                    receiptUri = uri,
                                    odometerUri = if (selectedExpenseType == ExpenseType.FUEL) odometerUri else null,
                                    vehicleId = if (selectedExpenseType == ExpenseType.FUEL) selectedVehicleId else "",
                                    vehicleLabel = if (selectedExpenseType == ExpenseType.FUEL) (selectedVehicleLabel.ifBlank { "Carro rentado" }) else "",
                                    odometerReadingKm = if (selectedExpenseType == ExpenseType.FUEL) (odometerReading.toDoubleOrNull() ?: 0.0) else 0.0,
                                    fuelLiters = if (selectedExpenseType == ExpenseType.FUEL) (fuelLiters.toDoubleOrNull() ?: 0.0) else 0.0
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = amount.toDoubleOrNull() != null && 
                             amount.toDoubleOrNull()!! > 0 && 
                             invoiceNumber.isNotBlank() &&
                             receiptUri != null &&
                             (selectedExpenseType != ExpenseType.FUEL || (
                                 odometerUri != null && (odometerReading.toDoubleOrNull() ?: 0.0) > 0.0 && (fuelLiters.toDoubleOrNull() ?: 0.0) > 0.0
                             ))
                ) {
                    Text("Registrar Gasto")
                }
            }

            if (expenseState is ExpenseState.Error) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = (expenseState as ExpenseState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

