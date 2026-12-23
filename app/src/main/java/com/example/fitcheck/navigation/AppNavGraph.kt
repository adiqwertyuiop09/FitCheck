package com.example.fitcheck.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.fitcheck.AppContainer
import com.example.fitcheck.ui.screens.dashboard.DashboardScreen
import com.example.fitcheck.ui.screens.dashboard.DashboardViewModel
import com.example.fitcheck.ui.screens.history.StudentHistoryScreen
import com.example.fitcheck.ui.screens.history.StudentHistoryViewModel
import com.example.fitcheck.ui.screens.log.LogViolationScreen
import com.example.fitcheck.ui.screens.log.LogViolationViewModel
import com.example.fitcheck.ui.screens.login.LoginScreen
import com.example.fitcheck.ui.screens.login.LoginViewModel
import com.example.fitcheck.ui.screens.schedule.WashDaySettingsScreen
import com.example.fitcheck.ui.screens.schedule.WashDaySettingsViewModel

@Composable
fun AppNavGraph(
    appContainer: AppContainer,
    modifier: Modifier = Modifier,
) {
    val startDestination: NavKey = if (appContainer.authRepository.currentOfficer.value != null) {
        Dashboard
    } else {
        Login
    }
    val backStack = rememberNavBackStack(startDestination)

    NavDisplay(
        backStack = backStack,
        modifier = modifier.fillMaxSize(),
        onBack = { backStack.popSafely() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<Login> {
                val loginViewModel: LoginViewModel = viewModel(
                    factory = LoginViewModel.factory(
                        authRepository = appContainer.authRepository,
                    ),
                )
                LoginScreen(
                    viewModel = loginViewModel,
                    onLoginSuccess = { backStack.replaceAll(Dashboard) },
                )
            }

            entry<Dashboard> {
                val dashboardViewModel: DashboardViewModel = viewModel(
                    factory = DashboardViewModel.factory(
                        authRepository = appContainer.authRepository,
                        scheduleRepository = appContainer.scheduleRepository,
                        violationRepository = appContainer.violationRepository,
                    ),
                )
                DashboardScreen(
                    viewModel = dashboardViewModel,
                    onLogViolationClick = { backStack.navigateSingleTop(LogViolation) },
                    onStudentClick = { studentNo ->
                        backStack.navigateSingleTop(StudentHistory(studentNo = studentNo))
                    },
                    onWashDaySettingsClick = { backStack.navigateSingleTop(WashDaySettings) },
                    onSignedOut = { backStack.replaceAll(Login) },
                )
            }

            entry<LogViolation> {
                val logViolationViewModel: LogViolationViewModel = viewModel(
                    factory = LogViolationViewModel.factory(
                        authRepository = appContainer.authRepository,
                        scheduleRepository = appContainer.scheduleRepository,
                        violationRepository = appContainer.violationRepository,
                    ),
                )
                LogViolationScreen(
                    viewModel = logViolationViewModel,
                    onNavigateBack = { backStack.popSafely() },
                    onViolationSaved = { backStack.popSafely() },
                )
            }

            entry<StudentHistory> { key ->
                val historyViewModel: StudentHistoryViewModel = viewModel(
                    factory = StudentHistoryViewModel.factory(
                        studentNo = key.studentNo,
                        authRepository = appContainer.authRepository,
                        scheduleRepository = appContainer.scheduleRepository,
                        violationRepository = appContainer.violationRepository,
                    ),
                )
                StudentHistoryScreen(
                    viewModel = historyViewModel,
                    onNavigateBack = { backStack.popSafely() },
                )
            }

            entry<WashDaySettings> {
                val settingsViewModel: WashDaySettingsViewModel = viewModel(
                    factory = WashDaySettingsViewModel.factory(
                        authRepository = appContainer.authRepository,
                        scheduleRepository = appContainer.scheduleRepository,
                    ),
                )
                WashDaySettingsScreen(
                    viewModel = settingsViewModel,
                    onNavigateBack = { backStack.popSafely() },
                )
            }
        },
    )
}

private fun NavBackStack<NavKey>.navigateSingleTop(destination: NavKey) {
    if (lastOrNull() != destination) {
        add(destination)
    }
}

private fun NavBackStack<NavKey>.popSafely() {
    if (size > 1) {
        removeLastOrNull()
    }
}

private fun NavBackStack<NavKey>.replaceAll(destination: NavKey) {
    add(destination)
    while (size > 1) {
        removeAt(0)
    }
}
