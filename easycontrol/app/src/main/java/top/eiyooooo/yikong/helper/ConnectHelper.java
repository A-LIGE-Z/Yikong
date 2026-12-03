package top.eiyooooo.yikong.helper;

import android.app.Dialog;
import android.content.Context;
import android.graphics.PixelFormat;
import android.os.Build;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import java.util.Objects;

import top.eiyooooo.yikong.R;
import top.eiyooooo.yikong.entity.AppData;
import top.eiyooooo.yikong.ui.ReconnectPanelView;

public class ConnectHelper {
  public static boolean status;

  private final Context context;

  public ConnectHelper(Context context) {
    this.context = context;
  }

  public static void show(ConnectHelper connectHelper, String uuid) {
    if (connectHelper != null && status) {
      AppData.uiHandler.post(() -> connectHelper.showDialog(uuid));
    } else if (haveOverlayPermission()) {
      showOverlay(uuid);
    }
  }

  public void showDialog(String uuid) {
    Dialog dialog = new Dialog(context);
    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
    ReconnectPanelView panel = new ReconnectPanelView(context);
    panel.bind(
      context.getString(R.string.tip_reconnect),
      getCountdown(),
      () -> {
        DeviceRepository.startByUUID(uuid);
        dialog.dismiss();
      },
      dialog::dismiss
    );
    dialog.setContentView(panel);
    dialog.setCanceledOnTouchOutside(true);
    dialog.setCancelable(true);
    dialog.show();
    Window window = Objects.requireNonNull(dialog.getWindow());
    window.addFlags(WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED);
    window.setBackgroundDrawableResource(android.R.color.transparent);
    window.setLayout(
      ViewGroup.LayoutParams.MATCH_PARENT,
      ViewGroup.LayoutParams.WRAP_CONTENT
    );
  }

  public static void showOverlay(String uuid) {
    ReconnectPanelView panel = new ReconnectPanelView(AppData.main);
    int width = Math.min(
      AppData.main.getResources().getDisplayMetrics().widthPixels - PublicTools.dp2px(24f),
      PublicTools.dp2px(440f)
    );
    WindowManager.LayoutParams params = new WindowManager.LayoutParams(
      width,
      WindowManager.LayoutParams.WRAP_CONTENT,
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
        ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        : WindowManager.LayoutParams.TYPE_PHONE,
      WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
        | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
      PixelFormat.TRANSLUCENT
    );
    params.gravity = Gravity.CENTER;
    panel.bind(
      AppData.main.getString(R.string.tip_reconnect),
      getCountdown(),
      () -> {
        DeviceRepository.startByUUID(uuid);
        removeViewSafely(panel);
      },
      () -> removeViewSafely(panel)
    );
    AppData.windowManager.addView(panel, params);
  }

  private static int getCountdown() {
    try {
      return Integer.parseInt(AppData.setting.getCountdownTime());
    } catch (NumberFormatException ignored) {
      return 0;
    }
  }

  private static void removeViewSafely(View view) {
    if (view.isAttachedToWindow()) AppData.windowManager.removeView(view);
  }

  private static boolean haveOverlayPermission() {
    return Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
      ? Settings.canDrawOverlays(AppData.main)
      : PublicTools.checkOpNoThrow(AppData.main, "OP_SYSTEM_ALERT_WINDOW", 24);
  }
}
