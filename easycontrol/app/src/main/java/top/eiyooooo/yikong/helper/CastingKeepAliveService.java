package top.eiyooooo.yikong.helper;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;

import top.eiyooooo.yikong.MainActivity;
import top.eiyooooo.yikong.R;
import top.eiyooooo.yikong.entity.AppData;

public final class CastingKeepAliveService extends Service {
  private static final String CHANNEL_ID = "casting_session";
  private static final int NOTIFICATION_ID = 1001;

  private PowerManager.WakeLock wakeLock;
  private WifiManager.WifiLock wifiLock;

  public static void start(Context context) {
    Intent intent = new Intent(context, CastingKeepAliveService.class);
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent);
      else context.startService(intent);
    } catch (RuntimeException ignored) {
      // The casting session can still continue when an OEM blocks background service starts.
    }
  }

  public static void stop(Context context) {
    context.stopService(new Intent(context, CastingKeepAliveService.class));
  }

  @Override
  public void onCreate() {
    super.onCreate();
    createNotificationChannel();
  }

  @Override
  public int onStartCommand(Intent intent, int flags, int startId) {
    startForeground(NOTIFICATION_ID, createNotification());
    acquireLocks();
    return START_NOT_STICKY;
  }

  @Override
  public void onDestroy() {
    releaseLocks();
    super.onDestroy();
  }

  @Override
  public IBinder onBind(Intent intent) {
    return null;
  }

  private void createNotificationChannel() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
    NotificationChannel channel = new NotificationChannel(
      CHANNEL_ID,
      getString(R.string.keep_alive_channel),
      NotificationManager.IMPORTANCE_LOW
    );
    channel.setDescription(getString(R.string.keep_alive_description));
    channel.setShowBadge(false);
    getSystemService(NotificationManager.class).createNotificationChannel(channel);
  }

  private Notification createNotification() {
    Intent openIntent = new Intent(this, MainActivity.class);
    PendingIntent pendingIntent = PendingIntent.getActivity(
      this,
      0,
      openIntent,
      PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
    );
    Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
      ? new Notification.Builder(this, CHANNEL_ID)
      : new Notification.Builder(this);
    return builder
      .setSmallIcon(R.drawable.ic_notification)
      .setContentTitle(getString(R.string.keep_alive_title))
      .setContentText(getString(R.string.keep_alive_text))
      .setContentIntent(pendingIntent)
      .setOngoing(true)
      .setCategory(Notification.CATEGORY_SERVICE)
      .build();
  }

  private void acquireLocks() {
    if (wakeLock == null) {
      PowerManager powerManager = (PowerManager) getSystemService(POWER_SERVICE);
      wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "yikong:cast-session");
    }
    if (!wakeLock.isHeld()) wakeLock.acquire();

    if (wifiLock == null && AppData.wifiManager != null) {
      wifiLock = AppData.wifiManager.createWifiLock(
        WifiManager.WIFI_MODE_FULL_HIGH_PERF,
        "yikong:cast-wifi"
      );
      wifiLock.setReferenceCounted(false);
    }
    if (wifiLock != null && !wifiLock.isHeld()) wifiLock.acquire();
  }

  private void releaseLocks() {
    if (wifiLock != null && wifiLock.isHeld()) wifiLock.release();
    if (wakeLock != null && wakeLock.isHeld()) wakeLock.release();
  }
}
