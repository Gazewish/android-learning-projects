package com.exam.waterpollution;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.exam.waterpollution.logic.QuizGrader;
import com.exam.waterpollution.model.OptionItem;
import com.exam.waterpollution.model.Question;

import org.junit.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class QuizGraderAndBankTest {

    @Test
    public void testNormalizeFullWidthAndSubscripts() {
        assertEquals("bod5", QuizGrader.normalize(" ＢＯＤ₅ "));
        assertEquals("50~150", QuizGrader.normalize("50～150"));
        assertEquals("50~150", QuizGrader.normalize("50 - 150"));
        assertEquals("103~105℃", QuizGrader.normalize("103—105°C"));
    }

    @Test
    public void testSingleAndMultiBlankMcqGrading() {
        Question single = new Question(
                "mcq_001", "mcq", 1, "single", "stem",
                Collections.emptyList(),
                Arrays.asList(new OptionItem("A", "a"), new OptionItem("C", "c")),
                Collections.singletonList("C"),
                Collections.emptyList(),
                false, false, "C", "exp");
        assertTrue(QuizGrader.gradeMcq(single, Collections.singletonList("c")));
        assertTrue(QuizGrader.gradeMcq(single, Collections.singletonList("Ｃ")));
        assertFalse(QuizGrader.gradeMcq(single, Collections.singletonList("A")));

        Question multi = new Question(
                "mcq_010", "mcq", 10, "multi_blank_choice", "stem",
                Arrays.asList("1", "2", "3"),
                Collections.emptyList(),
                Arrays.asList("B", "C", "D"),
                Collections.emptyList(),
                false, false, "BCD", "exp");
        assertTrue(QuizGrader.gradeMcq(multi, Arrays.asList("B", "C", "D")));
        assertFalse(QuizGrader.gradeMcq(multi, Arrays.asList("D", "C", "B")));
    }

    @Test
    public void testOrderedFillWithSynonyms() {
        Question q = new Question(
                "fill_004", "fill", 4, "fill", "汞的污染使人产生___病，镉的污染产生___病。",
                Arrays.asList("1", "2"),
                Collections.emptyList(),
                Arrays.asList("水俣", "痛痛"),
                Arrays.asList(
                        Arrays.asList("水俣", "水俣病"),
                        Arrays.asList("痛痛", "痛痛病", "骨痛", "骨痛病")
                ),
                false, false, "水俣 | 痛痛", "exp");
        assertTrue(QuizGrader.gradeFill(q, Arrays.asList("水俣", "痛痛")));
        assertTrue(QuizGrader.gradeFill(q, Arrays.asList("水俣病", "骨痛")));
        // 有序填空不可颠倒
        assertFalse(QuizGrader.gradeFill(q, Arrays.asList("痛痛", "水俣")));
    }

    @Test
    public void testUnorderedFillBipartiteMatchingRejectsDuplicates() {
        Question q = new Question(
                "fill_010", "fill", 10, "fill", "三类：___、___和___。",
                Arrays.asList("1", "2", "3"),
                Collections.emptyList(),
                Arrays.asList("悬浮物", "胶体", "溶解物"),
                Arrays.asList(
                        Arrays.asList("悬浮物", "悬浮态"),
                        Arrays.asList("胶体", "胶态"),
                        Arrays.asList("溶解物", "溶解态")
                ),
                true, false, "悬浮物 | 胶体 | 溶解物", "exp");

        // 任意顺序+同义词均应判对
        assertTrue(QuizGrader.gradeFill(q, Arrays.asList("溶解态", "悬浮物", "胶体")));
        assertTrue(QuizGrader.gradeFill(q, Arrays.asList("胶态", "溶解物", "悬浮态")));

        // 重复填写同一个答案占满三空必须判错
        assertFalse(QuizGrader.gradeFill(q, Arrays.asList("悬浮物", "悬浮物", "悬浮物")));
        assertFalse(QuizGrader.gradeFill(q, Arrays.asList("悬浮物", "悬浮态", "胶体")));
    }

    @Test
    public void testBundledQuestionBankAssetExistsAndContains229Items() throws Exception {
        File assetFile = new File("src/main/assets/question_bank.json");
        if (!assetFile.exists()) {
            assetFile = new File("app/src/main/assets/question_bank.json");
        }
        assertTrue("question_bank.json must exist in assets", assetFile.exists());
        String content = new String(Files.readAllBytes(assetFile.toPath()), StandardCharsets.UTF_8);
        assertTrue(content.contains("\"totalCount\": 229"));
        assertTrue(content.contains("\"uid\": \"term_031\""));
        assertTrue(content.contains("\"uid\": \"mcq_059\""));
        assertTrue(content.contains("\"uid\": \"fill_097\""));
        assertTrue(content.contains("\"uid\": \"short_028\""));
        assertTrue(content.contains("\"uid\": \"calc_014\""));
    }
}
