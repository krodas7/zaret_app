package com.example.telecomtechnologies.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.telecomtechnologies.data.model.Transaction
import com.example.telecomtechnologies.data.model.User
import com.example.telecomtechnologies.data.repository.TransactionRepository
import com.example.telecomtechnologies.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class WorkerDetailViewModel : ViewModel() {
    private val userRepository = UserRepository()
    private val transactionRepository = TransactionRepository()

    private val _worker = MutableStateFlow<User?>(null)
    val worker: StateFlow<User?> = _worker

    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun loadWorkerData(workerId: String) {
        println("👷 DEBUG: Cargando datos del trabajador: $workerId")
        viewModelScope.launch {
            _isLoading.value = true

            // Cargar trabajador en tiempo real
            launch {
                userRepository.getUserFlow(workerId).collect { user ->
                    _worker.value = user
                    println("👤 DEBUG: Trabajador cargado: ${user?.name}, balance: ${user?.balance}")
                }
            }

            // Cargar transacciones del trabajador
            val transactions = transactionRepository.getTransactionsByUser(workerId)
            println("📊 DEBUG: Transacciones del trabajador: ${transactions.size}")
            _transactions.value = transactions
            _isLoading.value = false
        }
    }

    fun refreshData(workerId: String) {
        loadWorkerData(workerId)
    }
}





