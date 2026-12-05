package com.example.tablecalc;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * 实验内容（1）：使用 TableLayout 实现一个简单的计算器界面。
 *
 * <p>本程序只负责界面呈现，不实现四则运算逻辑；整数加法的完整实现见实验内容（2）
 * 的“整数加法程序”（另一个独立工程）。</p>
 *
 * <p>界面结构见 res/layout/activity_main.xml：
 * 顶部标签栏、中部算式与结果显示区、底部 TableLayout 的 6 行 × 4 列圆形按键。
 * 所有按键统一在 {@link #bindKeys()} 中绑定点击事件，按下时把按键内容回写到结果区，
 * 用于验证按键响应与布局效果。</p>
 */
public class MainActivity extends AppCompatActivity {

    /** 显示区：算式（小字）与大号结果 */
    private TextView tvExpression, tvResult;

    /** 单次最多输入位数 */
    private static final int MAX_DIGITS = 15;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        tvExpression = findViewById(R.id.tv_expression);
        tvResult = findViewById(R.id.tv_result);
        bindKeys();
    }

    /**
     * 为全部按键绑定点击事件。
     *
     * <p>数字键把数字追加到结果区，功能键在算式区显示按键名称并弹出提示。
     * 这样既能验证每个按键的点击区域与触摸反馈，也方便后续接入真正的运算逻辑。</p>
     */
    private void bindKeys() {
        // 数字键 0~9：把数字追加到结果区末尾
        int[] digitIds = {
                R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
                R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9
        };
        for (int id : digitIds) {
            TextView key = findViewById(id);
            final String digit = key.getText().toString();
            key.setOnClickListener(v -> appendDigit(digit));
        }

        // 运算符
        bindTip(R.id.btn_plus, "+");
        bindTip(R.id.btn_minus, "−");
        bindTip(R.id.btn_multiply, "×");
        bindTip(R.id.btn_divide, "÷");
        bindTip(R.id.btn_dot, ".");
        bindTip(R.id.btn_equals, "=");

        // 功能键
        bindTip(R.id.btn_ac, "AC 清除");
        bindTip(R.id.btn_backspace, "退格");
        bindTip(R.id.btn_sign, "正负号");
        bindTip(R.id.btn_percent, "百分比");

        // 记忆键
        bindTip(R.id.btn_mc, "mc 清除记忆");
        bindTip(R.id.btn_m_plus, "m+ 存入记忆");
        bindTip(R.id.btn_m_minus, "m− 从记忆减去");
        bindTip(R.id.btn_mr, "mr 调出记忆");

        // 标题栏
        bindTip(R.id.btn_keyboard, "收起键盘");
        bindTip(R.id.btn_clear_icon, "历史记录");
        bindTip(R.id.btn_history, "历史记录");
        bindTip(R.id.btn_settings, "设置");
        bindTip(R.id.tab_calc, "计算");
        bindTip(R.id.tab_rate, "汇率");
    }

    /** 数字键：追加到结果区，超过最大位数时忽略 */
    private void appendDigit(String digit) {
        String current = tvResult.getText().toString();
        if (current.equals("0")) {
            current = "";
        }
        if (current.length() >= MAX_DIGITS) {
            return;
        }
        tvResult.setText(current + digit);
    }

    /** 功能键：在算式区显示按键名称，并弹出一个短提示 */
    private void bindTip(int id, String label) {
        findViewById(id).setOnClickListener(v -> {
            tvExpression.setText(label);
            Toast.makeText(this, label, Toast.LENGTH_SHORT).show();
        });
    }
}
