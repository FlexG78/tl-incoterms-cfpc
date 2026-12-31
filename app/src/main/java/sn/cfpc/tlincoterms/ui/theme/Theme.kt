package sn.cfpc.tlincoterms.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val TLNavy = Color(0xFF0B1D45)
val TLNavyLight = Color(0xFF16326E)
val TLTurquoise = Color(0xFF06B6D4)
val TLViolet = Color(0xFF7C3AED)
val TLOrange = Color(0xFFF97316)
val TLEmerald = Color(0xFF10B981)
val TLSurface = Color(0xFFF8FAFC)

private val LightColors = lightColorScheme(
    primary = TLNavy,
    onPrimary = Color.White,
    secondary = TLTurquoise,
    onSecondary = Color.White,
    tertiary = TLViolet,
    onTertiary = Color.White,
    background = TLSurface,
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A)
)

private val DarkColors = darkColorScheme(
    primary = TLTurquoise,
    onPrimary = TLNavy,
    secondary = TLViolet,
    onSecondary = Color.White,
    tertiary = TLOrange,
    onTertiary = Color.White,
    background = Color(0xFF0B1120),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF111827),
    onSurface = Color(0xFFF8FAFC)
)

@Composable
fun TLIncotermsTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
