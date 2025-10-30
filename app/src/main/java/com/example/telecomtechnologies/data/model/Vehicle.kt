package com.example.telecomtechnologies.data.model

data class Vehicle(
    val id: String = "",
    val brand: String = "",    // Marca
    val model: String = "",    // Modelo
    val line: String = "",     // Línea
    val plate: String = "",    // Placa
    val mileage: Long = 0L,     // Kilometraje actual reportado
    val createdBy: String = "" // Coordinador que registró
)


