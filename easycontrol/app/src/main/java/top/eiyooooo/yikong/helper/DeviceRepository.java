package top.eiyooooo.yikong.helper;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.os.Build;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import top.eiyooooo.yikong.adb.Adb;
import top.eiyooooo.yikong.client.Client;
import top.eiyooooo.yikong.entity.AppData;
import top.eiyooooo.yikong.entity.Device;

public final class DeviceRepository {
  public interface Listener {
    void onDevicesChanged();
  }

  private static final long CHECK_CACHE_MS = 6_000L;
  private static final int MAX_PARALLEL_CHECKS = 6;

  public static final ArrayList<Device> devices = new ArrayList<>();

  private final AtomicBoolean checking = new AtomicBoolean(false);
  private final Map<String, Long> lastCheckedAt = new ConcurrentHashMap<>();
  private final ConnectivityManager connectivityManager;
  private final ConnectivityManager.NetworkCallback networkCallback;
  private Listener listener;

  public DeviceRepository(Context context) {
    queryDevices();
    connectivityManager =
      (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
    networkCallback = new ConnectivityManager.NetworkCallback() {
      @Override
      public void onAvailable(Network network) {
        AppData.uiHandler.postDelayed(() -> checkAllConnections(true), 350);
      }
    };
    if (connectivityManager != null) {
      try {
        connectivityManager.registerDefaultNetworkCallback(networkCallback);
      } catch (RuntimeException ignored) {
      }
    }
  }

  public void setListener(Listener listener) {
    this.listener = listener;
  }

  public void update() {
    queryDevices();
    notifyChanged();
  }

  public void checkAllConnections() {
    checkAllConnections(false);
  }

  public void checkAllConnections(boolean force) {
    if (!checking.compareAndSet(false, true)) return;
    queryDevices();
    long now = System.currentTimeMillis();
    List<Device> pending = new ArrayList<>();
    for (Device device : devices) {
      Long checkedAt = lastCheckedAt.get(device.uuid);
      if (force || checkedAt == null || now - checkedAt >= CHECK_CACHE_MS) {
        if (device.connection < 0 || device.connection == 0) device.connection = 0;
        pending.add(device);
      }
    }
    if (pending.isEmpty()) {
      checking.set(false);
      notifyChanged();
      return;
    }

    notifyChanged();
    AtomicInteger remaining = new AtomicInteger(pending.size());
    ExecutorService executor =
      Executors.newFixedThreadPool(Math.min(pending.size(), MAX_PARALLEL_CHECKS));
    for (Device device : pending) {
      executor.execute(() -> {
        checkConnection(device);
        lastCheckedAt.put(device.uuid, System.currentTimeMillis());
        AppData.uiHandler.post(() -> {
          notifyChanged();
          if (remaining.decrementAndGet() == 0) checking.set(false);
        });
      });
    }
    executor.shutdown();
  }

  private void checkConnection(Device device) {
    Adb existing = Adb.adbMap.get(device.uuid);
    if (existing != null && !existing.isClosed()) {
      device.connection = 1;
      return;
    }
    if (existing != null) {
      existing.close();
      Adb.adbMap.remove(device.uuid, existing);
    }
    try {
      // This constructor performs only the ADB handshake and closes the probe
      // socket immediately. It does not start the remote server or streaming.
      new Adb(device.address, AppData.keyPair);
      device.connection = 1;
    } catch (Exception ignored) {
      device.connection = 2;
    }
  }

  private void queryDevices() {
    Map<String, Integer> previousStates = new HashMap<>();
    for (Device device : devices) previousStates.put(device.uuid, device.connection);
    ArrayList<Device> saved = AppData.dbHelper.getAll();
    devices.clear();
    for (Device device : saved) {
      Integer previous = previousStates.get(device.uuid);
      if (previous != null) device.connection = previous;
      devices.add(device);
    }
  }

  private void notifyChanged() {
    if (listener != null) listener.onDevicesChanged();
  }

  public void close() {
    if (connectivityManager != null && networkCallback != null) {
      try {
        connectivityManager.unregisterNetworkCallback(networkCallback);
      } catch (RuntimeException ignored) {
      }
    }
    checking.set(false);
  }

  public static void startByUUID(String uuid) {
    for (Device device : devices) {
      if (Objects.equals(device.uuid, uuid)) {
        startDevice(device);
        return;
      }
    }
  }

  public static void startDevice(Device device) {
    new Client(device);
  }
}
