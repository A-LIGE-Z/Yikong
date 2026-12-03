package top.eiyooooo.yikong.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

@Composable
fun EasyControlTheme(content: @Composable () -> Unit) {
  // 控制器必须记住，避免每次重组新建并重复注册监听
  val controller = remember { ThemeController(ColorSchemeMode.System) }
  MiuixTheme(controller = controller, content = content)
}
