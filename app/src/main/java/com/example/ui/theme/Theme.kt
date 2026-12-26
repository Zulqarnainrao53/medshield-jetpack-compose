package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val LocalMedShieldSemantics = staticCompositionLocalOf {
    MedShieldSemanticColors(
        safe = Color(0xFF047857),
        safeContainer = Color(0xFFD1FAE5),
        suspicious = Color(0xFFB45309),
        suspiciousContainer = Color(0xFFFEF3C7),
        phishing = Color(0xFFB91C1C),
        phishingContainer = Color(0xFFFEE2E2),
        info = Color(0xFF0369A1),
        infoContainer = Color(0xFFE0F2FE),
        sidebarBg = Color(0xFF0A2540),
        sidebarContent = Color(0xFFF8FAFC),
        sidebarMuted = Color(0xFF94A3B8),
        heroTint = Color(0x140B5FB0)
    )
}

val MedShieldShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun MedShieldTheme(
    palette: MedShieldPalette = MedShieldPalette.CLINICAL_BLUE,
    darkMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val resolved = resolveMedShieldTheme(palette, darkMode)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkMode
            insetsController.isAppearanceLightNavigationBars = !darkMode
        }
    }

    CompositionLocalProvider(LocalMedShieldSemantics provides resolved.semantics) {
        MaterialTheme(
            colorScheme = resolved.colorScheme,
            typography = MedShieldTypography,
            shapes = MedShieldShapes,
            content = content
        )
    }
}

object MedShieldColors {
    val semantics: MedShieldSemanticColors
        @Composable get() = LocalMedShieldSemantics.current
}
