package com.exam.waterpollution.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.exam.waterpollution.R;
import com.exam.waterpollution.data.QuestionBankRepository;
import com.exam.waterpollution.data.QuizDatabaseHelper;
import com.exam.waterpollution.model.Question;
import com.exam.waterpollution.model.QuestionRecord;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StatsFragment extends Fragment {

    private TextView tvStatsDetail;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_stats, container, false);
        tvStatsDetail = v.findViewById(R.id.tv_stats_detail);

        v.findViewById(R.id.btn_reset_progress).setOnClickListener(view ->
                new AlertDialog.Builder(requireContext())
                        .setTitle("重置全部记录")
                        .setMessage("确定清空所有已刷题目进度和错题本数据吗？此操作不可撤销。")
                        .setPositiveButton("确定重置", (d, w) -> {
                            QuizDatabaseHelper.getInstance(requireContext()).resetAllProgress();
                            Toast.makeText(requireContext(), "已重置全部刷题与错题记录", Toast.LENGTH_SHORT).show();
                            refreshStats();
                        })
                        .setNegativeButton("取消", null)
                        .show());

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshStats();
    }

    private void refreshStats() {
        QuestionBankRepository repo = QuestionBankRepository.getInstance(requireContext());
        QuizDatabaseHelper db = QuizDatabaseHelper.getInstance(requireContext());
        Map<String, QuestionRecord> records = db.getAllRecordsMap();

        List<Question> mcqs = repo.getMcqQuestions();
        List<Question> fills = repo.getInteractiveFillQuestions();

        int mcqAns = 0, mcqOk = 0;
        for (Question q : mcqs) {
            QuestionRecord r = records.get(q.uid);
            if (r != null && r.answered) {
                mcqAns++;
                if (r.isCorrect) mcqOk++;
            }
        }

        int fillAns = 0, fillOk = 0;
        for (Question q : fills) {
            QuestionRecord r = records.get(q.uid);
            if (r != null && r.answered) {
                fillAns++;
                if (r.isCorrect) fillOk++;
            }
        }

        int wrongTotal = db.getWrongBookUids().size();
        String mcqRate = mcqAns > 0 ? String.format(Locale.CHINA, "%.1f%%", mcqOk * 100.0 / mcqAns) : "--";
        String fillRate = fillAns > 0 ? String.format(Locale.CHINA, "%.1f%%", fillOk * 100.0 / fillAns) : "--";

        StringBuilder sb = new StringBuilder();
        sb.append("• 一、名词解释题：共 31 题（主观题专区直接背诵）\n");
        sb.append(String.format(Locale.CHINA,
                "• 二、选择题：已答 %d / %d 题，答对 %d 题（正确率 %s）\n",
                mcqAns, mcqs.size(), mcqOk, mcqRate));
        sb.append(String.format(Locale.CHINA,
                "• 三、填空题：已答 %d / %d 题［原卷编号1~97］，答对 %d 题（正确率 %s）\n",
                fillAns, fills.size(), fillOk, fillRate));
        sb.append("• 四、简答题：共 28 题（主观题专区含完整要点与流程图）\n");
        sb.append("• 五、计算题：共 14 题（主观题专区含分步推导与结果速览）\n");
        sb.append(String.format(Locale.CHINA, "• 当前错题本待攻克：%d 题", wrongTotal));

        tvStatsDetail.setText(sb.toString());
    }
}
