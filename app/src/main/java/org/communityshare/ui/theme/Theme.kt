package org.communityshare.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF276A50),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD4F2DE),
    onPrimaryContainer = Color(0xFF082719),
    secondary = Color(0xFF52634F),
    secondaryContainer = Color(0xFFD5E8D0),
    background = Color(0xFFF7F8F3),
    surface = Color(0xFFFFFEFA),
    surfaceVariant = Color(0xFFE7E9E1),
    onSurface = Color(0xFF191D19)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9CD5B5),
    primaryContainer = Color(0xFF184D37),
    secondary = Color(0xFFB9CCB4),
    secondaryContainer = Color(0xFF3B4B39)
)

@Composable
fun ShareKindTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = ShareKindTypography,
        content = content
    )
}
