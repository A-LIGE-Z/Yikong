package top.eiyooooo.yikong.server;

import android.content.Context;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.Looper;
import org.json.JSONObject;
import top.eiyooooo.yikong.server.helper.FakeContext;
import top.eiyooooo.yikong.server.utils.L;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;

public class Channel {
    Context context;
    boolean hasRealContext = false;

    public Channel() {
        L.d("Construct Channel without a context");
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    L.d("Runnable run");

                    Looper.prepare();

                    context = FakeContext.get();

                    DisplayManager dm = (DisplayManager) context.getSystemService(Context.DISPLAY_SERVICE);
                    dm.registerDisplayListener(new DisplayManager.DisplayListener() {
                        @Override
                        public void onDisplayAdded(int displayId) {
                            L.d("onDisplayAdded invoked displayId:" + displayId);
                        }

                        @Override
                        public void onDisplayRemoved(int displayId) {
                            L.d("onDisplayRemoved invoked displayId:" + displayId);

                        }

                        @Override
                        public void onDisplayChanged(int displayId) {
                            L.d("onDisplayChanged invoked displayId:" + displayId);
                        }
                    }, null);

                    L.d("Context: " + context.toString());

                    L.d("PHONE_INFO->" + getPhoneInfo());

                    Looper.loop();
                } catch (Exception e) {
                    L.w("Channel Runnable run error:", e);
                }
            }
        }).start();
    }

    public static JSONObject getPhoneInfo() throws Exception {
        JSONObject info = new JSONObject();
        info.put("Build.MANUFACTURER", Build.MANUFACTURER);
        info.put("Build.MODEL", Build.MODEL);
        info.put("Build.DEVICE", Build.DEVICE);
        info.put("Build.VERSION.RELEASE", Build.VERSION.RELEASE);
        info.put("Build.VERSION.SDK_INT", Build.VERSION.SDK_INT);
        info.put("Build.BOARD", Build.BOARD);
        info.put("Build.PRODUCT", Build.PRODUCT);
        info.put("Build.USER", Build.USER);
        info.put("Build.BRAND", Build.BRAND);
        info.put("Build.HARDWARE", Build.HARDWARE);
        info.put("Build.SUPPORTED_ABIS", Arrays.toString(Build.SUPPORTED_ABIS));
        return info;
    }

    public static String execReadOutput(String cmd) throws IOException, InterruptedException {
        Process process = new ProcessBuilder().command("sh", "-c", cmd).start();
        StringBuilder builder = new StringBuilder();
        String line;
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            while ((line = bufferedReader.readLine()) != null) builder.append(line).append("<!@n@!>");
        }
        int exitCode = process.waitFor();
        if (exitCode != 0)
            throw new IOException("command: " + cmd + "<!@n@!>failed with exit code: " + exitCode + "<!@n@!>debug info: " + builder);
        return builder.toString();
    }
}
