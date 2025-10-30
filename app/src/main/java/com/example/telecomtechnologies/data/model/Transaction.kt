package com.example.telecomtechnologies.data.model

import java.text.SimpleDateFormat
import java.util.*

data class Transaction(
    val id: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val userId: String = "",
    val userName: String = "",
    val amount: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis(),
    val receiptUrl: String = "",
    val invoiceNumber: String = "",
    val expenseType: ExpenseType? = null,
    val odometerUrl: String = "",
    val description: String = "",
    val coordinatorId: String = "", // ID del coordinador que hizo el depósito
    val period: String = getCurrentPeriod(), // Formato: "2025-01" para Enero 2025
    // Información de vehículo (para combustible)
    val vehicleId: String = "",
    val vehicleLabel: String = "", // Ej: "Toyota Corolla ABC123" o "Carro rentado"
    val odometerReadingKm: Double = 0.0, // Lectura de odómetro en km (para FUEL)
    val fuelLiters: Double = 0.0 // Litros cargados (para FUEL)
)

enum class TransactionType {
    DEPOSIT,
    EXPENSE,
    BALANCE_FORWARD // Balance arrastrado del mes anterior
}

// Función helper para obtener el periodo actual
private fun getCurrentPeriod(): String {
    val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
    return sdf.format(Date())
}

enum class ExpenseType(val displayName: String) {
    FUEL("Combustible"),
    LODGING("Hospedaje"),
    FOOD("Alimentación"),
    TRANSPORT("Transporte"),
    MATERIALS("Materiales"),
    MAINTENANCE("Mantenimiento"),
    TOOLS("Herramientas"),
    OTHER("Otros")
}


