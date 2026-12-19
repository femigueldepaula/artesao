package com.artesao.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = PlumPrimary,
    onPrimary = OnPlumPrimary,
    primaryContainer = PlumContainer,
    onPrimaryContainer = OnPlumContainer,
    secondary = RoseSecondary,
    onSecondary = OnRoseSecondary,
    secondaryContainer = RoseContainer,
    onSecondaryContainer = OnRoseContainer,
    tertiary = MintTertiary,
    onTertiary = OnMintTertiary,
    tertiaryContainer = MintContainer,
    onTertiaryContainer = OnMintContainer,
    background = PorcelainBackground,
    onBackground = OnPorcelainBackground,
    surface = PorcelainSurface,
    onSurface = OnPorcelainSurface,
    surfaceVariant = PorcelainSurfaceVariant,
    onSurfaceVariant = OnPorcelainSurfaceVariant,
    outline = PorcelainOutline,
    outlineVariant = PorcelainOutlineVariant,
    surfaceContainerLowest = PorcelainSurfaceContainerLowest,
    surfaceContainerLow = PorcelainSurfaceContainerLow,
    surfaceContainer = PorcelainSurfaceContainer,
    surfaceContainerHigh = PorcelainSurfaceContainerHigh,
    surfaceContainerHighest = PorcelainSurfaceContainerHighest,
    error = BoutiqueError,
    onError = OnBoutiqueError,
    errorContainer = BoutiqueErrorContainer,
    onErrorContainer = OnBoutiqueErrorContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = PlumPrimaryDark,
    onPrimary = OnPlumPrimaryDark,
    primaryContainer = PlumContainerDark,
    onPrimaryContainer = OnPlumContainerDark,
    secondary = RoseSecondaryDark,
    onSecondary = OnRoseSecondaryDark,
    secondaryContainer = RoseContainerDark,
    onSecondaryContainer = OnRoseContainerDark,
    tertiary = MintTertiaryDark,
    onTertiary = OnMintTertiaryDark,
    tertiaryContainer = MintContainerDark,
    onTertiaryContainer = OnMintContainerDark,
    background = DarkPlumBackground,
    onBackground = OnDarkPlumBackground,
    surface = DarkPlumSurface,
    onSurface = OnDarkPlumSurface,
    surfaceVariant = DarkPlumSurfaceVariant,
    onSurfaceVariant = OnDarkPlumSurfaceVariant,
    outline = DarkPlumOutline,
    outlineVariant = DarkPlumOutlineVariant,
    surfaceContainerLowest = DarkPlumSurfaceContainerLowest,
    surfaceContainerLow = DarkPlumSurfaceContainerLow,
    surfaceContainer = DarkPlumSurfaceContainer,
    surfaceContainerHigh = DarkPlumSurfaceContainerHigh,
    surfaceContainerHighest = DarkPlumSurfaceContainerHighest,
    error = BoutiqueErrorDark,
    onError = OnBoutiqueErrorDark,
    errorContainer = BoutiqueErrorContainerDark,
    onErrorContainer = OnBoutiqueErrorContainerDark
)

@Composable
fun ArtesaoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ArtesaoTypography,
        content = content
    )
}
