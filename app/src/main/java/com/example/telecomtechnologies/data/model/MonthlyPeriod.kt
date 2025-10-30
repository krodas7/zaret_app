package com.example.telecomtechnologies.data.model

data class MonthlyPeriod(
    val id: String = "",
    val userId: String = "",
    val period: String = "", // Formato: "2025-01"
    val openingBalance: Double = 0.0,
    val closingBalance: Double = 0.0,
    val totalDeposits: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val transactionCount: Int = 0,
    val isClosed: Boolean = false,
    val closedAt: Long = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun getDisplayName(): String {
        val parts = period.split("-")
        if (parts.size != 2) return period
        
        val year = parts[0]
        val month = parts[1].toIntOrNull() ?: return period
        
        val monthNames = listOf(
            "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
            "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
        )
        
        return "${monthNames.getOrNull(month - 1) ?: month} $year"
    }
}




