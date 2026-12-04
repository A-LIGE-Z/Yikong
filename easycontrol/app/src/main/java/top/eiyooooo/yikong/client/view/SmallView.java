package top.eiyooooo.yikong.client.view;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Outline;
import android.graphics.PixelFormat;
import android.os.Build;
import android.text.InputType;
import android.util.DisplayMetrics;
import android.util.Pair;
import android.view.*;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import top.eiyooooo.yikong.client.Client;
import top.eiyooooo.yikong.client.ControlPacket;
import top.eiyooooo.yikong.entity.AppData;
import top.eiyooooo.yikong.helper.PublicTools;
import top.eiyooooo.yikong.R;
import top.eiyooooo.yikong.databinding.ModuleSmallViewBinding;
import top.eiyooooo.yikong.ui.SessionControlsView;

public class SmallView extends ViewOutlineProvider {
  private final ClientView clientView;
  private final SharedPreferences.OnSharedPreferenceChangeListener topBarPrefListener = (prefs, key) -> {
    if ("hideTopBar".equals(key) || "smallWindowShadow".equals(key)) AppData.uiHandler.post(this::applyWindowAppearance);
  };
  private boolean topBarPrefRegistered = false;
  private static int statusBarHeight = 0;
  private boolean LocalIsPortrait() {
    return AppData.main.getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT;
  }
  private boolean LastLocalIsPortrait;
  private boolean RemoteIsPortrait = true;
  private int InitSize = 0;
  private boolean InitPos = false;
  int longEdge;
  int shortEdge;

  // 悬浮窗
  private final ModuleSmallViewBinding smallView = ModuleSmallViewBinding.inflate(LayoutInflater.from(AppData.main));
  private final WindowManager.LayoutParams smallViewParams =
    new WindowManager.LayoutParams(
      WindowManager.LayoutParams.WRAP_CONTENT,
      WindowManager.LayoutParams.WRAP_CONTENT,
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE,
      LayoutParamsFlagFocus,
      PixelFormat.TRANSLUCENT
    );

  private static final int LayoutParamsFlagFocus = WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED;
  private static final int LayoutParamsFlagNoFocus = WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED;

  public SmallView(ClientView clientView) {
    this.clientView = clientView;
    smallViewParams.gravity = Gravity.START | Gravity.TOP;
    // 设置默认导航栏状态
    setNavBarHide(AppData.setting.getDefaultShowNavBar());
    // 获取屏幕宽高
    DisplayMetrics displayMetrics = AppData.main.getResources().getDisplayMetrics();
    int screenWidth = displayMetrics.widthPixels;
    int screenHeight = displayMetrics.heightPixels + statusBarHeight;
    longEdge = Math.max(screenWidth, screenHeight);
    shortEdge = Math.min(screenWidth, screenHeight);
    // 设置默认大小
    if (clientView.device.small_p_p_width == 0 || clientView.device.small_p_p_height == 0
            || clientView.device.small_p_l_width == 0 || clientView.device.small_p_l_height == 0
            || clientView.device.small_l_p_width == 0 || clientView.device.small_l_p_height == 0
            || clientView.device.small_l_l_width == 0 || clientView.device.small_l_l_height == 0) {
      clientView.device.small_p_p_width = shortEdge * 4 / 5;
      clientView.device.small_p_p_height = longEdge * 4 / 5;
      clientView.device.small_p_l_width = shortEdge * 4 / 5;
      clientView.device.small_p_l_height = longEdge * 4 / 5;
      clientView.device.small_l_p_width = longEdge * 4 / 5;
      clientView.device.small_l_p_height = shortEdge * 4 / 5;
      clientView.device.small_l_l_width = longEdge * 4 / 5;
      clientView.device.small_l_l_height = shortEdge * 4 / 5;
    }
    // 设置监听控制
    setFloatVideoListener();
    setReSizeListener();
    setBarListener();
    // 设置窗口监听
    smallView.textureViewLayout.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
      if (right == 0 || bottom == 0) return;
      InitSize++;
      if (InitSize < 2) return;

      if (clientView.device.small_p_p_x == 0 && clientView.device.small_p_p_y == 0 && right < bottom && LocalIsPortrait()) {
        clientView.updateMaxSize(new Pair<>(clientView.device.small_p_p_width, clientView.device.small_p_p_height));
        ViewGroup.LayoutParams layoutParams = clientView.textureView.getLayoutParams();
        smallViewParams.x = clientView.device.small_p_p_x = (shortEdge - layoutParams.width) / 2;
        smallViewParams.y = clientView.device.small_p_p_y = (longEdge - layoutParams.height) / 2;
        AppData.windowManager.updateViewLayout(smallView.getRoot(), smallViewParams);
        InitPos = true;
        return;
      }
      if (clientView.device.small_p_l_x == 0 && clientView.device.small_p_l_y == 0 && right > bottom && LocalIsPortrait()) {
        clientView.updateMaxSize(new Pair<>(clientView.device.small_p_l_width, clientView.device.small_p_l_height));
        ViewGroup.LayoutParams layoutParams = clientView.textureView.getLayoutParams();
        smallViewParams.x = clientView.device.small_p_l_x = (shortEdge - layoutParams.width) / 2;
        smallViewParams.y = clientView.device.small_p_l_y = (longEdge - layoutParams.height) / 2;
        AppData.windowManager.updateViewLayout(smallView.getRoot(), smallViewParams);
        InitPos = true;
        return;
      }
      if (clientView.device.small_l_p_x == 0 && clientView.device.small_l_p_y == 0 && right < bottom && !LocalIsPortrait()) {
        clientView.updateMaxSize(new Pair<>(clientView.device.small_l_p_width, clientView.device.small_l_p_height));
        ViewGroup.LayoutParams layoutParams = clientView.textureView.getLayoutParams();
        smallViewParams.x = clientView.device.small_l_p_x = (longEdge - layoutParams.width) / 2;
        smallViewParams.y = clientView.device.small_l_p_y = (shortEdge - layoutParams.height) / 2;
        AppData.windowManager.updateViewLayout(smallView.getRoot(), smallViewParams);
        InitPos = true;
        return;
      }
      if (clientView.device.small_l_l_x == 0 && clientView.device.small_l_l_y == 0 && right > bottom && !LocalIsPortrait()) {
        clientView.updateMaxSize(new Pair<>(clientView.device.small_l_l_width, clientView.device.small_l_l_height));
        ViewGroup.LayoutParams layoutParams = clientView.textureView.getLayoutParams();
        smallViewParams.x = clientView.device.small_l_l_x = (longEdge - layoutParams.width) / 2;
        smallViewParams.y = clientView.device.small_l_l_y = (shortEdge - layoutParams.height) / 2;
        AppData.windowManager.updateViewLayout(smallView.getRoot(), smallViewParams);
        InitPos = true;
        return;
      }

      boolean LocalIsPortrait = LocalIsPortrait();
      if (!InitPos || right < bottom != RemoteIsPortrait || LocalIsPortrait != LastLocalIsPortrait) {
        InitPos = true;
        LastLocalIsPortrait = LocalIsPortrait;
        if (right < bottom) {
          if (LocalIsPortrait) {
            smallViewParams.x = clientView.device.small_p_p_x;
            smallViewParams.y = clientView.device.small_p_p_y;
            clientView.updateMaxSize(new Pair<>(clientView.device.small_p_p_width, clientView.device.small_p_p_height));
          } else {
            smallViewParams.x = clientView.device.small_l_p_x;
            smallViewParams.y = clientView.device.small_l_p_y;
            clientView.updateMaxSize(new Pair<>(clientView.device.small_l_p_width, clientView.device.small_l_p_height));
          }
        } else {
          if (LocalIsPortrait) {
            smallViewParams.x = clientView.device.small_p_l_x;
            smallViewParams.y = clientView.device.small_p_l_y;
            clientView.updateMaxSize(new Pair<>(clientView.device.small_p_l_width, clientView.device.small_p_l_height));
          } else {
            smallViewParams.x = clientView.device.small_l_l_x;
            smallViewParams.y = clientView.device.small_l_l_y;
            clientView.updateMaxSize(new Pair<>(clientView.device.small_l_l_width, clientView.device.small_l_l_height));
          }
        }
        AppData.windowManager.updateViewLayout(smallView.getRoot(), smallViewParams);
      }
      RemoteIsPortrait = right < bottom;
    });
    // 设置窗口大小
    clientView.updateMaxSize(new Pair<>(shortEdge * 4 / 5, shortEdge * 4 / 5));
    // 设置圆角
    smallView.getRoot().setOutlineProvider(this);
    smallView.getRoot().setClipToOutline(true);
    // 控制栏宽度与视频区域一致，避免展开控制栏时把悬浮窗撑大、右侧露出白边
    smallView.textureViewLayout.addOnLayoutChangeListener((v, l, t, r, b, oldL, oldT, oldR, oldB) -> {
      int width = r - l;
      if (width > 0) {
        // 控制栏保持紧凑比例，最宽不超过视频区域，避免撑大悬浮窗
        int desired = PublicTools.dp2px(188f);
        int barWidth = Math.min(width, desired);
        ViewGroup.LayoutParams lp = smallView.barView.getLayoutParams();
        if (lp.width != barWidth) {
          lp.width = barWidth;
          smallView.barView.setLayoutParams(lp);
        }
      }
    });
  }

  public void show() {
    // 初始化
    InitPos = false;
    smallView.barView.setVisibility(View.GONE);
    smallView.bar.setVisibility(View.VISIBLE);
    registerTopBarPreference();
    applyWindowAppearance();
    barTimer();
    // 设置监听
    bindControls();
    setKeyEvent(clientView.controlPacket);
    // 显示
    AppData.windowManager.addView(smallView.getRoot(), smallViewParams);
    smallView.textureViewLayout.addView(clientView.textureView, 0);
    clientView.viewAnim(smallView.getRoot(), true, 0, PublicTools.dp2px(40f), null);
  }

  public void hide() {
    try {
      unregisterTopBarPreference();
      if (barTimerThread != null) barTimerThread.interrupt();
      if (barViewTimerThread != null) barViewTimerThread.interrupt();
      smallView.textureViewLayout.removeView(clientView.textureView);
      AppData.windowManager.removeView(smallView.getRoot());
      clientView.updateDevice();
    } catch (Exception ignored) {
    }
  }

  // 设置焦点监听
  @SuppressLint("ClickableViewAccessibility")
  private void setFloatVideoListener() {
    smallView.getRoot().setOnTouchHandle(event -> {
      if (event.getAction() == MotionEvent.ACTION_OUTSIDE) {
        clientView.lastTouchIsInside = false;
        if (AppData.setting.getDefaultMiniOnOutside()) {
          if (Client.allClient.size() > 1) {
            new Thread(() -> {
              try {
                Thread.sleep(100);
                for (Client client : Client.allClient)
                  if (client.clientView.lastTouchIsInside) return;
                AppData.uiHandler.post(() -> clientView.changeToMini(1));
              } catch (InterruptedException ignored) {}
            }).start();
          }
          else clientView.changeToMini(1);
        }
        else if (smallViewParams.flags != LayoutParamsFlagNoFocus) {
          smallView.editText.clearFocus();
          smallViewParams.flags = LayoutParamsFlagNoFocus;
          AppData.windowManager.updateViewLayout(smallView.getRoot(), smallViewParams);
        }
        if (smallView.barView.getVisibility() == View.VISIBLE) {
          clientView.viewAnim(smallView.barView, false, 0, PublicTools.dp2px(-40f), (isStart -> {
            if (!isStart) smallView.barView.setVisibility(View.GONE);
          }));
        }
      } else {
        clientView.lastTouchIsInside = true;
        changeBar(1);
        barTimer();
        if (smallViewParams.flags != LayoutParamsFlagFocus) {
          smallView.editText.requestFocus();
          smallViewParams.flags = LayoutParamsFlagFocus;
          AppData.windowManager.updateViewLayout(smallView.getRoot(), smallViewParams);
        }
      }
    });
  }

  // 设置上横条监听控制
  private long lastBarClickTime = 0L;
  private Runnable pendingBarTap = null;

  @SuppressLint("ClickableViewAccessibility")
  private void setBarListener() {
    AtomicBoolean isFilp = new AtomicBoolean(false);
    AtomicInteger xx = new AtomicInteger();
    AtomicInteger yy = new AtomicInteger();
    AtomicInteger paramsX = new AtomicInteger();
    AtomicInteger paramsY = new AtomicInteger();
    smallView.bar.setOnTouchListener((v, event) -> {
      switch (event.getActionMasked()) {
        case MotionEvent.ACTION_DOWN: {
          xx.set((int) event.getRawX());
          yy.set((int) event.getRawY());
          paramsX.set(smallViewParams.x);
          paramsY.set(smallViewParams.y);
          isFilp.set(false);
          break;
        }
        case MotionEvent.ACTION_MOVE: {
          int x = (int) event.getRawX();
          int y = (int) event.getRawY();
          int flipX = x - xx.get();
          int flipY = y - yy.get();
          // 适配一些机器将点击视作小范围移动(小于50的圆内不做处理)
          if (!isFilp.get()) {
            if (flipX * flipX + flipY * flipY < 2500) return true;
            isFilp.set(true);
          }
          // 拖动限制，避免拖到状态栏
          if (y < statusBarHeight + 10) return true;
          // 更新
          smallViewParams.x = paramsX.get() + flipX;
          smallViewParams.y = paramsY.get() + flipY;

          if (RemoteIsPortrait) {
            if (LocalIsPortrait()) {
              clientView.device.small_p_p_x = smallViewParams.x;
              clientView.device.small_p_p_y = smallViewParams.y;
            } else {
              clientView.device.small_l_p_x = smallViewParams.x;
              clientView.device.small_l_p_y = smallViewParams.y;
            }
          } else {
            if (LocalIsPortrait()) {
              clientView.device.small_p_l_x = smallViewParams.x;
              clientView.device.small_p_l_y = smallViewParams.y;
            } else {
              clientView.device.small_l_l_x = smallViewParams.x;
              clientView.device.small_l_l_y = smallViewParams.y;
            }
          }
          AppData.windowManager.updateViewLayout(smallView.getRoot(), smallViewParams);
          break;
        }
        case MotionEvent.ACTION_UP:
          if (!isFilp.get()) {
            long now = System.currentTimeMillis();
            if (now - lastBarClickTime < 280 && pendingBarTap != null) {
              // 双击：调出工具栏，并取消等待中的单击穿透
              AppData.uiHandler.removeCallbacks(pendingBarTap);
              pendingBarTap = null;
              lastBarClickTime = 0L;
              changeBarView();
              barViewTimer();
            } else {
              // 单击：延迟 280ms 判定是否为双击；否则作为触摸穿透到被控端屏幕
              lastBarClickTime = now;
              final float rawX = event.getRawX();
              final float rawY = event.getRawY();
              pendingBarTap = () -> {
                pendingBarTap = null;
                sendTapToRemote(rawX, rawY);
              };
              AppData.uiHandler.postDelayed(pendingBarTap, 280);
            }
          }
          break;
      }
      return true;
    });
  }

  // 顶部工具条可设置“不可见但仍可点击/拖动”
  private void registerTopBarPreference() {
    if (!topBarPrefRegistered && AppData.setting != null) {
      AppData.setting.registerOnSharedPreferenceChangeListener(topBarPrefListener);
      topBarPrefRegistered = true;
    }
  }

  private void unregisterTopBarPreference() {
    if (topBarPrefRegistered && AppData.setting != null) {
      AppData.setting.unregisterOnSharedPreferenceChangeListener(topBarPrefListener);
      topBarPrefRegistered = false;
    }
  }

  private void applyWindowAppearance() {
    boolean hideBar = AppData.setting != null && AppData.setting.getHideTopBar();
    smallView.bar.setAlpha(hideBar ? 0f : 1f);
    boolean shadow = AppData.setting == null || AppData.setting.getSmallWindowShadow();
    float elevation = shadow ? PublicTools.dp2px(8f) : 0f;
    smallView.getRoot().setElevation(elevation);
    smallView.getRoot().setTranslationZ(0f);
    // 同步窗口 surfaceInsets，确保关闭阴影后窗口不再预留投影边距
    try {
      java.lang.reflect.Method m = WindowManager.LayoutParams.class.getMethod(
        "setSurfaceInsets", View.class, boolean.class, boolean.class);
      m.invoke(smallViewParams, smallView.getRoot(), true, false);
    } catch (Exception ignored) {
    }
    if (smallView.getRoot().getParent() != null) {
      try {
        AppData.windowManager.updateViewLayout(smallView.getRoot(), smallViewParams);
      } catch (Exception ignored) {
      }
    }
  }

  // 单击工具条时，把点击位置换算成视频坐标后发送到被控端，实现“穿透模拟点击”
  private void sendTapToRemote(float rawX, float rawY) {
    if (clientView == null || clientView.textureView == null) return;
    int width = clientView.textureView.getWidth();
    int height = clientView.textureView.getHeight();
    if (width <= 0 || height <= 0) return;
    int[] location = new int[2];
    clientView.textureView.getLocationOnScreen(location);
    float x = (rawX - location[0]) / (float) width;
    float y = (rawY - location[1]) / (float) height;
    x = Math.max(0f, Math.min(1f, x));
    y = Math.max(0f, Math.min(1f, y));
    clientView.controlPacket.sendTouchEvent(MotionEvent.ACTION_DOWN, 0, x, y, 0);
    clientView.controlPacket.sendTouchEvent(MotionEvent.ACTION_UP, 0, x, y, 60);
  }

  // 设置Miuix控制栏动作
  private void bindControls() {
    smallView.buttonBack.setOnClickListener(v -> clientView.controlPacket.sendKeyEvent(4, 0, -1));
    smallView.buttonHome.setOnClickListener(v -> clientView.controlPacket.sendKeyEvent(3, 0, -1));
    smallView.buttonSwitch.setOnClickListener(v -> clientView.controlPacket.sendKeyEvent(187, 0, -1));
    smallView.barView.bind(new SessionControlsView.Actions() {
      @Override
      public void onResetLocation() {
        resetLocation();
      }

      @Override
      public void onToggleNavBar() {
        setNavBarHide(smallView.navBar.getVisibility() == View.GONE);
        barViewTimer();
      }

      @Override
      public void onMinimize() {
        clientView.changeToMini(0);
        barViewTimer();
      }

      @Override
      public void onFullScreen() {
        clientView.changeToFull();
        barViewTimer();
      }

      @Override
      public void onExitFullScreen() {
        clientView.changeToSmall();
      }

      @Override
      public void onRotate() {
        clientView.controlPacket.sendRotateEvent();
        changeBarView();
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
      }

      @Override
      public void onClose() {
        clientView.updateDevice();
        clientView.onClose.run();
      }
    }, SessionControlsView.Variant.SMALL);
    updateControlsState();
  }

  private void resetLocation() {
    clientView.device.small_p_p_x = 0;
    clientView.device.small_p_p_y = 0;
    clientView.device.small_p_l_x = 0;
    clientView.device.small_p_l_y = 0;
    clientView.device.small_l_p_x = 0;
    clientView.device.small_l_p_y = 0;
    clientView.device.small_l_l_x = 0;
    clientView.device.small_l_l_y = 0;
    clientView.device.small_p_p_width = shortEdge * 4 / 5;
    clientView.device.small_p_p_height = longEdge * 4 / 5;
    clientView.device.small_p_l_width = shortEdge * 4 / 5;
    clientView.device.small_p_l_height = longEdge * 4 / 5;
    clientView.device.small_l_p_width = longEdge * 4 / 5;
    clientView.device.small_l_p_height = shortEdge * 4 / 5;
    clientView.device.small_l_l_width = longEdge * 4 / 5;
    clientView.device.small_l_l_height = shortEdge * 4 / 5;
    clientView.updateMaxSize(clientView.getMaxSize());
    barViewTimer();
  }

  // 导航栏隐藏
  private void setNavBarHide(boolean isShow) {
    smallView.navBar.setVisibility(isShow ? View.VISIBLE : View.GONE);
    updateControlsState();
  }

  private void updateControlsState() {
    smallView.barView.updateState(
      clientView.lightState,
      smallView.navBar.getVisibility() == View.VISIBLE,
      false
    );
  }

  private void changeBarView() {
    if (clientView == null) return;
    boolean toShowView = smallView.barView.getVisibility() == View.GONE;
    clientView.viewAnim(smallView.barView, toShowView, 0, PublicTools.dp2px(-40f), (isStart -> {
      if (isStart && toShowView) smallView.barView.setVisibility(View.VISIBLE);
      else if (!isStart && !toShowView) smallView.barView.setVisibility(View.GONE);
    }));
  }

  private void changeBar(int Show) {
    if (clientView == null) return;
    if (Show == 1 & smallView.bar.getVisibility() == View.VISIBLE) return;
    if (Show == -1 & smallView.bar.getVisibility() == View.GONE) return;
    boolean toShow = smallView.bar.getVisibility() == View.GONE;
    clientView.viewAnim(smallView.bar, toShow, 0, PublicTools.dp2px(-20f), (isStart -> {
      if (isStart && toShow) smallView.bar.setVisibility(View.VISIBLE);
      else if (!isStart && !toShow) smallView.bar.setVisibility(View.GONE);
    }));
  }

  private Thread barTimerThread = null;
  private void barTimer() {
    if (barTimerThread != null) barTimerThread.interrupt();
    barTimerThread = new Thread(() -> {
      try {
        Thread.sleep(10000);
        if (smallView.bar.getVisibility() == View.VISIBLE)
          AppData.uiHandler.post(() -> changeBar(0));
      } catch (InterruptedException ignored) {
      }
    });
    barTimerThread.start();
  }

  private Thread barViewTimerThread = null;
  private void barViewTimer() {
    if (barViewTimerThread != null) barViewTimerThread.interrupt();
    barViewTimerThread = new Thread(() -> {
      try {
        Thread.sleep(2000);
        if (smallView.barView.getVisibility() == View.VISIBLE)
          AppData.uiHandler.post(this::changeBarView);
      } catch (InterruptedException ignored) {
      }
    });
    barViewTimerThread.start();
  }

  // 设置悬浮窗大小拖动按钮监听控制
  @SuppressLint("ClickableViewAccessibility")
  private void setReSizeListener() {
    int minSize = PublicTools.dp2px(150f);
    smallView.reSize.setOnTouchListener((v, event) -> {
      if (!InitPos) return true;
      if (event.getActionMasked() == MotionEvent.ACTION_MOVE) {
        int sizeX = (int) (event.getRawX() - smallViewParams.x);
        int sizeY = (int) (event.getRawY() - smallViewParams.y);
        if (sizeX < minSize || sizeY < minSize) return true;

        clientView.updateMaxSize(new Pair<>(sizeX, sizeY));

        if (sizeX < sizeY) {
          if (LocalIsPortrait()) {
            clientView.device.small_p_p_width = sizeX;
            clientView.device.small_p_p_height = sizeY;
          } else {
            clientView.device.small_l_p_width = sizeX;
            clientView.device.small_l_p_height = sizeY;
          }
        } else {
          if (LocalIsPortrait()) {
            clientView.device.small_p_l_width = sizeX;
            clientView.device.small_p_l_height = sizeY;
          } else {
            clientView.device.small_l_l_width = sizeX;
            clientView.device.small_l_l_height = sizeY;
          }
        }
      }
      return true;
    });
  }

  // 设置键盘监听
  private void setKeyEvent(ControlPacket controlPacket) {
    smallView.editText.setInputType(InputType.TYPE_NULL);
    smallView.editText.setOnKeyListener((v, keyCode, event) -> {
      if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode != KeyEvent.KEYCODE_VOLUME_UP && keyCode != KeyEvent.KEYCODE_VOLUME_DOWN) {
        controlPacket.sendKeyEvent(event.getKeyCode(), event.getMetaState(), 0);
        return true;
      }
      return false;
    });
  }

  @Override
  public void getOutline(View view, Outline outline) {
    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), AppData.main.getResources().getDimension(R.dimen.round));
  }

  static {
    @SuppressLint("InternalInsetResource") int resourceId = AppData.main.getResources().getIdentifier("status_bar_height", "dimen", "android");
    if (resourceId > 0) {
      statusBarHeight = AppData.main.getResources().getDimensionPixelSize(resourceId);
    }
  }

}
