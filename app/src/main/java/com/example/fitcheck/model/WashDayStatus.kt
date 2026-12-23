package com.example.fitcheck.model

data class WashDayStatus(
    val isWashDay: Boolean,
    val label: String,
    val isOverride: Boolean = false,
)
