package com.example.lianliankan1;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.SystemClock;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.content.ContextCompat;

import com.example.lianliankan1.databinding.ActivityMainBinding;
import com.example.lianliankan1.game.Board;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Locale;

/**
 * 游戏主控：负责关卡、计时、计分、按钮和弹窗。
 * 棋盘逻辑在 {@link Board}，画面在 {@link LianliankanView}。
 */
public class MainActivity extends AppCompatActivity implements LianliankanView.GameListener {

    /**
     * 方块图案，数组下标 + 1 就是 Board 里的 type。
     * 顺序按"好区分"排列：前面的图案形状/颜色差异最大，
     * 关卡越高解锁越多种，避免小图上两个绿水果分不清。
     */
    private static final int[] FRUITS = {
            R.drawable.banana,
            R.drawable.orange,
            R.drawable.grape,
            R.drawable.watermelon,
            R.drawable.apple,
            R.drawable.peach,
            R.drawable.strawberry,
            R.drawable.lemon,
    };

    private static final Level[] LEVELS = {
            new Level(8, 6, 5, 150),
            new Level(8, 6, 6, 150),
            new Level(8, 8, 7, 180),
            new Level(8, 8, 8, 165),
            new Level(10, 8, 8, 200),
    };

    private static final int BASE_SCORE = 100;
    private static final int COMBO_WINDOW_MS = 2500;
    /** 剩余时间低于这个比例时，时间条和数字变成警示色。 */
    private static final float URGENT_RATIO = 0.25f;

    private ActivityMainBinding binding;
    private Board board;

    private int levelIndex;
    private int score;
    private int scoreAtLevelStart;
    private int combo;
    private long lastMatchAt;

    private long totalMs;
    private long leftMs;
    private long deadline;
    private CountDownTimer timer;
    private boolean playing;

    private int best;
    private boolean urgentShown;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 顶栏要给状态栏留出高度，否则标题会被状态栏压住
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, bars.top, 0, bars.bottom);
            binding.appBar.setPadding(0, 0, 0, 0);
            return windowInsets;
        });

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        SharedPreferences prefs = getSharedPreferences("lianliankan", MODE_PRIVATE);
        best = prefs.getInt("best", 0);

        binding.gameView.setFruits(FRUITS);
        binding.gameView.setGameListener(this);

        binding.btnHint.setOnClickListener(v -> {
            if (!playing) {
                return;
            }
            if (!binding.gameView.showHint()) {
                toast(getString(R.string.msg_no_hint));
            }
        });

        binding.btnShuffle.setOnClickListener(v -> {
            if (!playing) {
                return;
            }
            binding.gameView.shuffleBoard();
            combo = 0;
            toast(getString(R.string.msg_shuffled));
        });

        binding.btnRestart.setOnClickListener(v -> confirmRestart());

        startLevel(0);
    }

    // ---------------------------------------------------------------- 关卡

    private void startLevel(int index) {
        levelIndex = index;
        Level config = LEVELS[Math.min(index, LEVELS.length - 1)];
        int overflow = Math.max(0, index - (LEVELS.length - 1));

        board = new Board(config.rows, config.cols, config.types);
        board.generate();
        binding.gameView.setBoard(board);

        scoreAtLevelStart = score;
        combo = 0;
        lastMatchAt = 0;
        urgentShown = false;

        totalMs = Math.max(60, config.seconds - overflow * 15) * 1000L;
        leftMs = totalMs;
        playing = true;

        updateHud();
        startTimer(leftMs);
    }

    private void restartGame() {
        score = 0;
        combo = 0;
        startLevel(0);
    }

    private void confirmRestart() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dlg_restart_title)
                .setMessage(R.string.dlg_restart_msg)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_restart, (dialog, which) -> restartGame())
                .show();
    }

    // ---------------------------------------------------------------- 回调

    @Override
    public void onPairMatched() {
        long now = SystemClock.elapsedRealtime();
        if (now - lastMatchAt <= COMBO_WINDOW_MS) {
            combo = Math.min(combo + 1, 10);
        } else {
            combo = 0;
        }
        lastMatchAt = now;

        score += BASE_SCORE + combo * 20;
        updateHud();

        if (board.remaining() == 0) {
            onLevelCleared();
            return;
        }
        if (!board.hasMove()) {
            binding.gameView.shuffleBoard();
            toast(getString(R.string.msg_no_move));
        }
    }

    @Override
    public void onMismatch() {
        combo = 0;
    }

    // ---------------------------------------------------------------- 胜负

    private void onLevelCleared() {
        playing = false;
        cancelTimer();

        int timeBonus = (int) (leftMs / 1000) * 5;
        score += timeBonus;
        int levelScore = score - scoreAtLevelStart;
        saveBest();
        updateHud();

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dlg_win_title)
                .setMessage("第 " + (levelIndex + 1) + " 关完成\n\n"
                        + "本关得分　" + levelScore + "\n"
                        + "时间奖励　" + timeBonus + "\n"
                        + "总分　　　" + score)
                .setCancelable(false)
                .setNegativeButton(R.string.btn_again, (dialog, which) -> restartGame())
                .setPositiveButton(R.string.btn_next, (dialog, which) -> startLevel(levelIndex + 1))
                .show();
    }

    private void onTimeUp() {
        playing = false;
        combo = 0;
        saveBest();

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dlg_lose_title)
                .setMessage("还剩 " + (board.remaining() / 2) + " 对没消完\n\n"
                        + "本关得分　" + (score - scoreAtLevelStart) + "\n"
                        + "最高分　　" + best)
                .setCancelable(false)
                .setNegativeButton(R.string.btn_again, (dialog, which) -> restartGame())
                .setPositiveButton(R.string.btn_retry, (dialog, which) -> {
                    score = scoreAtLevelStart;
                    startLevel(levelIndex);
                })
                .show();
    }

    private void saveBest() {
        if (score > best) {
            best = score;
            getSharedPreferences("lianliankan", MODE_PRIVATE)
                    .edit().putInt("best", best).apply();
        }
    }

    // ---------------------------------------------------------------- 计时与状态

    private void startTimer(long ms) {
        cancelTimer();
        deadline = SystemClock.elapsedRealtime() + ms;
        timer = new CountDownTimer(ms, 100) {
            @Override
            public void onTick(long millisUntilFinished) {
                leftMs = millisUntilFinished;
                updateTimeUi();
            }

            @Override
            public void onFinish() {
                leftMs = 0;
                updateTimeUi();
                if (playing) {
                    onTimeUp();
                }
            }
        }.start();
    }

    private void cancelTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    private void updateHud() {
        binding.tvLevel.setText(String.valueOf(levelIndex + 1));
        binding.tvScore.setText(String.valueOf(score));
        binding.tvLeft.setText(String.valueOf(board == null ? 0 : board.remaining() / 2));
        updateTimeUi();
    }

    private void updateTimeUi() {
        int seconds = (int) Math.max(0, (leftMs + 999) / 1000);
        binding.tvTime.setText(String.format(Locale.getDefault(), "%02d:%02d",
                seconds / 60, seconds % 60));

        int progress = totalMs <= 0 ? 0 : (int) (1000L * leftMs / totalMs);
        binding.pbTime.setProgress(Math.max(0, Math.min(1000, progress)));

        // 剩余时间不多时整条变红，给玩家一个明确的紧迫信号
        boolean urgent = totalMs > 0 && leftMs / (float) totalMs <= URGENT_RATIO;
        if (urgent != urgentShown) {
            urgentShown = urgent;
            int color = ContextCompat.getColor(this,
                    urgent ? R.color.time_urgent : R.color.time_normal);
            binding.pbTime.setIndicatorColor(color);
            binding.tvTime.setTextColor(urgent ? color
                    : ContextCompat.getColor(this, R.color.text_primary));
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (playing) {
            leftMs = Math.max(0, deadline - SystemClock.elapsedRealtime());
            cancelTimer();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (playing && board != null) {
            startTimer(leftMs);
        }
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private static final class Level {
        final int rows;
        final int cols;
        final int types;
        final int seconds;

        Level(int rows, int cols, int types, int seconds) {
            this.rows = rows;
            this.cols = cols;
            this.types = types;
            this.seconds = seconds;
        }
    }
}
