package top.eiyooooo.yikong.ui

import android.content.Context
import android.util.AttributeSet
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import kotlinx.coroutines.delay
import top.eiyooooo.yikong.R
import top.eiyooooo.yikong.entity.AppData
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Info
import top.yukonga.miuix.kmp.theme.MiuixTheme

class ReconnectPanelView @JvmOverloads constructor(
  context: Context,
  attrs: AttributeSet? = null,
) : AbstractComposeView(context, attrs) {
  var message by mutableStateOf("")
  var seconds by mutableIntStateOf(0)
  var confirmAction by mutableStateOf<Runnable?>(null)
  var cancelAction by mutableStateOf<Runnable?>(null)

  init {
    val owner = context as? LifecycleOwner ?: AppData.activity as? LifecycleOwner
    if (owner != null) setViewTreeLifecycleOwner(owner)
    (context as? SavedStateRegistryOwner ?: AppData.activity as? SavedStateRegistryOwner)
      ?.let(::setViewTreeSavedStateRegistryOwner)
    (context as? ViewModelStoreOwner ?: AppData.activity as? ViewModelStoreOwner)
      ?.let(::setViewTreeViewModelStoreOwner)
  }

  fun bind(
    message: String,
    seconds: Int,
    onConfirm: Runnable,
    onCancel: Runnable,
  ) {
    this.message = message
    this.seconds = seconds
    this.confirmAction = onConfirm
    this.cancelAction = onCancel
  }

  @Composable
  override fun Content() {
    EasyControlTheme {
      ReconnectPanel(
        message = message,
        seconds = seconds,
        onConfirm = { confirmAction?.run() },
        onCancel = { cancelAction?.run() },
      )
    }
  }
}

@Composable
private fun ReconnectPanel(
  message: String,
  seconds: Int,
  onConfirm: () -> Unit,
  onCancel: () -> Unit,
) {
  var remaining by remember(seconds) { mutableIntStateOf(seconds) }
  var active by remember(seconds) { mutableStateOf(true) }
  val confirmLabel = stringResource(R.string.confirm)
  val cancelLabel = stringResource(R.string.cancel)

  LaunchedEffect(seconds) {
    remaining = seconds
    if (seconds <= 0) return@LaunchedEffect
    while (active && remaining > 0) {
      delay(1_000)
      remaining--
    }
    if (active && remaining == 0) {
      active = false
      onConfirm()
    }
  }

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .padding(16.dp),
  ) {
    // 不使用 Miuix Card：其 squircle 背景依赖 RuntimeShader，在软件渲染的悬浮窗/Dialog 中会崩溃
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(MiuixTheme.colorScheme.surface),
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = MiuixIcons.Info,
              contentDescription = null,
              tint = MiuixTheme.colorScheme.error,
              modifier = Modifier.size(24.dp),
            )
          }
          Text(
            text = message,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          TextButton(
            text = cancelLabel,
            onClick = {
              if (active) {
                active = false
                onCancel()
              }
            },
            modifier = Modifier.weight(1f),
          )
          TextButton(
            text = if (seconds > 0) "$confirmLabel (${remaining}s)" else confirmLabel,
            onClick = {
              if (active) {
                active = false
                onConfirm()
              }
            },
            modifier = Modifier.weight(1f),
            colors = top.yukonga.miuix.kmp.basic.ButtonDefaults.textButtonColorsPrimary(),
          )
        }
      }
    }
  }
}
