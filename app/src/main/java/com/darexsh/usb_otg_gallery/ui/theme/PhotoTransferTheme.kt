package com.darexsh.usb_otg_gallery.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.darexsh.usb_otg_gallery.data.AppTheme

private val LightColors = lightColorScheme()
private val DarkColors = darkColorScheme(
    primary = Color(0xFF2D7FF9),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1C3F70),
    onPrimaryContainer = Color(0xFFDCE9FF),
    background = Color(0xFF111111),
    surface = Color(0xFF111111),
    surfaceContainerLow = Color(0xFF171717),
    surfaceContainerHighest = Color(0xFF202020),
    onSurface = Color(0xFFF4F4F4),
    onSurfaceVariant = Color(0xFFAAAAAA),
    secondary = Color(0xFF9B9B9B)
)

@Composable
fun PhotoTransferTheme(theme: AppTheme, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val dark = when (theme) {
        AppTheme.SYSTEM -> isSystemInDarkTheme()
        AppTheme.LIGHT -> false
        AppTheme.DARK -> true
    }
    val colors = if (dark) DarkColors
    else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) dynamicLightColorScheme(context)
    else LightColors
    MaterialTheme(colorScheme = colors, content = content)
}
