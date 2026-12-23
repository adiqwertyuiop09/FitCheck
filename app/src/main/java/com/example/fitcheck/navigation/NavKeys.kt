package com.example.fitcheck.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object Login : NavKey

@Serializable
data object Dashboard : NavKey

@Serializable
data object LogViolation : NavKey

@Serializable
data class StudentHistory(val studentNo: String) : NavKey

@Serializable
data object WashDaySettings : NavKey
