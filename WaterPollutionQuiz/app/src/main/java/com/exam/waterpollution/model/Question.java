package com.exam.waterpollution.model;

import java.util.Collections;
import java.util.List;

public class Question {
    public final String uid;
    public final String section; // "terms" | "mcq" | "fill" | "short" | "calc"
    public final int number;
    public final String subType; // "single" | "multi_blank_choice" | "curve_match" | "fill" | "fill_context" | "term" | "short" | "calc"
    public final String stem;
    public final List<String> blankLabels;
    public final List<OptionItem> options;
    public final List<String> answers;
    public final List<List<String>> acceptedAliases;
    public final boolean unorderedBlanks;
    public final boolean hasCustomDiagram;
    public final String answerText;
    public final String explanation;

    public Question(
            String uid,
            String section,
            int number,
            String subType,
            String stem,
            List<String> blankLabels,
            List<OptionItem> options,
            List<String> answers,
            List<List<String>> acceptedAliases,
            boolean unorderedBlanks,
            boolean hasCustomDiagram,
            String answerText,
            String explanation) {
        this.uid = uid;
        this.section = section;
        this.number = number;
        this.subType = subType;
        this.stem = stem;
        this.blankLabels = blankLabels != null ? blankLabels : Collections.emptyList();
        this.options = options != null ? options : Collections.emptyList();
        this.answers = answers != null ? answers : Collections.emptyList();
        this.acceptedAliases = acceptedAliases != null ? acceptedAliases : Collections.emptyList();
        this.unorderedBlanks = unorderedBlanks;
        this.hasCustomDiagram = hasCustomDiagram;
        this.answerText = answerText != null ? answerText : "";
        this.explanation = explanation != null ? explanation : "";
    }

    public String getTypeDisplayName() {
        switch (subType) {
            case "single":
                return "单选题";
            case "multi_blank_choice":
                return "多空匹配选择题";
            case "curve_match":
                return "曲线识图选择题";
            case "fill":
                return unorderedBlanks ? "填空题（顺序可互换）" : "填空题";
            case "term":
                return "名词解释";
            case "short":
                return "简答题";
            case "calc":
                return "计算题";
            default:
                return "题目";
        }
    }

    public String getDisplayNumberLabel() {
        if ("fill_006".equals(uid)) {
            return "原卷填空第 5-6 题";
        }
        String prefix;
        switch (section) {
            case "mcq":
                prefix = "选择题";
                break;
            case "fill":
                prefix = "填空题";
                break;
            case "short":
                prefix = "简答题";
                break;
            case "calc":
                prefix = "计算题";
                break;
            case "terms":
                prefix = "名词解释";
                break;
            default:
                prefix = "题目";
                break;
        }
        return prefix + " #" + number;
    }
}
