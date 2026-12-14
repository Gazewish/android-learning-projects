package com.hw4.verifycode;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;

import java.util.Locale;
import java.util.Random;

/**
 * 60 秒倒计时服务：
 * 1. 通过 startService 启动独立计时，Activity 退出到后台后服务仍继续倒计时；
 * 2. 通过 bindService 绑定后注册 Callback，每秒将剩余秒数同步至获取验证码按钮；
 * 3. 同时生成 6 位随机验证码（5 分钟内有效）用于模拟短信验证，倒计时结束后调用 stopSelf() 自停。
 */
public class CountDownService extends Service {

    public static final String ACTION_START = "com.hw4.verifycode.action.START";
    public static final int TOTAL_SECONDS = 60;
    public static final long CODE_VALID_MILLIS = 5 * 60 * 1000L;

    public interface Callback {
        void onTick(int secondsLeft);

        void onFinish();
    }

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final CountDownBinder binder = new CountDownBinder();
    private final Random random = new Random();

    private Callback callback;
    private long endElapsed;
    private boolean running;
    private String currentCode;
    private String lastPhone;
    private long codeExpireElapsed;

    public class CountDownBinder extends Binder {
        public CountDownService getService() {
            return CountDownService.this;
        }
    }

    private final Runnable tickTask = new Runnable() {
        @Override
        public void run() {
            int left = getSecondsLeft();
            if (left > 0) {
                if (callback != null) {
                    callback.onTick(left);
                }
                handler.postDelayed(this, 1000L);
            } else {
                running = false;
                if (callback != null) {
                    callback.onFinish();
                }
                stopSelf();
            }
        }
    };

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_START.equals(intent.getAction()) && !running) {
            lastPhone = intent.getStringExtra("phone");
            startCountDown();
        }
        return START_NOT_STICKY;
    }

    private void startCountDown() {
        running = true;
        endElapsed = SystemClock.elapsedRealtime() + TOTAL_SECONDS * 1000L;
        currentCode = String.format(Locale.CHINA, "%06d", random.nextInt(1_000_000));
        codeExpireElapsed = SystemClock.elapsedRealtime() + CODE_VALID_MILLIS;
        handler.removeCallbacks(tickTask);
        handler.post(tickTask);
    }

    public int getSecondsLeft() {
        if (!running) {
            return 0;
        }
        long remainMs = endElapsed - SystemClock.elapsedRealtime();
        return (int) Math.max(0, (remainMs + 999L) / 1000L);
    }

    public boolean isRunning() {
        return running;
    }

    public String getCurrentCode() {
        return currentCode;
    }

    public String getLastPhone() {
        return lastPhone;
    }

    /** 校验验证码：0=验证通过，1=尚未获取，2=已过期，3=输入错误 */
    public int verifyCode(String input) {
        if (currentCode == null) {
            return 1;
        }
        if (SystemClock.elapsedRealtime() > codeExpireElapsed) {
            return 2;
        }
        return currentCode.equals(input) ? 0 : 3;
    }

    public void setCallback(Callback cb) {
        this.callback = cb;
        if (cb != null && running) {
            cb.onTick(getSecondsLeft());
        }
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(tickTask);
        super.onDestroy();
    }
}
