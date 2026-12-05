package com.example.lianliankan1;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.lianliankan1.game.Board;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * 棋盘控件：负责画方块、处理点击、画连线。
 * 所有游戏规则（能不能消、怎么连）都放在 {@link Board} 里，这里只管表现。
 */
public class LianliankanView extends View {

    public interface GameListener {
        /** 成功消掉一对（此时棋盘已经减掉这两个方块）。 */
        void onPairMatched();

        /** 点了两个对不上、或者连不通的方块。 */
        void onMismatch();
    }

    /** 消除后两方块连线的显示时长。 */
    private static final long LINK_DURATION = 380L;
    /** 方块消失动画时长。 */
    private static final long POP_DURATION = 260L;
    /** 提示光圈显示时长。 */
    private static final long HINT_DURATION = 2800L;
    /** 选中方块的呼吸周期。 */
    private static final float BREATH_PERIOD = 900f;

    private final Paint tilePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint boardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ringHaloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF rect = new RectF();
    private final RectF dst = new RectF();
    private final Path linePath = new Path();
    private final List<Pop> pops = new ArrayList<>();

    private Board board;
    private Bitmap[] fruitBitmaps;
    private GameListener listener;

    private float cell;
    private float originX;
    private float originY;

    private int selectedRow = -1;
    private int selectedCol = -1;

    private int hintRow1 = -1;
    private int hintCol1 = -1;
    private int hintRow2 = -1;
    private int hintCol2 = -1;
    private long hintStart;

    private List<int[]> linkPoints;
    private long linkStart;

    private float downX;
    private float downY;
    private final int touchSlop;

    public LianliankanView(Context context) {
        this(context, null);
    }

    public LianliankanView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public LianliankanView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();

        tilePaint.setColor(ContextCompat.getColor(context, R.color.tile_bg));
        shadowPaint.setColor(ContextCompat.getColor(context, R.color.tile_shadow));
        borderPaint.setColor(ContextCompat.getColor(context, R.color.tile_border));
        borderPaint.setStyle(Paint.Style.STROKE);
        boardPaint.setColor(ContextCompat.getColor(context, R.color.board_bg));
        ringPaint.setStyle(Paint.Style.STROKE);
        ringHaloPaint.setStyle(Paint.Style.STROKE);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);
        linePaint.setColor(ContextCompat.getColor(context, R.color.link_line));
        dotPaint.setStyle(Paint.Style.FILL);
        dotPaint.setColor(ContextCompat.getColor(context, R.color.link_line));

        setClickable(true);
    }

    public void setGameListener(GameListener listener) {
        this.listener = listener;
    }

    /** 传入水果图片资源，顺序即方块种类编号（type 从 1 开始）。 */
    public void setFruits(int[] drawableIds) {
        if (drawableIds == null) {
            fruitBitmaps = null;
            invalidate();
            return;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        // 这些图放在 drawable-nodpi 里，关掉缩放避免按屏幕密度被放大
        options.inScaled = false;
        fruitBitmaps = new Bitmap[drawableIds.length];
        for (int i = 0; i < drawableIds.length; i++) {
            fruitBitmaps[i] = BitmapFactory.decodeResource(getResources(), drawableIds[i], options);
        }
        invalidate();
    }

    public void setBoard(Board board) {
        this.board = board;
        selectedRow = -1;
        selectedCol = -1;
        clearHint();
        pops.clear();
        linkPoints = null;
        requestLayout();
        invalidate();
    }

    public Board getBoard() {
        return board;
    }

    /** 洗牌，并清掉当前选中状态。 */
    public void shuffleBoard() {
        if (board == null) {
            return;
        }
        board.shuffle();
        selectedRow = -1;
        selectedCol = -1;
        clearHint();
        invalidate();
    }

    /** 提示一对可消的方块，返回是否找到。 */
    public boolean showHint() {
        if (board == null) {
            return false;
        }
        int[] pair = board.findHintPair();
        if (pair == null) {
            return false;
        }
        hintRow1 = pair[0];
        hintCol1 = pair[1];
        hintRow2 = pair[2];
        hintCol2 = pair[3];
        hintStart = SystemClock.elapsedRealtime();
        invalidate();
        return true;
    }

    private void clearHint() {
        hintRow1 = -1;
        hintCol1 = -1;
        hintRow2 = -1;
        hintCol2 = -1;
    }

    // ------------------------------------------------------------------ 绘制

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (board == null) {
            return;
        }
        computeLayout();

        long now = SystemClock.elapsedRealtime();
        boolean animating = false;

        drawBoardPanel(canvas);

        // 方块本体
        for (int r = 1; r <= board.rows(); r++) {
            for (int c = 1; c <= board.cols(); c++) {
                int type = board.typeAt(r, c);
                if (type != Board.EMPTY) {
                    drawTile(canvas, r, c, type, 1f, 255);
                }
            }
        }

        // 正在消失的方块：先放大再缩没，透明度同步衰减
        if (!pops.isEmpty()) {
            Iterator<Pop> iterator = pops.iterator();
            while (iterator.hasNext()) {
                Pop pop = iterator.next();
                float t = (now - pop.start) / (float) POP_DURATION;
                if (t >= 1f) {
                    iterator.remove();
                    continue;
                }
                float eased = 1f - (1f - t) * (1f - t);
                float scale = 1f + 0.16f * eased - 0.30f * t * t;
                int alpha = (int) (255 * (1f - eased));
                drawTile(canvas, pop.row, pop.col, pop.type, scale, alpha);
                animating = true;
            }
        }

        // 选中态：橙色描边 + 外部柔光，随呼吸轻微明暗
        if (selectedRow > 0) {
            float phase = (now % (long) BREATH_PERIOD) / BREATH_PERIOD;
            float breath = 0.5f + 0.5f * (float) Math.sin(phase * 2 * Math.PI);

            int haloAlpha = (int) (50 + 40 * breath);
            ringHaloPaint.setColor(ContextCompat.getColor(getContext(), R.color.ring_select));
            ringHaloPaint.setStrokeWidth(cell * 0.20f);
            ringHaloPaint.setAlpha(haloAlpha);
            drawRing(canvas, selectedRow, selectedCol, cell * 0.30f, ringHaloPaint);

            ringPaint.setColor(ContextCompat.getColor(getContext(), R.color.ring_select));
            ringPaint.setStrokeWidth(cell * 0.075f);
            ringPaint.setAlpha((int) (200 + 55 * breath));
            drawRing(canvas, selectedRow, selectedCol, cell * 0.055f, ringPaint);
            animating = true;
        }

        // 提示：蓝色圆圈在水波纹式扩散
        if (hintRow1 > 0) {
            if (now - hintStart > HINT_DURATION) {
                clearHint();
            } else {
                float phase = (now - hintStart) / 500f;
                int halo = (int) (90 + 110 * (0.5f + 0.5f * (float) Math.sin(phase)));
                ringHaloPaint.setColor(ContextCompat.getColor(getContext(), R.color.ring_hint));
                ringHaloPaint.setStrokeWidth(cell * 0.16f);
                ringHaloPaint.setAlpha(halo / 2);
                drawRing(canvas, hintRow1, hintCol1, cell * 0.30f, ringHaloPaint);
                drawRing(canvas, hintRow2, hintCol2, cell * 0.30f, ringHaloPaint);

                ringPaint.setColor(ContextCompat.getColor(getContext(), R.color.ring_hint));
                ringPaint.setStrokeWidth(cell * 0.07f);
                ringPaint.setAlpha(halo);
                drawRing(canvas, hintRow1, hintCol1, cell * 0.055f, ringPaint);
                drawRing(canvas, hintRow2, hintCol2, cell * 0.055f, ringPaint);
                animating = true;
            }
        }

        // 消除连线
        if (linkPoints != null) {
            float t = (now - linkStart) / (float) LINK_DURATION;
            if (t >= 1f) {
                linkPoints = null;
            } else {
                drawLink(canvas, (int) (255 * (1f - t * t)));
                animating = true;
            }
        }

        if (animating) {
            postInvalidateOnAnimation();
        }
    }

    private void drawBoardPanel(Canvas canvas) {
        float pad = cell * 0.22f;
        rect.set(originX + cell - pad, originY + cell - pad,
                originX + cell * (board.cols() + 1) + pad,
                originY + cell * (board.rows() + 1) + pad);
        canvas.drawRoundRect(rect, cell * 0.5f, cell * 0.5f, boardPaint);
    }

    private void drawRing(Canvas canvas, int row, int col, float inset, Paint paint) {
        rect.set(originX + col * cell + inset,
                originY + row * cell + inset,
                originX + (col + 1) * cell - inset,
                originY + (row + 1) * cell - inset);
        float radius = Math.max(cell * 0.18f, (cell - 2 * inset) * 0.26f);
        canvas.drawRoundRect(rect, radius, radius, paint);
    }

    private void drawLink(Canvas canvas, int alpha) {
        linePath.reset();
        for (int i = 0; i < linkPoints.size(); i++) {
            int[] p = linkPoints.get(i);
            float x = originX + (p[1] + 0.5f) * cell;
            float y = originY + (p[0] + 0.5f) * cell;
            if (i == 0) {
                linePath.moveTo(x, y);
            } else {
                linePath.lineTo(x, y);
            }
        }
        linePaint.setStrokeWidth(cell * 0.085f);
        linePaint.setAlpha(alpha);
        canvas.drawPath(linePath, linePaint);

        // 两端 + 拐点画小圆点，让连线更有"连接感"
        dotPaint.setAlpha(alpha);
        for (int i = 0; i < linkPoints.size(); i++) {
            int[] p = linkPoints.get(i);
            float x = originX + (p[1] + 0.5f) * cell;
            float y = originY + (p[0] + 0.5f) * cell;
            float radius = (i == 0 || i == linkPoints.size() - 1) ? cell * 0.075f : cell * 0.055f;
            canvas.drawCircle(x, y, radius, dotPaint);
        }
    }

    /**
     * 画一个方块：投影 + 卡片 + 细边框 + 水果图。
     *
     * @param scale 缩放比，1 为原始大小（消除动画会变）
     * @param alpha 0~255
     */
    private void drawTile(Canvas canvas, int row, int col, int type, float scale, int alpha) {
        float size = cell * scale;
        float centerX = originX + (col + 0.5f) * cell;
        float centerY = originY + (row + 0.5f) * cell;
        float inset = cell * 0.055f;
        float half = size / 2f;
        float radius = size * 0.26f;

        // 投影：往下偏移一点点，制造轻微的层次
        rect.set(centerX - half + inset, centerY - half + inset + cell * 0.03f,
                centerX + half - inset, centerY + half - inset + cell * 0.03f);
        shadowPaint.setAlpha(alpha);
        canvas.drawRoundRect(rect, radius, radius, shadowPaint);

        // 卡片本体
        rect.set(centerX - half + inset, centerY - half + inset,
                centerX + half - inset, centerY + half - inset);
        tilePaint.setAlpha(alpha);
        canvas.drawRoundRect(rect, radius, radius, tilePaint);

        // 细边框：深色模式下靠它把方块和背景分开
        borderPaint.setStrokeWidth(Math.max(1f, cell * 0.015f));
        borderPaint.setAlpha(alpha);
        canvas.drawRoundRect(rect, radius, radius, borderPaint);

        // 水果图案
        if (fruitBitmaps != null && type >= 1 && type <= fruitBitmaps.length) {
            Bitmap bitmap = fruitBitmaps[type - 1];
            if (bitmap != null) {
                float padding = size * 0.11f;
                dst.set(centerX - half + padding, centerY - half + padding,
                        centerX + half - padding, centerY + half - padding);
                bitmapPaint.setAlpha(alpha);
                canvas.drawBitmap(bitmap, null, dst, bitmapPaint);
            }
        }
    }

    private void computeLayout() {
        int totalCols = board.totalCols();
        int totalRows = board.totalRows();
        float width = getWidth() - getPaddingLeft() - getPaddingRight();
        float height = getHeight() - getPaddingTop() - getPaddingBottom();
        cell = Math.min(width / totalCols, height / totalRows);
        originX = getPaddingLeft() + (width - cell * totalCols) / 2f;
        originY = getPaddingTop() + (height - cell * totalRows) / 2f;
    }

    // ------------------------------------------------------------------ 触摸

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (board == null) {
            return false;
        }
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getX();
                downY = event.getY();
                return true;
            case MotionEvent.ACTION_UP:
                if (Math.abs(event.getX() - downX) <= touchSlop
                        && Math.abs(event.getY() - downY) <= touchSlop) {
                    handleTap(event.getX(), event.getY());
                }
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    private void handleTap(float x, float y) {
        if (cell <= 0) {
            return;
        }
        int col = (int) Math.floor((x - originX) / cell);
        int row = (int) Math.floor((y - originY) / cell);
        if (row < 1 || col < 1 || row > board.rows() || col > board.cols()) {
            return;
        }
        if (board.isFree(row, col)) {
            return;
        }
        clearHint();

        if (row == selectedRow && col == selectedCol) {
            selectedRow = -1;
            selectedCol = -1;
            invalidate();
            return;
        }
        if (selectedRow < 0) {
            selectedRow = row;
            selectedCol = col;
            invalidate();
            return;
        }

        List<int[]> path = board.findPath(selectedRow, selectedCol, row, col);
        if (path == null) {
            // 连不通：把选中框挪到新点的这颗上，手感更顺
            selectedRow = row;
            selectedCol = col;
            if (listener != null) {
                listener.onMismatch();
            }
            invalidate();
            return;
        }

        int firstType = board.typeAt(selectedRow, selectedCol);
        int secondType = board.typeAt(row, col);
        long now = SystemClock.elapsedRealtime();
        pops.add(new Pop(selectedRow, selectedCol, firstType, now));
        pops.add(new Pop(row, col, secondType, now));

        board.removePair(selectedRow, selectedCol, row, col);

        linkPoints = path;
        linkStart = now;
        selectedRow = -1;
        selectedCol = -1;

        if (listener != null) {
            listener.onPairMatched();
        }
        invalidate();
    }

    private static class Pop {
        final int row;
        final int col;
        final int type;
        final long start;

        Pop(int row, int col, int type, long start) {
            this.row = row;
            this.col = col;
            this.type = type;
            this.start = start;
        }
    }
}
