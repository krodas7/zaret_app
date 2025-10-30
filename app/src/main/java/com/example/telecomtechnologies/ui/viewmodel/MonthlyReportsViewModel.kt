package com.example.telecomtechnologies.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.telecomtechnologies.data.model.MonthlyPeriod
import com.example.telecomtechnologies.data.model.Transaction
import com.example.telecomtechnologies.data.repository.PeriodRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MonthlyReportsViewModel : ViewModel() {
    private val periodRepository = PeriodRepository()

    private val _periods = MutableStateFlow<List<MonthlyPeriod>>(emptyList())
    val periods: StateFlow<List<MonthlyPeriod>> = _periods

    private val _selectedPeriod = MutableStateFlow<MonthlyPeriod?>(null)
    val selectedPeriod: StateFlow<MonthlyPeriod?> = _selectedPeriod

    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _closeState = MutableStateFlow<CloseState>(CloseState.Initial)
    val closeState: StateFlow<CloseState> = _closeState

    fun loadPeriods(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val periods = periodRepository.getUserPeriods(userId)
            _periods.value = periods
            _isLoading.value = false
        }
    }

    fun loadPeriodTransactions(userId: String, period: String) {
        viewModelScope.launch {
            _isLoading.value = true
            
            // Cargar info del periodo
            val periodInfo = periodRepository.getPeriod(userId, period)
            _selectedPeriod.value = periodInfo
            
            // Cargar transacciones
            val transactions = periodRepository.getTransactionsByPeriod(userId, period)
            _transactions.value = transactions
            
            _isLoading.value = false
        }
    }

    fun closeCurrentMonth(userId: String, userName: String) {
        viewModelScope.launch {
            _closeState.value = CloseState.Loading
            val currentPeriod = periodRepository.getCurrentPeriod()
            
            val result = periodRepository.closeMonth(userId, userName, currentPeriod)
            
            _closeState.value = if (result.isSuccess) {
                loadPeriods(userId) // Recargar periodos
                CloseState.Success
            } else {
                CloseState.Error(result.exceptionOrNull()?.message ?: "Error al cerrar mes")
            }
        }
    }

    fun resetCloseState() {
        _closeState.value = CloseState.Initial
    }
}

sealed class CloseState {
    object Initial : CloseState()
    object Loading : CloseState()
    object Success : CloseState()
    data class Error(val message: String) : CloseState()
}




