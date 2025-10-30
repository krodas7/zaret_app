package com.example.telecomtechnologies.data.model

data class Request(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val title: String = "", // Ej: "Cambio de llantas"
    val description: String = "",
    val amount: Double = 0.0,
    val status: RequestStatus = RequestStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis(),
    val approvedAt: Long = 0L,
    val rejectedAt: Long = 0L,
    val photoUrls: List<String> = emptyList(), // hasta 4
    val quotationUrl: String = "",
    val vehicleId: String = "",
    val vehicleLabel: String = ""
)

enum class RequestStatus { PENDING, APPROVED, REJECTED }


