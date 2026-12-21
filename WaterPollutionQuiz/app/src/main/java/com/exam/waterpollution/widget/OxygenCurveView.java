package com.exam.waterpollution.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

/**
 * 原生矢量重绘《水污染控制工程》教材经典图：
 * 不同有机物在不同浓度下微生物的相对耗氧速率曲线（对应选择题第 23 题）。
 */
public class OxygenCurveView extends View {

    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dashPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint curvePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF cardRect = new RectF();
    private final Path path = new Path();

    public OxygenCurveView(Context context) {
        super(context);
        init();
    }

    public OxygenCurveView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public OxygenCurveView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float dp = getResources().getDisplayMetrics().density;

        bgPaint.setColor(Color.parseColor("#F8FAFC"));
        bgPaint.setStyle(Paint.Style.FILL);

        borderPaint.setColor(Color.parseColor("#BAE6FD"));
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(1.2f * dp);

        axisPaint.setColor(Color.parseColor("#334155"));
        axisPaint.setStyle(Paint.Style.STROKE);
        axisPaint.setStrokeWidth(1.8f * dp);

        dashPaint.setColor(Color.parseColor("#64748B"));
        dashPaint.setStyle(Paint.Style.STROKE);
        dashPaint.setStrokeWidth(1.4f * dp);
        dashPaint.setPathEffect(new DashPathEffect(new float[]{6 * dp, 4 * dp}, 0));

        textPaint.setColor(Color.parseColor("#0F172A"));
        textPaint.setTextSize(11.5f * dp);

        curvePaint.setStyle(Paint.Style.STROKE);
        curvePaint.setStrokeWidth(2.4f * dp);
        curvePaint.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float dp = getResources().getDisplayMetrics().density;
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        cardRect.set(dp, dp, w - dp, h - dp);
        canvas.drawRoundRect(cardRect, 10 * dp, 10 * dp, bgPaint);
        canvas.drawRoundRect(cardRect, 10 * dp, 10 * dp, borderPaint);

        float left = 48 * dp;
        float right = w - 26 * dp;
        float top = 28 * dp;
        float bottom = h - 30 * dp;

        // 标题
        textPaint.setFakeBoldText(true);
        textPaint.setColor(Color.parseColor("#0369A1"));
        canvas.drawText("教材补绘图：微生物相对耗氧速率～有机物浓度曲线", 14 * dp, 19 * dp, textPaint);

        // 坐标轴
        canvas.drawLine(left, bottom, left, top, axisPaint);
        canvas.drawLine(left, bottom, right, bottom, axisPaint);
        // 箭头
        canvas.drawLine(left, top, left - 4 * dp, top + 7 * dp, axisPaint);
        canvas.drawLine(left, top, left + 4 * dp, top + 7 * dp, axisPaint);
        canvas.drawLine(right, bottom, right - 7 * dp, bottom - 4 * dp, axisPaint);
        canvas.drawLine(right, bottom, right - 7 * dp, bottom + 4 * dp, axisPaint);

        // 100% 内源呼吸基准线（中部偏下）
        float baseY = top + (bottom - top) * 0.56f;
        path.reset();
        path.moveTo(left, baseY);
        path.lineTo(right - 10 * dp, baseY);
        canvas.drawPath(path, dashPaint);

        textPaint.setFakeBoldText(false);
        textPaint.setColor(Color.parseColor("#475569"));
        textPaint.setTextSize(10.5f * dp);
        canvas.drawText("100%", 10 * dp, baseY + 4 * dp, textPaint);
        canvas.drawText("(内源)", 8 * dp, baseY + 16 * dp, textPaint);
        canvas.drawText("有机物浓度 C →", right - 88 * dp, bottom + 19 * dp, textPaint);

        float spanX = right - left - 28 * dp;

        // 曲线 ①：内源呼吸线上方大幅上升（可生化）
        curvePaint.setColor(Color.parseColor("#16A34A"));
        path.reset();
        path.moveTo(left, baseY);
        path.cubicTo(
                left + spanX * 0.25f, baseY - (baseY - top) * 0.45f,
                left + spanX * 0.55f, top + 12 * dp,
                left + spanX, top + 6 * dp);
        canvas.drawPath(path, curvePaint);
        textPaint.setFakeBoldText(true);
        textPaint.setTextSize(12f * dp);
        textPaint.setColor(Color.parseColor("#15803D"));
        canvas.drawText("①", left + spanX + 5 * dp, top + 11 * dp, textPaint);

        // 曲线 ②：略高于内源呼吸线平缓上升（难生化）
        curvePaint.setColor(Color.parseColor("#0284C7"));
        path.reset();
        path.moveTo(left, baseY);
        path.cubicTo(
                left + spanX * 0.3f, baseY - (baseY - top) * 0.14f,
                left + spanX * 0.65f, baseY - (baseY - top) * 0.24f,
                left + spanX, baseY - (baseY - top) * 0.28f);
        canvas.drawPath(path, curvePaint);
        textPaint.setColor(Color.parseColor("#0369A1"));
        canvas.drawText("②", left + spanX + 5 * dp, baseY - (baseY - top) * 0.26f, textPaint);

        // 曲线 ③：与内源呼吸基准线重合水平（不可生化无毒）
        curvePaint.setColor(Color.parseColor("#0D9488"));
        path.reset();
        path.moveTo(left, baseY);
        path.lineTo(left + spanX, baseY);
        canvas.drawPath(path, curvePaint);
        textPaint.setColor(Color.parseColor("#0F766E"));
        canvas.drawText("③", left + spanX + 5 * dp, baseY + 4 * dp, textPaint);

        // 曲线 ④：跌至内源呼吸线以下持续下降（不可生化有毒）
        curvePaint.setColor(Color.parseColor("#DC2626"));
        path.reset();
        path.moveTo(left, baseY);
        path.cubicTo(
                left + spanX * 0.3f, baseY + (bottom - baseY) * 0.28f,
                left + spanX * 0.6f, baseY + (bottom - baseY) * 0.68f,
                left + spanX, bottom - 8 * dp);
        canvas.drawPath(path, curvePaint);
        textPaint.setColor(Color.parseColor("#B91C1C"));
        canvas.drawText("④", left + spanX + 5 * dp, bottom - 5 * dp, textPaint);
    }
}
