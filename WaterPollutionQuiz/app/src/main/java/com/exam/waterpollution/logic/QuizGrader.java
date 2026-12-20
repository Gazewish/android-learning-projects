package com.exam.waterpollution.logic;

import com.exam.waterpollution.model.Question;

import java.util.List;
import java.util.Locale;

/**
 * 纯 Java 判分器（支持单选题、多空匹配选择题、同义词容错填空题及多空无序匹配填空题）。
 */
public final class QuizGrader {

    private QuizGrader() {
    }

    /**
     * 规范化用户输入与标准答案别名：去除空白与标点、统一波浪号与上下标字符、忽略大小写。
     */
    public static String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.trim();
        // 全角数字与字母转半角
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 'Ａ' && c <= 'Ｚ') {
                sb.append((char) (c - 'Ａ' + 'A'));
            } else if (c >= 'ａ' && c <= 'ｚ') {
                sb.append((char) (c - 'ａ' + 'a'));
            } else if (c >= '０' && c <= '９') {
                sb.append((char) (c - '０' + '0'));
            } else {
                sb.append(c);
            }
        }
        s = sb.toString();
        // 常见上下标数字统一为普通数字（例如 BOD₅ -> BOD5, Ca(OH)₂ -> Ca(OH)2）
        s = s.replace('₀', '0')
                .replace('₁', '1')
                .replace('₂', '2')
                .replace('₃', '3')
                .replace('₄', '4')
                .replace('₅', '5')
                .replace('₆', '6')
                .replace('₇', '7')
                .replace('₈', '8')
                .replace('₉', '9');
        // 波浪号与连接线统一为 '~'
        s = s.replace("～", "~")
                .replace("—", "~")
                .replace("－", "~")
                .replace("-", "~");
        // 温度符号兼容
        s = s.replace("°C", "℃").replace("°c", "℃");
        // 去除空格与末尾标点
        s = s.replaceAll("[\\s,，。；;、\"'“”‘’]", "");
        return s.toLowerCase(Locale.ROOT);
    }

    /**
     * 判定选择题（含单选、多空匹配选择、曲线识图题）。
     */
    public static boolean gradeMcq(Question question, List<String> selectedKeys) {
        if (question == null || selectedKeys == null) {
            return false;
        }
        List<String> expected = question.answers;
        if (expected.size() != selectedKeys.size() || expected.isEmpty()) {
            return false;
        }
        for (int i = 0; i < expected.size(); i++) {
            String exp = normalize(expected.get(i));
            String got = normalize(selectedKeys.get(i));
            if (got.isEmpty() || !exp.equals(got)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判定填空题：支持同义词列表，且当 unorderedBlanks 为 true 时支持多空无序一对一二分匹配。
     */
    public static boolean gradeFill(Question question, List<String> userInputs) {
        if (question == null || userInputs == null) {
            return false;
        }
        int n = question.answers.size();
        if (n == 0 || userInputs.size() != n) {
            return false;
        }
        String[] normalizedInputs = new String[n];
        for (int i = 0; i < n; i++) {
            normalizedInputs[i] = normalize(userInputs.get(i));
            if (normalizedInputs[i].isEmpty()) {
                return false;
            }
        }

        if (!question.unorderedBlanks) {
            for (int i = 0; i < n; i++) {
                if (!matchesSlot(question, i, normalizedInputs[i])) {
                    return false;
                }
            }
            return true;
        } else {
            boolean[] usedTargetSlots = new boolean[n];
            return backtrackUnordered(question, normalizedInputs, 0, usedTargetSlots);
        }
    }

    private static boolean backtrackUnordered(
            Question question,
            String[] normalizedInputs,
            int inputIdx,
            boolean[] usedTargetSlots) {
        int n = normalizedInputs.length;
        if (inputIdx == n) {
            return true;
        }
        for (int slot = 0; slot < n; slot++) {
            if (!usedTargetSlots[slot] && matchesSlot(question, slot, normalizedInputs[inputIdx])) {
                usedTargetSlots[slot] = true;
                if (backtrackUnordered(question, normalizedInputs, inputIdx + 1, usedTargetSlots)) {
                    return true;
                }
                usedTargetSlots[slot] = false;
            }
        }
        return false;
    }

    private static boolean matchesSlot(Question question, int slotIndex, String normalizedInput) {
        if (slotIndex < question.acceptedAliases.size()) {
            List<String> aliases = question.acceptedAliases.get(slotIndex);
            for (String alias : aliases) {
                if (normalize(alias).equals(normalizedInput)) {
                    return true;
                }
            }
        }
        return normalize(question.answers.get(slotIndex)).equals(normalizedInput);
    }
}
