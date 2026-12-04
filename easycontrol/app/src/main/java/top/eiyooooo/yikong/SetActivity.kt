package top.eiyooooo.yikong

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.Hd
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.ScreenLockPortrait
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.eiyooooo.yikong.entity.AppData
import top.eiyooooo.yikong.helper.PublicTools
import top.eiyooooo.yikong.ui.EasyControlTheme
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

class SetActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    AppData.init(this)
    PublicTools.setLocale(this)
    setContent {
      EasyControlTheme {
        SettingsScreen(
          onBack = { finish() },
          onOpenIp = { startActivity(Intent(this, IpActivity::class.java)) },
          onOpenLog = { startActivity(Intent(this, LogActivity::class.java)) },
          onOpenKeys = { startActivity(Intent(this, AdbKeyActivity::class.java)) },
          onRegenerateKey = {
            AppData.reGenerateAdbKeyPair(this)
            Toast.makeText(this, getString(R.string.set_other_clear_key_code), Toast.LENGTH_SHORT).show()
          },
          onToggleLanguage = { toggleLanguage() },
          onOpenUrl = { PublicTools.startUrl(this, it) },
          onOpenLocalPage = { PublicTools.openWebViewActivity(this, it) },
        )
      }
    }
  }

  private fun toggleLanguage() {
    val locale = AppData.setting.defaultLocale
    AppData.setting.defaultLocale = when (locale) {
      "en" -> "zh"
      "zh" -> "en"
      else -> "en"
    }
    Toast.makeText(this, getString(R.string.set_other_locale_code), Toast.LENGTH_SHORT).show()
    recreate()
  }
}

private data class SettingsAction(
  val icon: ImageVector,
  val title: String,
  val summary: String? = null,
  val onClick: () -> Unit,
)

@Composable
private fun SettingsScreen(
  onBack: () -> Unit,
  onOpenIp: () -> Unit,
  onOpenLog: () -> Unit,
  onOpenKeys: () -> Unit,
  onRegenerateKey: () -> Unit,
  onToggleLanguage: () -> Unit,
  onOpenUrl: (String) -> Unit,
  onOpenLocalPage: (String) -> Unit,
) {
  var revision by remember { mutableIntStateOf(0) }
  revision
  val setting = AppData.setting
  val scrollBehavior = MiuixScrollBehavior()
  val aboutActions = listOf(
    SettingsAction(Icons.Rounded.NetworkCheck, stringResource(R.string.set_about_ip), onClick = onOpenIp),
    SettingsAction(Icons.Rounded.BugReport, stringResource(R.string.set_other_log), onClick = onOpenLog),
    SettingsAction(Icons.Rounded.Key, stringResource(R.string.set_other_custom_key), onClick = onOpenKeys),
    SettingsAction(
      Icons.Rounded.Code,
      stringResource(R.string.set_other_clear_key),
      onClick = onRegenerateKey,
    ),
    SettingsAction(
      Icons.Rounded.Language,
      stringResource(R.string.set_other_locale),
      summary = if (setting.defaultLocale == "en") "English" else "中文",
      onClick = onToggleLanguage,
    ),
    SettingsAction(
      Icons.Rounded.Description,
      stringResource(R.string.set_about_how_to_use),
      onClick = { onOpenLocalPage("file:///android_asset/usage.html") },
    ),
    SettingsAction(
      Icons.Rounded.Info,
      stringResource(R.string.set_about_version) + BuildConfig.VERSION_NAME,
      onClick = { onOpenUrl("https://github.com/A-LIGE-Z/Yikong/releases") },
    ),
  )

  Scaffold(
    topBar = {
      TopAppBar(
        title = stringResource(R.string.settings_title),
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
          }
        },
        scrollBehavior = scrollBehavior,
      )
    },
    contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout)
      .only(WindowInsetsSides.Horizontal),
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(
        start = 12.dp,
        end = 12.dp,
        top = innerPadding.calculateTopPadding() + 10.dp,
        bottom = innerPadding.calculateBottomPadding() + 28.dp,
      ),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item { SectionTitle(stringResource(R.string.section_connection)) }
      item {
        Card(Modifier.fillMaxWidth()) {
          DefaultSwitch(
            titleRes = R.string.set_reconnect,
            summaryRes = R.string.set_reconnect_detail,
            icon = Icons.Rounded.NetworkCheck,
            checked = setting.showReconnect,
            onChange = {
              setting.showReconnect = it
              revision++
            },
          )
          OverlayDropdownPreference(
            title = stringResource(R.string.set_auto_countdown),
            summary = stringResource(R.string.set_auto_countdown_detail),
            items = listOf(stringResource(R.string.set_no_auto_countdown), "3", "5", "10"),
            selectedIndex = listOf("0", "3", "5", "10").indexOf(setting.countdownTime).coerceAtLeast(0),
            startAction = { PreferenceIcon(Icons.Rounded.Timer) },
            onSelectedIndexChange = {
              setting.countdownTime = listOf("0", "3", "5", "10")[it]
              revision++
            },
          )
          OverlayDropdownPreference(
            title = stringResource(R.string.set_audio_channel),
            summary = stringResource(R.string.set_audio_channel_detail),
            items = (0..20).map(Int::toString),
            selectedIndex = setting.audioChannel.coerceIn(0, 20),
            startAction = { PreferenceIcon(Icons.Rounded.AudioFile) },
            onSelectedIndexChange = {
              setting.audioChannel = it
              revision++
            },
          )
        }
      }

      item { SectionTitle(stringResource(R.string.set_default)) }
      item {
        Card(Modifier.fillMaxWidth()) {
          OverlayDropdownPreference(
            title = stringResource(R.string.option_max_size),
            summary = stringResource(R.string.option_max_size_detail),
            items = listOf(stringResource(R.string.option_max_size_original), "2560", "1920", "1600", "1280", "1024", "800"),
            selectedIndex = listOf(0, 2560, 1920, 1600, 1280, 1024, 800).indexOf(setting.defaultMaxSize).coerceAtLeast(0),
            startAction = { PreferenceIcon(Icons.Rounded.DisplaySettings) },
            onSelectedIndexChange = {
              setting.defaultMaxSize = listOf(0, 2560, 1920, 1600, 1280, 1024, 800)[it]
              revision++
            },
          )
          OverlayDropdownPreference(
            title = stringResource(R.string.option_max_fps),
            summary = stringResource(R.string.option_max_fps_detail),
            items = listOf("90", "60", "40", "30", "20", "10"),
            selectedIndex = listOf(90, 60, 40, 30, 20, 10).indexOf(setting.defaultMaxFps).coerceAtLeast(0),
            startAction = { PreferenceIcon(Icons.Rounded.Speed) },
            onSelectedIndexChange = {
              setting.defaultMaxFps = listOf(90, 60, 40, 30, 20, 10)[it]
              revision++
            },
          )
          OverlayDropdownPreference(
            title = stringResource(R.string.option_max_video_bit),
            summary = stringResource(R.string.option_max_video_bit_detail),
            items = listOf("12", "8", "4", "2", "1"),
            selectedIndex = listOf(12, 8, 4, 2, 1).indexOf(setting.defaultMaxVideoBit).coerceAtLeast(0),
            startAction = { PreferenceIcon(Icons.Rounded.Hd) },
            onSelectedIndexChange = {
              setting.defaultMaxVideoBit = listOf(12, 8, 4, 2, 1)[it]
              revision++
            },
          )
          DefaultSwitch(
            titleRes = R.string.option_is_audio,
            summaryRes = R.string.option_is_audio_detail,
            icon = Icons.Rounded.Android,
            checked = setting.defaultIsAudio,
            onChange = { setting.defaultIsAudio = it; revision++ },
          )
          DefaultSwitch(
            titleRes = R.string.option_use_h265,
            summaryRes = R.string.option_use_h265_detail,
            icon = Icons.Rounded.Memory,
            checked = setting.defaultUseH265,
            onChange = { setting.defaultUseH265 = it; revision++ },
          )
          DefaultSwitch(
            titleRes = R.string.option_use_opus,
            summaryRes = R.string.option_use_opus_detail,
            icon = Icons.Rounded.AudioFile,
            checked = setting.defaultUseOpus,
            onChange = { setting.defaultUseOpus = it; revision++ },
          )
          DefaultSwitch(
            titleRes = R.string.option_clipboard_sync,
            summaryRes = R.string.option_clipboard_sync_detail,
            icon = Icons.Rounded.SwapHoriz,
            checked = setting.defaultClipboardSync,
            onChange = { setting.defaultClipboardSync = it; revision++ },
          )
          DefaultSwitch(
            titleRes = R.string.option_night_mode_sync,
            summaryRes = R.string.option_night_mode_sync_detail,
            icon = Icons.Rounded.DarkMode,
            checked = setting.defaultNightModeSync,
            onChange = { setting.defaultNightModeSync = it; revision++ },
          )
          DefaultSwitch(
            titleRes = R.string.option_default_full,
            summaryRes = R.string.option_default_full_detail,
            icon = Icons.Rounded.DisplaySettings,
            checked = setting.defaultFull,
            onChange = { setting.defaultFull = it; revision++ },
          )
        }
      }

      item { SectionTitle(stringResource(R.string.set_display)) }
      item {
        Card(Modifier.fillMaxWidth()) {
          DefaultSwitch(
            titleRes = R.string.set_hide_top_bar,
            summaryRes = R.string.set_hide_top_bar_detail,
            icon = Icons.Rounded.VisibilityOff,
            checked = setting.hideTopBar,
            onChange = { setting.hideTopBar = it; revision++ },
          )
          DefaultSwitch(
            titleRes = R.string.set_small_window_shadow,
            summaryRes = R.string.set_small_window_shadow_detail,
            icon = Icons.Rounded.Layers,
            checked = setting.smallWindowShadow,
            onChange = { setting.smallWindowShadow = it; revision++ },
          )
          DefaultSwitch(
            titleRes = R.string.set_wake_up_screen_on_connect,
            summaryRes = R.string.set_wake_up_screen_on_connect_detail,
            icon = Icons.Rounded.SettingsBrightness,
            checked = setting.turnOnScreenIfStart,
            onChange = { setting.turnOnScreenIfStart = it; revision++ },
          )
          DefaultSwitch(
            titleRes = R.string.set_light_off_on_connect,
            summaryRes = R.string.set_light_off_on_connect_detail,
            icon = Icons.Rounded.DarkMode,
            checked = setting.turnOffScreenIfStart,
            onChange = { setting.turnOffScreenIfStart = it; revision++ },
          )
          DefaultSwitch(
            titleRes = R.string.set_lock_screen_on_close,
            summaryRes = R.string.set_lock_screen_on_close_detail,
            icon = Icons.Rounded.ScreenLockPortrait,
            checked = setting.turnOffScreenIfStop,
            onChange = { setting.turnOffScreenIfStop = it; revision++ },
          )
          DefaultSwitch(
            titleRes = R.string.set_light_on_on_close,
            summaryRes = R.string.set_light_on_on_close_detail,
            icon = Icons.Rounded.SettingsBrightness,
            checked = setting.turnOnScreenIfStop,
            onChange = { setting.turnOnScreenIfStop = it; revision++ },
          )
          DefaultSwitch(
            titleRes = R.string.set_display_keep_screen_awake,
            summaryRes = R.string.set_display_keep_screen_awake_detail,
            icon = Icons.Rounded.Memory,
            checked = setting.keepAwake,
            onChange = { setting.keepAwake = it; revision++ },
          )
          DefaultSwitch(
            titleRes = R.string.set_display_default_show_nav_bar,
            summaryRes = R.string.set_display_default_show_nav_bar_detail,
            icon = Icons.Rounded.DisplaySettings,
            checked = setting.defaultShowNavBar,
            onChange = { setting.defaultShowNavBar = it; revision++ },
          )
          DefaultSwitch(
            titleRes = R.string.set_display_default_mini_on_outside,
            summaryRes = R.string.set_display_default_mini_on_outside_detail,
            icon = Icons.Rounded.SwapHoriz,
            checked = setting.defaultMiniOnOutside,
            onChange = { setting.defaultMiniOnOutside = it; revision++ },
          )
          DefaultSwitch(
            titleRes = R.string.set_display_mini_recover_on_timeout,
            summaryRes = R.string.set_display_mini_recover_on_timeout_detail,
            icon = Icons.Rounded.Timer,
            checked = setting.miniRecoverOnTimeout,
            onChange = { setting.miniRecoverOnTimeout = it; revision++ },
          )
          DefaultSwitch(
            titleRes = R.string.set_display_full_to_mini_on_exit,
            summaryRes = R.string.set_display_full_to_mini_on_exit_detail,
            icon = Icons.Rounded.DisplaySettings,
            checked = setting.fullToMiniOnExit,
            onChange = { setting.fullToMiniOnExit = it; revision++ },
          )
          DefaultSwitch(
            titleRes = R.string.set_display_full_fill,
            summaryRes = R.string.set_display_full_fill_detail,
            icon = Icons.Rounded.DisplaySettings,
            checked = setting.fillFull,
            onChange = { setting.fillFull = it; revision++ },
          )
        }
      }

      item { SectionTitle(stringResource(R.string.set_other)) }
      item {
        Card(Modifier.fillMaxWidth()) {
          DefaultSwitch(
            titleRes = R.string.set_mirror_mode,
            summaryRes = R.string.set_mirror_mode_detail,
            icon = Icons.Rounded.Android,
            checked = setting.newMirrorMode,
            onChange = { setting.newMirrorMode = it; revision++ },
          )
        }
      }

      item { SectionTitle(stringResource(R.string.set_about)) }
      item {
        Card(Modifier.fillMaxWidth()) {
          aboutActions.forEach { action ->
            ArrowPreference(
              title = action.title,
              summary = action.summary,
              startAction = { PreferenceIcon(action.icon) },
              onClick = action.onClick,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun DefaultSwitch(
  titleRes: Int,
  summaryRes: Int,
  icon: ImageVector,
  checked: Boolean,
  onChange: (Boolean) -> Unit,
) {
  var localChecked by remember { mutableStateOf(checked) }
  LaunchedEffect(checked) {
    localChecked = checked
  }
  SwitchPreference(
    title = stringResource(titleRes),
    summary = stringResource(summaryRes),
    startAction = { PreferenceIcon(icon) },
    checked = localChecked,
    onCheckedChange = {
      localChecked = it
      onChange(it)
    },
  )
}

@Composable
private fun PreferenceIcon(icon: ImageVector) {
  Icon(
    imageVector = icon,
    contentDescription = null,
    modifier = Modifier.padding(end = 8.dp),
    tint = MiuixTheme.colorScheme.onBackground,
  )
}

@Composable
private fun SectionTitle(title: String) {
  Text(
    text = title,
    fontSize = 15.sp,
    fontWeight = FontWeight.Medium,
    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
    modifier = Modifier.padding(start = 8.dp, top = 6.dp),
  )
}
