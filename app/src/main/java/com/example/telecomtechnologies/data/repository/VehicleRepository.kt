package com.example.telecomtechnologies.data.repository

import com.example.telecomtechnologies.data.model.Vehicle
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.UUID

class VehicleRepository {
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun addVehicle(vehicle: Vehicle): Result<Vehicle> {
        return try {
            val id = if (vehicle.id.isBlank()) UUID.randomUUID().toString() else vehicle.id
            val toSave = vehicle.copy(id = id)
            firestore.collection("vehicles").document(id).set(toSave).await()
            Result.success(toSave)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllVehicles(): List<Vehicle> {
        return try {
            val snap = firestore.collection("vehicles").get().await()
            snap.toObjects(Vehicle::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Asignaciones vehículo-usuario en colección dedicada para flexibilidad
    // Collection: vehicle_assignments, fields: vehicleId, userId, active
    suspend fun assignVehicleToUser(vehicleId: String, userId: String): Result<Unit> {
        return try {
            val docId = "$userId-$vehicleId"
            val data = mapOf(
                "vehicleId" to vehicleId,
                "userId" to userId,
                "active" to true
            )
            firestore.collection("vehicle_assignments").document(docId).set(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun unassignVehicleFromUser(vehicleId: String, userId: String): Result<Unit> {
        return try {
            val docId = "$userId-$vehicleId"
            firestore.collection("vehicle_assignments").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    data class VehicleAssignmentRaw(
        val vehicleId: String = "",
        val userId: String = "",
        val active: Boolean = true
    )

    suspend fun getAllAssignments(): List<VehicleAssignmentRaw> {
        return try {
            val snap = firestore.collection("vehicle_assignments").get().await()
            snap.documents.mapNotNull { doc ->
                val vehicleId = doc.getString("vehicleId") ?: return@mapNotNull null
                val userId = doc.getString("userId") ?: return@mapNotNull null
                val active = doc.getBoolean("active") ?: true
                VehicleAssignmentRaw(vehicleId = vehicleId, userId = userId, active = active)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getVehiclesForUser(userId: String): List<Vehicle> {
        return try {
            val assignments = firestore.collection("vehicle_assignments")
                .whereEqualTo("userId", userId)
                .get().await()
                .documents
                .mapNotNull { it.getString("vehicleId") }

            if (assignments.isEmpty()) return emptyList()

            val snap = firestore.collection("vehicles")
                .whereIn("id", assignments)
                .get().await()
            snap.toObjects(Vehicle::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    data class VehicleStats(
        val vehicleId: String = "",
        val avgCostPerKm: Double = 0.0,
        val avgCostPerLiter: Double = 0.0,
        val avgKmPerLiter: Double = 0.0,
        val samples: Int = 0,
        val lastOdometerKm: Double = 0.0,
        val lastFuelAmount: Double = 0.0,
        val lastFuelLiters: Double = 0.0
    )

    suspend fun updateFuelStats(
        vehicleId: String,
        previousOdometerKm: Double,
        previousFuelAmount: Double,
        previousFuelLiters: Double,
        currentOdometerKm: Double,
        currentFuelAmount: Double,
        currentFuelLiters: Double
    ) {
        try {
            if (vehicleId.isBlank()) return // Carro rentado: no se promedia por vehículo
            if (previousOdometerKm <= 0 || currentOdometerKm <= previousOdometerKm) {
                // Solo actualizar últimos valores sin generar muestra
                val statsRef = firestore.collection("vehicle_stats").document(vehicleId)
                statsRef.set(
                    mapOf(
                        "vehicleId" to vehicleId,
                        "avgCostPerKm" to 0.0,
                        "avgCostPerLiter" to 0.0,
                        "avgKmPerLiter" to 0.0,
                        "samples" to 0,
                        "lastOdometerKm" to currentOdometerKm,
                        "lastFuelAmount" to currentFuelAmount,
                        "lastFuelLiters" to currentFuelLiters
                    ),
                    com.google.firebase.firestore.SetOptions.merge()
                ).await()
                return
            }

            val distanceKm = currentOdometerKm - previousOdometerKm
            val segmentCostPerKm = if (distanceKm > 0) previousFuelAmount / distanceKm else 0.0
            val segmentKmPerLiter = if (previousFuelLiters > 0) distanceKm / previousFuelLiters else 0.0
            val segmentCostPerLiter = if (previousFuelLiters > 0) previousFuelAmount / previousFuelLiters else 0.0

            val statsRef = firestore.collection("vehicle_stats").document(vehicleId)
            val snapshot = statsRef.get().await()
            val stats = snapshot.toObject(VehicleStats::class.java) ?: VehicleStats(vehicleId = vehicleId)

            val newSamples = stats.samples + 1
            val newAvgCostPerKm = if (stats.samples == 0) segmentCostPerKm else ((stats.avgCostPerKm * stats.samples) + segmentCostPerKm) / newSamples
            val newAvgKmPerLiter = if (stats.samples == 0) segmentKmPerLiter else ((stats.avgKmPerLiter * stats.samples) + segmentKmPerLiter) / newSamples
            val newAvgCostPerLiter = if (stats.samples == 0) segmentCostPerLiter else ((stats.avgCostPerLiter * stats.samples) + segmentCostPerLiter) / newSamples

            statsRef.set(
                mapOf(
                    "vehicleId" to vehicleId,
                    "avgCostPerKm" to newAvgCostPerKm,
                    "avgKmPerLiter" to newAvgKmPerLiter,
                    "avgCostPerLiter" to newAvgCostPerLiter,
                    "samples" to newSamples,
                    "lastOdometerKm" to currentOdometerKm,
                    "lastFuelAmount" to currentFuelAmount,
                    "lastFuelLiters" to currentFuelLiters
                ),
                com.google.firebase.firestore.SetOptions.merge()
            ).await()
        } catch (_: Exception) {
            // Silencioso: no bloquear flujo principal por estadísticas
        }
    }

    suspend fun getStatsMap(): Map<String, VehicleStats> {
        return try {
            val snap = firestore.collection("vehicle_stats").get().await()
            snap.documents.mapNotNull { d ->
                val vs = d.toObject(VehicleStats::class.java)
                if (vs != null && vs.vehicleId.isNotBlank()) vs.vehicleId to vs else null
            }.toMap()
        } catch (e: Exception) { emptyMap() }
    }
}


