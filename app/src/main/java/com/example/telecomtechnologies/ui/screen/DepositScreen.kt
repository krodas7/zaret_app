package com.example.telecomtechnologies.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.telecomtechnologies.data.model.User
import com.example.telecomtechnologies.ui.viewmodel.DepositState
import com.example.telecomtechnologies.ui.viewmodel.DepositViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DepositScreen(
    coordinatorId: String,
    onNavigateBack: () -> Unit,
    prefillUserId: String? = null,
    prefillUserName: String? = null,
    prefillAmount: Double? = null,
    prefillDescription: String? = null,
    viewModel: DepositViewModel = viewModel()
) {
    var selectedUser by remember { mutableStateOf<User?>(null) }
    var amount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var transferNumber by remember { mutableStateOf("") }
    var receiptUri by remember { mutableStateOf<Uri?>(null) }
    var expanded by remember { mutableStateOf(false) }

    val teamLeaders by viewModel.teamLeaders.collectAsState()
    val depositState by viewModel.depositState.collectAsState()

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        receiptUri = uri
    }

    LaunchedEffect(depositState) {
        when (depositState) {
            is DepositState.Success -> {
                onNavigateBack()
                viewModel.resetState()
            }
            else -> {}
        }
    }

    // Prefill selected user, amount and description when provided
    LaunchedEffect(teamLeaders, prefillUserId, prefillUserName, prefillAmount, prefillDescription) {
        if (selectedUser == null && (!prefillUserId.isNullOrBlank() || !prefillUserName.isNullOrBlank())) {
            val nameKey = prefillUserName?.trim()?.lowercase()
            val matchById = teamLeaders.firstOrNull { it.id == prefillUserId }
            val matchByName = teamLeaders.firstOrNull { it.name.trim().lowercase() == nameKey }
            val matchByEmail = teamLeaders.firstOrNull { it.email.trim().lowercase() == nameKey }
            selectedUser = matchById ?: matchByName ?: matchByEmail ?: selectedUser
            if (selectedUser == null && (!prefillUserId.isNullOrBlank() || !prefillUserName.isNullOrBlank())) {
                selectedUser = User(
                    id = prefillUserId ?: "",
                    name = prefillUserName ?: "",
                    email = "",
                    role = com.example.telecomtechnologies.data.model.UserRole.TEAM_LEADER,
                    balance = 0.0,
                    fcmToken = ""
                )
            }
        }
        if (prefillAmount != null && prefillAmount > 0) {
            amount = prefillAmount.toString()
        }
        if (!prefillDescription.isNullOrBlank()) {
            description = prefillDescription
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Depositar Dinero") },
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
            Text(
                text = "Transferir fondos a un trabajador",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Team Leader Selector
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it }
            ) {
                OutlinedTextField(
                    value = selectedUser?.name ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Seleccionar Trabajador") },
                    placeholder = { Text("Seleccione un trabajador") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    teamLeaders.forEach { user ->
                        DropdownMenuItem(
                            text = { Text("${user.name} (${user.email})") },
                            onClick = {
                                selectedUser = user
                                expanded = false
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
                label = { Text("Cantidad a Depositar") },
                placeholder = { Text("0.00") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                prefix = { Text("$") },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Description Field
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Transfer Number Field
            OutlinedTextField(
                value = transferNumber,
                onValueChange = { transferNumber = it },
                label = { Text("Número de Transferencia") },
                placeholder = { Text("Ej: 123456789") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Receipt Picker
            OutlinedButton(
                onClick = { imagePickerLauncher.launch("image/*") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (receiptUri != null) "Comprobante seleccionado ✓"
                    else "Adjuntar comprobante de transferencia"
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Submit Button
            if (depositState is DepositState.Loading) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Button(
                    onClick = {
                        selectedUser?.let { user ->
                            receiptUri?.let { uri ->
                                val amountValue = amount.toDoubleOrNull()
                                if (amountValue != null && amountValue > 0) {
                                    viewModel.createDeposit(
                                        userId = user.id,
                                        userName = user.name,
                                        amount = amountValue,
                                        transferNumber = transferNumber,
                                        description = description,
                                        coordinatorId = coordinatorId,
                                        receiptUri = uri
                                    )
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = selectedUser != null && 
                             amount.toDoubleOrNull() != null && 
                             amount.toDoubleOrNull()!! > 0 && 
                             transferNumber.isNotBlank() &&
                             receiptUri != null
                ) {
                    Text("Realizar Depósito")
                }
            }

            if (depositState is DepositState.Error) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = (depositState as DepositState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

