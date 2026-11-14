package com.example.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.model.BorderRadiusPreference
import com.example.model.BorderStyle
import com.example.model.BorderThicknessPreference
import com.example.model.FontSizeScale
import com.example.model.KdfThemePreset
import com.example.model.TypographyPreference

/**
 * Gestor Centralizado de Temas y Estilos Bimetálicos KDF A&O.
 * Sincroniza dinámicamente los temas exclusivos, estado Premium, estilos de borde, radios, grosores y tipografías
 * para que cada ajuste se refleje de inmediato en toda la aplicación.
 */
object ThemeManager {
    private const val PREFS_NAME = "kdf_theme_prefs"
    private const val KEY_IS_PREMIUM = "is_premium_enabled"

    var currentPreset by mutableStateOf(KdfThemePreset.ORO_PLATA_MORADO)
    var currentBorderStyle by mutableStateOf(BorderStyle.GOLD_ROYAL)
    var currentBorderRadius by mutableStateOf(BorderRadiusPreference.IMPERIAL_ROUNDED)
    var currentBorderThickness by mutableStateOf(BorderThicknessPreference.THIN)
    var currentTypography by mutableStateOf(TypographyPreference.SERIF_IMPERIAL)
    var currentFontSizeScale by mutableStateOf(FontSizeScale.STANDARD)
    var isPremium by mutableStateOf(false)

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        isPremium = prefs.getBoolean(KEY_IS_PREMIUM, false)
    }

    fun updatePremium(context: Context, enabled: Boolean) {
        isPremium = enabled
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_IS_PREMIUM, enabled)
            .apply()
    }
}

// --- Dark Mode Palette: Gold & Silver on Deep Black ---
val KdfGold = Color(0xFFD4AF37)
val KdfGoldLight = Color(0xFFFFDF73)
val KdfGoldDark = Color(0xFFAA8012)
val KdfGoldContainer = Color(0xFF332705)

val KdfSilver = Color(0xFFE5E4E2)
val KdfSilverDark = Color(0xFFA0A0A5)
val KdfSilverContainer = Color(0xFF28282D)

val KdfBlack = Color(0xFF070709)
val KdfSurfaceDark = Color(0xFF111114)
val KdfSurfaceElevatedDark = Color(0xFF19191E)
val KdfBorderDark = Color(0xFF2E2E36)
val KdfBorderGold = Color(0xFF6B531F)

// Compatibility aliases for existing components
val KdfSurface = KdfSurfaceDark
val KdfSurfaceElevated = KdfSurfaceElevatedDark
val KdfBorder = KdfBorderDark

// --- Light Mode Palette: Silver & Gold on Pure White Ceramic ---
val KdfLightBackground = Color(0xFFFFFFFF)
val KdfLightSurface = Color(0xFFFFFFFF)
val KdfLightSurfaceElevated = Color(0xFFF8F9FA)
val KdfLightBorder = Color(0xFFD9E2EC)
val KdfLightBorderGold = Color(0xFFB38728)

val KdfLightGoldPrimary = Color(0xFF946A00)
val KdfLightGoldSecondary = Color(0xFFB8860B)
val KdfLightGoldContainer = Color(0xFFFFF3D0)

val KdfLightSilverPrimary = Color(0xFF1C1C1E)
val KdfLightSilverSecondary = Color(0xFF5A6065)
val KdfLightSilverContainer = Color(0xFFE8ECEF)

// --- Functional Colors ---
val KdfGreen = Color(0xFF00E676)
val KdfGreenDark = Color(0xFF1B5E20)
val KdfRed = Color(0xFFFF3D57)
val KdfRedDark = Color(0xFFB71C1C)

val KdfWifiBlue = Color(0xFF00B0FF)
val KdfWifiBlueDark = Color(0xFF0277BD)
val KdfWifiContainer = Color(0xFF08263B)

// --- Dynamic Helpers synchronized with ThemeManager ---
fun kdfCardBackground(isDark: Boolean): Color {
    val preset = ThemeManager.currentPreset
    return if (preset.isDark == isDark) {
        Color(preset.surfaceHex)
    } else {
        if (isDark) Color(0xFF131317) else Color(0xFFFFFFFF)
    }
}

fun kdfCardBorder(isDark: Boolean): Color {
    val preset = ThemeManager.currentPreset
    return when (ThemeManager.currentBorderStyle) {
        BorderStyle.GOLD_ROYAL -> if (preset.isDark == isDark) Color(preset.borderHex) else (if (isDark) KdfBorderGold else KdfLightBorderGold)
        BorderStyle.SILVER_PLATINUM -> if (isDark) Color(0xFFBCCCDC) else Color(0xFF9FB3C8)
        BorderStyle.SUBTLE_MINIMAL -> if (isDark) Color(0xFF2E2E36) else Color(0xFFD9E2EC)
    }
}

fun kdfTextColor(isDark: Boolean): Color =
    if (isDark) KdfSilver else Color(0xFF1C1C1E)

fun kdfSubtitleColor(isDark: Boolean): Color =
    if (isDark) KdfSilverDark else Color(0xFF5A6065)

fun kdfInputBackground(isDark: Boolean): Color {
    val preset = ThemeManager.currentPreset
    return if (isDark) Color(preset.backgroundHex).copy(alpha = 0.85f) else Color(0xFFF8F9FA)
}

fun kdfAccentGold(isDark: Boolean): Color {
    val preset = ThemeManager.currentPreset
    return if (preset.isDark == isDark) {
        Color(preset.primaryAccentHex)
    } else {
        if (isDark) KdfGold else Color(0xFF9E7008)
    }
}

fun kdfAccentSilver(isDark: Boolean): Color {
    val preset = ThemeManager.currentPreset
    return if (preset.isDark == isDark) {
        Color(preset.secondaryHex)
    } else {
        if (isDark) KdfSilver else Color(0xFF42424E)
    }
}

// --- KdfThemePreset Specific Color Accessors ---
fun kdfThemePresetAccent(preset: KdfThemePreset): Color = Color(preset.primaryAccentHex)
fun kdfThemePresetSecondary(preset: KdfThemePreset): Color = Color(preset.secondaryHex)
fun kdfThemePresetBackground(preset: KdfThemePreset): Color = Color(preset.backgroundHex)
fun kdfThemePresetSurface(preset: KdfThemePreset): Color = Color(preset.surfaceHex)
fun kdfThemePresetBorder(preset: KdfThemePreset): Color = Color(preset.borderHex)
fun kdfThemePresetTag(preset: KdfThemePreset): Color = Color(preset.tagColorHex)
