package com.example.telecomtechnologies.data.repository

import android.net.Uri
import com.example.telecomtechnologies.data.model.Request
import com.example.telecomtechnologies.data.model.RequestStatus
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.UUID

class RequestRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    suspend fun createRequest(
        userId: String,
        userName: String,
        title: String,
        description: String,
        amount: Double,
        vehicleId: String,
        vehicleLabel: String,
        photoUris: List<Uri>, // up to 4
        quotationUri: Uri?
    ): Result<Request> {
        return try {
            val id = UUID.randomUUID().toString()
            val photoUrls = mutableListOf<String>()
            val base = "requests/$userId/$id"

            // Upload photos
            photoUris.take(4).forEachIndexed { index, uri ->
                val ref = storage.reference.child("$base/photos/photo_${index + 1}.jpg")
                ref.putFile(uri).await()
                photoUrls.add(ref.downloadUrl.await().toString())
            }

            // Upload quotation (optional)
            val quotationUrl = if (quotationUri != null) {
                val qRef = storage.reference.child("$base/quotation/quotation")
                qRef.putFile(quotationUri).await()
                qRef.downloadUrl.await().toString()
            } else ""

            val request = Request(
                id = id,
                userId = userId,
                userName = userName,
                title = title,
                description = description,
                amount = amount,
                status = RequestStatus.PENDING,
                photoUrls = photoUrls,
                quotationUrl = quotationUrl,
                vehicleId = vehicleId,
                vehicleLabel = vehicleLabel
            )

            firestore.collection("requests").document(id).set(request).await()
            Result.success(request)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPendingRequests(): List<Request> {
        return try {
            val snap = firestore.collection("requests")
                .whereEqualTo("status", RequestStatus.PENDING.name)
                .get().await()
            snap.toObjects(Request::class.java).sortedByDescending { it.createdAt }
        } catch (e: Exception) { emptyList() }
    }

    suspend fun getAllRequests(): List<Request> {
        return try {
            val snap = firestore.collection("requests").get().await()
            snap.toObjects(Request::class.java).sortedByDescending { it.createdAt }
        } catch (e: Exception) { emptyList() }
    }

    suspend fun getRequestsByUser(userId: String): List<Request> {
        return try {
            val snap = firestore.collection("requests")
                .whereEqualTo("userId", userId)
                .get().await()
            snap.toObjects(Request::class.java).sortedByDescending { it.createdAt }
        } catch (e: Exception) { emptyList() }
    }

    suspend fun approveRequest(id: String) {
        firestore.collection("requests").document(id)
            .update(mapOf("status" to RequestStatus.APPROVED.name, "approvedAt" to System.currentTimeMillis()))
            .await()
    }

    suspend fun rejectRequest(id: String) {
        firestore.collection("requests").document(id)
            .update(mapOf("status" to RequestStatus.REJECTED.name, "rejectedAt" to System.currentTimeMillis()))
            .await()
    }
}


