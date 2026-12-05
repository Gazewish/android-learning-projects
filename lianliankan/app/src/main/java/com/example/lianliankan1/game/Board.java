package com.example.lianliankan1.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * 连连看棋盘。
 *
 * 坐标说明（很重要）：
 * 真正摆放方块的区域是 [1..rows] x [1..cols]，
 * 四周额外留了一圈永远为空的边框（第 0 行/列 和 第 rows+1 行/列）。
 * 有了这圈空位，连线才能从棋盘外面绕过去，这也是连连看的经典做法。
 */
public class Board {

    public static final int EMPTY = 0;

    private final int rows;
    private final int cols;
    private final int typeCount;
    private final int[][] grid;
    private final Random random = new Random();
    private int remaining;

    public Board(int rows, int cols, int typeCount) {
        this.rows = rows;
        this.cols = cols;
        this.typeCount = Math.max(2, typeCount);
        this.grid = new int[rows + 2][cols + 2];
    }

    public int rows() {
        return rows;
    }

    public int cols() {
        return cols;
    }

    public int totalRows() {
        return rows + 2;
    }

    public int totalCols() {
        return cols + 2;
    }

    /** 还没被消掉的方块数量。 */
    public int remaining() {
        return remaining;
    }

    public int typeAt(int r, int c) {
        if (r < 0 || c < 0 || r >= rows + 2 || c >= cols + 2) {
            return EMPTY;
        }
        return grid[r][c];
    }

    public boolean isFree(int r, int c) {
        return typeAt(r, c) == EMPTY;
    }

    /** 重新生成一局，并保证开局至少有一步可走。 */
    public void generate() {
        int total = rows * cols;
        int pairCount = total / 2;
        List<Integer> pool = new ArrayList<>(pairCount * 2);
        for (int i = 0; i < pairCount; i++) {
            int type = i % typeCount + 1;
            pool.add(type);
            pool.add(type);
        }
        int guard = 0;
        do {
            Collections.shuffle(pool, random);
            int k = 0;
            for (int r = 1; r <= rows; r++) {
                for (int c = 1; c <= cols; c++) {
                    // 格子总数是奇数时，最后剩一个空位
                    grid[r][c] = k < pool.size() ? pool.get(k++) : EMPTY;
                }
            }
            remaining = pool.size();
        } while (remaining > 1 && !hasMove() && ++guard < 80);
    }

    /** 把剩下的方块重新打乱，直到打乱后还能继续消。 */
    public void shuffle() {
        List<int[]> cells = new ArrayList<>();
        List<Integer> types = new ArrayList<>();
        for (int r = 1; r <= rows; r++) {
            for (int c = 1; c <= cols; c++) {
                if (grid[r][c] != EMPTY) {
                    cells.add(new int[]{r, c});
                    types.add(grid[r][c]);
                }
            }
        }
        if (cells.isEmpty()) {
            return;
        }
        int guard = 0;
        do {
            Collections.shuffle(types, random);
            for (int i = 0; i < cells.size(); i++) {
                int[] p = cells.get(i);
                grid[p[0]][p[1]] = types.get(i);
            }
        } while (!hasMove() && ++guard < 200);
    }

    public void removePair(int r1, int c1, int r2, int c2) {
        if (grid[r1][c1] != EMPTY) {
            remaining--;
        }
        if (grid[r2][c2] != EMPTY) {
            remaining--;
        }
        grid[r1][c1] = EMPTY;
        grid[r2][c2] = EMPTY;
    }

    /** 找一对可以消掉的方块，返回 {r1, c1, r2, c2}，没有则返回 null。 */
    public int[] findHintPair() {
        List<int[]> positions = new ArrayList<>();
        for (int r = 1; r <= rows; r++) {
            for (int c = 1; c <= cols; c++) {
                if (grid[r][c] != EMPTY) {
                    positions.add(new int[]{r, c});
                }
            }
        }
        for (int i = 0; i < positions.size(); i++) {
            int[] a = positions.get(i);
            for (int j = i + 1; j < positions.size(); j++) {
                int[] b = positions.get(j);
                if (grid[a[0]][a[1]] != grid[b[0]][b[1]]) {
                    continue;
                }
                if (findPath(a[0], a[1], b[0], b[1]) != null) {
                    return new int[]{a[0], a[1], b[0], b[1]};
                }
            }
        }
        return null;
    }

    public boolean hasMove() {
        return findHintPair() != null;
    }

    /**
     * 求两个方块之间拐点不超过 2 个的通路。
     *
     * @return 通路上依次经过的格子坐标（含起点和终点，拐点都在里面），不通则返回 null
     */
    public List<int[]> findPath(int r1, int c1, int r2, int c2) {
        if (r1 == r2 && c1 == c2) {
            return null;
        }
        int type = grid[r1][c1];
        if (type == EMPTY || type != grid[r2][c2]) {
            return null;
        }

        // 直线相连（0 拐点）
        if ((r1 == r2 || c1 == c2) && lineClear(r1, c1, r2, c2)) {
            return points(r1, c1, r2, c2);
        }

        // 一个拐点
        int[] corner = cornerOf(r1, c1, r2, c2);
        if (corner != null) {
            return points(r1, c1, corner[0], corner[1], r2, c2);
        }

        // 两个拐点：第一个拐点必定在起点的同一行或同一列上
        for (int c = 0; c <= cols + 1; c++) {
            if (c == c1 || !isFree(r1, c) || !lineClear(r1, c1, r1, c)) {
                continue;
            }
            int[] second = cornerOf(r1, c, r2, c2);
            if (second != null) {
                return points(r1, c1, r1, c, second[0], second[1], r2, c2);
            }
        }
        for (int r = 0; r <= rows + 1; r++) {
            if (r == r1 || !isFree(r, c1) || !lineClear(r1, c1, r, c1)) {
                continue;
            }
            int[] second = cornerOf(r, c1, r2, c2);
            if (second != null) {
                return points(r1, c1, r, c1, second[0], second[1], r2, c2);
            }
        }
        return null;
    }

    /** 两点在同一行/列时，中间格子是否全空（不含两端自身）。 */
    private boolean lineClear(int r1, int c1, int r2, int c2) {
        if (r1 == r2) {
            int from = Math.min(c1, c2) + 1;
            int to = Math.max(c1, c2) - 1;
            for (int c = from; c <= to; c++) {
                if (!isFree(r1, c)) {
                    return false;
                }
            }
            return true;
        }
        if (c1 == c2) {
            int from = Math.min(r1, r2) + 1;
            int to = Math.max(r1, r2) - 1;
            for (int r = from; r <= to; r++) {
                if (!isFree(r, c1)) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    /** 找 a -> b 的一个拐点（a 或 b 可以是空格子）。 */
    private int[] cornerOf(int ar, int ac, int br, int bc) {
        if (ar == br || ac == bc) {
            return null;
        }
        if (isFree(ar, bc) && lineClear(ar, ac, ar, bc) && lineClear(ar, bc, br, bc)) {
            return new int[]{ar, bc};
        }
        if (isFree(br, ac) && lineClear(ar, ac, br, ac) && lineClear(br, ac, br, bc)) {
            return new int[]{br, ac};
        }
        return null;
    }

    private List<int[]> points(int... coords) {
        List<int[]> path = new ArrayList<>(coords.length / 2);
        for (int i = 0; i < coords.length; i += 2) {
            path.add(new int[]{coords[i], coords[i + 1]});
        }
        return path;
    }
}
