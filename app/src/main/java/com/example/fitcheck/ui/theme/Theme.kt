package com.example.fitcheck.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

@Immutable
data class FitCheckColors(
    val washDay: Color,
    val washDayContainer: Color,
    val onWashDayContainer: Color,
    val regularDay: Color,
    val regularDayContainer: Color,
    val onRegularDayContainer: Color,
    val exempted: Color,
    val exemptedContainer: Color,
    val onExemptedContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val offenseCritical: Color,
    val offenseCriticalContainer: Color,
    val onOffenseCriticalContainer: Color,
)

private val LightFitCheckColors = FitCheckColors(
    washDay = WashDayGreen,
    washDayContainer = WashDayGreenContainer,
    onWashDayContainer = WashDayOnGreenContainer,
    regularDay = RegularDayAccent,
    regularDayContainer = RegularDayContainer,
    onRegularDayContainer = RegularDayOnContainer,
    exempted = ExemptedTeal,
    exemptedContainer = ExemptedTealContainer,
    onExemptedContainer = ExemptedOnTealContainer,
    warning = WarningAmber,
    warningContainer = WarningAmberContainer,
    onWarningContainer = WarningOnAmberContainer,
    offenseCritical = OffenseRed,
    offenseCriticalContainer = OffenseRedContainer,
    onOffenseCriticalContainer = OffenseOnRedContainer,
)

private val DarkFitCheckColors = FitCheckColors(
    washDay = WashDayGreenDark,
    washDayContainer = WashDayGreenContainerDark,
    onWashDayContainer = WashDayOnGreenContainerDark,
    regularDay = RegularDayAccentDark,
    regularDayContainer = RegularDayContainerDark,
    onRegularDayContainer = RegularDayOnContainerDark,
    exempted = ExemptedTealDark,
    exemptedContainer = ExemptedTealContainerDark,
    onExemptedContainer = ExemptedOnTealContainerDark,
    warning = WarningAmberDark,
    warningContainer = WarningAmberContainerDark,
    onWarningContainer = WarningOnAmberContainerDark,
    offenseCritical = OffenseRedDark,
    offenseCriticalContainer = OffenseRedContainerDark,
    onOffenseCriticalContainer = OffenseOnRedContainerDark,
)

val LocalFitCheckColors = staticCompositionLocalOf { LightFitCheckColors }

object FitCheckTheme {
    val colors: FitCheckColors
        @Composable
        @ReadOnlyComposable
        get() = LocalFitCheckColors.current
}

private val LightColorScheme = lightColorScheme(
    primary = StiBlue,
    onPrimary = Color.White,
    primaryContainer = StiBlueContainer,
    onPrimaryContainer = StiOnBlueContainer,
    secondary = StiGold,
    onSecondary = Color.White,
    secondaryContainer = StiGoldContainer,
    onSecondaryContainer = StiOnGoldContainer,
    tertiary = StiSlate,
    onTertiary = Color.White,
    tertiaryContainer = StiSlateContainer,
    onTertiaryContainer = StiOnSlateContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    error = OffenseRed,
    onError = Color.White,
    errorContainer = OffenseRedContainer,
    onErrorContainer = OffenseOnRedContainer,
)

private val DarkColorScheme = darkColorScheme(
    primary = StiBlueDark,
    onPrimary = StiOnBlueContainer,
    primaryContainer = StiBlueContainerDark,
    onPrimaryContainer = StiOnBlueContainerDark,
    secondary = StiGoldDark,
    onSecondary = StiOnGoldContainer,
    secondaryContainer = StiGoldContainerDark,
    onSecondaryContainer = StiOnGoldContainerDark,
    tertiary = StiSlateDark,
    onTertiary = StiOnSlateContainer,
    tertiaryContainer = StiSlateContainerDark,
    onTertiaryContainer = StiOnSlateContainerDark,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    error = OffenseRedDark,
    onError = OffenseOnRedContainer,
    errorContainer = OffenseRedContainerDark,
    onErrorContainer = OffenseOnRedContainerDark,
)

@Composable
fun FitCheckTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val fitCheckColors = if (darkTheme) DarkFitCheckColors else LightFitCheckColors

    CompositionLocalProvider(LocalFitCheckColors provides fitCheckColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}
