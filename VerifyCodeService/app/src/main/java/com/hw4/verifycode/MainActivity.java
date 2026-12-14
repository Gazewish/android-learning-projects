package com.hw4.verifycode;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Deque;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements CountDownService.Callback {

    private EditText etPhone;
    private EditText etCode;
    private Button btnGetCode;
    private Button btnLogin;
    private Button btnAutofill;

    private TextView tvHeroBadge;
    private View cardSmsPreview;
    private TextView tvSmsCodeBig;
    private TextView tvSmsDetail;
    private TextView tvResult;
    private TextView tvServiceState;
    private ProgressBar pbCountdown;
    private TextView tvServiceLog;

    private CountDownService service;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private final Deque<String> logLines = new ArrayDeque<>();
    private final SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm:ss", Locale.CHINA);

    private final ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            service = ((CountDownService.CountDownBinder) binder).getService();
            service.setCallback(MainActivity.this);
            if (service.isRunning()) {
                appendLog("重新绑定 Service，当前剩余 " + service.getSecondsLeft() + " 秒");
                if (service.getCurrentCode() != null) {
                    renderSmsPreview(service.getLastPhone(), service.getCurrentCode(), false);
                }
            } else {
                resetButton(false);
                updateServiceMonitor(0, false);
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            service = null;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etPhone = findViewById(R.id.et_phone);
        etCode = findViewById(R.id.et_code);
        btnGetCode = findViewById(R.id.btn_get_code);
        btnLogin = findViewById(R.id.btn_login);
        btnAutofill = findViewById(R.id.btn_autofill);

        tvHeroBadge = findViewById(R.id.tv_hero_badge);
        cardSmsPreview = findViewById(R.id.card_sms_preview);
        tvSmsCodeBig = findViewById(R.id.tv_sms_code_big);
        tvSmsDetail = findViewById(R.id.tv_sms_detail);
        tvResult = findViewById(R.id.tv_result);
        tvServiceState = findViewById(R.id.tv_service_state);
        pbCountdown = findViewById(R.id.pb_countdown);
        tvServiceLog = findViewById(R.id.tv_service_log);

        pbCountdown.setMax(CountDownService.TOTAL_SECONDS);
        appendLog("已就绪，点击「获取验证码」将启动 CountDownService");

        btnGetCode.setOnClickListener(v -> requestCode());
        btnLogin.setOnClickListener(v -> verifyCode());
        btnAutofill.setOnClickListener(v -> {
            if (service != null && service.getCurrentCode() != null) {
                etCode.setText(service.getCurrentCode());
                etCode.setSelection(etCode.length());
                etCode.setError(null);
                appendLog("已一键填入模拟验证码 " + service.getCurrentCode());
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        bindService(new Intent(this, CountDownService.class), connection, Context.BIND_AUTO_CREATE);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (service != null) {
            service.setCallback(null);
        }
        unbindService(connection);
        service = null;
    }

    private void requestCode() {
        String phone = etPhone.getText().toString().trim();
        if (!phone.matches("^1[3-9]\\d{9}$")) {
            etPhone.setError("请输入正确的 11 位手机号");
            etPhone.requestFocus();
            showResult("手机号格式不正确，请检查后重试", false);
            return;
        }
        if (service != null && service.isRunning()) {
            return;
        }

        Intent intent = new Intent(this, CountDownService.class);
        intent.setAction(CountDownService.ACTION_START);
        intent.putExtra("phone", phone);
        startService(intent);

        btnGetCode.setEnabled(false);
        tvResult.setVisibility(View.GONE);
        appendLog("startService() 启动 60 秒后台倒计时");

        uiHandler.removeCallbacksAndMessages(null);
        uiHandler.postDelayed(() -> {
            if (service != null && service.getCurrentCode() != null) {
                renderSmsPreview(phone, service.getCurrentCode(), true);
                appendLog("模拟下发 6 位验证码：" + service.getCurrentCode());
            }
        }, 800L);
    }

    private void renderSmsPreview(String phone, String code, boolean animate) {
        String masked = (phone != null && phone.length() == 11)
                ? phone.substring(0, 3) + "****" + phone.substring(7)
                : "138****5678";
        String spacedCode = code.length() == 6
                ? code.substring(0, 3) + " " + code.substring(3)
                : code;
        tvSmsCodeBig.setText(spacedCode);
        tvSmsDetail.setText(getString(R.string.sms_detail_template, masked));
        if (cardSmsPreview.getVisibility() != View.VISIBLE) {
            cardSmsPreview.setVisibility(View.VISIBLE);
            if (animate) {
                cardSmsPreview.setAlpha(0f);
                cardSmsPreview.setTranslationY(-18f);
                cardSmsPreview.animate().alpha(1f).translationY(0f).setDuration(240).start();
            }
        }
    }

    private void verifyCode() {
        String input = etCode.getText().toString().trim();
        if (TextUtils.isEmpty(input)) {
            etCode.setError("请输入 6 位验证码");
            etCode.requestFocus();
            return;
        }
        int status = service == null ? 1 : service.verifyCode(input);
        switch (status) {
            case 0:
                showResult("✔ 验证码核验通过，登录成功", true);
                appendLog("核验成功：输入验证码 " + input + " 匹配");
                Toast.makeText(this, "验证成功，登录完成", Toast.LENGTH_SHORT).show();
                break;
            case 1:
                showResult("请先点击「获取验证码」", false);
                break;
            case 2:
                showResult("验证码已超过 5 分钟有效期，请重新获取", false);
                break;
            default:
                showResult("✘ 验证码错误，请核对后重新输入", false);
                appendLog("核验失败：输入 " + input + " 与下发不符");
                break;
        }
    }

    private void showResult(String message, boolean success) {
        tvResult.setVisibility(View.VISIBLE);
        tvResult.setText(message);
        tvResult.setTextColor(getColor(success ? R.color.success_text : R.color.error_text));
        tvResult.setBackgroundResource(success ? R.drawable.bg_result_ok : R.drawable.bg_result_err);
    }

    @Override
    public void onTick(int secondsLeft) {
        btnGetCode.setEnabled(false);
        btnGetCode.setText(getString(R.string.btn_countdown, secondsLeft));
        updateServiceMonitor(secondsLeft, true);
    }

    @Override
    public void onFinish() {
        resetButton(true);
        updateServiceMonitor(0, false);
        tvHeroBadge.setText("倒计时结束");
        tvServiceState.setText("已完成 · stopSelf() 自停");
        appendLog("60 秒倒计时完成，Service 已自动停止");
    }

    private void resetButton(boolean again) {
        btnGetCode.setEnabled(true);
        btnGetCode.setText(again ? R.string.btn_get_again : R.string.btn_get_code);
    }

    private void updateServiceMonitor(int secondsLeft, boolean running) {
        pbCountdown.setProgress(secondsLeft);
        if (running) {
            tvHeroBadge.setText(getString(R.string.badge_counting, secondsLeft));
            tvServiceState.setText(getString(R.string.service_running_fmt, secondsLeft));
            tvServiceState.setTextColor(getColor(R.color.emerald_primary));
        } else {
            tvHeroBadge.setText("服务待机");
            tvServiceState.setText("待机中 · 未计时");
            tvServiceState.setTextColor(getColor(R.color.text_sub));
        }
    }

    private void appendLog(String msg) {
        String line = "[" + timeFmt.format(new Date()) + "] " + msg;
        logLines.addLast(line);
        while (logLines.size() > 4) {
            logLines.removeFirst();
        }
        StringBuilder sb = new StringBuilder();
        for (String s : logLines) {
            if (sb.length() > 0) sb.append('\n');
            sb.append(s);
        }
        tvServiceLog.setText(sb.toString());
    }

    @Override
    protected void onDestroy() {
        uiHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
