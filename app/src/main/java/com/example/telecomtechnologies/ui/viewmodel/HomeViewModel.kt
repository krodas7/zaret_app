package com.example.telecomtechnologies.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.telecomtechnologies.data.model.Transaction
import com.example.telecomtechnologies.data.model.User
import com.example.telecomtechnologies.data.model.UserRole
import com.example.telecomtechnologies.data.repository.TransactionRepository
import com.example.telecomtechnologies.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {
    private val userRepository = UserRepository()
    private val transactionRepository = TransactionRepository()
    private val requestRepository = com.example.telecomtechnologies.data.repository.RequestRepository()

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user

    private val _recentTransactions = MutableStateFlow<List<Transaction>>(emptyList())
    val recentTransactions: StateFlow<List<Transaction>> = _recentTransactions
    
    private val _teamLeaders = MutableStateFlow<List<User>>(emptyList())
    val teamLeaders: StateFlow<List<User>> = _teamLeaders

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _pendingRequestsCount = MutableStateFlow(0)
    val pendingRequestsCount: StateFlow<Int> = _pendingRequestsCount

    fun loadUserData(userId: String) {
        println("🏠 DEBUG: Cargando datos del usuario: $userId")
        viewModelScope.launch {
            _isLoading.value = true
            
            // Cargar usuario en tiempo real
            launch {
                userRepository.getUserFlow(userId).collect { user ->
                    _user.value = user
                    println("👤 DEBUG: Usuario cargado: ${user?.name}, rol: ${user?.role}")
                    
                    // Si es coordinador, cargar lista de trabajadores
                    if (user?.role == UserRole.COORDINATOR) {
                        loadTeamLeaders()
                        // Cargar TODAS las transacciones para coordinador
                        loadRecentTransactions(userId, isCoordinator = true)
                        // Cargar conteo de solicitudes pendientes
                        loadPendingRequestsCount()
                    }
                }
            }
            
            // Cargar transacciones según rol
            val user = userRepository.getUser(userId)
            if (user?.role != UserRole.COORDINATOR) {
                loadRecentTransactions(userId, isCoordinator = false)
            }
        }
    }
    
    private suspend fun loadTeamLeaders() {
        println("👷 DEBUG: Cargando lista de trabajadores...")
        val leaders = userRepository.getAllTeamLeaders()
        println("👷 DEBUG: Trabajadores encontrados: ${leaders.size}")
        _teamLeaders.value = leaders
    }

    private suspend fun loadRecentTransactions(userId: String, isCoordinator: Boolean) {
        println("📊 DEBUG: Cargando transacciones - Coordinador: $isCoordinator")
        val transactions = if (isCoordinator) {
            println("📊 DEBUG: Cargando DEPÓSITOS realizados por el coordinador")
            transactionRepository.getDepositsByCoordinator(userId)
        } else {
            println("📊 DEBUG: Cargando transacciones del usuario: $userId")
            transactionRepository.getTransactionsByUser(userId)
        }
        println("📊 DEBUG: Transacciones encontradas: ${transactions.size}")
        _recentTransactions.value = transactions.take(5)
        _isLoading.value = false
    }
    
    fun refreshTransactions(userId: String, isCoordinator: Boolean) {
        viewModelScope.launch {
            loadRecentTransactions(userId, isCoordinator)
        }
    }

    private fun loadPendingRequestsCount() {
        viewModelScope.launch {
            try {
                val list = requestRepository.getPendingRequests()
                _pendingRequestsCount.value = list.size
            } catch (_: Exception) {
                _pendingRequestsCount.value = 0
            }
        }
    }
}

