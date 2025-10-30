package com.example.telecomtechnologies.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.telecomtechnologies.data.model.Request
import com.example.telecomtechnologies.data.repository.RequestRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RequestCreateViewModel : ViewModel() {
    private val repo = RequestRepository()

    private val _state = MutableStateFlow<RequestCreateState>(RequestCreateState.Initial)
    val state: StateFlow<RequestCreateState> = _state

    fun submit(
        userId: String,
        userName: String,
        title: String,
        description: String,
        amount: Double,
        vehicleId: String,
        vehicleLabel: String,
        photoUris: List<Uri>,
        quotationUri: Uri?
    ) {
        viewModelScope.launch {
            _state.value = RequestCreateState.Loading
            val result = repo.createRequest(
                userId, userName, title, description, amount, vehicleId, vehicleLabel, photoUris, quotationUri
            )
            _state.value = if (result.isSuccess) RequestCreateState.Success else RequestCreateState.Error(
                result.exceptionOrNull()?.message ?: "Error al crear solicitud"
            )
        }
    }

    fun reset() { _state.value = RequestCreateState.Initial }
}

sealed class RequestCreateState {
    object Initial : RequestCreateState()
    object Loading : RequestCreateState()
    object Success : RequestCreateState()
    data class Error(val message: String) : RequestCreateState()
}

class CoordinatorRequestsViewModel : ViewModel() {
    private val repo = RequestRepository()

    private val _requests = MutableStateFlow<List<Request>>(emptyList())
    val requests: StateFlow<List<Request>> = _requests

    fun load() {
        viewModelScope.launch {
            _requests.value = repo.getPendingRequests()
        }
    }

    suspend fun approve(id: String) { repo.approveRequest(id) }
    suspend fun reject(id: String) { repo.rejectRequest(id) }
}


