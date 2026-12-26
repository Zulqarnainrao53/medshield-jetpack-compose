package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

enum class MedShieldPalette(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val previewPrimary: Color,
    val previewSecondary: Color,
    val previewAccent: Color
) {
    CLINICAL_BLUE(
        id = "clinical_blue",
        displayName = "Clinical Blue",
        subtitle = "Crisp hospital blue & slate",
        previewPrimary = Color(0xFF0B5FB0),
        previewSecondary = Color(0xFF0E8A9B),
        previewAccent = Color(0xFF0A2540)
    ),
    MEDICAL_EMERALD(
        id = "medical_emerald",
        displayName = "Medical Emerald",
        subtitle = "Surgical green & clean mint",
        previewPrimary = Color(0xFF047857),
        previewSecondary = Color(0xFF0D9488),
        previewAccent = Color(0xFF06362A)
    ),
    TRUST_TEAL(
        id = "trust_teal",
        displayName = "Trust Teal",
        subtitle = "Balanced diagnostic teal",
        previewPrimary = Color(0xFF0F766E),
        previewSecondary = Color(0xFF0284C7),
        previewAccent = Color(0xFF0C343A)
    ),
    ROYAL_VIOLET(
        id = "royal_violet",
        displayName = "Royal Violet",
        subtitle = "Executive biotech indigo",
        previewPrimary = Color(0xFF5B3CC4),
        previewSecondary = Color(0xFF0E7490),
        previewAccent = Color(0xFF21134A)
    ),
    MIDNIGHT_NAVY(
        id = "midnight_navy",
        displayName = "Midnight Navy",
        subtitle = "Cybersecurity command navy",
        previewPrimary = Color(0xFF1D4ED8),
        previewSecondary = Color(0xFF06B6D4),
        previewAccent = Color(0xFF071529)
    ),
    WARM_SAND(
        id = "warm_sand",
        displayName = "Warm Sand",
        subtitle = "Calm wellness amber & stone",
        previewPrimary = Color(0xFF9A5B13),
        previewSecondary = Color(0xFF0F766E),
        previewAccent = Color(0xFF3E2914)
    );

    companion object {
        fun fromId(id: String): MedShieldPalette =
            entries.firstOrNull { it.id == id } ?: CLINICAL_BLUE
    }
}

data class MedShieldSemanticColors(
    val safe: Color,
    val safeContainer: Color,
    val suspicious: Color,
    val suspiciousContainer: Color,
    val phishing: Color,
    val phishingContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val sidebarBg: Color,
    val sidebarContent: Color,
    val sidebarMuted: Color,
    val heroTint: Color
)

data class ResolvedMedShieldTheme(
    val colorScheme: ColorScheme,
    val semantics: MedShieldSemanticColors,
    val isDark: Boolean
)

fun resolveMedShieldTheme(palette: MedShieldPalette, darkMode: Boolean): ResolvedMedShieldTheme {
    val lightSemantics = MedShieldSemanticColors(
        safe = Color(0xFF047857),
        safeContainer = Color(0xFFD1FAE5),
        suspicious = Color(0xFFB45309),
        suspiciousContainer = Color(0xFFFEF3C7),
        phishing = Color(0xFFB91C1C),
        phishingContainer = Color(0xFFFEE2E2),
        info = Color(0xFF0369A1),
        infoContainer = Color(0xFFE0F2FE),
        sidebarBg = palette.previewAccent,
        sidebarContent = Color(0xFFF8FAFC),
        sidebarMuted = Color(0xFF94A3B8),
        heroTint = palette.previewPrimary.copy(alpha = 0.08f)
    )
    val darkSemantics = MedShieldSemanticColors(
        safe = Color(0xFF34D399),
        safeContainer = Color(0xFF064E3B),
        suspicious = Color(0xFFFBBF24),
        suspiciousContainer = Color(0xFF78350F),
        phishing = Color(0xFFF87171),
        phishingContainer = Color(0xFF7F1D1D),
        info = Color(0xFF38BDF8),
        infoContainer = Color(0xFF0C4A6E),
        sidebarBg = Color(0xFF060E1A),
        sidebarContent = Color(0xFFF1F5F9),
        sidebarMuted = Color(0xFF94A3B8),
        heroTint = palette.previewPrimary.copy(alpha = 0.16f)
    )

    val scheme = when (palette) {
        MedShieldPalette.CLINICAL_BLUE -> if (!darkMode) lightColorScheme(
            primary = Color(0xFF0B5FB0), onPrimary = Color.White,
            primaryContainer = Color(0xFFD6E8FF), onPrimaryContainer = Color(0xFF04274A),
            secondary = Color(0xFF0E8A9B), onSecondary = Color.White,
            secondaryContainer = Color(0xFFD1F2F7), onSecondaryContainer = Color(0xFF043238),
            tertiary = Color(0xFF0A2540), onTertiary = Color.White,
            background = Color(0xFFF4F7FB), onBackground = Color(0xFF0F172A),
            surface = Color(0xFFFFFFFF), onSurface = Color(0xFF0F172A),
            surfaceVariant = Color(0xFFE6EDF6), onSurfaceVariant = Color(0xFF3E4C63),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF0F5FB),
            surfaceContainer = Color(0xFFEBF1F8),
            surfaceContainerHigh = Color(0xFFE2EAF4),
            surfaceContainerHighest = Color(0xFFD8E3F0),
            outline = Color(0xFF8C9BB2), outlineVariant = Color(0xFFD1DCEB),
            error = Color(0xFFDC2626), onError = Color.White,
            errorContainer = Color(0xFFFEE2E2), onErrorContainer = Color(0xFF7F1D1D)
        ) else darkColorScheme(
            primary = Color(0xFF60A5FA), onPrimary = Color(0xFF042447),
            primaryContainer = Color(0xFF123A69), onPrimaryContainer = Color(0xFFD6E8FF),
            secondary = Color(0xFF2DD4BF), onSecondary = Color(0xFF032E2B),
            secondaryContainer = Color(0xFF11444A), onSecondaryContainer = Color(0xFFCCFBF1),
            tertiary = Color(0xFF93C5FD), onTertiary = Color(0xFF08203E),
            background = Color(0xFF0B1220), onBackground = Color(0xFFE8EEF8),
            surface = Color(0xFF111B2E), onSurface = Color(0xFFE8EEF8),
            surfaceVariant = Color(0xFF1B2840), onSurfaceVariant = Color(0xFFA8B6CC),
            surfaceContainerLowest = Color(0xFF080E19),
            surfaceContainerLow = Color(0xFF111B2E),
            surfaceContainer = Color(0xFF162238),
            surfaceContainerHigh = Color(0xFF1D2C47),
            surfaceContainerHighest = Color(0xFF253756),
            outline = Color(0xFF475A78), outlineVariant = Color(0xFF283852),
            error = Color(0xFFF87171), onError = Color(0xFF450A0A),
            errorContainer = Color(0xFF7F1D1D), onErrorContainer = Color(0xFFFECACA)
        )

        MedShieldPalette.MEDICAL_EMERALD -> if (!darkMode) lightColorScheme(
            primary = Color(0xFF047857), onPrimary = Color.White,
            primaryContainer = Color(0xFFCCF5E4), onPrimaryContainer = Color(0xFF033023),
            secondary = Color(0xFF0D9488), onSecondary = Color.White,
            secondaryContainer = Color(0xFFCCFBF1), onSecondaryContainer = Color(0xFF042F2E),
            tertiary = Color(0xFF0F4C5C), onTertiary = Color.White,
            background = Color(0xFFF3FAF7), onBackground = Color(0xFF0E1F19),
            surface = Color(0xFFFFFFFF), onSurface = Color(0xFF0E1F19),
            surfaceVariant = Color(0xFFE1F0EA), onSurfaceVariant = Color(0xFF395247),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFECF7F2),
            surfaceContainer = Color(0xFFE4F2EC),
            surfaceContainerHigh = Color(0xFFD9ECE4),
            surfaceContainerHighest = Color(0xFFCDE5DB),
            outline = Color(0xFF7E9A8E), outlineVariant = Color(0xFFC8DDD4),
            error = Color(0xFFDC2626), onError = Color.White
        ) else darkColorScheme(
            primary = Color(0xFF34D399), onPrimary = Color(0xFF032D1F),
            primaryContainer = Color(0xFF0B4A38), onPrimaryContainer = Color(0xFFD1FAE5),
            secondary = Color(0xFF2DD4BF), onSecondary = Color(0xFF042F2E),
            secondaryContainer = Color(0xFF104843), onSecondaryContainer = Color(0xFFCCFBF1),
            tertiary = Color(0xFF6EE7B7), onTertiary = Color(0xFF042E21),
            background = Color(0xFF091613), onBackground = Color(0xFFE3F2EC),
            surface = Color(0xFF10211D), onSurface = Color(0xFFE3F2EC),
            surfaceVariant = Color(0xFF19302A), onSurfaceVariant = Color(0xFF9FBAB0),
            surfaceContainerLowest = Color(0xFF06100E),
            surfaceContainerLow = Color(0xFF10211D),
            surfaceContainer = Color(0xFF152924),
            surfaceContainerHigh = Color(0xFF1D352F),
            surfaceContainerHighest = Color(0xFF25423B),
            outline = Color(0xFF42635A), outlineVariant = Color(0xFF264039),
            error = Color(0xFFF87171), onError = Color(0xFF450A0A)
        )

        MedShieldPalette.TRUST_TEAL -> if (!darkMode) lightColorScheme(
            primary = Color(0xFF0F766E), onPrimary = Color.White,
            primaryContainer = Color(0xFFCCFBF1), onPrimaryContainer = Color(0xFF042F2E),
            secondary = Color(0xFF0284C7), onSecondary = Color.White,
            secondaryContainer = Color(0xFFE0F2FE), onSecondaryContainer = Color(0xFF082F49),
            tertiary = Color(0xFF0C4A6E), onTertiary = Color.White,
            background = Color(0xFFF2F9FA), onBackground = Color(0xFF0D2024),
            surface = Color(0xFFFFFFFF), onSurface = Color(0xFF0D2024),
            surfaceVariant = Color(0xFFDFEEF0), onSurfaceVariant = Color(0xFF395054),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFEBF5F6),
            surfaceContainer = Color(0xFFE2EFF1),
            surfaceContainerHigh = Color(0xFFD7E8EB),
            surfaceContainerHighest = Color(0xFFCBE0E4),
            outline = Color(0xFF7D979C), outlineVariant = Color(0xFFC5DCE0),
            error = Color(0xFFDC2626), onError = Color.White
        ) else darkColorScheme(
            primary = Color(0xFF2DD4BF), onPrimary = Color(0xFF042F2E),
            primaryContainer = Color(0xFF0E4944), onPrimaryContainer = Color(0xFFCCFBF1),
            secondary = Color(0xFF38BDF8), onSecondary = Color(0xFF062C42),
            secondaryContainer = Color(0xFF0E4261), onSecondaryContainer = Color(0xFFE0F2FE),
            tertiary = Color(0xFF5EEAD4), onTertiary = Color(0xFF042F2E),
            background = Color(0xFF081417), onBackground = Color(0xFFE2F1F3),
            surface = Color(0xFF0F2024), onSurface = Color(0xFFE2F1F3),
            surfaceVariant = Color(0xFF172E34), onSurfaceVariant = Color(0xFF9EBAC0),
            surfaceContainerLowest = Color(0xFF050F12),
            surfaceContainerLow = Color(0xFF0F2024),
            surfaceContainer = Color(0xFF14282D),
            surfaceContainerHigh = Color(0xFF1B343A),
            surfaceContainerHighest = Color(0xFF234148),
            outline = Color(0xFF3F6169), outlineVariant = Color(0xFF243E44),
            error = Color(0xFFF87171), onError = Color(0xFF450A0A)
        )

        MedShieldPalette.ROYAL_VIOLET -> if (!darkMode) lightColorScheme(
            primary = Color(0xFF5B3CC4), onPrimary = Color.White,
            primaryContainer = Color(0xFFEDE7FF), onPrimaryContainer = Color(0xFF24115C),
            secondary = Color(0xFF0E7490), onSecondary = Color.White,
            secondaryContainer = Color(0xFFCFFAFE), onSecondaryContainer = Color(0xFF083344),
            tertiary = Color(0xFF312E81), onTertiary = Color.White,
            background = Color(0xFFF6F5FC), onBackground = Color(0xFF18142C),
            surface = Color(0xFFFFFFFF), onSurface = Color(0xFF18142C),
            surfaceVariant = Color(0xFFECE8F7), onSurfaceVariant = Color(0xFF4B4563),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF1EEFA),
            surfaceContainer = Color(0xFFEBE7F6),
            surfaceContainerHigh = Color(0xFFE2DCF1),
            surfaceContainerHighest = Color(0xFFD8D0EB),
            outline = Color(0xFF8F87A8), outlineVariant = Color(0xFFD3CBE8),
            error = Color(0xFFDC2626), onError = Color.White
        ) else darkColorScheme(
            primary = Color(0xFFA78BFA), onPrimary = Color(0xFF24105A),
            primaryContainer = Color(0xFF3B247D), onPrimaryContainer = Color(0xFFEDE9FE),
            secondary = Color(0xFF22D3EE), onSecondary = Color(0xFF083344),
            secondaryContainer = Color(0xFF0F4C5E), onSecondaryContainer = Color(0xFFCFFAFE),
            tertiary = Color(0xFFC4B5FD), onTertiary = Color(0xFF24105A),
            background = Color(0xFF100E1E), onBackground = Color(0xFFECE9F7),
            surface = Color(0xFF17142B), onSurface = Color(0xFFECE9F7),
            surfaceVariant = Color(0xFF231E3E), onSurfaceVariant = Color(0xFFB3ACC9),
            surfaceContainerLowest = Color(0xFF0B0915),
            surfaceContainerLow = Color(0xFF17142B),
            surfaceContainer = Color(0xFF1D1936),
            surfaceContainerHigh = Color(0xFF262145),
            surfaceContainerHighest = Color(0xFF302956),
            outline = Color(0xFF564F7A), outlineVariant = Color(0xFF332D52),
            error = Color(0xFFF87171), onError = Color(0xFF450A0A)
        )

        MedShieldPalette.MIDNIGHT_NAVY -> if (!darkMode) lightColorScheme(
            primary = Color(0xFF1E3A8A), onPrimary = Color.White,
            primaryContainer = Color(0xFFDBEAFE), onPrimaryContainer = Color(0xFF102255),
            secondary = Color(0xFF0891B2), onSecondary = Color.White,
            secondaryContainer = Color(0xFFCFFAFE), onSecondaryContainer = Color(0xFF083344),
            tertiary = Color(0xFF0F172A), onTertiary = Color.White,
            background = Color(0xFFF1F5F9), onBackground = Color(0xFF0B1120),
            surface = Color(0xFFFFFFFF), onSurface = Color(0xFF0B1120),
            surfaceVariant = Color(0xFFE2E8F0), onSurfaceVariant = Color(0xFF334155),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFECF1F7),
            surfaceContainer = Color(0xFFE5ECF3),
            surfaceContainerHigh = Color(0xFFDAE3EE),
            surfaceContainerHighest = Color(0xFFCFDAE7),
            outline = Color(0xFF7A889B), outlineVariant = Color(0xFFCBD5E1),
            error = Color(0xFFDC2626), onError = Color.White
        ) else darkColorScheme(
            primary = Color(0xFF3B82F6), onPrimary = Color(0xFF071A3C),
            primaryContainer = Color(0xFF172B59), onPrimaryContainer = Color(0xFFDBEAFE),
            secondary = Color(0xFF22D3EE), onSecondary = Color(0xFF042833),
            secondaryContainer = Color(0xFF0A3D4D), onSecondaryContainer = Color(0xFFCFFAFE),
            tertiary = Color(0xFF94A3B8), onTertiary = Color(0xFF0F172A),
            background = Color(0xFF060C18), onBackground = Color(0xFFE6EDF7),
            surface = Color(0xFF0C1628), onSurface = Color(0xFFE6EDF7),
            surfaceVariant = Color(0xFF16243D), onSurfaceVariant = Color(0xFF9EB0C9),
            surfaceContainerLowest = Color(0xFF040811),
            surfaceContainerLow = Color(0xFF0C1628),
            surfaceContainer = Color(0xFF111E35),
            surfaceContainerHigh = Color(0xFF182844),
            surfaceContainerHighest = Color(0xFF203354),
            outline = Color(0xFF3B5072), outlineVariant = Color(0xFF22334F),
            error = Color(0xFFF87171), onError = Color(0xFF450A0A)
        )

        MedShieldPalette.WARM_SAND -> if (!darkMode) lightColorScheme(
            primary = Color(0xFF9A5B13), onPrimary = Color.White,
            primaryContainer = Color(0xFFFDEBD0), onPrimaryContainer = Color(0xFF3F2204),
            secondary = Color(0xFF0F766E), onSecondary = Color.White,
            secondaryContainer = Color(0xFFCCFBF1), onSecondaryContainer = Color(0xFF042F2E),
            tertiary = Color(0xFF57402B), onTertiary = Color.White,
            background = Color(0xFFFAF6F0), onBackground = Color(0xFF231B12),
            surface = Color(0xFFFFFFFF), onSurface = Color(0xFF231B12),
            surfaceVariant = Color(0xFFF0E8DC), onSurfaceVariant = Color(0xFF574A3B),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF5EFE6),
            surfaceContainer = Color(0xFFEEE6DA),
            surfaceContainerHigh = Color(0xFFE7DDCE),
            surfaceContainerHighest = Color(0xFFDFD3C1),
            outline = Color(0xFF998974), outlineVariant = Color(0xFFDDD1BE),
            error = Color(0xFFDC2626), onError = Color.White
        ) else darkColorScheme(
            primary = Color(0xFFF5B15E), onPrimary = Color(0xFF3A1F04),
            primaryContainer = Color(0xFF59330B), onPrimaryContainer = Color(0xFFFDEBD0),
            secondary = Color(0xFF2DD4BF), onSecondary = Color(0xFF042F2E),
            secondaryContainer = Color(0xFF104843), onSecondaryContainer = Color(0xFFCCFBF1),
            tertiary = Color(0xFFD6C0A5), onTertiary = Color(0xFF2F2316),
            background = Color(0xFF15110C), onBackground = Color(0xFFF3ECE2),
            surface = Color(0xFF1E1913), onSurface = Color(0xFFF3ECE2),
            surfaceVariant = Color(0xFF2C251C), onSurfaceVariant = Color(0xFFC2B3A0),
            surfaceContainerLowest = Color(0xFF0E0B08),
            surfaceContainerLow = Color(0xFF1E1913),
            surfaceContainer = Color(0xFF261F17),
            surfaceContainerHigh = Color(0xFF31281E),
            surfaceContainerHighest = Color(0xFF3C3125),
            outline = Color(0xFF6B5C4A), outlineVariant = Color(0xFF42372A),
            error = Color(0xFFF87171), onError = Color(0xFF450A0A)
        )
    }

    return ResolvedMedShieldTheme(
        colorScheme = scheme,
        semantics = if (darkMode) darkSemantics else lightSemantics,
        isDark = darkMode
    )
}
