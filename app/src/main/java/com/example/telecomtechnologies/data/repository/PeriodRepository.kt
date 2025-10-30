package com.example.telecomtechnologies.data.repository

import com.example.telecomtechnologies.data.model.MonthlyPeriod
import com.example.telecomtechnologies.data.model.Transaction
import com.example.telecomtechnologies.data.model.TransactionType
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

class PeriodRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val transactionRepository = TransactionRepository()

    /**
     * Obtiene el periodo actual en formato "2025-01"
     */
    fun getCurrentPeriod(): String {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        return sdf.format(Date())
    }

    /**
     * Obtiene el siguiente periodo
     */
    fun getNextPeriod(currentPeriod: String): String {
        val parts = currentPeriod.split("-")
        val year = parts[0].toInt()
        val month = parts[1].toInt()
        
        return if (month == 12) {
            "${year + 1}-01"
        } else {
            "$year-${String.format("%02d", month + 1)}"
        }
    }

    /**
     * Obtiene todos los periodos de un usuario
     */
    suspend fun getUserPeriods(userId: String): List<MonthlyPeriod> {
        return try {
            val snapshot = firestore.collection("monthly_periods")
                .whereEqualTo("userId", userId)
                .get()
                .await()
            
            snapshot.toObjects(MonthlyPeriod::class.java)
                .sortedByDescending { it.period }
        } catch (e: Exception) {
            println("❌ ERROR: al obtener periodos: ${e.message}")
            emptyList()
        }
    }

    /**
     * Obtiene un periodo específico
     */
    suspend fun getPeriod(userId: String, period: String): MonthlyPeriod? {
        return try {
            val snapshot = firestore.collection("monthly_periods")
                .whereEqualTo("userId", userId)
                .whereEqualTo("period", period)
                .get()
                .await()
            
            snapshot.toObjects(MonthlyPeriod::class.java).firstOrNull()
        } catch (e: Exception) {
            println("❌ ERROR: al obtener periodo: ${e.message}")
            null
        }
    }

    /**
     * Obtiene las transacciones de un periodo específico
     */
    suspend fun getTransactionsByPeriod(userId: String, period: String): List<Transaction> {
        return try {
            println("📊 DEBUG: Buscando transacciones del periodo $period para usuario $userId")
            
            val snapshot = firestore.collection("transactions")
                .whereEqualTo("userId", userId)
                .whereEqualTo("period", period)
                .get()
                .await()
            
            println("📊 DEBUG: Transacciones encontradas en periodo: ${snapshot.size()}")
            
            snapshot.toObjects(Transaction::class.java)
                .sortedBy { it.timestamp }
        } catch (e: Exception) {
            println("❌ ERROR: al obtener transacciones del periodo: ${e.message}")
            emptyList()
        }
    }

    /**
     * Realiza el cierre mensual
     */
    suspend fun closeMonth(userId: String, userName: String, currentPeriod: String): Result<MonthlyPeriod> {
        return try {
            println("🔒 DEBUG: Iniciando cierre del mes $currentPeriod para $userName")
            
            // Verificar si ya está cerrado
            val existingPeriod = getPeriod(userId, currentPeriod)
            if (existingPeriod?.isClosed == true) {
                return Result.failure(Exception("Este periodo ya fue cerrado el ${Date(existingPeriod.closedAt)}"))
            }
            
            // Obtener todas las transacciones del periodo
            val transactions = getTransactionsByPeriod(userId, currentPeriod)
            
            // Calcular totales
            val balanceForward = transactions.firstOrNull { it.type == TransactionType.BALANCE_FORWARD }?.amount ?: 0.0
            val deposits = transactions.filter { it.type == TransactionType.DEPOSIT }.sumOf { it.amount }
            val expenses = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
            val closingBalance = balanceForward + deposits - expenses
            
            // Crear registro de cierre
            val periodId = "$userId-$currentPeriod"
            val period = MonthlyPeriod(
                id = periodId,
                userId = userId,
                period = currentPeriod,
                openingBalance = balanceForward,
                closingBalance = closingBalance,
                totalDeposits = deposits,
                totalExpenses = expenses,
                transactionCount = transactions.size,
                isClosed = true,
                closedAt = System.currentTimeMillis()
            )
            
            // Guardar el cierre
            firestore.collection("monthly_periods")
                .document(periodId)
                .set(period)
                .await()
            
            println("✅ DEBUG: Periodo cerrado con balance: $$closingBalance")
            
            // Crear transacción de balance forward para el siguiente mes
            val nextPeriod = getNextPeriod(currentPeriod)
            val balanceForwardTransaction = Transaction(
                id = UUID.randomUUID().toString(),
                type = TransactionType.BALANCE_FORWARD,
                userId = userId,
                userName = userName,
                amount = closingBalance,
                timestamp = System.currentTimeMillis(),
                description = "Balance arrastrado de $currentPeriod",
                period = nextPeriod,
                invoiceNumber = "CIERRE-$currentPeriod"
            )
            
            // Guardar la transacción de balance forward
            firestore.collection("transactions")
                .document(balanceForwardTransaction.id)
                .set(balanceForwardTransaction)
                .await()
            
            println("✅ DEBUG: Balance forward creado para $nextPeriod: $$closingBalance")
            
            Result.success(period)
        } catch (e: Exception) {
            println("❌ ERROR: al cerrar mes: ${e.message}")
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Verifica si el periodo actual está cerrado
     */
    suspend fun isCurrentPeriodClosed(userId: String): Boolean {
        val currentPeriod = getCurrentPeriod()
        val period = getPeriod(userId, currentPeriod)
        return period?.isClosed == true
    }
}




