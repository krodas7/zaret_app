package com.example.telecomtechnologies.util

object PrefillBus {
    var userId: String? = null
    var userName: String? = null
    var amount: Double? = null
    var description: String? = null

    fun set(userId: String?, userName: String?, amount: Double?, description: String?) {
        this.userId = userId
        this.userName = userName
        this.amount = amount
        this.description = description
    }

    fun consume(): Quadruple<String?, String?, Double?, String?> {
        val out = Quadruple(userId, userName, amount, description)
        clear()
        return out
    }

    fun clear() {
        userId = null
        userName = null
        amount = null
        description = null
    }
}

data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)


