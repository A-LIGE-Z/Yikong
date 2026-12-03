package top.eiyooooo.yikong.server;

import top.eiyooooo.yikong.server.utils.L;
import top.eiyooooo.yikong.server.utils.Workarounds;
import top.eiyooooo.yikong.server.wrappers.ServiceManager;
import top.eiyooooo.yikong.server.wrappers.UiModeManager;

import java.io.DataOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;

public class Server {
    Channel channel;
    public static DataOutputStream outputStream;

    public static void main(String... args) throws Exception {
        L.logMode = 2;
        outputStream = new DataOutputStream(System.out);
        Workarounds.apply(0);
        ServiceManager.setManagers();
        new Server();
        while (true) {
            Thread.sleep(1000);
        }
    }

    public Server() {
        inputHandler();
        this.channel = new Channel();
    }

    private void inputHandler() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                Scanner scanner = new Scanner(System.in);
                while (true) {
                    try {
                        String input = scanner.nextLine();
                        L.d("INPUT: " + input);
                        if (input.startsWith("/exit")) System.exit(0);
                        else if (input.startsWith("/")) handleRequest(parseRequest(input));
                        else throw new Exception("Unknown command");
                    } catch (Exception e) {
                        L.e("consoleInputHandler error", e);
                    }
                }
            }
        }).start();
    }

    private void postResponse(String response) {
        try {
            if (response == null) response = "null";
            L.d("RESPONSE: " + response);
            byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
            outputStream.writeInt(responseBytes.length);
            outputStream.writeInt(responseBytes.length);
            outputStream.write(responseBytes);
        } catch (Exception e) {
            L.e("postResponse error", e);
        }
    }

    private static HashMap<String, String> parseRequest(String input) {
        HashMap<String, String> request = new HashMap<>();

        String[] parts = input.split("\\?");
        String path = parts[0];
        request.put("request", path);
        if (parts.length == 1) return request;

        String params = parts[1];
        String[] keyValuePairs = params.split("&");
        for (String pair : keyValuePairs) {
            String[] keyValue = pair.split("=");
            if (keyValue.length != 2) continue;
            String key = keyValue[0];
            String value = keyValue[1];
            request.put(key, value);
        }
        return request;
    }

    private void handleRequest(HashMap<String, String> request) {
        try {
            switch (Objects.requireNonNull(request.get("request"))) {
                case "/getPhoneInfo": {
                    postResponse(Channel.getPhoneInfo().toString());
                    break;
                }
                case "/runShell": {
                    String cmd = request.get("cmd");
                    if (cmd == null) throw new Exception("parameter 'cmd' not found");
                    L.d("runShell cmd: " + cmd);
                    postResponse(Channel.execReadOutput(cmd));
                    break;
                }
                case "/getNightMode": {
                    int nightMode = UiModeManager.getNightMode();
                    L.d("nightMode: " + nightMode);
                    postResponse(String.valueOf(nightMode));
                    break;
                }
                case "/setNightMode": {
                    String nightMode = request.get("nightMode");
                    if (nightMode == null) throw new Exception("parameter 'nightMode' not found");
                    UiModeManager.setNightMode(Integer.parseInt(nightMode));
                    postResponse("success");
                    break;
                }
                default:
                    postResponse("Unknown request");
            }
        } catch (Exception e) {
            postResponse(e.getMessage());
            L.e("handleRequest error", e);
        }
    }
}
