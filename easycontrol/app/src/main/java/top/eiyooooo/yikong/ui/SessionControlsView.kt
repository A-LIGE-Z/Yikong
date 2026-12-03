package top.eiyooooo.yikong.ui

import android.content.Context
import android.util.AttributeSet
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.AbstractComposeView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Minimize
import androidx.compose.material.icons.rounded.PowerSettingsNew
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Close
import top.yukonga.miuix.kmp.icon.extended.Lock
import top.yukonga.miuix.kmp.icon.extended.Reset
import top.yukonga.miuix.kmp.icon.extended.RotateLeft
import top.yukonga.miuix.kmp.icon.extended.Sidebar
import top.yukonga.miuix.kmp.icon.extended.Show
import top.yukonga.miuix.kmp.icon.extended.Hide
import top.yukonga.miuix.kmp.icon.extended.Unlock
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.eiyooooo.yikong.R
import top.eiyooooo.yikong.entity.AppData

class SessionControlsView @JvmOverloads constructor(
  context: Context,
  attrs: AttributeSet? = null,
) : AbstractComposeView(context, attrs) {
  interface Actions {
    fun onResetLocation()
    fun onToggleNavBar()
    fun onMinimize()
    fun onFullScreen()
    fun onExitFullScreen()
    fun onRotate()
    fun onToggleLight()
    fun onPower()
    fun onToggleOrientationLock()
    fun onClose()
  }

  enum class Variant { SMALL, FULL }

  private var actions by mutableStateOf<Actions?>(null)
  private var variant by mutableStateOf(Variant.SMALL)
  private var lightOn by mutableStateOf(true)
  private var navBarVisible by mutableStateOf(true)
  private var orientationLocked by mutableStateOf(false)

  init {
    // 作为普通 View 被 XML 注入或加入 WindowManager 时，Compose 需要 ViewTree 所有者，
    // 否则会在首次组合时抛出 ViewTreeLifecycleOwner not found 并导致全屏崩溃。
    val owner = context as? LifecycleOwner ?: AppData.activity as? LifecycleOwner
    if (owner != null) setViewTreeLifecycleOwner(owner)
    (context as? SavedStateRegistryOwner ?: AppData.activity as? SavedStateRegistryOwner)
      ?.let(::setViewTreeSavedStateRegistryOwner)
    (context as? ViewModelStoreOwner ?: AppData.activity as? ViewModelStoreOwner)
      ?.let(::setViewTreeViewModelStoreOwner)
  }

  @Composable
  override fun Content() {
    EasyControlTheme {
      SessionControls(
        actions = actions,
        variant = variant,
        lightOn = lightOn,
        navBarVisible = navBarVisible,
        orientationLocked = orientationLocked,
      )
    }
  }

  fun bind(
    actions: Actions,
    variant: Variant = Variant.SMALL,
  ) {
    this.actions = actions
    this.variant = variant
  }

  fun updateState(
    lightOn: Boolean = this.lightOn,
    navBarVisible: Boolean = this.navBarVisible,
    orientationLocked: Boolean = this.orientationLocked,
  ) {
    this.lightOn = lightOn
    this.navBarVisible = navBarVisible
    this.orientationLocked = orientationLocked
  }
}

private data class ControlItem(
  val icon: ImageVector,
  val label: String,
  val description: String,
  val onClick: () -> Unit,
)

@Composable
private fun SessionControls(
  actions: SessionControlsView.Actions?,
  variant: SessionControlsView.Variant,
  lightOn: Boolean,
  navBarVisible: Boolean,
  orientationLocked: Boolean,
) {
  val current = actions ?: return
  val fillWidth = variant == SessionControlsView.Variant.SMALL
  val items = when (variant) {
    SessionControlsView.Variant.SMALL -> listOf(
      ControlItem(MiuixIcons.Reset, stringResource(R.string.control_reset), stringResource(R.string.control_reset_desc), current::onResetLocation),
      ControlItem(MiuixIcons.Sidebar, stringResource(R.string.control_navbar), if (navBarVisible) stringResource(R.string.control_hide_navbar) else stringResource(R.string.control_show_navbar), current::onToggleNavBar),
      ControlItem(Icons.Rounded.Minimize, stringResource(R.string.control_minimize), stringResource(R.string.control_minimize_desc), current::onMinimize),
      ControlItem(Icons.Rounded.Fullscreen, stringResource(R.string.control_fullscreen), stringResource(R.string.control_fullscreen_desc), current::onFullScreen),
      ControlItem(MiuixIcons.RotateLeft, stringResource(R.string.control_rotate), stringResource(R.string.control_rotate_desc), current::onRotate),
      ControlItem(if (lightOn) MiuixIcons.Hide else MiuixIcons.Show, stringResource(R.string.control_light), if (lightOn) stringResource(R.string.control_light_off) else stringResource(R.string.control_light_on), current::onToggleLight),
      ControlItem(Icons.Rounded.PowerSettingsNew, stringResource(R.string.control_power), stringResource(R.string.control_power_desc), current::onPower),
      ControlItem(MiuixIcons.Close, stringResource(R.string.control_close), stringResource(R.string.control_close_desc), current::onClose),
    )

    SessionControlsView.Variant.FULL -> listOf(
      ControlItem(MiuixIcons.Sidebar, stringResource(R.string.control_navbar), if (navBarVisible) stringResource(R.string.control_hide_navbar) else stringResource(R.string.control_show_navbar), current::onToggleNavBar),
      ControlItem(Icons.Rounded.Minimize, stringResource(R.string.control_minimize), stringResource(R.string.control_minimize_desc), current::onMinimize),
      ControlItem(Icons.Rounded.FullscreenExit, stringResource(R.string.control_exit_fullscreen), stringResource(R.string.control_exit_fullscreen), current::onExitFullScreen),
      ControlItem(if (lightOn) MiuixIcons.Hide else MiuixIcons.Show, stringResource(R.string.control_light), if (lightOn) stringResource(R.string.control_light_off) else stringResource(R.string.control_light_on), current::onToggleLight),
      ControlItem(Icons.Rounded.PowerSettingsNew, stringResource(R.string.control_power), stringResource(R.string.control_power_desc), current::onPower),
      ControlItem(if (orientationLocked) MiuixIcons.Unlock else MiuixIcons.Lock, stringResource(R.string.control_direction), if (orientationLocked) stringResource(R.string.control_unlock_orientation) else stringResource(R.string.control_lock_orientation), current::onToggleOrientationLock),
      ControlItem(MiuixIcons.Close, stringResource(R.string.control_close), stringResource(R.string.control_close_desc), current::onClose),
    )
  }

  // 不使用 Miuix Card：其 squircle 背景依赖 RuntimeShader，在软件渲染的悬浮窗/全屏窗口中会崩溃
  Box(
    modifier = (if (fillWidth) Modifier.fillMaxWidth() else Modifier)
      .clip(RoundedCornerShape(20.dp))
      .background(MiuixTheme.colorScheme.surface),
  ) {
    Column(
      modifier = (if (fillWidth) Modifier.fillMaxWidth() else Modifier).padding(4.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      items.chunked(4).forEach { rowItems ->
        Row(
          modifier = if (fillWidth) Modifier.fillMaxWidth() else Modifier,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          rowItems.forEach { item ->
            Column(
              modifier = (if (fillWidth) Modifier.weight(1f) else Modifier.width(54.dp))
                .height(58.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MiuixTheme.colorScheme.surfaceContainer)
                .clickable(onClick = item.onClick)
                .padding(vertical = 6.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Icon(
                imageVector = item.icon,
                contentDescription = item.description,
                tint = MiuixTheme.colorScheme.onSurface,
                modifier = Modifier.size(21.dp),
              )
              Text(
                text = item.label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }
  }
}
