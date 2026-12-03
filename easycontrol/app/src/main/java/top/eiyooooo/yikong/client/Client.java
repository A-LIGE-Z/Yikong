package top.eiyooooo.yikong.client;

import static android.content.ClipDescription.MIMETYPE_TEXT_PLAIN;

import android.content.ClipData;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Pair;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CopyOnWriteArrayList;

import android.view.Surface;
import android.view.View;
import android.view.WindowManager;
import top.eiyooooo.yikong.entity.AppData;
import top.eiyooooo.yikong.entity.Device;
import top.eiyooooo.yikong.helper.CastingKeepAliveService;
import top.eiyooooo.yikong.helper.L;
import top.eiyooooo.yikong.helper.PublicTools;
import top.eiyooooo.yikong.BuildConfig;
import top.eiyooooo.yikong.R;
import top.eiyooooo.yikong.adb.Adb;
import top.eiyooooo.yikong.buffer.BufferStream;
import top.eiyooooo.yikong.client.view.ClientView;

public class Client {
  // 状态，0为初始，1为连接，-1为关闭
  private volatile int status = 0;
  public static final CopyOnWriteArrayList<Client> allClient = new CopyOnWriteArrayList<>();

  // 连接
  public Adb adb;
  private BufferStream bufferStream;
  private BufferStream videoStream;
  private BufferStream shell;

  // 子服务
  private final Thread executeStreamInThread = new Thread(this::executeStreamIn);
  private final Thread executeStreamVideoThread = new Thread(this::executeStreamVideo);
  private HandlerThread handlerThread;
  private Handler handler;
  private VideoDecode videoDecode;
  private AudioDecode audioDecode;
  public final ControlPacket controlPacket = new ControlPacket(this::write);
  public final ClientView clientView;
  public final String uuid;
  private Thread startThread;
  private final Thread loadingTimeOutThread;
  private final Thread keepAliveThread;
  private static final int timeoutDelay = 15 * 1000;
  private volatile long lastKeepAliveTime;
  public int multiLink = 0; // 0为单连接，1为多连接主，2为多连接从

  private static final String serverName = "/data/local/tmp/yikong_server_" + BuildConfig.VERSION_CODE + ".jar";
  private static final boolean supportH265 = PublicTools.isDecoderSupport("hevc");
  private static final boolean supportOpus = PublicTools.isDecoderSupport("opus");

  public Client(Device device) {
    for (Client client : allClient) {
      if (client.uuid.equals(device.uuid)) {
        if (client.multiLink == 0) client.changeMultiLinkMode(1);
        this.multiLink = 2;
        break;
      }
    }
    allClient.add(this);
    CastingKeepAliveService.start(AppData.main);
    // 初始化
    uuid = device.uuid;
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
      handlerThread = new HandlerThread("yikong_mediacodec");
      handlerThread.start();
      handler = new Handler(handlerThread.getLooper());
    }
    clientView = new ClientView(device, controlPacket, () -> {
      status = 1;
      executeStreamInThread.start();
      executeStreamVideoThread.start();
      controlPacket.sendConfigChangedEvent(0);
      AppData.uiHandler.post(this::executeOtherService);
    }, () -> release(null));
    Pair<View, WindowManager.LayoutParams> loading = PublicTools.createLoading(AppData.main);
    // 连接
    loadingTimeOutThread = new Thread(() -> {
      try {
        Thread.sleep(timeoutDelay);
        if (startThread != null) startThread.interrupt();
        if (loading.first.getParent() != null) AppData.windowManager.removeView(loading.first);
        release(null);
      } catch (InterruptedException ignored) {
      }
    });
    keepAliveThread = new Thread(() -> {
      lastKeepAliveTime = System.currentTimeMillis();
      while (status != -1) {
        if (System.currentTimeMillis() - lastKeepAliveTime > timeoutDelay)
          release(AppData.main.getString(R.string.error_stream_closed));
        try {
          Thread.sleep(1500);
        } catch (InterruptedException ignored) {
        }
      }
    });
    startThread = new Thread(() -> {
      try {
        adb = connectADB(device);
        changeMultiLinkMode(multiLink);
        startServer(device);
        connectServer();
        AppData.uiHandler.post(() -> {
          if (device.nightModeSync) controlPacket.sendNightModeEvent(AppData.nightMode);
          if (device.defaultFull) clientView.changeToFull();
          else clientView.changeToSmall();
        });
      } catch (Exception e) {
        L.log(device.uuid, e);
        release(AppData.main.getString(R.string.log_notify));
      } finally {
        if (loading.first.getParent() != null) AppData.windowManager.removeView(loading.first);
        loadingTimeOutThread.interrupt();
        keepAliveThread.start();
      }
    });
    AppData.windowManager.addView(loading.first, loading.second);
    loadingTimeOutThread.start();
    startThread.start();
  }

  // 连接ADB
  private static Adb connectADB(Device device) throws Exception {
    Adb existing = Adb.adbMap.get(device.uuid);
    if (existing != null) {
      if (!existing.isClosed()) return existing;
      Adb.adbMap.remove(device.uuid);
      existing.close();
    }
    Adb adb = new Adb(device.uuid, device.address, AppData.keyPair);
    Adb.adbMap.put(device.uuid, adb);
    return adb;
  }

  // 启动Server
  private void startServer(Device device) throws Exception {
    if (adb.serverShell == null || adb.serverShell.isClosed()) adb.startServer();
    shell = adb.getShell();
    int ScreenMode = (AppData.setting.getTurnOnScreenIfStart() ? 1 : 0) * 1000
            + (AppData.setting.getTurnOffScreenIfStart() ? 1 : 0) * 100
            + (AppData.setting.getTurnOffScreenIfStop() ? 1 : 0) * 10
            + (AppData.setting.getTurnOnScreenIfStop() ? 1 : 0);
    StringBuilder cmd = new StringBuilder();
    cmd.append("app_process -Djava.class.path=").append(serverName).append(" / top.eiyooooo.yikong.server.Scrcpy");
    if (!device.isAudio) cmd.append(" isAudio=0");
    if (device.maxSize != 1600) cmd.append(" maxSize=").append(device.maxSize);
    if (device.maxFps != 60) cmd.append(" maxFps=").append(device.maxFps);
    if (device.maxVideoBit != 4) cmd.append(" maxVideoBit=").append(device.maxVideoBit);
    if (AppData.setting.getNewMirrorMode()) cmd.append(" mirrorMode=1");
    if (!AppData.setting.getKeepAwake()) cmd.append(" keepAwake=0");
    if (ScreenMode != 1001) cmd.append(" ScreenMode=").append(ScreenMode);
    if (!(device.useH265 && supportH265)) cmd.append(" useH265=0");
    if (!(device.useOpus && supportOpus)) cmd.append(" useOpus=0");
    cmd.append(" \n");
    shell.write(ByteBuffer.wrap(cmd.toString().getBytes()));
    logger();
  }

  private Thread loggerThread;
  private void logger() {
    loggerThread = new Thread(() -> {
      try {
        while (!Thread.interrupted()) {
          String log = new String(shell.readAllBytes().array(), StandardCharsets.UTF_8);
          if (!log.isEmpty()) L.logWithoutTime(uuid, log);
          Thread.sleep(1000);
        }
      } catch (Exception ignored) {
      }
    });
    loggerThread.start();
  }

  // 连接Server
  private void connectServer() throws Exception {
    for (int i = 0; i < 100; i++) {
      try {
        bufferStream = adb.localSocketForward("yikong_scrcpy");
        videoStream = adb.localSocketForward("yikong_scrcpy");
        return;
      } catch (Exception ignored) {
        Thread.sleep(Math.min(50 + i * 10L, 300));
      }
    }
    throw new Exception(AppData.main.getString(R.string.error_connect_server));
  }

  // 服务分发
  private static final int AUDIO_EVENT = 2;
  private static final int CLIPBOARD_EVENT = 3;
  private static final int CHANGE_SIZE_EVENT = 4;
  private static final int KEEP_ALIVE_EVENT = 5;

  private void executeStreamVideo() {
    try {
      // 视频流参数
      boolean useH265 = videoStream.readByte() == 1;
      Pair<Integer, Integer> videoSize = new Pair<>(videoStream.readInt(), videoStream.readInt());
      Surface surface = clientView.getSurface();
      Pair<byte[], Long> csd0 = new Pair<>(controlPacket.readFrame(videoStream), videoStream.readLong());
      Pair<byte[], Long> csd1 = useH265 ? null : new Pair<>(controlPacket.readFrame(videoStream), videoStream.readLong());
      videoDecode = new VideoDecode(videoSize, surface, csd0, csd1, handler);
      // 循环处理报文
      while (!Thread.interrupted()) {
        videoDecode.decodeIn(controlPacket.readFrame(videoStream), videoStream.readLong());
      }
    } catch (Exception e) {
      L.log(uuid, e);
      release(AppData.main.getString(R.string.log_notify));
    }
  }

  private void executeStreamIn() {
    try {
      // 音频流参数
      boolean useOpus = true;
      if (bufferStream.readByte() == 1) useOpus = bufferStream.readByte() == 1;
      // 循环处理报文
      while (!Thread.interrupted()) {
        switch (bufferStream.readByte()) {
          case AUDIO_EVENT:
            byte[] audioFrame = controlPacket.readFrame(bufferStream);
            if (audioDecode != null) audioDecode.decodeIn(audioFrame);
            else {
              audioDecode = new AudioDecode(useOpus, audioFrame, handler);
              if (multiLink != 2) playAudio(true);
            }
            break;
          case CLIPBOARD_EVENT:
            controlPacket.nowClipboardText = new String(bufferStream.readByteArray(bufferStream.readInt()).array());
            if (clientView.device.clipboardSync) AppData.clipBoard.setPrimaryClip(ClipData.newPlainText(MIMETYPE_TEXT_PLAIN, controlPacket.nowClipboardText));
            break;
          case CHANGE_SIZE_EVENT:
            Pair<Integer, Integer> newVideoSize = new Pair<>(bufferStream.readInt(), bufferStream.readInt());
            AppData.uiHandler.post(() -> clientView.updateVideoSize(newVideoSize));
            break;
          case KEEP_ALIVE_EVENT:
            lastKeepAliveTime = System.currentTimeMillis();
            break;
        }
      }
    } catch (Exception e) {
      L.log(uuid, e);
      release(AppData.main.getString(R.string.log_notify));
    }
  }

  private void executeOtherService() {
    if (status == 1) {
      if (clientView.device.clipboardSync) controlPacket.checkClipBoard();
      controlPacket.sendKeepAlive();
      AppData.uiHandler.postDelayed(this::executeOtherService, 1500);
    }
  }

  private void write(ByteBuffer byteBuffer) {
    try {
      bufferStream.write(byteBuffer);
    } catch (Exception e) {
      L.log(uuid, e);
      release(AppData.main.getString(R.string.log_notify));
    }
  }

  public synchronized void release(String error) {
    if (status == -1) return;
    status = -1;
    allClient.remove(this);
    if (allClient.isEmpty()) CastingKeepAliveService.stop(AppData.main);
    if (error != null) {
      PublicTools.logToast(error);
      if (AppData.setting.getShowReconnect())
        AppData.uiHandler.postDelayed(() -> AppData.myBroadcastReceiver.handleReconnect(clientView.deviceOriginal), 500);
    }
    for (int i = 0; i < 6; i++) {
      try {
        switch (i) {
          case 0:
            if (multiLink == 1) {
              Client target = null;
              boolean multi = false;
              for (Client client : allClient) {
                if (client.uuid.equals(uuid) && client.multiLink == 2) {
                  if (target != null) {
                    multi = true;
                    break;
                  }
                  target = client;
                }
              }
              if (target != null) {
                if (multi) target.changeMultiLinkMode(1);
                else target.changeMultiLinkMode(0);
              }
            }
            break;
          case 1:
            if (loggerThread != null) loggerThread.interrupt();
            String log = new String(shell.readAllBytes().array(), StandardCharsets.UTF_8);
            if (!log.isEmpty()) L.logWithoutTime(uuid, log);
            break;
          case 2:
            keepAliveThread.interrupt();
            executeStreamInThread.interrupt();
            executeStreamVideoThread.interrupt();
            if (handlerThread != null) handlerThread.quit();
            break;
          case 3:
            AppData.uiHandler.post(() -> clientView.hide(true));
            break;
          case 4:
            bufferStream.close();
            break;
          case 5:
            videoDecode.release();
            if (audioDecode != null) audioDecode.release();
            break;
        }
      } catch (Exception ignored) {
      }
    }
  }

  // 检查是否启动完成
  public boolean isStarted() {
    return status == 1 && clientView != null;
  }

  public boolean isClosed() {
    return status == -1 || clientView == null;
  }

  public void changeMultiLinkMode(int multiLink) {
    playAudio(multiLink == 0 || multiLink == 1);
    if (multiLink == 2) {
      clientView.device.clipboardSync = false;
      clientView.device.nightModeSync = false;
    } else if (multiLink == 0 || multiLink == 1) {
      if (clientView.deviceOriginal.clipboardSync) clientView.device.clipboardSync = true;
      if (clientView.deviceOriginal.nightModeSync) clientView.device.nightModeSync = true;
    }
    this.multiLink = multiLink;
    clientView.multiLink = multiLink;
  }

  public void playAudio(boolean play) {
    if (audioDecode != null) audioDecode.playAudio(play);
  }
}
