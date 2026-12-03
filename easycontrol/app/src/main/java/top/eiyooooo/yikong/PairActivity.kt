package top.eiyooooo.yikong

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.eiyooooo.yikong.adb.AdbPairManager
import top.eiyooooo.yikong.entity.AppData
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
import top.yukonga.miuix.kmp.theme.MiuixTheme

class PairActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    AppData.init(this)
    PublicTools.setLocale(this)
    setContent {
      EasyControlTheme {
        PairScreen(onBack = { finish() })
      }
    }
  }
}

@Composable
private fun PairScreen(onBack: () -> Unit) {
  val scope = rememberCoroutineScope()
  val context = LocalContext.current
  val scrollBehavior = MiuixScrollBehavior()
  var ip by remember { mutableStateOf("") }
  var pairingPort by remember { mutableStateOf("") }
  var pairingCode by remember { mutableStateOf("") }
  var pairStatus by remember { mutableStateOf("") }
  var pairSuccess by remember { mutableStateOf(false) }
  var certName by remember { mutableStateOf(context.getString(R.string.pair_cert_generating)) }
  var certReady by remember { mutableStateOf(false) }

  androidx.compose.runtime.LaunchedEffect(Unit) {
    withContext(Dispatchers.IO) {
      runCatching { AdbPairManager.init() }
    }.onSuccess {
      certName = AdbPairManager.keyName
      certReady = true
    }.onFailure {
      certName = context.getString(R.string.pair_no_cert_reset)
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = stringResource(R.string.pair_title),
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
        bottom = innerPadding.calculateBottomPadding() + 24.dp,
      ),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Card(Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(stringResource(R.string.pair_prepare_title), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Text(
              stringResource(R.string.pair_prepare_desc),
              color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            )
            Text(stringResource(R.string.pair_step1))
            Text(stringResource(R.string.pair_step2))
            Text(stringResource(R.string.pair_step3))
          }
        }
      }

      item {
        Card(Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(stringResource(R.string.pair_device_title), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            TextField(label = stringResource(R.string.pair_ip), value = ip, onValueChange = { ip = it.trim() })
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              TextField(
                label = stringResource(R.string.pair_pairing_port_hint),
                value = pairingPort,
                onValueChange = { pairingPort = it.filter(Char::isDigit).take(5) },
                modifier = Modifier.weight(1f),
              )
              TextField(
                label = stringResource(R.string.pair_pairing_code_hint),
                value = pairingCode,
                onValueChange = { pairingCode = it.filter(Char::isDigit).take(6) },
                modifier = Modifier.weight(1f),
              )
            }
            if (pairStatus.isNotEmpty()) {
              Text(
                pairStatus,
                color = if (pairSuccess) MiuixTheme.colorScheme.primary
                else MiuixTheme.colorScheme.error,
              )
            }
            TextButton(
              text = stringResource(R.string.pair_start),
              onClick = {
                if (!certReady) {
                  PublicTools.logToast(context.getString(R.string.pair_cert_not_ready))
                  return@TextButton
                }
                if (ip.isBlank() || pairingPort.isBlank() || pairingCode.isBlank()) {
                  PublicTools.logToast(context.getString(R.string.pair_fill_all))
                  return@TextButton
                }
                scope.launch {
                  pairStatus = context.getString(R.string.pair_pairing_now)
                  pairStatus = withContext(Dispatchers.IO) {
                    runCatching {
                      AdbPairManager.INSTANCE.pair(ip, pairingPort.toInt(), pairingCode)
                    }.fold(
                      { pairSuccess = true; context.getString(R.string.pair_success_text) },
                      { pairSuccess = false; context.getString(R.string.pair_failed_text) },
                    )
                  }
                }
              },
              modifier = Modifier.fillMaxWidth(),
              colors = ButtonDefaults.textButtonColorsPrimary(),
              enabled = certReady,
            )
          }
        }
      }

      item {
        Card(Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Column(Modifier.weight(1f)) {
              Text(stringResource(R.string.pair_cert), fontWeight = FontWeight.Medium)
              Text(
                certName,
                fontSize = 13.sp,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
              )
            }
            TextButton(
              text = stringResource(R.string.pair_reset),
              onClick = {
                scope.launch {
                  certReady = false
                  certName = context.getString(R.string.pair_cert_generating)
                  withContext(Dispatchers.IO) { runCatching { AdbPairManager.regenerateKey() } }
                    .onSuccess {
                      certName = AdbPairManager.keyName
                      certReady = true
                    }
                    .onFailure { certName = context.getString(R.string.pair_no_cert_reset) }
                }
              },
            )
          }
        }
      }
    }
  }
}
