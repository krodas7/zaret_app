package com.example.telecomtechnologies.data.model

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val role: UserRole = UserRole.TEAM_LEADER,
    val balance: Double = 0.0,
    val fcmToken: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

enum class UserRole {
    COORDINATOR,
    TEAM_LEADER
}


