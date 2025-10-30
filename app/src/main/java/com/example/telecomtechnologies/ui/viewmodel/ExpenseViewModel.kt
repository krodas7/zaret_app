package com.example.telecomtechnologies.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.telecomtechnologies.data.model.ExpenseType
import com.example.telecomtechnologies.data.model.Transaction
import com.example.telecomtechnologies.data.model.TransactionType
import com.example.telecomtechnologies.data.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ExpenseViewModel : ViewModel() {
    private val transactionRepository = TransactionRepository()

    private val _expenseState = MutableStateFlow<ExpenseState>(ExpenseState.Initial)
    val expenseState: StateFlow<ExpenseState> = _expenseState

    fun createExpense(
        userId: String,
        userName: String,
        amount: Double,
        expenseType: ExpenseType,
        invoiceNumber: String,
        description: String,
        receiptUri: Uri,
        odometerUri: Uri? = null,
        vehicleId: String = "",
        vehicleLabel: String = "",
        odometerReadingKm: Double = 0.0,
        fuelLiters: Double = 0.0
    ) {
        viewModelScope.launch {
            _expenseState.value = ExpenseState.Loading
            
            val transaction = Transaction(
                type = TransactionType.EXPENSE,
                amount = amount,
                expenseType = expenseType,
                invoiceNumber = invoiceNumber,
                description = description,
                vehicleId = vehicleId,
                vehicleLabel = vehicleLabel,
                odometerReadingKm = if (expenseType == ExpenseType.FUEL) odometerReadingKm else 0.0,
                fuelLiters = if (expenseType == ExpenseType.FUEL) fuelLiters else 0.0
            )

            val result = transactionRepository.createExpense(
                userId = userId,
                userName = userName,
                transaction = transaction,
                receiptUri = receiptUri,
                odometerUri = odometerUri
            )

            _expenseState.value = if (result.isSuccess) {
                ExpenseState.Success
            } else {
                ExpenseState.Error(result.exceptionOrNull()?.message ?: "Error al registrar gasto")
            }
        }
    }

    fun resetState() {
        _expenseState.value = ExpenseState.Initial
    }
}

sealed class ExpenseState {
    object Initial : ExpenseState()
    object Loading : ExpenseState()
    object Success : ExpenseState()
    data class Error(val message: String) : ExpenseState()
}


