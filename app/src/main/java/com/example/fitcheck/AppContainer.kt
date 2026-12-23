package com.example.fitcheck

import android.content.Context
import com.example.fitcheck.data.local.AppDatabase
import com.example.fitcheck.data.local.SeedData
import com.example.fitcheck.data.repository.AuthRepository
import com.example.fitcheck.data.repository.ScheduleRepository
import com.example.fitcheck.data.repository.ViolationRepository

interface AppContainer {
    val database: AppDatabase
    val scheduleRepository: ScheduleRepository
    val violationRepository: ViolationRepository
    val authRepository: AuthRepository

    suspend fun seedDebugDataIfNeeded()
}

class DefaultAppContainer(
    context: Context,
) : AppContainer {
    private val appContext = context.applicationContext

    override val database: AppDatabase by lazy {
        AppDatabase.build(appContext)
    }

    override val scheduleRepository: ScheduleRepository by lazy {
        ScheduleRepository(database.scheduleDao())
    }

    override val violationRepository: ViolationRepository by lazy {
        ViolationRepository(
            violationDao = database.violationDao(),
            studentDao = database.studentDao(),
        )
    }

    override val authRepository: AuthRepository by lazy {
        AuthRepository()
    }

    override suspend fun seedDebugDataIfNeeded() {
        SeedData.seedIfDebugAndEmpty(
            context = appContext,
            database = database,
        )
    }
}
