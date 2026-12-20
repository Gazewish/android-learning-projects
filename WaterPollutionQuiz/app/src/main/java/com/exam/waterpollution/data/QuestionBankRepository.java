package com.exam.waterpollution.data;

import android.content.Context;

import com.exam.waterpollution.model.OptionItem;
import com.exam.waterpollution.model.Question;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class QuestionBankRepository {

    private static QuestionBankRepository instance;

    private final List<Question> allQuestions;
    private final Map<String, Question> byUid;

    private QuestionBankRepository(Context context) {
        List<Question> loaded = new ArrayList<>();
        Map<String, Question> map = new HashMap<>();
        try (InputStream is = context.getAssets().open("question_bank.json");
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            JSONObject root = new JSONObject(sb.toString());
            JSONArray arr = root.getJSONArray("questions");
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                Question q = parseQuestion(obj);
                loaded.add(q);
                map.put(q.uid, q);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to load assets/question_bank.json", e);
        }
        this.allQuestions = Collections.unmodifiableList(loaded);
        this.byUid = Collections.unmodifiableMap(map);
    }

    public static synchronized QuestionBankRepository getInstance(Context context) {
        if (instance == null) {
            instance = new QuestionBankRepository(context.getApplicationContext());
        }
        return instance;
    }

    public static Question parseQuestion(JSONObject obj) throws Exception {
        String uid = obj.getString("uid");
        String section = obj.getString("section");
        int number = obj.getInt("number");
        String subType = obj.getString("subType");
        String stem = obj.getString("stem");

        List<String> blankLabels = new ArrayList<>();
        JSONArray lblArr = obj.optJSONArray("blankLabels");
        if (lblArr != null) {
            for (int i = 0; i < lblArr.length(); i++) {
                blankLabels.add(lblArr.getString(i));
            }
        }

        List<OptionItem> options = new ArrayList<>();
        JSONArray optArr = obj.optJSONArray("options");
        if (optArr != null) {
            for (int i = 0; i < optArr.length(); i++) {
                JSONObject o = optArr.getJSONObject(i);
                options.add(new OptionItem(o.getString("key"), o.getString("text")));
            }
        }

        List<String> answers = new ArrayList<>();
        JSONArray ansArr = obj.optJSONArray("answers");
        if (ansArr != null) {
            for (int i = 0; i < ansArr.length(); i++) {
                answers.add(ansArr.getString(i));
            }
        }

        List<List<String>> aliases = new ArrayList<>();
        JSONArray aliasOuter = obj.optJSONArray("acceptedAliases");
        if (aliasOuter != null) {
            for (int i = 0; i < aliasOuter.length(); i++) {
                JSONArray inner = aliasOuter.getJSONArray(i);
                List<String> slotList = new ArrayList<>();
                for (int j = 0; j < inner.length(); j++) {
                    slotList.add(inner.getString(j));
                }
                aliases.add(slotList);
            }
        }

        boolean unordered = obj.optBoolean("unorderedBlanks", false);
        boolean hasDiagram = obj.optBoolean("hasCustomDiagram", false);
        String answerText = obj.optString("answerText", "");
        String explanation = obj.optString("explanation", "");

        return new Question(
                uid,
                section,
                number,
                subType,
                stem,
                blankLabels,
                options,
                answers,
                aliases,
                unordered,
                hasDiagram,
                answerText,
                explanation);
    }

    public List<Question> getAllQuestions() {
        return allQuestions;
    }

    public Question getByUid(String uid) {
        return byUid.get(uid);
    }

    /**
     * 获取全部可交互作答的选择题（共 59 题）。
     */
    public List<Question> getMcqQuestions() {
        List<Question> list = new ArrayList<>();
        for (Question q : allQuestions) {
            if ("mcq".equals(q.section)) {
                list.add(q);
            }
        }
        return list;
    }

    /**
     * 获取全部可交互作答的填空题（共 96 题，原卷第 5 题无空格题干已合并至第 6 题）。
     */
    public List<Question> getInteractiveFillQuestions() {
        List<Question> list = new ArrayList<>();
        for (Question q : allQuestions) {
            if ("fill".equals(q.section) && "fill".equals(q.subType)) {
                list.add(q);
            }
        }
        return list;
    }

    /**
     * 获取主观题专区题目（short: 简答 28 题, calc: 计算 14 题, terms: 名词解释 31 题）。
     */
    public List<Question> getSubjectiveQuestions(String sectionId, String keyword) {
        String kw = keyword != null ? keyword.trim().toLowerCase(Locale.ROOT) : "";
        List<Question> list = new ArrayList<>();
        for (Question q : allQuestions) {
            boolean matchSection;
            if ("all".equals(sectionId)) {
                matchSection = "short".equals(q.section) || "calc".equals(q.section) || "terms".equals(q.section);
            } else {
                matchSection = sectionId.equals(q.section);
            }
            if (!matchSection) {
                continue;
            }
            if (!kw.isEmpty()) {
                boolean hit = q.stem.toLowerCase(Locale.ROOT).contains(kw)
                        || q.answerText.toLowerCase(Locale.ROOT).contains(kw)
                        || q.explanation.toLowerCase(Locale.ROOT).contains(kw)
                        || String.valueOf(q.number).equals(kw);
                if (!hit) {
                    continue;
                }
            }
            list.add(q);
        }
        return list;
    }
}
