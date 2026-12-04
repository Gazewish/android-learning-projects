package cn.itcast.countduck;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity implements OnDuckCountListener {

    public static final String ACTION_COUNT_DUCK = "cn.itcast.countduck.COUNT_DUCK";

    private DuckOneReceiver receiverOne;
    private DuckTwoReceiver receiverTwo;
    private DuckThreeReceiver receiverThree;
    private boolean receiversRegistered = false;

    private ImageView ivBoy;
    private ImageView ivSoundWave;
    private TextView tvBoySpeech;
    private TextView tvRoundBadge;
    private TextView tvCount1;
    private TextView tvCount2;
    private TextView tvCount3;
    private TextView tvStep1;
    private TextView tvStep2;
    private TextView tvStep3;
    private TextView tvArrow1;
    private TextView tvArrow2;
    private TextView tvStatus;
    private ImageView ivDuck1;
    private ImageView ivDuck2;
    private ImageView ivDuck3;
    private View splash1;
    private View splash2;
    private View splash3;
    private View btnBroadcast;

    private ObjectAnimator bobAnim1;
    private ObjectAnimator bobAnim2;
    private ObjectAnimator bobAnim3;

    private int broadcastRound = 0;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        View container = findViewById(R.id.content_container);
        ViewCompat.setOnApplyWindowInsetsListener(container, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), insets.top + 8, v.getPaddingRight(), insets.bottom + 18);
            return windowInsets;
        });

        ivBoy = findViewById(R.id.iv_boy);
        ivSoundWave = findViewById(R.id.iv_sound_wave);
        tvBoySpeech = findViewById(R.id.tv_boy_speech);
        tvRoundBadge = findViewById(R.id.tv_round_badge);
        tvCount1 = findViewById(R.id.tv_count_1);
        tvCount2 = findViewById(R.id.tv_count_2);
        tvCount3 = findViewById(R.id.tv_count_3);
        tvStep1 = findViewById(R.id.tv_step_1);
        tvStep2 = findViewById(R.id.tv_step_2);
        tvStep3 = findViewById(R.id.tv_step_3);
        tvArrow1 = findViewById(R.id.tv_arrow_1);
        tvArrow2 = findViewById(R.id.tv_arrow_2);
        tvStatus = findViewById(R.id.tv_status);
        ivDuck1 = findViewById(R.id.iv_duck_1);
        ivDuck2 = findViewById(R.id.iv_duck_2);
        ivDuck3 = findViewById(R.id.iv_duck_3);
        splash1 = findViewById(R.id.splash_1);
        splash2 = findViewById(R.id.splash_2);
        splash3 = findViewById(R.id.splash_3);
        btnBroadcast = findViewById(R.id.btn_broadcast);

        ivBoy.setOnClickListener(v -> sendCountBroadcast());
        tvBoySpeech.setOnClickListener(v -> sendCountBroadcast());
        btnBroadcast.setOnClickListener(v -> {
            v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(75)
                    .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(110).start())
                    .start();
            sendCountBroadcast();
        });

        startGentleDuckBobbing();
    }

    private void startGentleDuckBobbing() {
        bobAnim1 = createBobAnimator(ivDuck1, 0);
        bobAnim2 = createBobAnimator(ivDuck2, 340);
        bobAnim3 = createBobAnimator(ivDuck3, 680);
        bobAnim1.start();
        bobAnim2.start();
        bobAnim3.start();
    }

    private ObjectAnimator createBobAnimator(View target, long startDelay) {
        ObjectAnimator anim = ObjectAnimator.ofFloat(target, "translationY", 0f, -7f, 0f);
        anim.setDuration(2000);
        anim.setStartDelay(startDelay);
        anim.setRepeatCount(ValueAnimator.INFINITE);
        anim.setInterpolator(new AccelerateDecelerateInterpolator());
        return anim;
    }

    @Override
    protected void onStart() {
        super.onStart();
        registerDuckReceivers();
    }

    @Override
    protected void onStop() {
        super.onStop();
        unregisterDuckReceivers();
    }

    private void registerDuckReceivers() {
        if (receiversRegistered) {
            return;
        }
        receiverOne = new DuckOneReceiver(this);
        receiverTwo = new DuckTwoReceiver(this);
        receiverThree = new DuckThreeReceiver(this);

        IntentFilter filter1 = new IntentFilter(ACTION_COUNT_DUCK);
        filter1.setPriority(1000);
        ContextCompat.registerReceiver(this, receiverOne, filter1,
                ContextCompat.RECEIVER_NOT_EXPORTED);

        IntentFilter filter2 = new IntentFilter(ACTION_COUNT_DUCK);
        filter2.setPriority(800);
        ContextCompat.registerReceiver(this, receiverTwo, filter2,
                ContextCompat.RECEIVER_NOT_EXPORTED);

        IntentFilter filter3 = new IntentFilter(ACTION_COUNT_DUCK);
        filter3.setPriority(600);
        ContextCompat.registerReceiver(this, receiverThree, filter3,
                ContextCompat.RECEIVER_NOT_EXPORTED);
        receiversRegistered = true;
    }

    private void unregisterDuckReceivers() {
        if (!receiversRegistered) {
            return;
        }
        unregisterReceiver(receiverOne);
        unregisterReceiver(receiverTwo);
        unregisterReceiver(receiverThree);
        receiversRegistered = false;
    }

    private void resetStepChips() {
        resetChip(tvStep1, "1号 · P1000\n待命");
        resetChip(tvStep2, "2号 · P800\n待命");
        resetChip(tvStep3, "3号 · P600\n待命");
        tvArrow1.setTextColor(0xFFCBD5E1);
        tvArrow2.setTextColor(0xFFCBD5E1);
    }

    private void resetChip(TextView chip, String text) {
        chip.setText(text);
        chip.setBackgroundResource(R.drawable.bg_step_idle);
        chip.setTextColor(0xFF64748B);
    }

    private void activateChip(TextView chip, int duckIndex, int number) {
        int priority = duckIndex == 1 ? 1000 : (duckIndex == 2 ? 800 : 600);
        chip.setText(duckIndex + "号 · P" + priority + "\n报数 " + number);
        chip.setBackgroundResource(R.drawable.bg_step_active);
        chip.setTextColor(0xFFC2410C);
    }

    private void animateWaterSplash(View splash) {
        splash.setAlpha(0.95f);
        splash.setScaleX(0.65f);
        splash.setScaleY(0.65f);
        splash.animate()
                .scaleX(1.38f)
                .scaleY(1.38f)
                .alpha(0f)
                .setDuration(600)
                .start();
    }

    private void sendCountBroadcast() {
        mainHandler.removeCallbacksAndMessages(null);
        broadcastRound++;
        tvRoundBadge.setText("● 第 " + broadcastRound + " 轮广播");
        tvCount1.setVisibility(View.INVISIBLE);
        tvCount2.setVisibility(View.INVISIBLE);
        tvCount3.setVisibility(View.INVISIBLE);
        resetStepChips();
        tvStatus.setText("有序广播已发出，小鸭子依次报数...");

        tvBoySpeech.setText("小鸭子们，1·2·3 报数！");
        tvBoySpeech.setScaleX(0.85f);
        tvBoySpeech.setScaleY(0.85f);
        tvBoySpeech.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(240)
                .setInterpolator(new OvershootInterpolator(1.5f))
                .start();

        ivBoy.animate()
                .scaleX(1.09f)
                .scaleY(1.09f)
                .setDuration(130)
                .withEndAction(() -> ivBoy.animate().scaleX(1f).scaleY(1f).setDuration(150).start())
                .start();

        ivSoundWave.setAlpha(1f);
        ivSoundWave.setScaleX(0.6f);
        ivSoundWave.setScaleY(0.6f);
        ivSoundWave.animate()
                .scaleX(1.3f)
                .scaleY(1.3f)
                .alpha(0f)
                .setDuration(650)
                .start();

        Log.i(DuckOneReceiver.TAG, "点击喇叭发送有序广播：开始数鸭子！");
        Intent intent = new Intent(ACTION_COUNT_DUCK);
        intent.setPackage(getPackageName());
        sendOrderedBroadcast(intent, null);
    }

    @Override
    public void onDuckCounted(int duckIndex, int number) {
        TextView bubble;
        TextView stepChip;
        ImageView duck;
        View splash;
        if (duckIndex == 1) {
            bubble = tvCount1;
            stepChip = tvStep1;
            duck = ivDuck1;
            splash = splash1;
        } else if (duckIndex == 2) {
            bubble = tvCount2;
            stepChip = tvStep2;
            duck = ivDuck2;
            splash = splash2;
            tvArrow1.setTextColor(0xFFEA580C);
        } else {
            bubble = tvCount3;
            stepChip = tvStep3;
            duck = ivDuck3;
            splash = splash3;
            tvArrow2.setTextColor(0xFFEA580C);
        }

        activateChip(stepChip, duckIndex, number);
        animateWaterSplash(splash);

        bubble.setText(String.valueOf(number));
        bubble.setVisibility(View.VISIBLE);
        bubble.setScaleX(0.35f);
        bubble.setScaleY(0.35f);
        bubble.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(180)
                .setInterpolator(new OvershootInterpolator(1.5f))
                .start();

        duck.animate()
                .scaleX(1.1f)
                .scaleY(1.1f)
                .setDuration(100)
                .withEndAction(() -> duck.animate().scaleX(1f).scaleY(1f).setDuration(120).start())
                .start();

        if (duckIndex == 3) {
            tvStatus.setText("报数完成：1 → 2 → 3！");
            Toast.makeText(this, "小鸭子报数：1、2、3！", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mainHandler.removeCallbacksAndMessages(null);
        if (bobAnim1 != null) bobAnim1.cancel();
        if (bobAnim2 != null) bobAnim2.cancel();
        if (bobAnim3 != null) bobAnim3.cancel();
        unregisterDuckReceivers();
    }
}
