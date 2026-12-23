package com.example.fitcheck.data.repository

import com.example.fitcheck.model.CurrentOfficer
import com.example.fitcheck.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class AuthRepository {
    private val _currentOfficer = MutableStateFlow<CurrentOfficer?>(null)
    val currentOfficer: StateFlow<CurrentOfficer?> = _currentOfficer.asStateFlow()

    fun signIn(
        email: String,
        password: String,
    ): Result<CurrentOfficer> {
        val normalizedEmail = email.trim().lowercase(Locale.ROOT)
        if (normalizedEmail.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Email and password are required."))
        }

        val officer = when {
            normalizedEmail == TEST_ADMIN.email || normalizedEmail.contains("admin") ->
                TEST_ADMIN.copy(email = normalizedEmail)

            normalizedEmail == TEST_OFFICER.email ->
                TEST_OFFICER

            else ->
                TEST_OFFICER.copy(email = normalizedEmail)
        }

        _currentOfficer.value = officer
        return Result.success(officer)
    }

    fun signInAsTestRole(role: UserRole): CurrentOfficer {
        val officer = when (role) {
            UserRole.OSA_ADMIN -> TEST_ADMIN
            UserRole.OSA_OFFICER -> TEST_OFFICER
        }
        _currentOfficer.value = officer
        return officer
    }

    fun signOut() {
        _currentOfficer.value = null
    }

    companion object {
        val TEST_OFFICER = CurrentOfficer(
            id = "local-osa-officer",
            fullName = "OSA Officer",
            email = "officer@sti.edu",
            role = UserRole.OSA_OFFICER,
        )

        val TEST_ADMIN = CurrentOfficer(
            id = "local-osa-admin",
            fullName = "OSA Admin",
            email = "admin@sti.edu",
            role = UserRole.OSA_ADMIN,
        )
    }
}
