package com.nattwoo.alertavecinal.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import com.nattwoo.alertavecinal.domain.model.AppTheme

@Composable
fun AlertaVecinalTheme(
    appTheme: AppTheme = AppTheme.SYSTEM,
    content: @Composable () -> Unit,
) {
    val dark = when (appTheme) {
        AppTheme.SYSTEM -> isSystemInDarkTheme()
        AppTheme.LIGHT -> false
        AppTheme.DARK -> true
    }
    val retro = if (dark) DarkRetroColors else LightRetroColors
    val scheme = if (dark) {
        darkColorScheme(
            primary = retro.peach, onPrimary = retro.background,
            secondary = retro.lilac, onSecondary = retro.ink,
            background = retro.background, onBackground = retro.ink,
            surface = retro.surface, onSurface = retro.ink,
            error = retro.danger,
        )
    } else {
        lightColorScheme(
            primary = retro.peach, onPrimary = retro.ink,
            secondary = retro.lilac, onSecondary = retro.ink,
            background = retro.background, onBackground = retro.ink,
            surface = retro.surface, onSurface = retro.ink,
            error = retro.danger,
        )
    }
    CompositionLocalProvider(LocalRetroColors provides retro) {
        MaterialTheme(colorScheme = scheme, typography = RetroTypography, content = content)
    }
}

/** Acceso corto a la paleta: Retro.colors.peach */
object Retro {
    val colors: RetroColors
        @Composable @ReadOnlyComposable
        get() = LocalRetroColors.current
}
