package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppThemeMode
import com.example.model.BorderRadiusPreference
import com.example.model.BorderStyle
import com.example.model.BorderThicknessPreference
import com.example.model.FontSizeScale
import com.example.model.KdfThemePreset
import com.example.model.TypographyPreference

fun colorSchemeForPreset(preset: KdfThemePreset, fallbackMode: AppThemeMode): ColorScheme {
    val primary = Color(preset.primaryAccentHex)
    val secondary = Color(preset.secondaryHex)
    val bg = Color(preset.backgroundHex)
    val surface = Color(preset.surfaceHex)
    val border = Color(preset.borderHex)

    return if (preset.isDark && fallbackMode == AppThemeMode.DARK) {
        darkColorScheme(
            primary = primary,
            onPrimary = Color.Black,
            primaryContainer = surface,
            onPrimaryContainer = primary,
            secondary = secondary,
            onSecondary = Color.Black,
            secondaryContainer = surface,
            onSecondaryContainer = secondary,
            tertiary = KdfWifiBlue,
            onTertiary = Color.Black,
            background = bg,
            onBackground = KdfSilver,
            surface = surface,
            onSurface = KdfSilver,
            surfaceVariant = surface,
            onSurfaceVariant = KdfSilverDark,
            outline = border,
            error = KdfRed,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = if (!preset.isDark) primary else KdfLightGoldPrimary,
            onPrimary = Color.White,
            primaryContainer = KdfLightGoldContainer,
            onPrimaryContainer = KdfLightGoldPrimary,
            secondary = KdfLightSilverPrimary,
            onSecondary = Color.White,
            secondaryContainer = KdfLightSilverContainer,
            onSecondaryContainer = KdfLightSilverPrimary,
            tertiary = KdfWifiBlueDark,
            onTertiary = Color.White,
            background = if (!preset.isDark) bg else KdfLightBackground,
            onBackground = KdfLightSilverPrimary,
            surface = if (!preset.isDark) surface else KdfLightSurface,
            onSurface = KdfLightSilverPrimary,
            surfaceVariant = KdfLightSurfaceElevated,
            onSurfaceVariant = KdfLightSilverSecondary,
            outline = if (!preset.isDark) border else KdfLightBorderGold,
            error = KdfRedDark,
            onError = Color.White
        )
    }
}

@Composable
fun MyApplicationTheme(
    themePreset: KdfThemePreset = KdfThemePreset.ORO_OBSIDIANA,
    themeMode: AppThemeMode = AppThemeMode.DARK,
    borderStyle: BorderStyle = BorderStyle.GOLD_ROYAL,
    borderRadius: BorderRadiusPreference = BorderRadiusPreference.IMPERIAL_ROUNDED,
    borderThickness: BorderThicknessPreference = BorderThicknessPreference.THIN,
    typographyPreference: TypographyPreference = TypographyPreference.SERIF_IMPERIAL,
    fontSizeScale: FontSizeScale = FontSizeScale.STANDARD,
    content: @Composable () -> Unit
) {
    SideEffect {
        ThemeManager.currentPreset = themePreset
        ThemeManager.currentBorderStyle = borderStyle
        ThemeManager.currentBorderRadius = borderRadius
        ThemeManager.currentBorderThickness = borderThickness
        ThemeManager.currentTypography = typographyPreference
        ThemeManager.currentFontSizeScale = fontSizeScale
    }

    val colorScheme = colorSchemeForPreset(themePreset, themeMode)
    val fontFamily = when (typographyPreference) {
        TypographyPreference.SERIF_IMPERIAL -> FontFamily.Serif
        TypographyPreference.SANS_MODERN -> FontFamily.SansSerif
    }
    val scale = fontSizeScale.scaleFactor

    val dynamicTypography = Typography(
        bodyLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (16f * scale).sp,
            lineHeight = (22f * scale).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (14f * scale).sp,
            lineHeight = (20f * scale).sp
        ),
        titleLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (20f * scale).sp
        ),
        labelSmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (11f * scale).sp
        )
    )

    val dynamicShapes = Shapes(
        small = RoundedCornerShape((borderRadius.dpValue * 0.6f).dp),
        medium = RoundedCornerShape(borderRadius.dpValue.dp),
        large = RoundedCornerShape((borderRadius.dpValue * 1.25f).dp)
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = dynamicTypography,
        shapes = dynamicShapes,
        content = content
    )
}
