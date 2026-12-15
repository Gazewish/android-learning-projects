package com.hw4.videoplayer;

import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

/**
 * 使用 SurfaceView + MediaPlayer 播放视频：
 * - 触摸屏幕时显示播放/暂停按钮、进度条、当前播放时间及视频总时间；
 * - 触摸事件消失（手指抬起/取消）5 秒后自动隐藏全部控制内容；
 * - 支持进度条拖动跳转、横竖屏切换与退后台恢复播放进度。
 */
public class MainActivity extends AppCompatActivity implements SurfaceHolder.Callback {

    private static final int HIDE_DELAY_SECONDS = 5;
    private static final long PROGRESS_INTERVAL_MS = 250L;

    private View root;
    private View controls;
    private SurfaceView surfaceView;
    private ProgressBar loading;
    private ImageButton btnPlay;
    private ImageButton btnCenter;
    private ImageButton btnRotate;
    private SeekBar seekBar;
    private TextView tvCurrent;
    private TextView tvTotal;
    private TextView tvPlayState;
    private TextView tvAutoHideHint;

    private MediaPlayer player;
    private boolean prepared;
    private boolean userSeeking;
    private int savedPosition;
    private boolean resumePlaying = true;
    private int videoW;
    private int videoH;
    private int hideCountdown;

    private final Handler handler = new Handler(Looper.getMainLooper());

    /** 触摸结束后每秒倒计时，满 5 秒自动隐藏控制层 */
    private final Runnable hideCountdownTask = new Runnable() {
        @Override
        public void run() {
            if (hideCountdown > 0) {
                tvAutoHideHint.setText(String.format(Locale.CHINA, "%ds 后自动隐藏", hideCountdown));
                hideCountdown--;
                handler.postDelayed(this, 1000L);
            } else {
                hideControls();
            }
        }
    };

    /** 定时同步当前时间与进度条 */
    private final Runnable progressTask = new Runnable() {
        @Override
        public void run() {
            if (prepared && player != null && !userSeeking) {
                int pos = player.getCurrentPosition();
                seekBar.setProgress(pos);
                tvCurrent.setText(formatTime(pos));
            }
            handler.postDelayed(this, PROGRESS_INTERVAL_MS);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        root = findViewById(R.id.root);
        controls = findViewById(R.id.controls);
        surfaceView = findViewById(R.id.surface_view);
        loading = findViewById(R.id.loading);
        btnPlay = findViewById(R.id.btn_play);
        btnCenter = findViewById(R.id.btn_center);
        btnRotate = findViewById(R.id.btn_rotate);
        seekBar = findViewById(R.id.seek_bar);
        tvCurrent = findViewById(R.id.tv_current);
        tvTotal = findViewById(R.id.tv_total);
        tvPlayState = findViewById(R.id.tv_play_state);
        tvAutoHideHint = findViewById(R.id.tv_auto_hide_hint);

        surfaceView.getHolder().addCallback(this);

        btnPlay.setOnClickListener(v -> togglePlay());
        btnCenter.setOnClickListener(v -> togglePlay());
        btnRotate.setOnClickListener(v -> toggleOrientation());

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser) {
                    tvCurrent.setText(formatTime(progress));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar sb) {
                userSeeking = true;
                handler.removeCallbacks(hideCountdownTask);
                tvAutoHideHint.setText("拖动进度中");
            }

            @Override
            public void onStopTrackingTouch(SeekBar sb) {
                userSeeking = false;
                if (prepared && player != null) {
                    player.seekTo(sb.getProgress());
                }
                scheduleAutoHide();
            }
        });

        root.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (r - l != or - ol || b - t != ob - ot) {
                fitSurfaceSize();
            }
        });
    }

    // ======================== 触摸控制显示与 5 秒自动隐藏 ========================

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                boolean wasHidden = controls.getVisibility() != View.VISIBLE;
                handler.removeCallbacks(hideCountdownTask);
                showControls();
                tvAutoHideHint.setText("5s 后自动隐藏");
                if (wasHidden) {
                    // 控制层原为隐藏状态：本次触摸仅用于唤出控制栏，避免误触下方按钮
                    return true;
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (!userSeeking) {
                    scheduleAutoHide();
                }
                break;
        }
        return super.dispatchTouchEvent(ev);
    }

    private void scheduleAutoHide() {
        handler.removeCallbacks(hideCountdownTask);
        hideCountdown = HIDE_DELAY_SECONDS;
        handler.post(hideCountdownTask);
    }

    private void showControls() {
        if (controls.getVisibility() == View.VISIBLE && controls.getAlpha() == 1f) {
            return;
        }
        controls.animate().cancel();
        controls.setAlpha(0f);
        controls.setVisibility(View.VISIBLE);
        controls.animate().alpha(1f).setDuration(180).start();
    }

    private void hideControls() {
        controls.animate().cancel();
        controls.animate().alpha(0f).setDuration(260)
                .withEndAction(() -> controls.setVisibility(View.GONE)).start();
    }

    // ======================== SurfaceView 与 MediaPlayer ========================

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        initPlayer(holder);
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        if (player != null) {
            if (prepared) {
                savedPosition = player.getCurrentPosition();
            }
            releasePlayer();
        }
    }

    private void initPlayer(SurfaceHolder holder) {
        releasePlayer();
        loading.setVisibility(View.VISIBLE);
        player = new MediaPlayer();
        player.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                .build());
        try {
            Uri uri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.big_buck_bunny);
            player.setDataSource(this, uri);
        } catch (Exception e) {
            Toast.makeText(this, "视频加载失败：" + e.getMessage(), Toast.LENGTH_LONG).show();
            return;
        }
        player.setDisplay(holder);
        player.setScreenOnWhilePlaying(true);

        player.setOnPreparedListener(mp -> {
            prepared = true;
            loading.setVisibility(View.GONE);
            int duration = mp.getDuration();
            seekBar.setMax(duration);
            tvTotal.setText(formatTime(duration));
            if (savedPosition > 0) {
                mp.seekTo(savedPosition);
            }
            tvCurrent.setText(formatTime(savedPosition));
            seekBar.setProgress(savedPosition);
            if (resumePlaying) {
                mp.start();
            }
            updatePlayStateUi();
            handler.removeCallbacks(progressTask);
            handler.post(progressTask);
        });

        player.setOnVideoSizeChangedListener((mp, w, h) -> {
            videoW = w;
            videoH = h;
            fitSurfaceSize();
        });

        player.setOnCompletionListener(mp -> {
            seekBar.setProgress(seekBar.getMax());
            tvCurrent.setText(formatTime(seekBar.getMax()));
            savedPosition = 0;
            updatePlayStateUi();
            handler.removeCallbacks(hideCountdownTask);
            showControls();
            tvAutoHideHint.setText("播放结束");
        });

        player.setOnBufferingUpdateListener((mp, percent) ->
                seekBar.setSecondaryProgress(seekBar.getMax() * percent / 100));

        player.setOnErrorListener((mp, what, extra) -> {
            Toast.makeText(this, "播放出错 what=" + what, Toast.LENGTH_SHORT).show();
            return true;
        });

        player.prepareAsync();
    }

    private void togglePlay() {
        if (!prepared || player == null) {
            return;
        }
        if (player.isPlaying()) {
            player.pause();
        } else {
            player.start();
        }
        updatePlayStateUi();
    }

    private void toggleOrientation() {
        int current = getResources().getConfiguration().orientation;
        if (current == Configuration.ORIENTATION_LANDSCAPE) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        } else {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        }
    }

    private void updatePlayStateUi() {
        boolean playing = prepared && player != null && player.isPlaying();
        int iconRes = playing ? R.drawable.ic_pause : R.drawable.ic_play;
        btnPlay.setImageResource(iconRes);
        btnCenter.setImageResource(iconRes);
        tvPlayState.setText(playing ? "播放中" : "已暂停");
        tvPlayState.setBackgroundResource(playing ? R.drawable.bg_state_playing : R.drawable.bg_state_paused);
        tvPlayState.setTextColor(getColor(playing ? R.color.amber_bright : R.color.slate_muted));
    }

    private void releasePlayer() {
        handler.removeCallbacks(progressTask);
        prepared = false;
        if (player != null) {
            player.release();
            player = null;
        }
    }

    /** 按视频原始 16:9 宽高比等比适配 SurfaceView，防止画面变形 */
    private void fitSurfaceSize() {
        if (videoW == 0 || videoH == 0) {
            return;
        }
        int cw = root.getWidth();
        int ch = root.getHeight();
        if (cw == 0 || ch == 0) {
            return;
        }
        float scale = Math.min((float) cw / videoW, (float) ch / videoH);
        ViewGroup.LayoutParams lp = surfaceView.getLayoutParams();
        lp.width = Math.round(videoW * scale);
        lp.height = Math.round(videoH * scale);
        ((FrameLayout.LayoutParams) lp).gravity = Gravity.CENTER;
        surfaceView.setLayoutParams(lp);
    }

    private static String formatTime(int ms) {
        int totalSec = Math.max(0, ms / 1000);
        return String.format(Locale.CHINA, "%02d:%02d", totalSec / 60, totalSec % 60);
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        root.post(this::fitSurfaceSize);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (prepared && player != null) {
            resumePlaying = player.isPlaying();
            player.pause();
            updatePlayStateUi();
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        releasePlayer();
        super.onDestroy();
    }
}
