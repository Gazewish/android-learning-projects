package com.example.register;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 后端接口封装，对应 Django 的 /api/auth/*。
 * <p>
 * BASE_URL 说明：Android 模拟器里 10.0.2.2 指向宿主机（也就是你电脑的 127.0.0.1）；
 * 用真机调试时改成电脑的局域网地址，例如 http://192.168.1.8:8003/api，
 * 同时后端要用 runserver 0.0.0.0:8003 启动。
 */
final class ApiClient {

    /**
     * 现在只做界面，先不连后端：false 时登录/注册在本地直接通过。
     * 等后端可用时改成 true，并把 BASE_URL 换成实际地址即可。
     */
    static final boolean USE_BACKEND = false;

    static final String BASE_URL = "http://10.0.2.2:8003/api";

    interface Callback {
        void onSuccess(JSONObject data);

        void onFailure(String message);
    }

    private static final ExecutorService POOL = Executors.newFixedThreadPool(2);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private ApiClient() {
    }

    static void login(String account, String password, boolean remember, Callback callback) {
        JSONObject body = new JSONObject();
        try {
            body.put("account", account);
            body.put("password", password);
            body.put("rememberMe", remember);
        } catch (Exception ignored) {
            // JSONObject 塞 String / boolean 不会失败
        }
        post("/auth/login", body, callback);
    }

    static void register(String account, String password, Callback callback) {
        JSONObject body = new JSONObject();
        try {
            body.put("account", account);
            body.put("password", password);
        } catch (Exception ignored) {
            // 同上
        }
        post("/auth/register", body, callback);
    }

    private static void post(String path, JSONObject body, Callback callback) {
        POOL.execute(() -> {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(BASE_URL + path).openConnection();
                conn.setRequestMethod("POST");
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                conn.setRequestProperty("Accept", "application/json");

                byte[] payload = body.toString().getBytes(StandardCharsets.UTF_8);
                // 必须写明长度：用分块传输时 Django 的开发服务器会直接把请求挂住
                conn.setFixedLengthStreamingMode(payload.length);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(payload);
                }

                int status = conn.getResponseCode();
                InputStream stream = status >= 400 ? conn.getErrorStream() : conn.getInputStream();
                String text = read(stream);
                JSONObject json = new JSONObject(text == null || text.isEmpty() ? "{}" : text);

                int code = json.optInt("code", -1);
                String message = json.optString("message", "请求失败");
                if (code == 0) {
                    JSONObject data = json.optJSONObject("data");
                    JSONObject result = data == null ? new JSONObject() : data;
                    MAIN.post(() -> callback.onSuccess(result));
                } else {
                    MAIN.post(() -> callback.onFailure(message));
                }
            } catch (Exception e) {
                Log.e("ApiClient", "请求失败: " + BASE_URL + path, e);
                final String detail = e.getClass().getSimpleName();
                MAIN.post(() -> callback.onFailure(
                        "连不上后端（" + detail + "）：" + BASE_URL));
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        });
    }

    private static String read(InputStream stream) throws Exception {
        if (stream == null) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        }
        return builder.toString();
    }
}
