package com.example.telecomtechnologies.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.telecomtechnologies.data.model.User
import com.example.telecomtechnologies.data.repository.TransactionRepository
import com.example.telecomtechnologies.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DepositViewModel : ViewModel() {
    private val userRepository = UserRepository()
    private val transactionRepository = TransactionRepository()

    private val _teamLeaders = MutableStateFlow<List<User>>(emptyList())
    val teamLeaders: StateFlow<List<User>> = _teamLeaders

    private val _depositState = MutableStateFlow<DepositState>(DepositState.Initial)
    val depositState: StateFlow<DepositState> = _depositState

    init {
        loadTeamLeaders()
    }

    private fun loadTeamLeaders() {
        viewModelScope.launch {
            val leaders = userRepository.getAllTeamLeaders()
            _teamLeaders.value = leaders
        }
    }

    fun createDeposit(
        userId: String,
        userName: String,
        amount: Double,
        transferNumber: String,
        description: String,
        coordinatorId: String,
        receiptUri: Uri
    ) {
        viewModelScope.launch {
            _depositState.value = DepositState.Loading
            val result = transactionRepository.createDeposit(
                userId = userId,
                userName = userName,
                amount = amount,
                transferNumber = transferNumber,
                description = description,
                coordinatorId = coordinatorId,
                receiptUri = receiptUri
            )
            _depositState.value = if (result.isSuccess) {
                DepositState.Success
            } else {
                DepositState.Error(result.exceptionOrNull()?.message ?: "Error al crear depósito")
            }
        }
    }

    fun resetState() {
        _depositState.value = DepositState.Initial
    }
}

sealed class DepositState {
    object Initial : DepositState()
    object Loading : DepositState()
    object Success : DepositState()
    data class Error(val message: String) : DepositState()
}

