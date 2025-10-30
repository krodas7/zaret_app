package com.example.telecomtechnologies.data.repository

import android.net.Uri
import com.example.telecomtechnologies.data.model.Transaction
import com.example.telecomtechnologies.data.model.TransactionType
import com.example.telecomtechnologies.data.model.ExpenseType
import com.example.telecomtechnologies.service.NotificationHelper
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.UUID
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TransactionRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    suspend fun createDeposit(
        userId: String,
        userName: String,
        amount: Double,
        transferNumber: String,
        description: String,
        coordinatorId: String,
        receiptUri: Uri
    ): Result<Transaction> {
        return try {
            println("💰 DEBUG: Iniciando depósito de $$amount para $userName")
            println("💰 DEBUG: Número de transferencia: $transferNumber")
            val transactionId = UUID.randomUUID().toString()
            
            // Definir periodo actual (yyyy-MM)
            val period = getCurrentPeriod()

            // Upload receipt usando nueva estructura de carpetas
            println("📤 DEBUG: Subiendo comprobante...")
            val receiptUrl = uploadImage(
                userId = userId,
                transactionId = transactionId,
                uri = receiptUri,
                transactionType = TransactionType.DEPOSIT,
                period = period,
                fileType = "receipt"
            )
            println("✅ DEBUG: Comprobante subido: $receiptUrl")

            val transaction = Transaction(
                id = transactionId,
                type = TransactionType.DEPOSIT,
                userId = userId,
                userName = userName,
                amount = amount,
                timestamp = System.currentTimeMillis(),
                receiptUrl = receiptUrl,
                invoiceNumber = transferNumber,  // Guardar número de transferencia
                coordinatorId = coordinatorId,
                description = description
            )

            // Save transaction
            println("💾 DEBUG: Guardando transacción en Firestore...")
            firestore.collection("transactions")
                .document(transactionId)
                .set(transaction)
                .await()
            println("✅ DEBUG: Transacción guardada")

            // Update user balance
            println("💵 DEBUG: Actualizando balance del usuario...")
            val userDoc = firestore.collection("users").document(userId).get().await()
            val currentBalance = userDoc.getDouble("balance") ?: 0.0
            val newBalance = currentBalance + amount
            
            firestore.collection("users")
                .document(userId)
                .update("balance", newBalance)
                .await()
            println("✅ DEBUG: Balance actualizado de $$currentBalance a $$newBalance")

            Result.success(transaction)
        } catch (e: Exception) {
            println("❌ DEBUG: Error en depósito: ${e.message}")
            println("❌ DEBUG: Error completo: ${e.javaClass.simpleName}")
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun createExpense(
        userId: String,
        userName: String,
        transaction: Transaction,
        receiptUri: Uri,
        odometerUri: Uri? = null
    ): Result<Transaction> {
        return try {
            val transactionId = UUID.randomUUID().toString()
            
            // Periodo para el gasto (si no viene en el modelo, usar actual)
            val period = transaction.period.ifBlank { getCurrentPeriod() }

            // Upload receipt
            val receiptUrl = uploadImage(
                userId = userId,
                transactionId = transactionId,
                uri = receiptUri,
                transactionType = TransactionType.EXPENSE,
                period = period,
                fileType = "receipt"
            )
            
            // Upload odometer if provided
            val odometerUrl = odometerUri?.let {
                uploadImage(
                    userId = userId,
                    transactionId = transactionId,
                    uri = it,
                    transactionType = TransactionType.EXPENSE,
                    period = period,
                    fileType = "odometer"
                )
            } ?: ""

            val finalTransaction = transaction.copy(
                id = transactionId,
                userId = userId,
                userName = userName,
                receiptUrl = receiptUrl,
                odometerUrl = odometerUrl,
                timestamp = System.currentTimeMillis()
            )

            // Save transaction
            firestore.collection("transactions")
                .document(transactionId)
                .set(finalTransaction)
                .await()

            // Update user balance
            val userDoc = firestore.collection("users").document(userId).get().await()
            val currentBalance = userDoc.getDouble("balance") ?: 0.0
            val newBalance = currentBalance - transaction.amount
            
            firestore.collection("users")
                .document(userId)
                .update("balance", newBalance)
                .await()

            // Check if balance is low and notify coordinator
            if (newBalance < 30.0) {
                // Get all coordinators
                val coordinators = firestore.collection("users")
                    .whereEqualTo("role", "COORDINATOR")
                    .get()
                    .await()
                
                // Notify all coordinators
                coordinators.documents.forEach { coordinatorDoc ->
                    NotificationHelper.notifyLowBalance(
                        coordinatorId = coordinatorDoc.id,
                        teamLeaderName = userName,
                        balance = newBalance
                    )
                }
            }

            // Actualizar estadísticas de costo por km (para combustible con vehículo asignado o rentado)
            if (finalTransaction.expenseType == ExpenseType.FUEL && finalTransaction.odometerReadingKm > 0) {
                try {
                    val previousFuelSnapshot = firestore.collection("transactions")
                        .whereEqualTo("userId", userId)
                        .whereEqualTo("type", "EXPENSE")
                        .whereEqualTo("expenseType", "FUEL")
                        .get().await()
                    val previous = previousFuelSnapshot.toObjects(Transaction::class.java)
                        .filter { it.id != finalTransaction.id && it.odometerReadingKm > 0 }
                        .sortedByDescending { it.timestamp }
                        .firstOrNull()

                    if (previous != null) {
                        val vehicleRepo = VehicleRepository()
                        vehicleRepo.updateFuelStats(
                            vehicleId = finalTransaction.vehicleId,
                            previousOdometerKm = previous.odometerReadingKm,
                            previousFuelAmount = previous.amount,
                            previousFuelLiters = previous.fuelLiters,
                            currentOdometerKm = finalTransaction.odometerReadingKm,
                            currentFuelAmount = finalTransaction.amount,
                            currentFuelLiters = finalTransaction.fuelLiters
                        )
                    } else {
                        // No hay previo: inicializar últimos valores
                        val vehicleRepo = VehicleRepository()
                        vehicleRepo.updateFuelStats(
                            vehicleId = finalTransaction.vehicleId,
                            previousOdometerKm = 0.0,
                            previousFuelAmount = 0.0,
                            previousFuelLiters = 0.0,
                            currentOdometerKm = finalTransaction.odometerReadingKm,
                            currentFuelAmount = finalTransaction.amount,
                            currentFuelLiters = finalTransaction.fuelLiters
                        )
                    }
                } catch (_: Exception) { }
            }

            Result.success(finalTransaction)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTransactionsByUser(userId: String): List<Transaction> {
        return try {
            println("📊 DEBUG: Buscando transacciones para userId: $userId")
            
            val snapshot = firestore.collection("transactions")
                .whereEqualTo("userId", userId)
                .get()
                .await()
            
            println("📊 DEBUG: Documentos encontrados: ${snapshot.size()}")
            
            val transactions = snapshot.toObjects(Transaction::class.java)
            println("📊 DEBUG: Transacciones parseadas: ${transactions.size}")
            
            // Ordenar en memoria en lugar de en la query (para evitar índice compuesto)
            transactions.sortedByDescending { it.timestamp }
        } catch (e: Exception) {
            println("❌ DEBUG: Error al obtener transacciones: ${e.message}")
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getAllTransactions(): List<Transaction> {
        return try {
            println("📊 DEBUG: Obteniendo TODAS las transacciones (coordinador)")
            
            val snapshot = firestore.collection("transactions")
                .get()
                .await()
            
            println("📊 DEBUG: Total de documentos: ${snapshot.size()}")
            
            val transactions = snapshot.toObjects(Transaction::class.java)
            println("📊 DEBUG: Transacciones parseadas: ${transactions.size}")
            
            // Ordenar en memoria
            transactions.sortedByDescending { it.timestamp }
        } catch (e: Exception) {
            println("❌ DEBUG: Error al obtener todas las transacciones: ${e.message}")
            e.printStackTrace()
            emptyList()
        }
    }
    
    suspend fun getDepositsByCoordinator(coordinatorId: String): List<Transaction> {
        return try {
            println("📊 DEBUG: Buscando depósitos del coordinador: $coordinatorId")
            
            val snapshot = firestore.collection("transactions")
                .whereEqualTo("coordinatorId", coordinatorId)
                .whereEqualTo("type", "DEPOSIT")
                .get()
                .await()
            
            println("📊 DEBUG: Depósitos encontrados: ${snapshot.size()}")
            
            val transactions = snapshot.toObjects(Transaction::class.java)
            transactions.sortedByDescending { it.timestamp }
        } catch (e: Exception) {
            println("❌ DEBUG: Error al obtener depósitos del coordinador: ${e.message}")
            e.printStackTrace()
            emptyList()
        }
    }

    private suspend fun uploadImage(
        userId: String,
        transactionId: String,
        uri: Uri,
        transactionType: TransactionType,
        period: String,
        fileType: String
    ): String {
        try {
            val categoryFolder = when (transactionType) {
                TransactionType.DEPOSIT -> "deposits"
                TransactionType.EXPENSE -> "expenses"
                TransactionType.BALANCE_FORWARD -> "balance_forward"
            }
            // Estructura: <period>/<userId>/<category>/<transactionId>/<fileType>.jpg
            val path = "$period/$userId/$categoryFolder/$transactionId/${fileType}.jpg"
            println("📤 DEBUG: Iniciando subida de imagen")
            println("📤 DEBUG: Ruta en Storage: $path")
            println("📤 DEBUG: URI local del archivo: $uri")
            
            val storageRef = storage.reference
            println("📤 DEBUG: Storage reference obtenida: ${storageRef.bucket}")
            
            val imageRef = storageRef.child(path)
            println("📤 DEBUG: Image reference creada para path: ${imageRef.path}")
            
            // Subir el archivo
            println("📤 DEBUG: Iniciando putFile...")
            val uploadTask = imageRef.putFile(uri)
            
            // Esperar a que termine
            val taskSnapshot = uploadTask.await()
            println("✅ DEBUG: putFile completado")
            println("✅ DEBUG: Bytes transferidos: ${taskSnapshot.bytesTransferred}")
            println("✅ DEBUG: Total bytes: ${taskSnapshot.totalByteCount}")
            
            // Verificar que se subió correctamente
            if (taskSnapshot.bytesTransferred == 0L) {
                throw Exception("No se transfirieron bytes - la imagen no se subió")
            }
            
            // Obtener URL de descarga
            println("📤 DEBUG: Obteniendo URL de descarga...")
            val downloadUrl = imageRef.downloadUrl.await()
            println("✅ DEBUG: URL obtenida: $downloadUrl")
            
            // Verificar que la URL sea válida
            val urlString = downloadUrl.toString()
            if (urlString.isBlank() || !urlString.startsWith("https://")) {
                throw Exception("URL de descarga inválida: $urlString")
            }
            
            println("✅ DEBUG: ¡Imagen subida y URL válida!")
            return urlString
        } catch (e: Exception) {
            println("❌ DEBUG: ERROR al subir imagen")
            println("❌ DEBUG: Mensaje: ${e.message}")
            println("❌ DEBUG: Clase: ${e.javaClass.simpleName}")
            println("❌ DEBUG: StackTrace:")
            e.printStackTrace()
            throw Exception("Error al subir imagen: ${e.message}")
        }
    }

    private fun getCurrentPeriod(): String {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        return sdf.format(Date())
    }
}

