package com.example.gametermslayout;

import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.gametermslayout.databinding.ActivityMainBinding;
import com.example.gametermslayout.databinding.ItemTermClauseBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * 实验一（深空暗黑科幻风 UI 优化版）：游戏开始界面 —— “我同意游戏条款”
 * <p>
 * 核心布局：纯 LinearLayout 嵌套 + layout_weight 固定上下区域，中部 ScrollView 独立滚动。
 * 优化亮点：
 * 1. 深空星云渐变头图 + 霓虹微光玻璃拟态卡片 + 统一 dimens/colors 视觉令牌；
 * 2. 14 条协议结构化分段呈现，重点条款琥珀微光高亮标注；
 * 3. 实时阅读进度条 + 必须滑动至协议末尾才解锁勾选（附“直达底部”快捷入口）；
 * 4. 勾选后触发发光描边、按钮颜色渐变与锁→火箭图标切换动画；
 * 5. 补全“查看协议要点 / 关于我们 / 退出确认 / 曲率启动”深色 Material 弹窗。
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    private int colorBtnEnabled;
    private int colorBtnDisabled;
    private int colorStrokeEnabled;
    private int colorStrokeDisabled;
    private int colorTextEnabled;
    private int colorTextDisabled;

    /** 是否已滑动至协议底部（用于“完整阅读后才允许勾选”校验） */
    private boolean hasReadToBottom = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        colorBtnEnabled = ContextCompat.getColor(this, R.color.btn_start_enabled);
        colorBtnDisabled = ContextCompat.getColor(this, R.color.btn_start_disabled);
        colorStrokeEnabled = ContextCompat.getColor(this, R.color.neon_emerald_bright);
        colorStrokeDisabled = ContextCompat.getColor(this, R.color.stroke);
        colorTextEnabled = ContextCompat.getColor(this, R.color.white);
        colorTextDisabled = ContextCompat.getColor(this, R.color.btn_start_text_disabled);

        fitSystemBars();
        renderClauses();
        initViews();
    }

    /** 深空暗色主题：状态栏与底部导航栏均采用浅色图标并做好避让 */
    private void fitSystemBars() {
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(false);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightNavigationBars(false);

        final int headerPaddingTop = binding.header.getPaddingTop();
        final int headerPaddingBottom = binding.header.getPaddingBottom();
        final int bottomPaddingBottom = binding.bottomBar.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, 0, bars.right, 0);
            binding.header.setPadding(
                    binding.header.getPaddingLeft(),
                    headerPaddingTop + bars.top,
                    binding.header.getPaddingRight(),
                    headerPaddingBottom);
            binding.bottomBar.setPadding(
                    binding.bottomBar.getPaddingLeft(),
                    binding.bottomBar.getPaddingTop(),
                    binding.bottomBar.getPaddingRight(),
                    bottomPaddingBottom + bars.bottom);
            return insets;
        });
    }

    /** 将 14 条服务条款渲染为结构化条目卡片，并对关键条款做琥珀色高亮 */
    private void renderClauses() {
        Clause[] clauses = {
                new Clause("01", "使用范围说明",
                        "本游戏仅面向个人娱乐使用，禁止任何形式的商业用途、租赁或未授权传播。", false),
                new Clause("02", "未成年人防沉迷保护",
                        "未成年人须在监护人陪同与同意下进行游戏，每日游戏时长请勿超过 1 小时。", true),
                new Clause("03", "公平竞技与反外挂约定",
                        "用户承诺不使用外挂、脚本、修改器等第三方违规工具，不破坏星海竞技公平性。", true),
                new Clause("04", "文明社区行为规范",
                        "禁止在游戏聊天或社区中发布暴力、色情、辱骂、广告及违法违规内容。", false),
                new Clause("05", "违规账号处理机制",
                        "若用户违反协议约定，运营方有权视情节对账号进行警告、限时封禁或永久封禁。", false),
                new Clause("06", "虚拟道具资产规则",
                        "游戏内虚拟道具与星币仅在本游戏内生效，不可兑换现金、禁止线下交易或转让。", true),
                new Clause("07", "版本更新与条款同步",
                        "游戏将持续进行内容与系统版本更新，更新后服务协议内容可能同步调整并公示。", false),
                new Clause("08", "账号密码安全义务",
                        "用户有义务妥善保管个人账号与密码，因个人保管不善导致账号被盗的损失由用户承担。", false),
                new Clause("09", "协议最终解释权",
                        "在法律法规允许的范围内，本协议条款的最终解释权归《星际冒险》开发团队所有。", false),
                new Clause("10", "反欺诈与合法使用",
                        "用户不得利用游戏服务从事网络诈骗、恶意引流或其他违反国家法律法规的活动。", false),
                new Clause("11", "服务器定期维护说明",
                        "游戏服务器会进行定期停机维护与星区扩容，维护期间将暂时无法登录游戏。", false),
                new Clause("12", "问题反馈与客服渠道",
                        "如在航行中遇到程序 BUG 或有任何优化建议，可通过底部「关于我们」页面联系反馈。", false),
                new Clause("13", "官方充值渠道保障",
                        "请务必通过游戏内官方认证渠道进行充值，任何非官方代充渠道造成的损失不予承担。", true),
                new Clause("14", "协议生效与确认",
                        "本协议自用户完整阅读全部条款并勾选「我已阅读并同意」之日起正式生效。", false)
        };

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Clause clause : clauses) {
            ItemTermClauseBinding item = ItemTermClauseBinding.inflate(
                    inflater, binding.termsContainer, false);
            item.tvClauseNum.setText(clause.number);
            item.tvClauseTitle.setText(clause.title);
            item.tvClauseContent.setText(clause.content);

            if (clause.key) {
                item.clauseRoot.setBackgroundResource(R.drawable.bg_clause_highlight);
                item.tvClauseNum.setBackgroundResource(R.drawable.bg_clause_num_key);
                item.tvClauseNum.setTextColor(ContextCompat.getColor(this, R.color.neon_amber_bright));
                item.tvClauseTitle.setTextColor(ContextCompat.getColor(this, R.color.neon_amber_bright));
                item.tvClauseKey.setVisibility(View.VISIBLE);
            }
            binding.termsContainer.addView(item.getRoot());
        }

        // 末尾抵达提示
        TextView endView = new TextView(this);
        endView.setText(R.string.terms_end_marker);
        endView.setTextColor(ContextCompat.getColor(this, R.color.text_tertiary));
        endView.setTextSize(11f);
        endView.setGravity(Gravity.CENTER);
        endView.setPadding(0, dp(6), 0, dp(14));
        binding.termsContainer.addView(endView);
    }

    private void initViews() {
        // 初始状态：未同意，开始游戏按钮置灰锁定
        binding.btnStart.setEnabled(false);
        binding.btnStart.setBackgroundTintList(ColorStateList.valueOf(colorBtnDisabled));
        binding.btnStart.setStrokeColor(ColorStateList.valueOf(colorStrokeDisabled));
        binding.btnStart.setTextColor(colorTextDisabled);
        binding.btnStart.setIconTint(ColorStateList.valueOf(colorTextDisabled));
        binding.tvReadStatus.setText(getString(R.string.terms_progress_fmt, 0));
        binding.pbRead.setProgress(8);

        // 实时监听 ScrollView 滚动进度，抵达底部后解锁勾选
        binding.svTerms.setOnScrollChangeListener((v, scrollX, scrollY, oldScrollX, oldScrollY) ->
                updateScrollProgress(scrollY));

        // 快捷按钮：一键平滑滑动至协议末尾
        binding.tvJumpBottom.setOnClickListener(v -> {
            View child = binding.svTerms.getChildAt(0);
            if (child != null) {
                int targetY = Math.max(0,
                        child.getHeight() + binding.svTerms.getPaddingTop()
                                + binding.svTerms.getPaddingBottom() - binding.svTerms.getHeight());
                binding.svTerms.smoothScrollTo(0, targetY);
                binding.svTerms.postDelayed(this::markReadCompleted, 320);
            }
        });

        // 勾选校验：必须先滑到底部才允许勾选同意
        binding.cbAgree.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked && !hasReadToBottom) {
                buttonView.setChecked(false);
                Toast.makeText(this, R.string.toast_scroll_first, Toast.LENGTH_SHORT).show();
                shakeHintBar();
                return;
            }
            updateStartButtonState(isChecked);
        });

        // 点击游戏图标：轻微旋转动效 + 自检提示
        binding.btnLogo.setOnClickListener(v -> {
            v.animate().rotationBy(360f).setDuration(420).start();
            Toast.makeText(this, R.string.toast_logo, Toast.LENGTH_SHORT).show();
        });

        // 开始游戏：打开曲率引擎就绪弹窗
        binding.btnStart.setOnClickListener(v -> {
            if (binding.cbAgree.isChecked()) {
                new MaterialAlertDialogBuilder(this)
                        .setTitle(R.string.dialog_start_title)
                        .setMessage(R.string.dialog_start_msg)
                        .setPositiveButton(R.string.dialog_start_ok, null)
                        .show();
            } else {
                Toast.makeText(this, R.string.toast_need_agree, Toast.LENGTH_SHORT).show();
            }
        });

        // 查看协议要点弹窗（支持直接阅读完并勾选）
        binding.tvViewTerms.setOnClickListener(v -> showTermsSummaryDialog());

        // 关于我们弹窗
        binding.btnAbout.setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle(R.string.dialog_about_title)
                        .setMessage(R.string.dialog_about_msg)
                        .setPositiveButton(R.string.dialog_terms_close, null)
                        .show());

        // 退出游戏：增加防误触二次确认弹窗
        binding.btnExit.setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle(R.string.dialog_exit_title)
                        .setMessage(R.string.dialog_exit_msg)
                        .setNegativeButton(R.string.dialog_cancel, null)
                        .setPositiveButton(R.string.dialog_exit_confirm, (d, which) -> finish())
                        .show());
    }

    private void updateScrollProgress(int scrollY) {
        View child = binding.svTerms.getChildAt(0);
        if (child == null) return;
        int maxScroll = child.getHeight() - binding.svTerms.getHeight()
                + binding.svTerms.getPaddingTop() + binding.svTerms.getPaddingBottom();
        if (maxScroll <= 0) {
            markReadCompleted();
            return;
        }
        int percent = Math.min(100, Math.max(0, (int) Math.round(scrollY * 100.0 / maxScroll)));
        binding.pbRead.setProgress(Math.max(8, percent));

        if (!hasReadToBottom) {
            binding.tvReadStatus.setText(getString(R.string.terms_progress_fmt, percent));
            if (scrollY >= maxScroll - dp(24) || percent >= 98) {
                markReadCompleted();
            }
        }
    }

    private void markReadCompleted() {
        if (hasReadToBottom) return;
        hasReadToBottom = true;
        binding.pbRead.setProgress(100);
        binding.tvReadStatus.setText(R.string.terms_read_done);
        binding.tvReadStatus.setBackgroundResource(R.drawable.bg_chip_done);
        binding.tvReadStatus.setTextColor(ContextCompat.getColor(this, R.color.neon_emerald_bright));

        binding.readHintBar.setBackgroundResource(R.drawable.bg_hint_bar_done);
        binding.tvReadHint.setText(R.string.terms_hint_unlocked);
        binding.tvReadHint.setTextColor(ContextCompat.getColor(this, R.color.neon_emerald_bright));
        binding.tvJumpBottom.setVisibility(View.GONE);
    }

    private void shakeHintBar() {
        ObjectAnimator.ofFloat(binding.readHintBar, "translationX",
                0f, -12f, 12f, -8f, 8f, -4f, 4f, 0f)
                .setDuration(360)
                .start();
    }

    private void showTermsSummaryDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_terms_title)
                .setMessage(R.string.dialog_terms_msg)
                .setNegativeButton(R.string.dialog_terms_close, null)
                .setPositiveButton(R.string.dialog_terms_agree, (dialog, which) -> {
                    View child = binding.svTerms.getChildAt(0);
                    if (child != null) {
                        int targetY = Math.max(0, child.getHeight() - binding.svTerms.getHeight());
                        binding.svTerms.smoothScrollTo(0, targetY);
                    }
                    markReadCompleted();
                    binding.cbAgree.setChecked(true);
                })
                .show();
    }

    /**
     * 勾选状态驱动：
     * 1. 勾选容器切换翡翠绿微光描边；
     * 2. “开始游戏”按钮通过 ValueAnimator 渐变底色，并由锁定图标切换为火箭启动图标。
     */
    private void updateStartButtonState(boolean agreed) {
        binding.btnStart.setEnabled(agreed);
        binding.agreeBox.setBackgroundResource(
                agreed ? R.drawable.bg_agree_box_checked : R.drawable.bg_agree_box);

        int fromColor = agreed ? colorBtnDisabled : colorBtnEnabled;
        int toColor = agreed ? colorBtnEnabled : colorBtnDisabled;

        ValueAnimator animator = ValueAnimator.ofObject(new ArgbEvaluator(), fromColor, toColor);
        animator.setDuration(260);
        animator.addUpdateListener(animation -> {
            int color = (int) animation.getAnimatedValue();
            binding.btnStart.setBackgroundTintList(ColorStateList.valueOf(color));
        });
        animator.start();

        int textColor = agreed ? colorTextEnabled : colorTextDisabled;
        binding.btnStart.setTextColor(textColor);
        binding.btnStart.setIconResource(agreed ? R.drawable.ic_rocket : R.drawable.ic_lock);
        binding.btnStart.setIconTint(ColorStateList.valueOf(textColor));
        binding.btnStart.setStrokeColor(ColorStateList.valueOf(
                agreed ? colorStrokeEnabled : colorStrokeDisabled));

        if (agreed) {
            binding.btnStart.animate().scaleX(1.02f).scaleY(1.03f).setDuration(120)
                    .withEndAction(() -> binding.btnStart.animate()
                            .scaleX(1f).scaleY(1f).setDuration(120).start())
                    .start();
        }
    }

    private int dp(int value) {
        return (int) (getResources().getDisplayMetrics().density * value + 0.5f);
    }

    /** 单条协议数据结构 */
    private static class Clause {
        final String number;
        final String title;
        final String content;
        final boolean key;

        Clause(String number, String title, String content, boolean key) {
            this.number = number;
            this.title = title;
            this.content = content;
            this.key = key;
        }
    }
}
