package cn.itcast.monitordata;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "监测数据变化";
    private static final Uri OBSERVE_URI =
            Uri.parse("content://cn.itcast.contentobserverdb.personprovider/info");

    private MyObserver myObserver;
    private TextView tvEventCount;
    private TextView tvLastTime;
    private TextView tvEmptyHint;
    private LinearLayout llEventList;
    private AnimatorSet pulseSet;
    private int eventCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        View root = findViewById(R.id.monitor_root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), insets.top + 28, v.getPaddingRight(), insets.bottom + 24);
            return windowInsets;
        });

        tvEventCount = findViewById(R.id.tv_event_count);
        tvLastTime = findViewById(R.id.tv_last_time);
        tvEmptyHint = findViewById(R.id.tv_empty_hint);
        llEventList = findViewById(R.id.ll_event_list);

        startRadarPulse(findViewById(R.id.view_pulse_ring));

        findViewById(R.id.btn_clear_logs).setOnClickListener(v -> {
            eventCount = 0;
            tvEventCount.setText("0 次");
            tvLastTime.setText("--:--:--");
            llEventList.removeAllViews();
            tvEmptyHint.setVisibility(View.VISIBLE);
        });

        findViewById(R.id.btn_open_db_app).setOnClickListener(v -> {
            Intent launch = getPackageManager().getLaunchIntentForPackage("cn.itcast.contentobserverdb");
            if (launch != null) {
                startActivity(launch);
            } else {
                Toast.makeText(this, "请先安装 ContentObserverDB", Toast.LENGTH_SHORT).show();
            }
        });

        myObserver = new MyObserver(new Handler(Looper.getMainLooper()));
        getContentResolver().registerContentObserver(OBSERVE_URI, true, myObserver);
    }

    private void startRadarPulse(View ring) {
        ObjectAnimator sx = ObjectAnimator.ofFloat(ring, "scaleX", 0.6f, 1.45f);
        ObjectAnimator sy = ObjectAnimator.ofFloat(ring, "scaleY", 0.6f, 1.45f);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(ring, "alpha", 0.9f, 0f);
        sx.setRepeatCount(ValueAnimator.INFINITE);
        sy.setRepeatCount(ValueAnimator.INFINITE);
        alpha.setRepeatCount(ValueAnimator.INFINITE);
        pulseSet = new AnimatorSet();
        pulseSet.playTogether(sx, sy, alpha);
        pulseSet.setDuration(1600);
        pulseSet.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (pulseSet != null) {
            pulseSet.cancel();
        }
        if (myObserver != null) {
            getContentResolver().unregisterContentObserver(myObserver);
        }
    }

    private class MyObserver extends ContentObserver {

        public MyObserver(Handler handler) {
            super(handler);
        }

        @Override
        public void onChange(boolean selfChange) {
            super.onChange(selfChange);
            Log.i(TAG, "有人动了你的数据库!");
            eventCount++;

            Date now = new Date();
            String fullTime = new SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault()).format(now);
            String shortTime = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(now);

            tvEventCount.setText(eventCount + " 次");
            tvLastTime.setText(shortTime);
            tvEmptyHint.setVisibility(View.GONE);

            View card = LayoutInflater.from(MainActivity.this)
                    .inflate(R.layout.item_event_card, llEventList, false);
            TextView tvIndex = card.findViewById(R.id.tv_event_index);
            TextView tvTime = card.findViewById(R.id.tv_event_time);
            tvIndex.setText("#" + eventCount);
            tvTime.setText(fullTime);

            card.setAlpha(0f);
            card.setTranslationY(-16f);
            llEventList.addView(card, 0);
            card.animate().alpha(1f).translationY(0f).setDuration(260).start();
        }
    }
}
