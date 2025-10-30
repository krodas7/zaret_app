package com.example.telecomtechnologies.data.repository

import com.example.telecomtechnologies.data.model.User
import com.example.telecomtechnologies.data.model.UserRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    suspend fun signUp(
        email: String,
        password: String,
        name: String,
        role: UserRole
    ): Result<User> {
        return try {
            println("📝 DEBUG: Intentando registrar usuario: $email")
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user ?: return Result.failure(Exception("Error al crear usuario"))

            val user = User(
                id = firebaseUser.uid,
                name = name,
                email = email,
                role = role,
                balance = 0.0
            )

            println("💾 DEBUG: Guardando usuario en Firestore...")
            firestore.collection("users")
                .document(firebaseUser.uid)
                .set(user)
                .await()

            println("✅ DEBUG: Usuario registrado exitosamente")
            Result.success(user)
        } catch (e: Exception) {
            println("❌ DEBUG: Error en registro: ${e.message}")
            val errorMessage = when {
                e.message?.contains("already in use") == true -> "Este email ya está registrado"
                e.message?.contains("Password should be at least") == true -> "La contraseña debe tener al menos 6 caracteres"
                e.message?.contains("badly formatted") == true -> "Email inválido"
                e.message?.contains("network") == true -> "Sin conexión a internet"
                else -> e.message ?: "Error desconocido"
            }
            Result.failure(Exception(errorMessage))
        }
    }

    suspend fun signIn(email: String, password: String): Result<User> {
        return try {
            println("🔐 DEBUG: Intentando login con email: $email")
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user ?: return Result.failure(Exception("Error al iniciar sesión"))
            
            println("✅ DEBUG: Login exitoso, obteniendo datos del usuario...")
            val userDoc = firestore.collection("users")
                .document(firebaseUser.uid)
                .get()
                .await()

            val user = userDoc.toObject(User::class.java)
                ?: return Result.failure(Exception("Datos de usuario no encontrados"))

            println("✅ DEBUG: Usuario cargado: ${user.name}")
            Result.success(user)
        } catch (e: Exception) {
            println("❌ DEBUG: Error en login: ${e.message}")
            val errorMessage = when {
                e.message?.contains("password is invalid") == true -> "Contraseña incorrecta"
                e.message?.contains("no user record") == true -> "Usuario no encontrado. ¿Ya te registraste?"
                e.message?.contains("badly formatted") == true -> "Email inválido"
                e.message?.contains("network") == true -> "Sin conexión a internet"
                else -> e.message ?: "Error desconocido"
            }
            Result.failure(Exception(errorMessage))
        }
    }

    fun signOut() {
        auth.signOut()
    }

    suspend fun getCurrentUser(): User? {
        return try {
            val firebaseUser = currentUser ?: return null
            val userDoc = firestore.collection("users")
                .document(firebaseUser.uid)
                .get()
                .await()
            userDoc.toObject(User::class.java)
        } catch (e: Exception) {
            null
        }
    }
}

