package com.example.register;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.animation.ValueAnimator;

import androidx.annotation.Nullable;

import java.util.Random;

/**
 * 登录页顶部那四个几何小人：紫色高块、墨黑高块、琥珀半圆、柠檬圆顶。
 * 几何数据照搬 uni-app 的 components/animated-characters（基准舞台 560x400）。
 * <p>
 * 所有状态都用 0~1 的权重做缓动，不直接跳变：呼吸、瞳孔游移、眨眼、
 * 对视、扭头躲、偷看、哭脸都是连续过渡，嘴形也会在普通表情和哭脸之间变形。
 */
public class CharactersView extends View {

    private static final float STAGE_H = 400f;
    private static final float CONTENT_LEFT = 20f;
    private static final float CONTENT_W = 450f;
    private static final long FALL_DURATION = 700L;
    private static final float SMOOTH = 0.16f;

    private static final class Character {
        float left;
        float width;
        float height;
        float radius;
        int color;
        boolean hasWhite;
        float eyeSize;
        float pupilSize;
        float gap;
        float maxDistance;
        float eyesLeft;
        float eyesTop;
        float lookLeft;
        float lookTop;
        float hideLeft;
        float hideTop;
        String mouth;
        float mouthLeft;
        float mouthTop;
        float mouthHideLeft;
        float mouthHideTop;
        float mouthWidth;
        float mouthHeight;
        float sadWidth;
        float sadHeight;
        int mouthColor;
        long delay;
    }

    private final Character[] characters;
    private final Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint facePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path shapePath = new Path();
    private final RectF shapeRect = new RectF();
    private final RectF tearRect = new RectF();
    private final Random random = new Random();

    private float progress;
    private float phase;
    private float shakeX;
    private float tearProgress;
    private float blinkW;
    private long blinkAt = -1;
    private int blinkIndex = -1;

    private float lookW;
    private float hideW;
    private float peekW;
    private float errorW;
    private float typeW;

    private boolean typing;
    private boolean looking;
    private boolean hiding;
    private boolean peeking;
    private boolean peekingNow;
    private boolean error;

    private ValueAnimator tearAnimator;

    private final Runnable stopLooking = () -> {
        looking = false;
    };

    private final Runnable stopPeek = () -> {
        peekingNow = false;
        schedulePeek();
    };

    private final Runnable startPeek = () -> {
        if (!peeking) {
            return;
        }
        peekingNow = true;
        postDelayed(stopPeek, 1300);
    };

    private final Runnable blinker = new Runnable() {
        @Override
        public void run() {
            blinkIndex = random.nextInt(2);
            blinkAt = SystemClock.uptimeMillis();
            postDelayed(this, 2400 + random.nextInt(2600));
        }
    };

    /** 统一的心跳：推进呼吸相位，并把各个状态权重缓动到目标值 */
    private final Runnable idleTick = new Runnable() {
        @Override
        public void run() {
            long now = SystemClock.uptimeMillis();
            phase = (now % 4200L) / 4200f * (float) (Math.PI * 2);

            lookW = approach(lookW, looking ? 1f : 0f);
            hideW = approach(hideW, (hiding && !error) ? 1f : 0f);
            peekW = approach(peekW, peekingNow ? 1f : 0f);
            errorW = approach(errorW, error ? 1f : 0f);
            typeW = approach(typeW, (typing || hiding) ? 1f : 0f);

            if (blinkAt > 0) {
                float t = (now - blinkAt) / 300f;
                if (t >= 1f) {
                    blinkAt = -1;
                    blinkW = 0f;
                } else {
                    // 0 → 1 → 0，闭眼和睁眼都是平滑的
                    blinkW = (float) Math.sin(Math.PI * t);
                }
            }

            invalidate();
            postDelayed(this, 33);
        }
    };

    private static float approach(float current, float target) {
        return current + (target - current) * SMOOTH;
    }

    private static float lerp(float from, float to, float weight) {
        return from + (to - from) * weight;
    }

    public CharactersView(Context context) {
        this(context, null);
    }

    public CharactersView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        characters = buildCharacters();
        facePaint.setStyle(Paint.Style.FILL);
    }

    private static Character[] buildCharacters() {
        Character purple = new Character();
        purple.left = 96;
        purple.width = 168;
        purple.height = 380;
        purple.radius = 12;
        purple.color = 0xFFA855F7;
        purple.hasWhite = true;
        purple.eyeSize = 20;
        purple.pupilSize = 8;
        purple.gap = 30;
        purple.maxDistance = 6;
        purple.eyesLeft = 36;
        purple.eyesTop = 52;
        purple.lookLeft = 48;
        purple.lookTop = 76;
        purple.hideLeft = 14;
        purple.hideTop = 46;
        purple.mouth = "dot";
        purple.mouthLeft = 62;
        purple.mouthTop = 98;
        purple.mouthHideLeft = 44;
        purple.mouthHideTop = 92;
        purple.mouthWidth = 24;
        purple.mouthHeight = 9;
        purple.sadWidth = 22;
        purple.sadHeight = 10;
        purple.mouthColor = 0xFF2B2D36;
        purple.delay = 0;

        Character ink = new Character();
        ink.left = 250;
        ink.width = 118;
        ink.height = 300;
        ink.radius = 10;
        ink.color = 0xFF2B2D36;
        ink.hasWhite = true;
        ink.eyeSize = 22;
        ink.pupilSize = 9;
        ink.gap = 22;
        ink.maxDistance = 5;
        ink.eyesLeft = 26;
        ink.eyesTop = 42;
        ink.lookLeft = 34;
        ink.lookTop = 16;
        ink.hideLeft = 8;
        ink.hideTop = 38;
        ink.mouth = null;
        ink.mouthLeft = 42;
        ink.mouthTop = 96;
        ink.mouthHideLeft = 24;
        ink.mouthHideTop = 94;
        ink.mouthWidth = 30;
        ink.mouthHeight = 12;
        ink.sadWidth = 30;
        ink.sadHeight = 12;
        ink.mouthColor = 0xFFFFFFFF;
        ink.delay = 90;

        Character amber = new Character();
        amber.left = 20;
        amber.width = 250;
        amber.height = 210;
        amber.radius = 130;
        amber.color = 0xFFFFC94A;
        amber.hasWhite = false;
        amber.eyeSize = 13;
        amber.pupilSize = 13;
        amber.gap = 34;
        amber.maxDistance = 6;
        amber.eyesLeft = 88;
        amber.eyesTop = 82;
        amber.lookLeft = -1;
        amber.lookTop = -1;
        amber.hideLeft = 52;
        amber.hideTop = 78;
        amber.mouth = "smile";
        amber.mouthLeft = 109;
        amber.mouthTop = 106;
        amber.mouthHideLeft = 78;
        amber.mouthHideTop = 102;
        amber.mouthWidth = 32;
        amber.mouthHeight = 16;
        amber.sadWidth = 34;
        amber.sadHeight = 15;
        amber.mouthColor = 0xFF2B2D36;
        amber.delay = 180;

        Character lemon = new Character();
        lemon.left = 330;
        lemon.width = 140;
        lemon.height = 250;
        lemon.radius = 70;
        lemon.color = 0xFFF2E33C;
        lemon.hasWhite = false;
        lemon.eyeSize = 12;
        lemon.pupilSize = 12;
        lemon.gap = 26;
        lemon.maxDistance = 6;
        lemon.eyesLeft = 44;
        lemon.eyesTop = 58;
        lemon.lookLeft = -1;
        lemon.lookTop = -1;
        lemon.hideLeft = 20;
        lemon.hideTop = 54;
        lemon.mouth = "line";
        lemon.mouthLeft = 46;
        lemon.mouthTop = 96;
        lemon.mouthHideLeft = 24;
        lemon.mouthHideTop = 92;
        lemon.mouthWidth = 48;
        lemon.mouthHeight = 7;
        lemon.sadWidth = 34;
        lemon.sadHeight = 14;
        lemon.mouthColor = 0xFF2B2D36;
        lemon.delay = 270;

        return new Character[]{purple, ink, amber, lemon};
    }

    public void setTyping(boolean value) {
        if (typing == value) {
            return;
        }
        typing = value;
        removeCallbacks(stopLooking);
        if (value) {
            looking = true;
            postDelayed(stopLooking, 900);
        } else {
            looking = false;
        }
    }

    public void setPasswordState(int length, boolean visible) {
        boolean nowHiding = length > 0 && !visible;
        boolean nowPeeking = length > 0 && visible;
        if (hiding != nowHiding || peeking != nowPeeking) {
            hiding = nowHiding;
            peeking = nowPeeking;
            removeCallbacks(startPeek);
            removeCallbacks(stopPeek);
            peekingNow = false;
            if (peeking) {
                schedulePeek();
            }
        }
    }

    private void schedulePeek() {
        if (!peeking) {
            return;
        }
        removeCallbacks(startPeek);
        postDelayed(startPeek, 1200 + random.nextInt(1800));
    }

    public void playError() {
        error = true;
        ValueAnimator shake = ValueAnimator.ofFloat(0f, 1f);
        shake.setDuration(520L);
        shake.setInterpolator(new DecelerateInterpolator());
        shake.addUpdateListener(a -> {
            float t = (float) a.getAnimatedValue();
            shakeX = (float) Math.sin(t * Math.PI * 6) * 9f * (1f - t);
        });
        shake.start();

        if (tearAnimator == null) {
            tearAnimator = ValueAnimator.ofFloat(0f, 1f);
            tearAnimator.setDuration(1300L);
            tearAnimator.setRepeatCount(ValueAnimator.INFINITE);
            tearAnimator.addUpdateListener(a -> tearProgress = (float) a.getAnimatedValue());
        }
        if (!tearAnimator.isStarted()) {
            tearAnimator.start();
        }
    }

    public void clearError() {
        if (!error) {
            return;
        }
        error = false;
        if (tearAnimator != null && tearAnimator.isStarted()) {
            tearAnimator.cancel();
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(1270L);
        animator.setInterpolator(new DecelerateInterpolator(1.4f));
        animator.addUpdateListener(a -> progress = (float) a.getAnimatedValue());
        animator.start();
        postDelayed(blinker, 1600);
        post(idleTick);
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(blinker);
        removeCallbacks(stopLooking);
        removeCallbacks(startPeek);
        removeCallbacks(stopPeek);
        removeCallbacks(idleTick);
        if (tearAnimator != null) {
            tearAnimator.cancel();
        }
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (getWidth() == 0 || getHeight() == 0) {
            return;
        }
        float scale = Math.min(getWidth() / CONTENT_W, getHeight() / STAGE_H);
        float tx = (getWidth() - CONTENT_W * scale) / 2f - CONTENT_LEFT * scale;
        float ty = getHeight() - STAGE_H * scale;

        canvas.save();
        canvas.translate(tx, ty);
        canvas.scale(scale, scale);
        for (int i = 0; i < characters.length; i++) {
            drawCharacter(canvas, characters[i], i);
        }
        canvas.restore();
    }

    private void drawCharacter(Canvas canvas, Character c, int index) {
        float local = ((progress * 1270f) - c.delay) / FALL_DURATION;
        local = Math.max(0f, Math.min(1f, local));
        // 缓出 + 落地后一点回弹，不再是直线砸下来
        float eased = 1f - (1f - local) * (1f - local);
        float bounce = local > 0.8f
                ? (float) Math.sin((local - 0.8f) / 0.2f * Math.PI) * 10f
                : 0f;
        float fall = 520f * (1f - eased) + bounce;

        boolean isPurple = "dot".equals(c.mouth);
        boolean isInk = c.mouth == null;

        float height = c.height + (isPurple ? 26f * typeW : 0f);
        float top = STAGE_H - height;

        float bob = progress >= 1f
                ? (float) Math.sin(phase + index * 0.9) * 2.2f
                : 0f;

        float skewDeg = isPurple
                ? 5f * hideW
                : isInk ? 4f * hideW + 9f * lookW : 0f;
        float shiftX = isPurple
                ? -14f * hideW
                : isInk ? 18f * lookW : 0f;

        canvas.save();
        canvas.translate(shakeX + shiftX, -fall + bob);
        if (skewDeg != 0f) {
            float pivotX = c.left + c.width / 2f;
            canvas.translate(pivotX, STAGE_H);
            canvas.skew((float) Math.tan(Math.toRadians(skewDeg)), 0f);
            canvas.translate(-pivotX, -STAGE_H);
        }

        shapeRect.set(c.left, top, c.left + c.width, top + height);
        shapePath.reset();
        float r = c.radius;
        shapePath.addRoundRect(shapeRect, new float[]{r, r, r, r, 0f, 0f, 0f, 0f},
                Path.Direction.CW);
        bodyPaint.setColor(c.color);
        canvas.drawPath(shapePath, bodyPaint);

        // 眼位：静息 → 对视 → 扭头 → 偷看，逐级插值
        float eyeLeft = c.eyesLeft;
        float eyeTop = c.eyesTop;
        if (c.lookLeft >= 0) {
            eyeLeft = lerp(eyeLeft, c.lookLeft, lookW);
            eyeTop = lerp(eyeTop, c.lookTop, lookW);
        }
        eyeLeft = lerp(eyeLeft, c.hideLeft, hideW);
        eyeTop = lerp(eyeTop, c.hideTop, hideW);
        if (isPurple) {
            eyeLeft += 12f * peekW;
            eyeTop += 10f * peekW;
        }
        eyeLeft = c.left + eyeLeft;
        eyeTop = top + eyeTop;

        // 瞳孔：静息游移 → 对视 → 偷看 → 扭头 → 出错，逐级插值
        float pupilX = (float) Math.sin(phase * 0.8f + index) * 1.8f;
        float pupilY = (float) Math.cos(phase * 0.6f + index) * 1.4f;
        float lookX = isPurple ? 4f : isInk ? 0f : pupilX;
        float lookY = isPurple ? 5f : isInk ? -5f : pupilY;
        pupilX = lerp(pupilX, lookX, lookW);
        pupilY = lerp(pupilY, lookY, lookW);
        if (isPurple) {
            pupilX = lerp(pupilX, 9f, peekW);
            pupilY = lerp(pupilY, 10f, peekW);
        }
        pupilX = lerp(pupilX, -c.maxDistance, hideW);
        pupilY = lerp(pupilY, -Math.min(2f, c.maxDistance), hideW);
        pupilX = lerp(pupilX, 0f, errorW);
        pupilY = lerp(pupilY, Math.min(4f, c.maxDistance), errorW);

        float blink = (index == blinkIndex && c.hasWhite) ? blinkW : 0f;
        drawEye(canvas, eyeLeft, eyeTop, c, pupilX, pupilY, blink);
        drawEye(canvas, eyeLeft + c.eyeSize + c.gap, eyeTop, c, pupilX, pupilY, blink);

        if (errorW > 0.01f) {
            drawTear(canvas, eyeLeft, eyeTop, c, errorW);
        }

        drawMouth(canvas, c, top);
        canvas.restore();
    }

    private void drawEye(Canvas canvas, float left, float top, Character c,
                         float pupilX, float pupilY, float blink) {
        float cx = left + c.eyeSize / 2f;
        float cy = top + c.eyeSize / 2f;

        canvas.save();
        if (blink > 0f) {
            canvas.scale(1f, 1f - 0.88f * blink, cx, cy);
        }
        if (c.hasWhite) {
            facePaint.setColor(0xFFFFFFFF);
            canvas.drawCircle(cx, cy, c.eyeSize / 2f, facePaint);
        }
        facePaint.setColor(0xFF2B2D36);
        canvas.drawCircle(cx + pupilX, cy + pupilY, c.pupilSize / 2f, facePaint);
        canvas.restore();
    }

    /** 嘴形在普通表情与哭脸之间连续变形：圆角半径、尺寸、位置全部插值 */
    private void drawMouth(Canvas canvas, Character c, float top) {
        float mx = lerp(c.mouthLeft, c.mouthHideLeft, hideW);
        float my = lerp(c.mouthTop, c.mouthHideTop, hideW);
        float mw = lerp(c.mouthWidth, c.sadWidth, errorW);
        float mh = lerp(c.mouthHeight, c.sadHeight, errorW);
        float rr = mh / 2f;

        float[] base;
        if (c.mouth == null || "dot".equals(c.mouth) || "line".equals(c.mouth)) {
            base = new float[]{rr, rr, rr, rr, rr, rr, rr, rr};
        } else if ("smile".equals(c.mouth)) {
            base = new float[]{0f, 0f, 0f, 0f, rr, rr, rr, rr};
        } else {
            base = new float[]{rr, rr, rr, rr, 0f, 0f, 0f, 0f};
        }
        float[] sad = new float[]{rr, rr, rr, rr, 0f, 0f, 0f, 0f};

        float[] radii = new float[8];
        for (int i = 0; i < 8; i++) {
            radii[i] = lerp(base[i], sad[i], errorW);
        }

        // 墨黑小人平时没嘴，出错时长出一张白色哭嘴
        float alpha = c.mouth == null ? errorW : 1f;
        if (alpha <= 0.01f) {
            return;
        }

        shapeRect.set(c.left + mx, top + my, c.left + mx + mw, top + my + mh);
        shapePath.reset();
        shapePath.addRoundRect(shapeRect, radii, Path.Direction.CW);
        facePaint.setColor(c.mouthColor);
        facePaint.setAlpha((int) (255 * alpha));
        canvas.drawPath(shapePath, facePaint);
        facePaint.setAlpha(255);
    }

    private void drawTear(Canvas canvas, float eyeLeft, float eyeTop,
                          Character c, float weight) {
        float cx = eyeLeft + c.eyeSize / 2f + 2f;
        float cy = eyeTop + c.eyeSize + 6f + tearProgress * 16f;
        int alpha = tearProgress < 0.25f
                ? (int) (255 * (tearProgress / 0.25f))
                : (int) (255 * (1f - (tearProgress - 0.25f) / 0.75f));
        facePaint.setColor(0xFF4FC3F7);
        facePaint.setAlpha((int) (Math.max(0, Math.min(255, alpha)) * weight));
        tearRect.set(cx - 3f, cy - 4f, cx + 3f, cy + 4f);
        canvas.drawOval(tearRect, facePaint);
        facePaint.setAlpha(255);
    }
}
