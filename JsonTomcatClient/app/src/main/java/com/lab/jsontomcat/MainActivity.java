package com.lab.jsontomcat;

import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 实验二（Test7）：基于 Apache Tomcat + Servlet 的 JSON 数据交换客户端
 */
public class MainActivity extends AppCompatActivity {

    private EditText etUsername;
    private EditText etPassword;
    private TextView tvJsonResult;
    private TextView tvHttpStatus;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        View heroOverlay = findViewById(R.id.heroOverlay);
        View contentBody = findViewById(R.id.contentBody);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootLayout), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            heroOverlay.setPadding(
                    heroOverlay.getPaddingLeft(),
                    bars.top + 12,
                    heroOverlay.getPaddingRight(),
                    16
            );
            contentBody.setPadding(
                    contentBody.getPaddingLeft(),
                    0,
                    contentBody.getPaddingRight(),
                    bars.bottom + 10
            );
            return insets;
        });

        etUsername = findViewById(R.id.etUsername);
        etPassword = YOUR_SECRET_HERE;
        tvJsonResult = findViewById(R.id.tvJsonResult);
        tvHttpStatus = findViewById(R.id.tvHttpStatus);

        View btnLogin = findViewById(R.id.btnLogin);
        View btnRegister = findViewById(R.id.btnRegister);
        View btnTest = findViewById(R.id.btnTest);

        btnLogin.setOnClickListener(v -> sendAuthRequest("/login", "登录"));
        btnRegister.setOnClickListener(v -> sendAuthRequest("/register", "注册"));
        btnTest.setOnClickListener(v -> sendTestRequest());
    }

    private void updateStatusBadge(int code) {
        if (code == 200) {
            tvHttpStatus.setText("HTTP 200 OK");
            tvHttpStatus.setTextColor(Color.parseColor("#6EE7B7"));
        } else if (code > 0) {
            tvHttpStatus.setText("HTTP " + code);
            tvHttpStatus.setTextColor(Color.parseColor("#FCA5A5"));
        } else {
            tvHttpStatus.setText("ERROR");
            tvHttpStatus.setTextColor(Color.parseColor("#FCA5A5"));
        }
    }

    private void sendAuthRequest(String endpoint, String actionName) {
        String username = etUsername.getText().toString().trim();
        String password = YOUR_SECRET_HERE;
        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "请输入用户名和密码", Toast.LENGTH_SHORT).show();
            return;
        }

        tvJsonResult.setText("正在向 Tomcat 发送 " + actionName + " JSON 请求...");
        executor.execute(() -> {
            try {
                JSONObject reqJson = new JSONObject();
                reqJson.put("username", username);
                reqJson.put("password", password);

                String respStr = JsonHttpClient.postJson(endpoint, reqJson.toString());

                JSONObject respJson = new JSONObject(respStr);
                int code = respJson.optInt("code", -1);
                String status = respJson.optString("status", "unknown");
                String msg = respJson.optString("msg", "");
                JSONObject userObj = respJson.optJSONObject("user");

                StringBuilder display = new StringBuilder();
                display.append("▶ POST ").append(JsonHttpClient.BASE_URL).append(endpoint).append("\n");
                display.append("【发送JSON】").append(reqJson).append("\n");
                display.append("【响应JSON】").append(respStr).append("\n");
                display.append("【解析结果】code=").append(code)
                        .append(" | status=").append(status)
                        .append(" | msg=").append(msg);
                if (userObj != null) {
                    display.append("\n【用户信息】ID=").append(userObj.optInt("id"))
                            .append(", 用户名=").append(userObj.optString("username"));
                }

                runOnUiThread(() -> {
                    updateStatusBadge(code);
                    Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
                    tvJsonResult.setText(display.toString());
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    updateStatusBadge(-1);
                    String err = "连接 Tomcat 失败：" + e.getMessage();
                    Toast.makeText(MainActivity.this, err, Toast.LENGTH_LONG).show();
                    tvJsonResult.setText(err + "\n请确认本机 Tomcat 已在 8080 端口启动。");
                });
            }
        });
    }

    private void sendTestRequest() {
        tvJsonResult.setText("正在请求 Tomcat /test 接口获取 JSON 数据...");
        executor.execute(() -> {
            try {
                String respStr = JsonHttpClient.getJson("/test");
                JSONObject root = new JSONObject(respStr);
                int code = root.optInt("code", 200);
                String server = root.optString("server");
                String serverTime = root.optString("serverTime");
                String msg = root.optString("msg");
                int userCount = root.optInt("userCount");
                JSONArray usersArr = root.optJSONArray("users");

                StringBuilder display = new StringBuilder();
                display.append("▶ GET ").append(JsonHttpClient.BASE_URL).append("/test\n");
                display.append("【服务状态】").append(server).append(" · ").append(msg).append("\n");
                display.append("【服务时间】").append(serverTime).append(" | 用户总数：").append(userCount).append("\n");
                display.append("【JSONArray解析结果】\n");
                if (usersArr != null) {
                    for (int i = 0; i < usersArr.length(); i++) {
                        JSONObject item = usersArr.getJSONObject(i);
                        display.append("  #").append(item.optInt("id"))
                                .append("  username=").append(item.optString("username"))
                                .append(", password="YOUR_SECRET_HERE"password"))
                                .append("\n");
                    }
                }
                display.append("【原始JSON】\n").append(respStr);

                runOnUiThread(() -> {
                    updateStatusBadge(code);
                    Toast.makeText(MainActivity.this, msg + "（共" + userCount + "人）", Toast.LENGTH_SHORT).show();
                    tvJsonResult.setText(display.toString());
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    updateStatusBadge(-1);
                    String err = "测试连接失败：" + e.getMessage();
                    Toast.makeText(MainActivity.this, err, Toast.LENGTH_LONG).show();
                    tvJsonResult.setText(err);
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
