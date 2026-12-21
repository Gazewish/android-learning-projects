package com.exam.waterpollution.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.exam.waterpollution.R;
import com.exam.waterpollution.data.QuestionBankRepository;
import com.exam.waterpollution.data.QuizDatabaseHelper;
import com.exam.waterpollution.model.Question;
import com.exam.waterpollution.model.QuestionRecord;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PracticeHomeFragment extends Fragment {

    private TextView tvHeroSummary;
    private ProgressBar pbHeroOverall;
    private TextView tvHeroAccuracy;
    private TextView tvHeroWrongCount;
    private TextView tvMcqStat;
    private TextView tvFillStat;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_practice_home, container, false);

        tvHeroSummary = v.findViewById(R.id.tv_hero_summary);
        pbHeroOverall = v.findViewById(R.id.pb_hero_overall);
        tvHeroAccuracy = v.findViewById(R.id.tv_hero_accuracy);
        tvHeroWrongCount = v.findViewById(R.id.tv_hero_wrong_count);
        tvMcqStat = v.findViewById(R.id.tv_mcq_stat);
        tvFillStat = v.findViewById(R.id.tv_fill_stat);

        QuestionBankRepository repo = QuestionBankRepository.getInstance(requireContext());

        // 选择题三个入口
        v.findViewById(R.id.btn_mcq_seq).setOnClickListener(view ->
                startQuiz(collectUids(repo.getMcqQuestions()), "选择题顺序练习", false, false, "mcq_seq"));
        v.findViewById(R.id.btn_mcq_rand).setOnClickListener(view ->
                startQuiz(pickRandomUids(repo.getMcqQuestions(), 20), "选择题随机抽测 (20题)", false, false, null));
        v.findViewById(R.id.btn_mcq_study).setOnClickListener(view ->
                startQuiz(collectUids(repo.getMcqQuestions()), "选择题背题速览", true, false, "mcq_study"));

        // 填空题三个入口
        v.findViewById(R.id.btn_fill_seq).setOnClickListener(view ->
                startQuiz(collectUids(repo.getInteractiveFillQuestions()), "填空题顺序练习", false, false, "fill_seq"));
        v.findViewById(R.id.btn_fill_rand).setOnClickListener(view ->
                startQuiz(pickRandomUids(repo.getInteractiveFillQuestions(), 20), "填空题随机抽测 (20题)", false, false, null));
        v.findViewById(R.id.btn_fill_study).setOnClickListener(view ->
                startQuiz(collectUids(repo.getInteractiveFillQuestions()), "填空题免打字背题", true, false, "fill_study"));

        // 混合抽测与错题速攻
        v.findViewById(R.id.btn_mix_exam).setOnClickListener(view -> {
            List<Question> combined = new ArrayList<>();
            combined.addAll(repo.getMcqQuestions());
            combined.addAll(repo.getInteractiveFillQuestions());
            startQuiz(pickRandomUids(combined, 30), "选择+填空混合模拟 (30题)", false, false, null);
        });

        v.findViewById(R.id.btn_quick_wrong).setOnClickListener(view -> {
            QuizDatabaseHelper db = QuizDatabaseHelper.getInstance(requireContext());
            List<String> wrongUids = db.getWrongBookUids();
            if (wrongUids.isEmpty()) {
                Toast.makeText(requireContext(), "当前错题本为空，先去刷几道题吧！", Toast.LENGTH_SHORT).show();
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).openWrongBookTab();
                }
            } else {
                startQuiz(new ArrayList<>(wrongUids), "错题本专项重练", false, true, null);
            }
        });

        // 主观题专区快捷跳转
        v.findViewById(R.id.btn_jump_short).setOnClickListener(view -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openSubjectiveCategory("short");
            }
        });
        v.findViewById(R.id.btn_jump_calc).setOnClickListener(view -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openSubjectiveCategory("calc");
            }
        });
        v.findViewById(R.id.btn_jump_terms).setOnClickListener(view -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openSubjectiveCategory("terms");
            }
        });

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshDashboard();
    }

    private void refreshDashboard() {
        QuestionBankRepository repo = QuestionBankRepository.getInstance(requireContext());
        QuizDatabaseHelper db = QuizDatabaseHelper.getInstance(requireContext());
        Map<String, QuestionRecord> records = db.getAllRecordsMap();

        List<Question> mcqs = repo.getMcqQuestions();
        List<Question> fills = repo.getInteractiveFillQuestions();

        int mcqAnswered = 0;
        int mcqCorrect = 0;
        for (Question q : mcqs) {
            QuestionRecord r = records.get(q.uid);
            if (r != null && r.answered) {
                mcqAnswered++;
                if (r.isCorrect) mcqCorrect++;
            }
        }

        int fillAnswered = 0;
        int fillCorrect = 0;
        for (Question q : fills) {
            QuestionRecord r = records.get(q.uid);
            if (r != null && r.answered) {
                fillAnswered++;
                if (r.isCorrect) fillCorrect++;
            }
        }

        int totalInteractive = mcqs.size() + fills.size();
        int totalAnswered = mcqAnswered + fillAnswered;
        int totalCorrect = mcqCorrect + fillCorrect;
        int wrongCount = db.getWrongBookUids().size();

        tvHeroSummary.setText(String.format(Locale.CHINA, "已刷 %d / %d 道客观题", totalAnswered, totalInteractive));
        pbHeroOverall.setMax(totalInteractive);
        pbHeroOverall.setProgress(totalAnswered);

        if (totalAnswered > 0) {
            double acc = totalCorrect * 100.0 / totalAnswered;
            tvHeroAccuracy.setText(String.format(Locale.CHINA, "正确率：%.1f%%（答对 %d 题）", acc, totalCorrect));
        } else {
            tvHeroAccuracy.setText("正确率：尚未作答");
        }
        tvHeroWrongCount.setText(String.format(Locale.CHINA, "错题本：%d 题", wrongCount));

        tvMcqStat.setText(String.format(Locale.CHINA, "已练 %d/%d", mcqAnswered, mcqs.size()));
        tvFillStat.setText(String.format(Locale.CHINA, "已练 %d/%d", fillAnswered, fills.size()));
    }

    private ArrayList<String> collectUids(List<Question> list) {
        ArrayList<String> uids = new ArrayList<>(list.size());
        for (Question q : list) {
            uids.add(q.uid);
        }
        return uids;
    }

    private ArrayList<String> pickRandomUids(List<Question> source, int limit) {
        List<Question> copy = new ArrayList<>(source);
        Collections.shuffle(copy);
        int count = Math.min(limit, copy.size());
        ArrayList<String> uids = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            uids.add(copy.get(i).uid);
        }
        return uids;
    }

    private void startQuiz(
            ArrayList<String> uids,
            String title,
            boolean studyMode,
            boolean wrongBookRetry,
            String progressKey) {
        Intent intent = new Intent(requireContext(), QuizActivity.class);
        intent.putStringArrayListExtra(QuizActivity.EXTRA_UID_LIST, uids);
        intent.putExtra(QuizActivity.EXTRA_TITLE, title);
        intent.putExtra(QuizActivity.EXTRA_STUDY_MODE, studyMode);
        intent.putExtra(QuizActivity.EXTRA_WRONG_RETRY, wrongBookRetry);
        if (progressKey != null) {
            intent.putExtra(QuizActivity.EXTRA_PROGRESS_KEY, progressKey);
        }
        startActivity(intent);
    }
}
