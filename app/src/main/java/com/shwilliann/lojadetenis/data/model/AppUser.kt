package com.shwilliann.lojadetenis.data.model

data class AppUser(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "cliente",
    val createdAt: Long = System.currentTimeMillis()
)
