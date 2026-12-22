package com.example.simpleschedule.ui.miuix

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

/** UI 风格取值（持久化在 DataStore 的 SettingsKeys.UI_STYLE 中）。 */
const val UI_STYLE_MD3E = "MD3E"
const val UI_STYLE_MIUIX = "MIUIX"

/** 默认 UI 风格：保持现有 Material 3 Expressive 外观不变。 */
const val UI_STYLE_DEFAULT = UI_STYLE_MD3E

/** 当前是否使用 Miuix（小米风格）组件渲染。由 MainActivity 在根部提供。 */
val LocalUseMiuix = compositionLocalOf { false }

/**
 * 根据应用现有的「深色模式」与「壁纸取色 (materialYou)」设置推导 Miuix 的配色模式。
 * - materialYou 开启 -> Monet*（Android 12+ 上读取系统动态色）
 * - 否则使用固定的 Light / Dark
 */
fun resolveMiuixColorSchemeMode(isDark: Boolean, materialYou: Boolean): ColorSchemeMode = when {
    materialYou && isDark -> ColorSchemeMode.MonetDark
    materialYou -> ColorSchemeMode.MonetLight
    isDark -> ColorSchemeMode.Dark
    else -> ColorSchemeMode.Light
}

/**
 * 仅在 [enabled] 时包裹 [MiuixTheme]；否则原样输出内容，
 * 以保证 MD3E 路径的行为与外观完全不变。
 */
@Composable
fun MiuixThemeIf(
    enabled: Boolean,
    colorSchemeMode: ColorSchemeMode,
    content: @Composable () -> Unit
) {
    if (enabled) {
        val controller = remember(colorSchemeMode) { ThemeController(colorSchemeMode = colorSchemeMode) }
        MiuixTheme(controller = controller, content = content)
    } else {
        content()
    }
}
