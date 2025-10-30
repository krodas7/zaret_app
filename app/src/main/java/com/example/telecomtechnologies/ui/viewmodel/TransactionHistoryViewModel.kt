package com.example.telecomtechnologies.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.telecomtechnologies.data.model.Transaction
import com.example.telecomtechnologies.data.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TransactionHistoryViewModel : ViewModel() {
    private val transactionRepository = TransactionRepository()

    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun loadTransactions(userId: String, isCoordinator: Boolean) {
        viewModelScope.launch {
            _isLoading.value = true
            val transactions = if (isCoordinator) {
                transactionRepository.getAllTransactions()
            } else {
                transactionRepository.getTransactionsByUser(userId)
            }
            _transactions.value = transactions
            _isLoading.value = false
        }
    }
}


