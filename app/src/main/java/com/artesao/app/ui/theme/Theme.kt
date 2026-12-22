package com.artesao.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.artesao.app.domain.model.StatusPedido

enum class ResumoCardStyle {
    BANNER_SOLIDO_PRIMARIO,
    GRADIENTE_SUAVE,
    CARDS_BIPARTIDOS
}

enum class WhatsAppButtonStyle {
    OUTLINED_PILL,
    TONAL_PILL
}

@Immutable
data class StatusVisualColors(
    val container: Color,
    val content: Color,
    val accentBar: Color
)

@Immutable
data class ArtesaoExtendedStyle(
    val layoutTheme: AppLayoutTheme,
    val isDark: Boolean,
    val resumoStyle: ResumoCardStyle,
    val resumoGradientStart: Color,
    val resumoGradientEnd: Color,
    val resumoOnBackgroundLabel: Color,
    val resumoOnBackgroundPrimary: Color,
    val resumoOnBackgroundValue: Color,
    val destaqueSuaveGradientStart: Color,
    val destaqueSuaveGradientEnd: Color,
    val cardCornerRadius: Dp,
    val mostrarFaixaLateralStatus: Boolean,
    val whatsappButtonStyle: WhatsAppButtonStyle,
    val prazoFuturoDestacado: Boolean,
    val pilulaQuantidadeAcompanhaPendente: Boolean,
    private val statusPalette: Map<StatusPedido, StatusVisualColors>
) {
    fun coresStatus(status: StatusPedido): StatusVisualColors =
        statusPalette.getValue(status)
}

// ============================================================================
// ColorSchemes (Light & Dark para cada um dos 3 temas)
// ============================================================================

private val AmeixaLightColorScheme = lightColorScheme(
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

private val AmeixaDarkColorScheme = darkColorScheme(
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

private val BotanicoLightColorScheme = lightColorScheme(
    primary = BotanicoPrimary,
    onPrimary = OnBotanicoPrimary,
    primaryContainer = BotanicoPrimaryContainer,
    onPrimaryContainer = OnBotanicoPrimaryContainer,
    secondary = BotanicoSecondary,
    onSecondary = OnBotanicoSecondary,
    secondaryContainer = BotanicoSecondaryContainer,
    onSecondaryContainer = OnBotanicoSecondaryContainer,
    tertiary = BotanicoTertiary,
    onTertiary = OnBotanicoTertiary,
    tertiaryContainer = BotanicoTertiaryContainer,
    onTertiaryContainer = OnBotanicoTertiaryContainer,
    background = BotanicoBackground,
    onBackground = OnBotanicoBackground,
    surface = BotanicoSurface,
    onSurface = OnBotanicoSurface,
    surfaceVariant = BotanicoSurfaceVariant,
    onSurfaceVariant = OnBotanicoSurfaceVariant,
    outline = BotanicoOutline,
    outlineVariant = BotanicoOutlineVariant,
    surfaceContainerLowest = BotanicoSurfaceContainerLowest,
    surfaceContainerLow = BotanicoSurfaceContainerLow,
    surfaceContainer = BotanicoSurfaceContainer,
    surfaceContainerHigh = BotanicoSurfaceContainerHigh,
    surfaceContainerHighest = BotanicoSurfaceContainerHighest,
    error = BoutiqueError,
    onError = OnBoutiqueError,
    errorContainer = BoutiqueErrorContainer,
    onErrorContainer = OnBoutiqueErrorContainer
)

private val BotanicoDarkColorScheme = darkColorScheme(
    primary = BotanicoPrimaryDark,
    onPrimary = OnBotanicoPrimaryDark,
    primaryContainer = BotanicoPrimaryContainerDark,
    onPrimaryContainer = OnBotanicoPrimaryContainerDark,
    secondary = BotanicoSecondaryDark,
    onSecondary = OnBotanicoSecondaryDark,
    secondaryContainer = BotanicoSecondaryContainerDark,
    onSecondaryContainer = OnBotanicoSecondaryContainerDark,
    tertiary = BotanicoTertiaryDark,
    onTertiary = OnBotanicoTertiaryDark,
    tertiaryContainer = BotanicoTertiaryContainerDark,
    onTertiaryContainer = OnBotanicoTertiaryContainerDark,
    background = BotanicoBackgroundDark,
    onBackground = OnBotanicoBackgroundDark,
    surface = BotanicoSurfaceDark,
    onSurface = OnBotanicoSurfaceDark,
    surfaceVariant = BotanicoSurfaceVariantDark,
    onSurfaceVariant = OnBotanicoSurfaceVariantDark,
    outline = BotanicoOutlineDark,
    outlineVariant = BotanicoOutlineVariantDark,
    surfaceContainerLowest = BotanicoSurfaceContainerLowestDark,
    surfaceContainerLow = BotanicoSurfaceContainerLowDark,
    surfaceContainer = BotanicoSurfaceContainerDark,
    surfaceContainerHigh = BotanicoSurfaceContainerHighDark,
    surfaceContainerHighest = BotanicoSurfaceContainerHighestDark,
    error = BoutiqueErrorDark,
    onError = OnBoutiqueErrorDark,
    errorContainer = BoutiqueErrorContainerDark,
    onErrorContainer = OnBoutiqueErrorContainerDark
)

private val IndigoLightColorScheme = lightColorScheme(
    primary = IndigoPrimary,
    onPrimary = OnIndigoPrimary,
    primaryContainer = IndigoPrimaryContainer,
    onPrimaryContainer = OnIndigoPrimaryContainer,
    secondary = IndigoSecondary,
    onSecondary = OnIndigoSecondary,
    secondaryContainer = IndigoSecondaryContainer,
    onSecondaryContainer = OnIndigoSecondaryContainer,
    tertiary = IndigoTertiary,
    onTertiary = OnIndigoTertiary,
    tertiaryContainer = IndigoTertiaryContainer,
    onTertiaryContainer = OnIndigoTertiaryContainer,
    background = IndigoBackground,
    onBackground = OnIndigoBackground,
    surface = IndigoSurface,
    onSurface = OnIndigoSurface,
    surfaceVariant = IndigoSurfaceVariant,
    onSurfaceVariant = OnIndigoSurfaceVariant,
    outline = IndigoOutline,
    outlineVariant = IndigoOutlineVariant,
    surfaceContainerLowest = IndigoSurfaceContainerLowest,
    surfaceContainerLow = IndigoSurfaceContainerLow,
    surfaceContainer = IndigoSurfaceContainer,
    surfaceContainerHigh = IndigoSurfaceContainerHigh,
    surfaceContainerHighest = IndigoSurfaceContainerHighest,
    error = BoutiqueError,
    onError = OnBoutiqueError,
    errorContainer = BoutiqueErrorContainer,
    onErrorContainer = OnBoutiqueErrorContainer
)

private val IndigoDarkColorScheme = darkColorScheme(
    primary = IndigoPrimaryDark,
    onPrimary = OnIndigoPrimaryDark,
    primaryContainer = IndigoPrimaryContainerDark,
    onPrimaryContainer = OnIndigoPrimaryContainerDark,
    secondary = IndigoSecondaryDark,
    onSecondary = OnIndigoSecondaryDark,
    secondaryContainer = IndigoSecondaryContainerDark,
    onSecondaryContainer = OnIndigoSecondaryContainerDark,
    tertiary = IndigoTertiaryDark,
    onTertiary = OnIndigoTertiaryDark,
    tertiaryContainer = IndigoTertiaryContainerDark,
    onTertiaryContainer = OnIndigoTertiaryContainerDark,
    background = IndigoBackgroundDark,
    onBackground = OnIndigoBackgroundDark,
    surface = IndigoSurfaceDark,
    onSurface = OnIndigoSurfaceDark,
    surfaceVariant = IndigoSurfaceVariantDark,
    onSurfaceVariant = OnIndigoSurfaceVariantDark,
    outline = IndigoOutlineDark,
    outlineVariant = IndigoOutlineVariantDark,
    surfaceContainerLowest = IndigoSurfaceContainerLowestDark,
    surfaceContainerLow = IndigoSurfaceContainerLowDark,
    surfaceContainer = IndigoSurfaceContainerDark,
    surfaceContainerHigh = IndigoSurfaceContainerHighDark,
    surfaceContainerHighest = IndigoSurfaceContainerHighestDark,
    error = BoutiqueErrorDark,
    onError = OnBoutiqueErrorDark,
    errorContainer = BoutiqueErrorContainerDark,
    onErrorContainer = OnBoutiqueErrorContainerDark
)

// ============================================================================
// Extended Style Builders
// ============================================================================

private fun colorSchemePara(layoutTheme: AppLayoutTheme, darkTheme: Boolean): ColorScheme =
    when (layoutTheme) {
        AppLayoutTheme.BOTANICO_ESMERALDA ->
            if (darkTheme) BotanicoDarkColorScheme else BotanicoLightColorScheme
        AppLayoutTheme.AMEIXA_ROSE ->
            if (darkTheme) AmeixaDarkColorScheme else AmeixaLightColorScheme
        AppLayoutTheme.INDIGO_MINIMALISTA ->
            if (darkTheme) IndigoDarkColorScheme else IndigoLightColorScheme
    }

private fun extendedStylePara(
    layoutTheme: AppLayoutTheme,
    darkTheme: Boolean,
    colorScheme: ColorScheme
): ArtesaoExtendedStyle = when (layoutTheme) {
    AppLayoutTheme.BOTANICO_ESMERALDA -> ArtesaoExtendedStyle(
        layoutTheme = layoutTheme,
        isDark = darkTheme,
        resumoStyle = ResumoCardStyle.BANNER_SOLIDO_PRIMARIO,
        resumoGradientStart = if (darkTheme) BotanicoResumoStartDark else BotanicoResumoStartLight,
        resumoGradientEnd = if (darkTheme) BotanicoResumoEndDark else BotanicoResumoEndLight,
        resumoOnBackgroundLabel = if (darkTheme) BotanicoResumoLabelDark else BotanicoResumoLabelLight,
        resumoOnBackgroundPrimary = Color.White,
        resumoOnBackgroundValue = Color.White,
        destaqueSuaveGradientStart = if (darkTheme) BotanicoDestaqueSuaveStartDark else BotanicoDestaqueSuaveStartLight,
        destaqueSuaveGradientEnd = if (darkTheme) BotanicoDestaqueSuaveEndDark else BotanicoDestaqueSuaveEndLight,
        cardCornerRadius = 18.dp,
        mostrarFaixaLateralStatus = true,
        whatsappButtonStyle = WhatsAppButtonStyle.OUTLINED_PILL,
        prazoFuturoDestacado = false,
        pilulaQuantidadeAcompanhaPendente = true,
        statusPalette = mapOf(
            StatusPedido.PENDENTE to StatusVisualColors(
                container = if (darkTheme) StatusPendenteBotanicoContainerDark else StatusPendenteBotanicoContainerLight,
                content = if (darkTheme) StatusPendenteBotanicoTextDark else StatusPendenteBotanicoTextLight,
                accentBar = if (darkTheme) StatusPendenteBotanicoBarDark else StatusPendenteBotanicoBarLight
            ),
            StatusPedido.EM_PREPARACAO to StatusVisualColors(
                container = if (darkTheme) StatusProducaoContainerDark else StatusProducaoContainerLight,
                content = if (darkTheme) StatusProducaoTextDark else StatusProducaoTextLight,
                accentBar = if (darkTheme) StatusProducaoBarDark else StatusProducaoBarLight
            ),
            StatusPedido.PRONTO to StatusVisualColors(
                container = if (darkTheme) StatusProntoBotanicoContainerDark else StatusProntoBotanicoContainerLight,
                content = if (darkTheme) StatusProntoBotanicoTextDark else StatusProntoBotanicoTextLight,
                accentBar = if (darkTheme) StatusProntoBotanicoBarDark else StatusProntoBotanicoTextLight
            ),
            StatusPedido.ENTREGUE to StatusVisualColors(
                container = if (darkTheme) StatusEntregueBotanicoContainerDark else StatusEntregueBotanicoContainerLight,
                content = if (darkTheme) StatusEntregueBotanicoTextDark else StatusEntregueBotanicoTextLight,
                accentBar = if (darkTheme) StatusEntregueBotanicoBarDark else StatusEntregueBotanicoBarLight
            ),
            StatusPedido.CANCELADO to StatusVisualColors(
                container = if (darkTheme) StatusCanceladoContainerDark else StatusCanceladoContainerLight,
                content = if (darkTheme) StatusCanceladoTextDark else StatusCanceladoTextLight,
                accentBar = if (darkTheme) StatusCanceladoBarDark else StatusCanceladoBarLight
            )
        )
    )

    AppLayoutTheme.AMEIXA_ROSE -> ArtesaoExtendedStyle(
        layoutTheme = layoutTheme,
        isDark = darkTheme,
        resumoStyle = ResumoCardStyle.GRADIENTE_SUAVE,
        resumoGradientStart = if (darkTheme) ResumoGradientStartDark else ResumoGradientStartLight,
        resumoGradientEnd = if (darkTheme) ResumoGradientEndDark else ResumoGradientEndLight,
        resumoOnBackgroundLabel = colorScheme.onSurfaceVariant,
        resumoOnBackgroundPrimary = colorScheme.onPrimaryContainer,
        resumoOnBackgroundValue = colorScheme.primary,
        destaqueSuaveGradientStart = if (darkTheme) ResumoGradientStartDark else ResumoGradientStartLight,
        destaqueSuaveGradientEnd = if (darkTheme) ResumoGradientEndDark else ResumoGradientEndLight,
        cardCornerRadius = 18.dp,
        mostrarFaixaLateralStatus = false,
        whatsappButtonStyle = WhatsAppButtonStyle.TONAL_PILL,
        prazoFuturoDestacado = false,
        pilulaQuantidadeAcompanhaPendente = false,
        statusPalette = mapOf(
            StatusPedido.PENDENTE to StatusVisualColors(
                container = if (darkTheme) StatusPendenteAmeixaContainerDark else StatusPendenteAmeixaContainerLight,
                content = if (darkTheme) StatusPendenteAmeixaTextDark else StatusPendenteAmeixaTextLight,
                accentBar = if (darkTheme) StatusPendenteAmeixaBarDark else StatusPendenteAmeixaBarLight
            ),
            StatusPedido.EM_PREPARACAO to StatusVisualColors(
                container = if (darkTheme) StatusProducaoContainerDark else StatusProducaoContainerLight,
                content = if (darkTheme) StatusProducaoTextDark else StatusProducaoTextLight,
                accentBar = if (darkTheme) StatusProducaoBarDark else StatusProducaoBarLight
            ),
            StatusPedido.PRONTO to StatusVisualColors(
                container = if (darkTheme) StatusProntoAmeixaContainerDark else StatusProntoAmeixaContainerLight,
                content = if (darkTheme) StatusProntoAmeixaTextDark else StatusProntoAmeixaTextLight,
                accentBar = if (darkTheme) StatusProntoAmeixaBarDark else StatusProntoAmeixaTextLight
            ),
            StatusPedido.ENTREGUE to StatusVisualColors(
                container = if (darkTheme) StatusEntregueAmeixaContainerDark else StatusEntregueAmeixaContainerLight,
                content = if (darkTheme) StatusEntregueAmeixaTextDark else StatusEntregueAmeixaTextLight,
                accentBar = if (darkTheme) StatusEntregueAmeixaBarDark else StatusEntregueAmeixaBarLight
            ),
            StatusPedido.CANCELADO to StatusVisualColors(
                container = if (darkTheme) StatusCanceladoContainerDark else StatusCanceladoContainerLight,
                content = if (darkTheme) StatusCanceladoTextDark else StatusCanceladoTextLight,
                accentBar = if (darkTheme) StatusCanceladoBarDark else StatusCanceladoBarLight
            )
        )
    )

    AppLayoutTheme.INDIGO_MINIMALISTA -> ArtesaoExtendedStyle(
        layoutTheme = layoutTheme,
        isDark = darkTheme,
        resumoStyle = ResumoCardStyle.CARDS_BIPARTIDOS,
        resumoGradientStart = colorScheme.surfaceContainerLowest,
        resumoGradientEnd = colorScheme.surfaceContainerLowest,
        resumoOnBackgroundLabel = colorScheme.onSurfaceVariant,
        resumoOnBackgroundPrimary = colorScheme.onSurface,
        resumoOnBackgroundValue = colorScheme.primary,
        destaqueSuaveGradientStart = if (darkTheme) IndigoDestaqueSuaveStartDark else IndigoDestaqueSuaveStartLight,
        destaqueSuaveGradientEnd = if (darkTheme) IndigoDestaqueSuaveEndDark else IndigoDestaqueSuaveEndLight,
        cardCornerRadius = 14.dp,
        mostrarFaixaLateralStatus = false,
        whatsappButtonStyle = WhatsAppButtonStyle.TONAL_PILL,
        prazoFuturoDestacado = true,
        pilulaQuantidadeAcompanhaPendente = false,
        statusPalette = mapOf(
            StatusPedido.PENDENTE to StatusVisualColors(
                container = if (darkTheme) StatusPendenteIndigoContainerDark else StatusPendenteIndigoContainerLight,
                content = if (darkTheme) StatusPendenteIndigoTextDark else StatusPendenteIndigoTextLight,
                accentBar = if (darkTheme) StatusPendenteIndigoBarDark else StatusPendenteIndigoBarLight
            ),
            StatusPedido.EM_PREPARACAO to StatusVisualColors(
                container = if (darkTheme) StatusProducaoContainerDark else StatusProducaoContainerLight,
                content = if (darkTheme) StatusProducaoTextDark else StatusProducaoTextLight,
                accentBar = if (darkTheme) StatusProducaoBarDark else StatusProducaoBarLight
            ),
            StatusPedido.PRONTO to StatusVisualColors(
                container = if (darkTheme) StatusProntoIndigoContainerDark else StatusProntoIndigoContainerLight,
                content = if (darkTheme) StatusProntoIndigoTextDark else StatusProntoIndigoTextLight,
                accentBar = if (darkTheme) StatusProntoIndigoBarDark else StatusProntoIndigoBarLight
            ),
            StatusPedido.ENTREGUE to StatusVisualColors(
                container = if (darkTheme) StatusEntregueIndigoContainerDark else StatusEntregueIndigoContainerLight,
                content = if (darkTheme) StatusEntregueIndigoTextDark else StatusEntregueIndigoTextLight,
                accentBar = if (darkTheme) StatusEntregueIndigoBarDark else StatusEntregueIndigoBarLight
            ),
            StatusPedido.CANCELADO to StatusVisualColors(
                container = if (darkTheme) StatusCanceladoContainerDark else StatusCanceladoContainerLight,
                content = if (darkTheme) StatusCanceladoTextDark else StatusCanceladoTextLight,
                accentBar = if (darkTheme) StatusCanceladoBarDark else StatusCanceladoBarLight
            )
        )
    )
}

private val DefaultExtendedStyle = extendedStylePara(
    layoutTheme = AppLayoutTheme.AMEIXA_ROSE,
    darkTheme = false,
    colorScheme = AmeixaLightColorScheme
)

val LocalArtesaoExtendedStyle = staticCompositionLocalOf { DefaultExtendedStyle }

object ArtesaoTheme {
    val extended: ArtesaoExtendedStyle
        @Composable
        @ReadOnlyComposable
        get() = LocalArtesaoExtendedStyle.current

    fun previewColors(layoutTheme: AppLayoutTheme): ThemePreviewColors = when (layoutTheme) {
        AppLayoutTheme.BOTANICO_ESMERALDA -> ThemePreviewColors(
            background = BotanicoBackground,
            border = BotanicoOutlineVariant,
            resumoStart = BotanicoResumoStartLight,
            resumoEnd = BotanicoResumoEndLight,
            primary = BotanicoPrimary,
            primaryContainer = BotanicoPrimaryContainer,
            secondaryContainer = BotanicoSecondaryContainer,
            tertiary = BotanicoTertiary,
            tertiaryContainer = BotanicoTertiaryContainer,
            pendenteContainer = StatusPendenteBotanicoContainerLight,
            accentStripePrimary = StatusProducaoBarLight,
            accentStripeSecondary = StatusPendenteBotanicoBarLight,
            titleColor = OnBotanicoSurface,
            mutedLineColor = Color(0xFFD0DDD6),
            paletteDots = listOf(
                BotanicoPrimary,
                BotanicoPrimaryContainer,
                StatusPendenteBotanicoContainerLight,
                StatusProducaoBarLight
            )
        )

        AppLayoutTheme.AMEIXA_ROSE -> ThemePreviewColors(
            background = PorcelainBackground,
            border = PorcelainOutlineVariant,
            resumoStart = ResumoGradientStartLight,
            resumoEnd = ResumoGradientEndLight,
            primary = PlumPrimary,
            primaryContainer = PlumContainer,
            secondaryContainer = RoseContainer,
            tertiary = MintTertiary,
            tertiaryContainer = MintContainer,
            pendenteContainer = StatusPendenteAmeixaContainerLight,
            accentStripePrimary = PlumPrimary,
            accentStripeSecondary = RoseSecondary,
            titleColor = OnPorcelainSurface,
            mutedLineColor = Color(0xFFDCD3E6),
            paletteDots = listOf(
                PlumPrimary,
                PlumContainer,
                RoseContainer,
                MintContainer
            )
        )

        AppLayoutTheme.INDIGO_MINIMALISTA -> ThemePreviewColors(
            background = IndigoBackground,
            border = IndigoOutlineVariant,
            resumoStart = IndigoSurfaceContainerLowest,
            resumoEnd = IndigoSurfaceContainerLowest,
            primary = IndigoPrimary,
            primaryContainer = IndigoPrimaryContainer,
            secondaryContainer = IndigoSecondaryContainer,
            tertiary = IndigoTertiary,
            tertiaryContainer = IndigoTertiaryContainer,
            pendenteContainer = StatusPendenteIndigoContainerLight,
            accentStripePrimary = IndigoPrimary,
            accentStripeSecondary = IndigoTertiary,
            titleColor = OnIndigoSurface,
            mutedLineColor = Color(0xFFD2DCEB),
            paletteDots = listOf(
                IndigoPrimary,
                IndigoPrimaryContainer,
                IndigoTertiary,
                StatusPendenteIndigoContainerLight
            )
        )
    }
}

@Immutable
data class ThemePreviewColors(
    val background: Color,
    val border: Color,
    val resumoStart: Color,
    val resumoEnd: Color,
    val primary: Color,
    val primaryContainer: Color,
    val secondaryContainer: Color,
    val tertiary: Color,
    val tertiaryContainer: Color,
    val pendenteContainer: Color,
    val accentStripePrimary: Color,
    val accentStripeSecondary: Color,
    val titleColor: Color,
    val mutedLineColor: Color,
    val paletteDots: List<Color>
)

@Composable
fun ArtesaoTheme(
    layoutTheme: AppLayoutTheme = AppLayoutTheme.AMEIXA_ROSE,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = colorSchemePara(layoutTheme = layoutTheme, darkTheme = darkTheme)
    val extendedStyle = extendedStylePara(
        layoutTheme = layoutTheme,
        darkTheme = darkTheme,
        colorScheme = colorScheme
    )

    CompositionLocalProvider(LocalArtesaoExtendedStyle provides extendedStyle) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ArtesaoTypography,
            content = content
        )
    }
}
