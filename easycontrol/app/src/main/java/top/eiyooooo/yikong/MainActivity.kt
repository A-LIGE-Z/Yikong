package top.eiyooooo.yikong

import android.Manifest
import android.content.ClipData
import android.content.ClipDescription.MIMETYPE_TEXT_PLAIN
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DevicesOther
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.eiyooooo.yikong.client.Client
import top.eiyooooo.yikong.adb.Adb
import top.eiyooooo.yikong.entity.AppData
import top.eiyooooo.yikong.entity.Device
import top.eiyooooo.yikong.helper.ConnectHelper
import top.eiyooooo.yikong.helper.DeviceRepository
import top.eiyooooo.yikong.helper.PublicTools
import top.eiyooooo.yikong.ui.EasyControlTheme
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Copy
import top.yukonga.miuix.kmp.icon.extended.Delete
import top.yukonga.miuix.kmp.icon.extended.Edit
import top.yukonga.miuix.kmp.icon.extended.Scan
import top.yukonga.miuix.kmp.window.WindowDialog
import java.util.UUID

class MainActivity : ComponentActivity() {
  private var adapter: DeviceRepository? = null
  private var connectHelper: ConnectHelper? = null
  private var started = false
  private var revision by mutableIntStateOf(0)
  private var showPermissionDialog by mutableStateOf(false)
  private var overlayAllowed by mutableStateOf(false)
  private var pendingDevice: Device? = null
  private var editorDevice by mutableStateOf<Device?>(null)
  private var actionDevice by mutableStateOf<Device?>(null)
  private val statusPolling = object : Runnable {
    override fun run() {
      adapter?.checkAllConnections()
      AppData.uiHandler.postDelayed(this, 12_000)
    }
  }
  private val notificationPermissionLauncher =
    registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    AppData.init(this)
    PublicTools.setLocale(this)
    overlayAllowed = hasOverlayPermission()
    WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars =
      (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) !=
        android.content.res.Configuration.UI_MODE_NIGHT_YES

    setContent {
      EasyControlTheme {
        MainScreen(
          revision = revision,
          overlayAllowed = overlayAllowed,
          onGrantOverlay = {
            startActivity(PublicTools.getOverlayPermissionIntent(this@MainActivity))
          },
          onRefresh = ::refreshDevices,
          onAdd = ::addDevice,
          onPair = { startActivity(Intent(this@MainActivity, PairActivity::class.java)) },
          onSettings = { startActivity(Intent(this@MainActivity, SetActivity::class.java)) },
          onToggleDevice = { device, key, value ->
            when (key) {
              "audio" -> {
                device.isAudio = value
                AppData.dbHelper.update(device)
                revision++
              }
              "full" -> {
                device.defaultFull = value
                AppData.dbHelper.update(device)
                revision++
              }
            }
          },
          onStartDevice = ::requestStartDevice,
          onDeviceInfo = { device -> actionDevice = device },
        )

        actionDevice?.let { device ->
          DeviceActionsDialog(
            device = device,
            onDismiss = { actionDevice = null },
            onEdit = {
              actionDevice = null
              editorDevice = device
            },
            onNightMode = {
              actionDevice = null
              PublicTools.showNightModeChanger(this@MainActivity, device)
            },
            onCopyId = {
              AppData.clipBoard.setPrimaryClip(ClipData.newPlainText(MIMETYPE_TEXT_PLAIN, device.uuid))
              Toast.makeText(this@MainActivity, getString(R.string.set_device_button_get_uuid_success), Toast.LENGTH_SHORT).show()
              actionDevice = null
            },
            onDelete = {
              AppData.dbHelper.delete(device)
              Adb.adbMap.remove(device.uuid)?.close()
              actionDevice = null
              adapter?.update()
            },
          )
        }

        editorDevice?.let { device ->
          DeviceEditorDialog(
            device = device,
            onDismiss = { editorDevice = null },
            onSave = { updated ->
              if (updated.name.isBlank() || updated.address.isBlank()) {
                Toast.makeText(this@MainActivity, getString(R.string.main_toast_name_address_required), Toast.LENGTH_SHORT).show()
              } else {
                if (device.address != updated.address) Adb.adbMap.remove(device.uuid)?.close()
                updated.name = updated.name.trim()
                updated.address = updated.address.trim()
                if (AppData.dbHelper.getByUUID(updated.uuid) == null) AppData.dbHelper.insert(updated)
                else AppData.dbHelper.update(updated)
                editorDevice = null
                adapter?.update()
                adapter?.checkAllConnections(true)
              }
            },
          )
        }

        WindowDialog(
          show = showPermissionDialog,
          title = stringResource(R.string.main_float_permission),
          onDismissRequest = { showPermissionDialog = false },
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
              text = stringResource(R.string.main_float_permission),
              color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              TextButton(
                text = stringResource(R.string.cancel),
                onClick = { showPermissionDialog = false },
                modifier = Modifier.weight(1f),
              )
              TextButton(
                text = stringResource(R.string.main_float_permission_button),
                onClick = { startActivity(PublicTools.getOverlayPermissionIntent(this@MainActivity)) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.textButtonColorsPrimary(),
              )
            }
          }
        }
      }
    }

    startApp()
  }

  override fun onResume() {
    super.onResume()
    AppData.init(this)
    ConnectHelper.status = true
    overlayAllowed = hasOverlayPermission()
    if (overlayAllowed) {
      showPermissionDialog = false
      pendingDevice?.let { requestStartDevice(it) }
      pendingDevice = null
      adapter?.update()
      adapter?.checkAllConnections()
      AppData.uiHandler.removeCallbacks(statusPolling)
      AppData.uiHandler.postDelayed(statusPolling, 12_000)
    }
  }

  override fun onPause() {
    AppData.uiHandler.removeCallbacks(statusPolling)
    ConnectHelper.status = false
    super.onPause()
  }

  override fun onDestroy() {
    AppData.myBroadcastReceiver.setConnectHelper(null)
    ConnectHelper.status = false
    AppData.uiHandler.removeCallbacks(statusPolling)
    adapter?.close()
    super.onDestroy()
  }

  private fun startApp() {
    if (started) return
    started = true
    val listAdapter = DeviceRepository(this).also {
      it.setListener(object : DeviceRepository.Listener {
        override fun onDevicesChanged() {
          revision++
        }
      })
      adapter = it
    }
    connectHelper = ConnectHelper(this).also {
      AppData.myBroadcastReceiver.setConnectHelper(it)
    }
    ConnectHelper.status = true
    listAdapter.checkAllConnections(true)

    if (!AppData.setting.showUsage) {
      AppData.setting.showUsage = true
      AppData.uiHandler.postDelayed(
        { PublicTools.openWebViewActivity(this, "file:///android_asset/usage.html") },
        1_500,
      )
    }

    if (Client.allClient.isNotEmpty()) {
      Client.allClient.firstOrNull { it.clientView.viewMode == 3 }?.clientView?.changeToFull()
    }
  }

  private fun refreshDevices() {
    val current = adapter ?: return
    current.update()
    current.checkAllConnections(true)
  }

  private fun addDevice() {
    editorDevice = Device.getDefaultDevice(UUID.randomUUID().toString()).also { it.name = "" }
  }

  private fun requestStartDevice(device: Device) {
    if (!hasOverlayPermission()) {
      overlayAllowed = false
      pendingDevice = device
      showPermissionDialog = true
      return
    }
    overlayAllowed = true
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
      checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
    ) {
      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    DeviceRepository.startDevice(device)
  }

  private fun hasOverlayPermission(): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) Settings.canDrawOverlays(this)
    else PublicTools.checkOpNoThrow(this, "OP_SYSTEM_ALERT_WINDOW", 24)
}

@Composable
private fun MainScreen(
  revision: Int,
  overlayAllowed: Boolean,
  onGrantOverlay: () -> Unit,
  onRefresh: () -> Unit,
  onAdd: () -> Unit,
  onPair: () -> Unit,
  onSettings: () -> Unit,
  onToggleDevice: (Device, String, Boolean) -> Unit,
  onStartDevice: (Device) -> Unit,
  onDeviceInfo: (Device) -> Unit,
) {
  val devices = remember(revision) { DeviceRepository.devices.toList() }
  val expanded = remember { mutableStateListOf<String>() }
  val scrollBehavior = MiuixScrollBehavior()
  val gridState = rememberLazyGridState()
  val scope = rememberCoroutineScope()
  var refreshRotation by remember { mutableStateOf(0f) }
  val rotation by animateFloatAsState(refreshRotation, tween(650), label = "refresh")

  Scaffold(
    topBar = {
      TopAppBar(
        title = stringResource(R.string.app_name),
        scrollBehavior = scrollBehavior,
        actions = {
          IconButton(
            onClick = {
              refreshRotation += 360f
              scope.launch { gridState.animateScrollToItem(0) }
              onRefresh()
            },
          ) {
            Icon(
              Icons.Rounded.Refresh,
              contentDescription = stringResource(R.string.cd_refresh),
              modifier = Modifier.rotate(rotation),
            )
          }
          IconButton(onClick = onAdd) {
            Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.cd_add_device))
          }
          IconButton(onClick = onSettings) {
            Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.cd_settings))
          }
        },
      )
    },
    contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout)
      .only(WindowInsetsSides.Horizontal),
  ) { innerPadding ->
    LazyVerticalGrid(
      state = gridState,
      columns = GridCells.Adaptive(360.dp),
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(
        start = 12.dp + innerPadding.calculateStartPadding(androidx.compose.ui.platform.LocalLayoutDirection.current),
        end = 12.dp + innerPadding.calculateEndPadding(androidx.compose.ui.platform.LocalLayoutDirection.current),
        top = innerPadding.calculateTopPadding() + 10.dp,
        bottom = innerPadding.calculateBottomPadding() + 20.dp,
      ),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item(span = { GridItemSpan(maxLineSpan) }) {
        HeroCard(
          deviceCount = devices.size,
          onlineCount = devices.count { it.connection == 1 },
          overlayAllowed = overlayAllowed,
          onGrantOverlay = onGrantOverlay,
          onPair = onPair,
          onAdd = onAdd,
        )
      }

      if (devices.isEmpty()) {
        item(span = { GridItemSpan(maxLineSpan) }) {
          EmptyDeviceCard(onAdd)
        }
      } else {
        items(devices, key = { it.uuid }) { device ->
          DeviceCard(
            device = device,
            expanded = expanded.contains(device.uuid),
            onExpand = {
              if (expanded.contains(device.uuid)) expanded.remove(device.uuid)
              else expanded.add(device.uuid)
            },
            onInfo = { onDeviceInfo(device) },
            onToggle = { key, value -> onToggleDevice(device, key, value) },
            onStart = { onStartDevice(device) },
          )
        }
      }
    }
  }
}

@Composable
private fun DeviceActionsDialog(
  device: Device,
  onDismiss: () -> Unit,
  onEdit: () -> Unit,
  onNightMode: () -> Unit,
  onCopyId: () -> Unit,
  onDelete: () -> Unit,
) {
  WindowDialog(
    show = true,
    title = device.name,
    onDismissRequest = onDismiss,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = device.address.ifBlank { stringResource(R.string.address_unset) },
        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        fontSize = 13.sp,
        modifier = Modifier.padding(start = 4.dp),
      )
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        DeviceActionTile(
          icon = MiuixIcons.Edit,
          label = stringResource(R.string.set_device_button_change),
          onClick = onEdit,
          modifier = Modifier.weight(1f),
        )
        DeviceActionTile(
          icon = Icons.Rounded.DarkMode,
          label = stringResource(R.string.set_device_button_night_mode),
          onClick = onNightMode,
          modifier = Modifier.weight(1f),
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        DeviceActionTile(
          icon = MiuixIcons.Copy,
          label = stringResource(R.string.set_device_button_get_uuid),
          onClick = onCopyId,
          modifier = Modifier.weight(1f),
        )
        DeviceActionTile(
          icon = MiuixIcons.Delete,
          label = stringResource(R.string.set_device_button_delete),
          onClick = onDelete,
          destructive = true,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun DeviceActionTile(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  destructive: Boolean = false,
) {
  val contentColor = if (destructive) MiuixTheme.colorScheme.error else MiuixTheme.colorScheme.onSurface
  val backgroundColor = if (destructive) {
    MiuixTheme.colorScheme.error.copy(alpha = 0.1f)
  } else {
    MiuixTheme.colorScheme.surfaceContainer
  }
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(backgroundColor)
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(9.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = contentColor,
      modifier = Modifier.size(21.dp),
    )
    Text(
      text = label,
      fontSize = 14.sp,
      color = contentColor,
      maxLines = 1,
    )
  }
}

@Composable
private fun DeviceEditorDialog(
  device: Device,
  onDismiss: () -> Unit,
  onSave: (Device) -> Unit,
) {
  var name by remember(device.uuid) { mutableStateOf(device.name) }
  var address by remember(device.uuid) { mutableStateOf(device.address) }
  var scanning by remember(device.uuid) { mutableStateOf(false) }
  var scanMessage by remember(device.uuid) { mutableStateOf("") }
  var scanResults by remember(device.uuid) { mutableStateOf<List<String>>(emptyList()) }
  var maxSize by remember(device.uuid) { mutableIntStateOf(device.maxSize) }
  var maxFps by remember(device.uuid) { mutableIntStateOf(device.maxFps) }
  var maxVideoBit by remember(device.uuid) { mutableIntStateOf(device.maxVideoBit) }
  var isAudio by remember(device.uuid) { mutableStateOf(device.isAudio) }
  var clipboardSync by remember(device.uuid) { mutableStateOf(device.clipboardSync) }
  var nightModeSync by remember(device.uuid) { mutableStateOf(device.nightModeSync) }
  var defaultFull by remember(device.uuid) { mutableStateOf(device.defaultFull) }
  var useH265 by remember(device.uuid) { mutableStateOf(device.useH265) }
  var useOpus by remember(device.uuid) { mutableStateOf(device.useOpus) }
  val scope = rememberCoroutineScope()
  val context = LocalContext.current
  WindowDialog(
    show = true,
    title = stringResource(if (device.address.isBlank()) R.string.title_add_device else R.string.title_edit_device),
    onDismissRequest = onDismiss,
  ) {
    Column(
      modifier = Modifier
        .heightIn(max = 540.dp)
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      TextField(
        label = stringResource(R.string.add_device_name),
        value = name,
        onValueChange = { name = it },
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        TextField(
          label = stringResource(R.string.add_device_address),
          value = address,
          onValueChange = { address = it.trim() },
          modifier = Modifier.weight(1f),
        )
        Box(
          modifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
              if (scanning) MiuixTheme.colorScheme.primary.copy(alpha = 0.55f)
              else MiuixTheme.colorScheme.primary
            )
            .clickable(enabled = !scanning) {
              scanning = true
              scanMessage = context.getString(R.string.scan_scanning_lan)
              scanResults = emptyList()
              scope.launch {
                val results = withContext(Dispatchers.IO) { PublicTools.scanAddress() }
                scanResults = results
                scanMessage = if (results.isEmpty()) context.getString(R.string.scan_none) else context.getString(R.string.scan_found, results.size)
                scanning = false
              }
            },
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = MiuixIcons.Scan,
            contentDescription = stringResource(R.string.cd_scan_lan),
            tint = MiuixTheme.colorScheme.onPrimary,
            modifier = Modifier.size(24.dp),
          )
        }
      }
      if (scanMessage.isNotEmpty()) {
        Text(
          text = scanMessage,
          color = if (scanResults.isEmpty()) MiuixTheme.colorScheme.onSurfaceVariantSummary
          else MiuixTheme.colorScheme.primary,
          fontSize = 12.sp,
        )
      }
      scanResults.take(6).forEach { scanned ->
        TextButton(
          text = scanned,
          onClick = {
            address = scanned
            scanMessage = context.getString(R.string.scan_filled, scanned)
            scanResults = emptyList()
          },
          modifier = Modifier.fillMaxWidth(),
        )
      }
      EditorSectionTitle(stringResource(R.string.set_default))
      OptionSelector(
        title = stringResource(R.string.option_max_size),
        summary = stringResource(R.string.option_max_size_detail),
        options = listOf(stringResource(R.string.option_max_size_original), "2560", "1920", "1600", "1280", "1024", "800"),
        selectedIndex = listOf(0, 2560, 1920, 1600, 1280, 1024, 800).indexOf(maxSize).coerceAtLeast(0),
        onSelected = { maxSize = listOf(0, 2560, 1920, 1600, 1280, 1024, 800)[it] },
      )
      OptionSelector(
        title = stringResource(R.string.option_max_fps),
        summary = stringResource(R.string.option_max_fps_detail),
        options = listOf("90", "60", "40", "30", "20", "10"),
        selectedIndex = listOf(90, 60, 40, 30, 20, 10).indexOf(maxFps).coerceAtLeast(0),
        onSelected = { maxFps = listOf(90, 60, 40, 30, 20, 10)[it] },
      )
      OptionSelector(
        title = stringResource(R.string.option_max_video_bit),
        summary = stringResource(R.string.option_max_video_bit_detail),
        options = listOf("12", "8", "4", "2", "1"),
        selectedIndex = listOf(12, 8, 4, 2, 1).indexOf(maxVideoBit).coerceAtLeast(0),
        onSelected = { maxVideoBit = listOf(12, 8, 4, 2, 1)[it] },
      )
      SwitchPreference(
        title = stringResource(R.string.option_is_audio),
        summary = stringResource(R.string.option_is_audio_detail),
        checked = isAudio,
        onCheckedChange = { isAudio = it },
      )
      SwitchPreference(
        title = stringResource(R.string.option_clipboard_sync),
        summary = stringResource(R.string.option_clipboard_sync_detail),
        checked = clipboardSync,
        onCheckedChange = { clipboardSync = it },
      )
      SwitchPreference(
        title = stringResource(R.string.option_night_mode_sync),
        summary = stringResource(R.string.option_night_mode_sync_detail),
        checked = nightModeSync,
        onCheckedChange = { nightModeSync = it },
      )
      SwitchPreference(
        title = stringResource(R.string.option_default_full),
        summary = stringResource(R.string.option_default_full_detail),
        checked = defaultFull,
        onCheckedChange = { defaultFull = it },
      )
      SwitchPreference(
        title = stringResource(R.string.option_use_h265),
        summary = stringResource(R.string.option_use_h265_detail),
        checked = useH265,
        onCheckedChange = { useH265 = it },
      )
      SwitchPreference(
        title = stringResource(R.string.option_use_opus),
        summary = stringResource(R.string.option_use_opus_detail),
        checked = useOpus,
        onCheckedChange = { useOpus = it },
      )
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        TextButton(
          text = stringResource(R.string.cancel),
          onClick = onDismiss,
          modifier = Modifier.weight(1f),
        )
        TextButton(
          text = stringResource(R.string.add_device_button),
          onClick = {
            val updated = Device(device.uuid).also {
              Device.copyDevice(device, it)
              it.name = name
              it.address = address
              it.maxSize = maxSize
              it.maxFps = maxFps
              it.maxVideoBit = maxVideoBit
              it.isAudio = isAudio
              it.clipboardSync = clipboardSync
              it.nightModeSync = nightModeSync
              it.defaultFull = defaultFull
              it.useH265 = useH265
              it.useOpus = useOpus
            }
            onSave(updated)
          },
          modifier = Modifier.weight(1f),
          colors = ButtonDefaults.textButtonColorsPrimary(),
        )
      }
    }
  }
}

@Composable
private fun EditorSectionTitle(title: String) {
  Text(
    text = title,
    fontSize = 13.sp,
    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
    modifier = Modifier.padding(top = 4.dp, start = 4.dp),
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OptionSelector(
  title: String,
  summary: String,
  options: List<String>,
  selectedIndex: Int,
  onSelected: (Int) -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .background(MiuixTheme.colorScheme.surfaceContainer)
      .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = title,
        fontSize = 17.sp,
        fontWeight = FontWeight.Medium,
        color = MiuixTheme.colorScheme.onSurface,
      )
      Text(
        text = summary,
        fontSize = 13.sp,
        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
      )
    }
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      options.forEachIndexed { index, option ->
        val selected = index == selectedIndex
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
              if (selected) MiuixTheme.colorScheme.primary
              else MiuixTheme.colorScheme.surface
            )
            .clickable { onSelected(index) }
            .padding(horizontal = 14.dp, vertical = 8.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = option,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            color = if (selected) MiuixTheme.colorScheme.onPrimary
            else MiuixTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}

@Composable
private fun HeroCard(
  deviceCount: Int,
  onlineCount: Int,
  overlayAllowed: Boolean,
  onGrantOverlay: () -> Unit,
  onPair: () -> Unit,
  onAdd: () -> Unit,
) {
  Card(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            Icons.Rounded.DevicesOther,
            contentDescription = null,
            tint = MiuixTheme.colorScheme.primary,
            modifier = Modifier.size(30.dp),
          )
        }
        Spacer(Modifier.size(14.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(if (deviceCount == 0) R.string.hero_connect_first else R.string.hero_screencast),
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text = if (deviceCount == 0) stringResource(R.string.hero_connect_first_sub) else stringResource(R.string.hero_stats, onlineCount, deviceCount),
            fontSize = 14.sp,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            modifier = Modifier.padding(top = 2.dp),
          )
        }
      }
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        TextButton(
          text = stringResource(R.string.action_pair),
          onClick = onPair,
          modifier = Modifier.weight(1f),
          colors = ButtonDefaults.textButtonColorsPrimary(),
        )
        TextButton(
          text = stringResource(R.string.action_add),
          onClick = onAdd,
          modifier = Modifier.weight(1f),
        )
      }
      if (!overlayAllowed) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = stringResource(R.string.overlay_missing),
            color = MiuixTheme.colorScheme.error,
            fontSize = 13.sp,
          )
          TextButton(
            text = stringResource(R.string.main_float_permission_button),
            onClick = onGrantOverlay,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.textButtonColorsPrimary(),
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DeviceCard(
  device: Device,
  expanded: Boolean,
  onExpand: () -> Unit,
  onInfo: () -> Unit,
  onToggle: (String, Boolean) -> Unit,
  onStart: () -> Unit,
) {
  val connectionText = when (device.connection) {
    0 -> stringResource(R.string.status_checking)
    1 -> stringResource(R.string.status_online)
    else -> stringResource(R.string.status_offline)
  }
  val connectionColor = when (device.connection) {
    0 -> MiuixTheme.colorScheme.primary
    1 -> Color(0xFF2E9D63)
    else -> MiuixTheme.colorScheme.onSurfaceVariantSummary
  }
  val icon = Icons.Rounded.Smartphone

  Card(modifier = Modifier.animateContentSize()) {
    Column {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier
            .weight(1f)
            .combinedClickable(onClick = onStart, onLongClick = onInfo)
            .padding(start = 16.dp, top = 15.dp, bottom = 15.dp, end = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(28.dp),
            tint = MiuixTheme.colorScheme.primary,
          )
          Spacer(Modifier.size(13.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = device.name.ifBlank { device.address },
              fontSize = 18.sp,
              fontWeight = FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .padding(end = 6.dp)
                  .size(7.dp)
                  .clip(RoundedCornerShape(50))
                  .then(Modifier.background(connectionColor)),
              )
              Text(
                text = connectionText,
                fontSize = 13.sp,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                maxLines = 1,
              )
            }
          }
        }
        IconButton(onClick = onExpand) {
          Icon(
            Icons.Rounded.ExpandMore,
            contentDescription = stringResource(R.string.cd_device_settings),
            modifier = Modifier
              .size(24.dp)
              .rotate(if (expanded) 180f else 0f),
            tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
          )
        }
        Spacer(Modifier.size(6.dp))
      }

      AnimatedVisibility(
        visible = expanded,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
      ) {
        Column {
          // 本地状态先行，保证开关颜色立即跟随点击；外部数据变化时再同步回来
          var audioOn by remember(device.uuid) { mutableStateOf(device.isAudio) }
          var fullOn by remember(device.uuid) { mutableStateOf(device.defaultFull) }
          LaunchedEffect(device.isAudio) { audioOn = device.isAudio }
          LaunchedEffect(device.defaultFull) { fullOn = device.defaultFull }
          SwitchPreference(
            title = stringResource(R.string.option_is_audio),
            summary = stringResource(R.string.option_is_audio_detail),
            checked = audioOn,
            onCheckedChange = {
              audioOn = it
              onToggle("audio", it)
            },
          )
          SwitchPreference(
            title = stringResource(R.string.option_default_full),
            summary = stringResource(R.string.option_default_full_detail),
            checked = fullOn,
            onCheckedChange = {
              fullOn = it
              onToggle("full", it)
            },
          )
          Spacer(Modifier.height(6.dp))
        }
      }
    }
  }
}

@Composable
private fun EmptyDeviceCard(onAdd: () -> Unit) {
  Card(modifier = Modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        Icons.Rounded.DevicesOther,
        contentDescription = null,
        modifier = Modifier.size(40.dp),
        tint = MiuixTheme.colorScheme.primary,
      )
      Text(text = stringResource(R.string.empty_title), fontWeight = FontWeight.Medium)
      Text(
        text = stringResource(R.string.empty_sub),
        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
      )
      TextButton(
        text = stringResource(R.string.action_add),
        onClick = onAdd,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.textButtonColorsPrimary(),
      )
    }
  }
}
