package com.jaimerosales.alquilapro.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Light theme only for now. Dynamic colour is switched off on purpose -
// on Android 12+ it would swap our colours for the user's wallpaper colours.
private val AlquilaProColors = lightColorScheme(
    primary = Navy900,
    onPrimary = Ivory,
    primaryContainer = Navy100,
    onPrimaryContainer = Navy900,

    secondary = Terracotta,
    onSecondary = Color.White,
    secondaryContainer = TerracottaLight,
    onSecondaryContainer = TerracottaDark,

    tertiary = PaidGreen,
    onTertiary = Color.White,

    error = ErrorRed,

    background = Ivory,
    onBackground = Navy900,
    surface = Ivory,
    onSurface = Navy900,
    surfaceVariant = Cream,
    onSurfaceVariant = InkMuted,

    // Cards and the bottom bar use these
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = CardWhite,
    surfaceContainer = Cream,
    surfaceContainerHigh = CardWhite,
    surfaceContainerHighest = CardWhite,

    outline = OutlineGrey,
    outlineVariant = Sand
)

/** Wraps every screen so they all share the same colours and fonts. */
@Composable
fun AlquilaProTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AlquilaProColors,
        typography = Typography,
        content = content
    )
}