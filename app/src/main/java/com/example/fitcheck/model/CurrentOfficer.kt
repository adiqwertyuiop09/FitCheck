package com.example.fitcheck.model

data class CurrentOfficer(
    val id: String,
    val fullName: String,
    val email: String,
    val role: UserRole,
) {
    val isAdmin: Boolean
        get() = role == UserRole.OSA_ADMIN
}
