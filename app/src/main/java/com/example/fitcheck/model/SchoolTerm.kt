package com.example.fitcheck.model

import java.time.LocalDate

object SchoolTerm {
    fun current(date: LocalDate = LocalDate.now()): String {
        val year = date.year
        return when (date.monthValue) {
            in 8..12 -> "$year-${year + 1} 1st Term"
            in 1..5 -> "${year - 1}-$year 2nd Term"
            else -> "${year - 1}-$year Summer"
        }
    }
}
