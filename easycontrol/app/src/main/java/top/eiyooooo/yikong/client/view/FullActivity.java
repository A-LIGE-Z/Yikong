package top.eiyooooo.yikong.client.view;

import android.content.pm.ActivityInfo;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.Build;
import android.text.InputType;
import android.util.DisplayMetrics;
import android.util.Pair;
import android.view.Display;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.activity.OnBackPressedCallback;

import top.eiyooooo.yikong.helper.PublicTools;
import top.eiyooooo.yikong.R;
import top.eiyooooo.yikong.client.Client;
import top.eiyooooo.yikong.databinding.ActivityFullBinding;
import top.eiyooooo.yikong.entity.AppData;
import top.eiyooooo.yikong.ui.SessionControlsView;

public class FullActivity extends ComponentActivity implements SensorEventListener {
  private ClientView clientView;
  private ActivityFullBinding fullActivity;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    AppData.init(this);
    PublicTools.setLocale(this);
    getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
      @Override
      public void handleOnBackPressed() {
        Toast.makeText(AppData.main, getString(R.string.error_refused_back), Toast.LENGTH_SHORT).show();
      }
    });
    fullActivity = ActivityFullBinding.inflate(this.getLayoutInflater());
    setContentView(fullActivity.getRoot());
    Client client;
    try {
      client = Client.allClient.get(getIntent().getIntExtra("index", 0));
      if (client.isClosed()) throw new Exception();
      if (client.clientView.textureView.getParent() != null) client.clientView.hide(false);
    } catch (Exception ignored) {
      finish();
      return;
    }
    clientView = client.clientView;
    clientView.setFullView(this);
    // 监听
    setButtonListener();
    setKeyEvent();
    fullActivity.textureViewLayout.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom)->{
      if (left == oldLeft && top == oldTop && right == oldRight && bottom == oldBottom) return;
      updateMaxSize();
    });
    // 更新textureView（若仍挂在其它父容器上，先安全解绑，避免 child already has a parent 崩溃）
    if (clientView.textureView.getParent() instanceof ViewGroup) {
      ((ViewGroup) clientView.textureView.getParent()).removeView(clientView.textureView);
    }
    fullActivity.textureViewLayout.addView(clientView.textureView, 0);
    setNavBarHide(AppData.setting.getDefaultShowNavBar());
    // 页面自动旋转
    if (AppData.sensorManager != null) {
      AppData.sensorManager.registerListener(this, AppData.sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER), SensorManager.SENSOR_DELAY_NORMAL);
    }
  }

  public Pair<Integer, Integer> fullMaxSize;

  private void updateMaxSize() {
    if (clientView == null) return;
    fullMaxSize = new Pair<>(fullActivity.textureViewLayout.getMeasuredWidth(), fullActivity.textureViewLayout.getMeasuredHeight());
    clientView.updateMaxSize(fullMaxSize);
  }

  @Override
  protected void onPause() {
    if (AppData.sensorManager != null) AppData.sensorManager.unregisterListener(this);
    if (clientView == null) {
      super.onPause();
      return;
    }
    if (isChangingConfigurations()) {
      if (clientView.textureView.getParent() == fullActivity.textureViewLayout) {
        fullActivity.textureViewLayout.removeView(clientView.textureView);
      }
    } else if (AppData.setting != null) {
      if (AppData.setting.getFullToMiniOnExit()) clientView.changeToMini(2);
      else clientView.changeToSmall();
    }
    super.onPause();
  }

  @Override
  protected void onResume() {
    super.onResume();
    if (AppData.setting != null && AppData.setting.getSetFullScreen()) PublicTools.setFullScreen(this);
  }

  @Override
  public void onWindowFocusChanged(boolean hasFocus) {
    super.onWindowFocusChanged(hasFocus);
    // 从弹窗/通知返回后系统栏会重新出现，重新隐藏保证全屏状态
    if (hasFocus && AppData.setting != null && AppData.setting.getSetFullScreen()) {
      PublicTools.setFullScreen(this);
    }
  }

  public void hide() {
    try {
      if (clientView != null) {
        if (clientView.textureView.getParent() == fullActivity.textureViewLayout) {
          fullActivity.textureViewLayout.removeView(clientView.textureView);
        }
        clientView.setFullView(null);
      }
      clientView = null;
      finish();
    } catch (Exception ignored) {
    }
  }

  // 设置按钮监听
  private void setButtonListener() {
    fullActivity.buttonRotate.setOnClickListener(v -> clientView.controlPacket.sendRotateEvent());
    fullActivity.buttonBack.setOnClickListener(v -> clientView.controlPacket.sendKeyEvent(4, 0, -1));
    fullActivity.buttonHome.setOnClickListener(v -> clientView.controlPacket.sendKeyEvent(3, 0, -1));
    fullActivity.buttonSwitch.setOnClickListener(v -> clientView.controlPacket.sendKeyEvent(187, 0, -1));
    fullActivity.buttonMore.setOnClickListener(v -> {
      changeBarView();
      barViewTimer();
    });
    fullActivity.barView.bind(new SessionControlsView.Actions() {
      @Override
      public void onResetLocation() {
      }

      @Override
      public void onToggleNavBar() {
        setNavBarHide(fullActivity.navBar.getVisibility() == View.GONE);
        barViewTimer();
      }

      @Override
      public void onMinimize() {
        clientView.changeToMini(0);
      }

      @Override
      public void onFullScreen() {
      }

      @Override
      public void onExitFullScreen() {
        clientView.changeToSmall();
      }

      @Override
      public void onRotate() {
        clientView.controlPacket.sendRotateEvent();
        barViewTimer();
      }

      @Override
      public void onToggleLight() {
        if (clientView.lightState) {
          clientView.controlPacket.sendLightEvent(Display.STATE_UNKNOWN);
          clientView.lightState = false;
        } else {
          clientView.controlPacket.sendLightEvent(Display.STATE_ON);
          clientView.lightState = true;
        }
        updateControlsState();
        barViewTimer();
      }

      @Override
      public void onPower() {
        clientView.controlPacket.sendPowerEvent();
        barViewTimer();
      }

      @Override
      public void onToggleOrientationLock() {
        lockOrientation = !lockOrientation;
        updateControlsState();
        barViewTimer();
      }

      @Override
      public void onClose() {
        clientView.onClose.run();
      }
    }, SessionControlsView.Variant.FULL);
    updateControlsState();
  }

  // 导航栏隐藏
  private void setNavBarHide(boolean isShow) {
    fullActivity.navBar.setVisibility(isShow ? View.VISIBLE : View.GONE);
    updateControlsState();
  }

  private void updateControlsState() {
    fullActivity.barView.updateState(
      clientView.lightState,
      fullActivity.navBar.getVisibility() == View.VISIBLE,
      lockOrientation
    );
  }

  private void changeBarView() {
    if (clientView == null) return;
    boolean toShowView = fullActivity.barView.getVisibility() == View.GONE;
    boolean isLandscape = lastOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE || lastOrientation == ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE;
    clientView.viewAnim(fullActivity.barView, toShowView, 0, PublicTools.dp2px(40f) * (isLandscape ? -1 : 1), (isStart -> {
      if (isStart && toShowView) fullActivity.barView.setVisibility(View.VISIBLE);
      else if (!isStart && !toShowView) fullActivity.barView.setVisibility(View.GONE);
    }));
  }

  private Thread barViewTimerThread = null;
  private void barViewTimer() {
    if (barViewTimerThread != null) barViewTimerThread.interrupt();
    barViewTimerThread = new Thread(() -> {
      try {
        Thread.sleep(2000);
        AppData.uiHandler.post(() -> {
          if (fullActivity.barView.getVisibility() == View.VISIBLE) changeBarView();
        });
      } catch (InterruptedException ignored) {
      }
    });
    barViewTimerThread.start();
  }

  private boolean lockOrientation = false;
  private int lastOrientation = -1;

  @Override
  public void onSensorChanged(SensorEvent sensorEvent) {
    if (lockOrientation || Sensor.TYPE_ACCELEROMETER != sensorEvent.sensor.getType()) return;
    if (isFinishing() || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && isDestroyed())) return;
    float[] values = sensorEvent.values;
    float x = values[0];
    float y = values[1];
    int newOrientation = lastOrientation;

    if (x > -3 && x < 3 && y >= 4.5) newOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
    else if (y > -3 && y < 3 && x >= 4.5) newOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;
    else if (y > -3 && y < 3 && x <= -4.5) newOrientation = ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE;
    else if (x > -3 && x < 3 && y <= -4.5) newOrientation = ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT;

    if (lastOrientation != newOrientation) {
      lastOrientation = newOrientation;
      try {
        setRequestedOrientation(newOrientation);
      } catch (Exception ignored) {
      }
    }
  }

  @Override
  public void onAccuracyChanged(Sensor sensor, int i) {

  }

  // 设置键盘监听
  private void setKeyEvent() {
    fullActivity.editText.requestFocus();
    fullActivity.editText.setInputType(InputType.TYPE_NULL);
    fullActivity.editText.setOnKeyListener((v, keyCode, event) -> {
      if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode != KeyEvent.KEYCODE_VOLUME_UP && keyCode != KeyEvent.KEYCODE_VOLUME_DOWN) {
        clientView.controlPacket.sendKeyEvent(event.getKeyCode(), event.getMetaState(), 0);
        return true;
      }
      return false;
    });
  }
}
