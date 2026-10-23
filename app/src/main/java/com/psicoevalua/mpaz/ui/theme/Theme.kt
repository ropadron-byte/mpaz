package com.psicoevalua.mpaz.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private val LightColors = lightColorScheme(
    primary = Tinta,
    onPrimary = Papel,
    primaryContainer = TintaSuave,
    onPrimaryContainer = Tinta,
    secondary = TintaClaro,
    onSecondary = Papel,
    secondaryContainer = TintaSuave,
    onSecondaryContainer = Tinta,
    tertiary = Marcador,
    onTertiary = Texto,
    background = Papel,
    onBackground = Texto,
    surface = Superficie,
    onSurface = Texto,
    surfaceVariant = TintaSuave,
    onSurfaceVariant = TextoSuave,
    surfaceContainer = Superficie,
    surfaceContainerHigh = Superficie,
    surfaceContainerHighest = TintaSuave,
    outline = Borde,
    outlineVariant = Borde,
    error = Coral,
    onError = Papel,
    errorContainer = CoralSuave,
    onErrorContainer = Texto,
)

private val DarkColors = darkColorScheme(
    primary = TintaOscuro,
    onPrimary = PapelOscuro,
    primaryContainer = TintaSuaveOscuro,
    onPrimaryContainer = TintaOscuro,
    secondary = TintaClaro,
    onSecondary = Papel,
    secondaryContainer = TintaSuaveOscuro,
    onSecondaryContainer = TintaOscuro,
    tertiary = Marcador,
    onTertiary = Texto,
    background = PapelOscuro,
    onBackground = TextoOscuro,
    surface = SuperficieOscuro,
    onSurface = TextoOscuro,
    surfaceVariant = TintaSuaveOscuro,
    onSurfaceVariant = TextoSuaveOscuro,
    surfaceContainer = SuperficieOscuro,
    surfaceContainerHigh = SuperficieOscuro,
    surfaceContainerHighest = TintaSuaveOscuro,
    outline = BordeOscuro,
    outlineVariant = BordeOscuro,
    error = CoralOscuro,
    onError = PapelOscuro,
    errorContainer = CoralSuaveOscuro,
    onErrorContainer = TextoOscuro,
)

/**
 * Tema de la app. Ya no usa color dinámico: la paleta es fija para que la
 * app se vea igual en todos los teléfonos y tabletas de la escuela.
 */
@Composable
fun MpazTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val extra = ExtraColors(
        exito = if (darkTheme) MentaOscuro else Menta,
        marcador = Marcador,
        sobreMarcador = Texto,
        barra = if (darkTheme) SuperficieOscuro else Tinta,
        sobreBarra = if (darkTheme) TextoOscuro else Papel,
    )
    CompositionLocalProvider(LocalExtraColors provides extra) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = MpazTypography,
            shapes = MpazShapes,
            content = content,
        )
    }
}

/** Acceso corto: MpazTheme.extra.exito */
object MpazTheme {
    val extra: ExtraColors
        @Composable get() = LocalExtraColors.current
}
