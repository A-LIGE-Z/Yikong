package top.eiyooooo.yikong.helper;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;

import top.eiyooooo.yikong.client.Client;
import top.eiyooooo.yikong.entity.AppData;
import top.eiyooooo.yikong.entity.Device;

public class MyBroadcastReceiver extends BroadcastReceiver {
  public static final String ACTION_CONFIGURATION_CHANGED = "android.intent.action.CONFIGURATION_CHANGED";

  private ConnectHelper connectHelper;

  @SuppressLint("UnspecifiedRegisterReceiverFlag")
  public void register(Context context) {
    IntentFilter filter = new IntentFilter(ACTION_CONFIGURATION_CHANGED);
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      context.registerReceiver(this, filter, Context.RECEIVER_NOT_EXPORTED);
    } else {
      context.registerReceiver(this, filter);
    }
  }

  public void unRegister(Context context) {
    context.unregisterReceiver(this);
  }

  @Override
  public void onReceive(Context context, Intent intent) {
    if (ACTION_CONFIGURATION_CHANGED.equals(intent.getAction())) handleConfigurationChanged();
  }

  public void handleConfigurationChanged() {
    int nightMode = AppData.uiModeManager.getNightMode();
    if (nightMode == AppData.nightMode) return;
    for (Client client : Client.allClient) {
      if (client.clientView.device.nightModeSync) {
        client.controlPacket.sendNightModeEvent(nightMode);
      }
    }
    AppData.nightMode = nightMode;
  }

  public void setConnectHelper(ConnectHelper connectHelper) {
    this.connectHelper = connectHelper;
  }

  public void handleReconnect(Device device) {
    ConnectHelper.show(connectHelper, device.uuid);
  }
}
