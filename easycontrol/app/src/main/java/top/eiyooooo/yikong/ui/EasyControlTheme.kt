package top.eiyooooo.yikong.ui

import androidx.compose.runtime.Composable
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

@Composable
fun EasyControlTheme(content: @Composable () -> Unit) {
  MiuixTheme(controller = ThemeController(ColorSchemeMode.System), content = content)
}
