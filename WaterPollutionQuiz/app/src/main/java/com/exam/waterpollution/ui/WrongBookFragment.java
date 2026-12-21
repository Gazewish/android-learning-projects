package com.exam.waterpollution.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.exam.waterpollution.R;
import com.exam.waterpollution.data.QuestionBankRepository;
import com.exam.waterpollution.data.QuizDatabaseHelper;
import com.exam.waterpollution.model.Question;
import com.exam.waterpollution.model.QuestionRecord;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class WrongBookFragment extends Fragment {

    private String currentFilter = "all"; // "all" | "mcq" | "fill"

    private TextView tvHeaderCount;
    private TextView tvSubDetail;
    private SwitchCompat switchAutoRemove;
    private MaterialButton btnFilterAll;
    private MaterialButton btnFilterMcq;
    private MaterialButton btnFilterFill;
    private LinearLayout layoutEmpty;
    private RecyclerView rvWrong;
    private WrongQuestionAdapter adapter;

    private final List<Question> currentFilteredQuestions = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_wrong_book, container, false);

        tvHeaderCount = v.findViewById(R.id.tv_wrong_header_count);
        tvSubDetail = v.findViewById(R.id.tv_wrong_sub_detail);
        switchAutoRemove = v.findViewById(R.id.switch_auto_remove_wrong);
        btnFilterAll = v.findViewById(R.id.btn_filter_wrong_all);
        btnFilterMcq = v.findViewById(R.id.btn_filter_wrong_mcq);
        btnFilterFill = v.findViewById(R.id.btn_filter_wrong_fill);
        layoutEmpty = v.findViewById(R.id.layout_empty_wrong);
        rvWrong = v.findViewById(R.id.rv_wrong_list);

        QuizDatabaseHelper db = QuizDatabaseHelper.getInstance(requireContext());
        switchAutoRemove.setChecked(db.isAutoRemoveWrongOnCorrect());
        switchAutoRemove.setOnCheckedChangeListener((btn, checked) ->
                db.setAutoRemoveWrongOnCorrect(checked));

        adapter = new WrongQuestionAdapter(question -> {
            db.setInWrongBook(question.uid, false);
            Toast.makeText(requireContext(), "已移出：" + question.getDisplayNumberLabel(), Toast.LENGTH_SHORT).show();
            refreshList();
        });
        rvWrong.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvWrong.setAdapter(adapter);

        btnFilterAll.setOnClickListener(view -> {
            currentFilter = "all";
            refreshList();
        });
        btnFilterMcq.setOnClickListener(view -> {
            currentFilter = "mcq";
            refreshList();
        });
        btnFilterFill.setOnClickListener(view -> {
            currentFilter = "fill";
            refreshList();
        });

        v.findViewById(R.id.btn_practice_wrong).setOnClickListener(view -> {
            if (currentFilteredQuestions.isEmpty()) {
                Toast.makeText(requireContext(), "当前筛选下没有错题", Toast.LENGTH_SHORT).show();
                return;
            }
            ArrayList<String> uids = new ArrayList<>();
            for (Question q : currentFilteredQuestions) {
                uids.add(q.uid);
            }
            Intent intent = new Intent(requireContext(), QuizActivity.class);
            intent.putStringArrayListExtra(QuizActivity.EXTRA_UID_LIST, uids);
            intent.putExtra(QuizActivity.EXTRA_TITLE, "错题本专项重练");
            intent.putExtra(QuizActivity.EXTRA_STUDY_MODE, false);
            intent.putExtra(QuizActivity.EXTRA_WRONG_RETRY, true);
            startActivity(intent);
        });

        v.findViewById(R.id.btn_clear_all_wrong).setOnClickListener(view -> {
            if (db.getWrongBookUids().isEmpty()) {
                Toast.makeText(requireContext(), "错题本已经是空的", Toast.LENGTH_SHORT).show();
                return;
            }
            new AlertDialog.Builder(requireContext())
                    .setTitle("清空错题本")
                    .setMessage("确认清空错题本中的所有错题记录吗？")
                    .setPositiveButton("确认清空", (d, w) -> {
                        db.clearAllWrongBook();
                        refreshList();
                    })
                    .setNegativeButton("取消", null)
                    .show();
        });

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshList();
    }

    private void refreshList() {
        updateFilterButtons();
        QuestionBankRepository repo = QuestionBankRepository.getInstance(requireContext());
        QuizDatabaseHelper db = QuizDatabaseHelper.getInstance(requireContext());

        List<String> allWrongUids = db.getWrongBookUids();
        Map<String, QuestionRecord> records = db.getAllRecordsMap();

        int mcqWrong = 0;
        int fillWrong = 0;
        currentFilteredQuestions.clear();

        for (String uid : allWrongUids) {
            Question q = repo.getByUid(uid);
            if (q == null) continue;
            if ("mcq".equals(q.section)) mcqWrong++;
            if ("fill".equals(q.section)) fillWrong++;

            if ("all".equals(currentFilter) || currentFilter.equals(q.section)) {
                currentFilteredQuestions.add(q);
            }
        }

        tvHeaderCount.setText(String.format(Locale.CHINA, "待攻克错题：%d 题", allWrongUids.size()));
        tvSubDetail.setText(String.format(Locale.CHINA, "选择题 %d 题 · 填空题 %d 题", mcqWrong, fillWrong));

        adapter.submitData(currentFilteredQuestions, records);
        if (currentFilteredQuestions.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            rvWrong.setVisibility(View.GONE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            rvWrong.setVisibility(View.VISIBLE);
        }
    }

    private void updateFilterButtons() {
        styleFilterButton(btnFilterAll, "all".equals(currentFilter));
        styleFilterButton(btnFilterMcq, "mcq".equals(currentFilter));
        styleFilterButton(btnFilterFill, "fill".equals(currentFilter));
    }

    private void styleFilterButton(MaterialButton btn, boolean active) {
        if (active) {
            btn.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.ocean_primary));
            btn.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
        } else {
            btn.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.white));
            btn.setTextColor(ContextCompat.getColor(requireContext(), R.color.ocean_primary));
            btn.setStrokeColor(ContextCompat.getColorStateList(requireContext(), R.color.ocean_primary));
            btn.setStrokeWidth(Math.round(1.2f * getResources().getDisplayMetrics().density));
        }
    }
}
