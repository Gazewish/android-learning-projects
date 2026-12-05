package com.example.addcalc;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.animation.CycleInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * 实验内容（2）：整数加法程序 —— 读取两个输入框中的整数，相加后把结果显示到界面顶部。
 *
 * <p>处理流程：取值 → 非空校验 → 合法性校验 → 相加（含溢出判断）→ 显示结果。
 * 数值用 int 解析，求和时先用 long 承接，避免两个 int 相加溢出后得不到正确的判断结果。</p>
 */
public class MainActivity extends AppCompatActivity {

    /** 输入框与其容器（容器用于在输入框下方显示错误提示） */
    private TextInputLayout tilNum1, tilNum2;
    private TextInputEditText etNum1, etNum2;

    /** 操作按钮 */
    private AppCompatButton btnAdd, btnClear;

    /** 结果显示控件 */
    private TextView tvResult, tvExpression;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindViews();
        setListeners();
    }

    /** 绑定布局中的控件 */
    private void bindViews() {
        tilNum1 = findViewById(R.id.til_num1);
        tilNum2 = findViewById(R.id.til_num2);
        etNum1 = findViewById(R.id.et_num1);
        etNum2 = findViewById(R.id.et_num2);
        btnAdd = findViewById(R.id.btn_add);
        btnClear = findViewById(R.id.btn_clear);
        tvResult = findViewById(R.id.tv_result);
        tvExpression = findViewById(R.id.tv_expression);
    }

    /** 注册点击、键盘动作与文本监听 */
    private void setListeners() {
        // 点击「相加」执行计算
        btnAdd.setOnClickListener(v -> calculate());

        // 点击「清空」恢复初始状态
        btnClear.setOnClickListener(v -> resetAll());

        // 第二个输入框的键盘「完成」键同样触发计算
        etNum2.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                calculate();
                return true;
            }
            return false;
        });

        // 用户重新输入时自动清除对应的错误提示
        attachClearErrorWatcher(etNum1, tilNum1);
        attachClearErrorWatcher(etNum2, tilNum2);
    }

    private void attachClearErrorWatcher(TextInputEditText editText, TextInputLayout layout) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                layout.setError(null);
            }
        });
    }

    /** 核心逻辑：取值 → 校验 → 相加 → 显示结果 */
    private void calculate() {
        String s1 = textOf(etNum1);
        String s2 = textOf(etNum2);
        clearErrors();

        // 1. 非空校验
        if (s1.isEmpty()) {
            tilNum1.setError(getString(R.string.error_empty));
            etNum1.requestFocus();
            showError(getString(R.string.error_empty));
            return;
        }
        if (s2.isEmpty()) {
            tilNum2.setError(getString(R.string.error_empty));
            etNum2.requestFocus();
            showError(getString(R.string.error_empty));
            return;
        }

        // 2. 合法性校验：把字符串转成整数，非法输入会抛出 NumberFormatException
        int a, b;
        try {
            a = Integer.parseInt(s1);
        } catch (NumberFormatException e) {
            tilNum1.setError(getString(R.string.error_invalid));
            showError(getString(R.string.error_invalid));
            return;
        }
        try {
            b = Integer.parseInt(s2);
        } catch (NumberFormatException e) {
            tilNum2.setError(getString(R.string.error_invalid));
            showError(getString(R.string.error_invalid));
            return;
        }

        // 3. 求和：先用 long 承接，避免 int 溢出时得不到正确的判断结果
        long sum = (long) a + (long) b;
        if (sum > Integer.MAX_VALUE || sum < Integer.MIN_VALUE) {
            showError(getString(R.string.error_overflow));
            return;
        }

        // 4. 正常显示：算式 + 结果
        hideKeyboard();
        tvExpression.setText(buildExpression(a, b));
        showResult(String.valueOf(sum));
    }

    /** 拼装算式文本，负数显示为「12 − 34」而不是「12 + -34」 */
    private String buildExpression(int a, int b) {
        if (b < 0) {
            return a + "  −  " + Math.abs((long) b) + "  =";
        }
        return a + "  +  " + b + "  =";
    }

    /** 显示计算结果，并带一个轻微的弹入动画 */
    private void showResult(String result) {
        tvResult.setText(result);
        tvResult.setScaleX(0.92f);
        tvResult.setScaleY(0.92f);
        tvResult.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(220)
                .setInterpolator(new OvershootInterpolator())
                .start();
    }

    /** 显示错误状态：结果占位符 + 原因说明 + 抖动提示 */
    private void showError(String message) {
        tvResult.setText(R.string.result_placeholder);
        tvExpression.setText(message);
        tvResult.animate().cancel();
        tvResult.setTranslationX(0f);
        tvResult.animate()
                .translationX(9f)
                .setDuration(90)
                .setInterpolator(new CycleInterpolator(2.5f))
                .withEndAction(() -> tvResult.setTranslationX(0f))
                .start();
    }

    /** 清空输入与结果，回到初始状态 */
    private void resetAll() {
        etNum1.setText("");
        etNum2.setText("");
        clearErrors();
        tvResult.setText(R.string.result_placeholder);
        tvExpression.setText(R.string.expression_placeholder);
        etNum1.requestFocus();
    }

    private void clearErrors() {
        tilNum1.setError(null);
        tilNum2.setError(null);
    }

    private void hideKeyboard() {
        View focus = getCurrentFocus();
        if (focus == null) {
            return;
        }
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
        }
        focus.clearFocus();
    }

    private String textOf(TextView view) {
        CharSequence text = view.getText();
        return text == null ? "" : text.toString().trim();
    }
}
