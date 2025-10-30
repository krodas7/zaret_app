package com.example.telecomtechnologies.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.telecomtechnologies.data.model.User
import com.example.telecomtechnologies.data.model.Vehicle
import com.example.telecomtechnologies.data.repository.UserRepository
import com.example.telecomtechnologies.data.repository.VehicleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class VehicleViewModel : ViewModel() {
    private val vehicleRepo = VehicleRepository()
    private val userRepo = UserRepository()

    private val _vehicles = MutableStateFlow<List<Vehicle>>(emptyList())
    val vehicles: StateFlow<List<Vehicle>> = _vehicles

    private val _teamLeaders = MutableStateFlow<List<User>>(emptyList())
    val teamLeaders: StateFlow<List<User>> = _teamLeaders

    data class AssignmentItem(
        val vehicle: Vehicle,
        val user: User
    )

    private val _assignments = MutableStateFlow<List<AssignmentItem>>(emptyList())
    val assignments: StateFlow<List<AssignmentItem>> = _assignments

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _message = MutableStateFlow("")
    val message: StateFlow<String> = _message

    private val _vehicleStats = MutableStateFlow<Map<String, VehicleRepository.VehicleStats>>(emptyMap())
    val vehicleStats: StateFlow<Map<String, VehicleRepository.VehicleStats>> = _vehicleStats

    fun loadData() {
        viewModelScope.launch {
            _isLoading.value = true
            val veh = vehicleRepo.getAllVehicles()
            val tl = userRepo.getAllTeamLeaders()
            val assignsRaw = vehicleRepo.getAllAssignments().filter { it.active }
            val stats = vehicleRepo.getStatsMap()
            _vehicles.value = veh
            _teamLeaders.value = tl
            _vehicleStats.value = stats
            _assignments.value = assignsRaw.mapNotNull { arw ->
                val v = veh.firstOrNull { it.id == arw.vehicleId } ?: return@mapNotNull null
                val u = tl.firstOrNull { it.id == arw.userId } ?: return@mapNotNull null
                AssignmentItem(vehicle = v, user = u)
            }
            _isLoading.value = false
        }
    }

    fun addVehicle(brand: String, model: String, line: String, plate: String, mileage: Long, createdBy: String) {
        viewModelScope.launch {
            if (brand.isBlank() || model.isBlank() || plate.isBlank()) {
                _message.value = "Complete los campos obligatorios"
                return@launch
            }
            _isLoading.value = true
            val result = vehicleRepo.addVehicle(
                Vehicle(
                    brand = brand.trim(),
                    model = model.trim(),
                    line = line.trim(),
                    plate = plate.trim(),
                    mileage = mileage,
                    createdBy = createdBy
                )
            )
            _isLoading.value = false
            if (result.isSuccess) {
                _message.value = "Vehículo agregado"
                loadData()
            } else {
                _message.value = result.exceptionOrNull()?.message ?: "Error al agregar vehículo"
            }
        }
    }

    fun assignVehicle(vehicleId: String, userId: String) {
        viewModelScope.launch {
            if (vehicleId.isBlank() || userId.isBlank()) return@launch
            _isLoading.value = true
            val result = vehicleRepo.assignVehicleToUser(vehicleId, userId)
            _isLoading.value = false
            if (result.isSuccess) {
                _message.value = "Vehículo asignado"
                loadData()
            } else {
                _message.value = result.exceptionOrNull()?.message ?: "Error al asignar"
            }
        }
    }

    fun unassignVehicle(vehicleId: String, userId: String) {
        viewModelScope.launch {
            if (vehicleId.isBlank() || userId.isBlank()) return@launch
            _isLoading.value = true
            val result = vehicleRepo.unassignVehicleFromUser(vehicleId, userId)
            _isLoading.value = false
            if (result.isSuccess) {
                _message.value = "Asignación finalizada"
                loadData()
            } else {
                _message.value = result.exceptionOrNull()?.message ?: "Error al finalizar asignación"
            }
        }
    }
}


