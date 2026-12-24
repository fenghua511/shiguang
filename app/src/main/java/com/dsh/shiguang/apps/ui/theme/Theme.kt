package com.dsh.shiguang.apps.ui.theme

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

fun parseHexColor(hex: String): Color = Color(AndroidColor.parseColor(hex))

@Immutable
data class SgColors(
    val isDark: Boolean,
    val bg: Color,
    val card: Color,
    val ink: Color,
    val sub: Color,
    val line: Color,
    val pri: Color,
    val pri2: Color,
    val soft: Color,
    val gold: Color,
    val ok: Color,
    val navOn: Color,
    val danger: Color,
    val cardGlass: Color,
    val barGlass: Color,
    val bgTop: Color,
    val bgBottom: Color,
    val glow: Color
)

private val LightSg = SgColors(
    isDark = false,
    bg = parseHexColor("#fbf6f0"),
    card = parseHexColor("#ffffff"),
    ink = parseHexColor("#2c2320"),
    sub = parseHexColor("#8d7c72"),
    line = parseHexColor("#f1e7dc"),
    pri = parseHexColor("#d2562d"),
    pri2 = parseHexColor("#ef8a5f"),
    soft = parseHexColor("#fdeee7"),
    gold = parseHexColor("#b8862f"),
    ok = parseHexColor("#3f9d63"),
    navOn = parseHexColor("#f5e5db"),
    danger = parseHexColor("#c0392b"),
    cardGlass = Color(0xD6FFFFFF),
    barGlass = Color(0xF2FDFAF7),
    bgTop = parseHexColor("#fdfaf6"),
    bgBottom = parseHexColor("#f6eee6"),
    glow = Color(0x4DFFB284)
)

private val DarkSg = SgColors(
    isDark = true,
    bg = parseHexColor("#141110"),
    card = parseHexColor("#1f1b19"),
    ink = parseHexColor("#f2eae3"),
    sub = parseHexColor("#a2938a"),
    line = parseHexColor("#2e2724"),
    pri = parseHexColor("#f0764d"),
    pri2 = parseHexColor("#ff9d73"),
    soft = parseHexColor("#33211a"),
    gold = parseHexColor("#d9ab55"),
    ok = parseHexColor("#63b982"),
    navOn = parseHexColor("#2f2825"),
    danger = parseHexColor("#ff8a77"),
    cardGlass = Color(0xB0262425),
    barGlass = Color(0xEE1C1917),
    bgTop = parseHexColor("#131213"),
    bgBottom = parseHexColor("#09090a"),
    glow = Color(0x21FF8454)
)

val LocalSgColors = staticCompositionLocalOf { LightSg }

object SgTheme {
    val colors: SgColors
        @Composable get() = LocalSgColors.current
}

@Composable
fun ShiguangTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val c = if (dark) DarkSg else LightSg
    val scheme = if (dark) {
        darkColorScheme(
            primary = c.pri,
            onPrimary = Color.White,
            primaryContainer = c.soft,
            onPrimaryContainer = c.pri,
            secondary = c.pri2,
            background = c.bg,
            onBackground = c.ink,
            surface = c.card,
            onSurface = c.ink,
            surfaceVariant = c.soft,
            onSurfaceVariant = c.sub,
            surfaceContainer = c.card,
            surfaceContainerHigh = c.card,
            outline = c.line,
            outlineVariant = c.line,
            error = c.danger
        )
    } else {
        lightColorScheme(
            primary = c.pri,
            onPrimary = Color.White,
            primaryContainer = c.soft,
            onPrimaryContainer = c.pri,
            secondary = c.pri2,
            background = c.bg,
            onBackground = c.ink,
            surface = c.card,
            onSurface = c.ink,
            surfaceVariant = c.soft,
            onSurfaceVariant = c.sub,
            surfaceContainer = c.card,
            surfaceContainerHigh = c.card,
            outline = c.line,
            outlineVariant = c.line,
            error = c.danger
        )
    }
    CompositionLocalProvider(LocalSgColors provides c) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
