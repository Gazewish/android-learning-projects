package com.exam.waterpollution.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.exam.waterpollution.R;
import com.exam.waterpollution.data.QuestionBankRepository;
import com.exam.waterpollution.model.Question;
import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.Locale;

/**
 * 独立的主观题解析专区：简答题（28 道）、计算题（14 道）、名词解释（31 道）直接给出完整解题过程。
 */
public class SubjectiveFragment extends Fragment {

    private static final String ARG_CATEGORY = "arg_category";

    private String currentCategory = "short"; // "short" | "calc" | "terms"
    private String currentKeyword = "";
    private boolean maskMode = false;

    private MaterialButton btnShort;
    private MaterialButton btnCalc;
    private MaterialButton btnTerms;
    private EditText etSearch;
    private TextView btnClearSearch;
    private TextView tvCount;
    private SwitchCompat switchMask;
    private RecyclerView rvSubjective;
    private SubjectiveAdapter adapter;

    public static SubjectiveFragment newInstance(String initialCategory) {
        SubjectiveFragment f = new SubjectiveFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CATEGORY, initialCategory);
        f.setArguments(args);
        return f;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            String cat = getArguments().getString(ARG_CATEGORY);
            if (cat != null && !cat.isEmpty()) {
                currentCategory = cat;
            }
        }
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_subjective, container, false);

        btnShort = v.findViewById(R.id.btn_tab_short);
        btnCalc = v.findViewById(R.id.btn_tab_calc);
        btnTerms = v.findViewById(R.id.btn_tab_terms);
        etSearch = v.findViewById(R.id.et_search_subjective);
        btnClearSearch = v.findViewById(R.id.btn_clear_search);
        tvCount = v.findViewById(R.id.tv_subjective_count);
        switchMask = v.findViewById(R.id.switch_mask_answer);
        rvSubjective = v.findViewById(R.id.rv_subjective);

        adapter = new SubjectiveAdapter();
        rvSubjective.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvSubjective.setAdapter(adapter);

        btnShort.setOnClickListener(view -> {
            currentCategory = "short";
            reloadData(true);
        });
        btnCalc.setOnClickListener(view -> {
            currentCategory = "calc";
            reloadData(true);
        });
        btnTerms.setOnClickListener(view -> {
            currentCategory = "terms";
            reloadData(true);
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentKeyword = s != null ? s.toString() : "";
                btnClearSearch.setVisibility(currentKeyword.isEmpty() ? View.GONE : View.VISIBLE);
                reloadData(false);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnClearSearch.setOnClickListener(view -> etSearch.setText(""));

        switchMask.setOnCheckedChangeListener((buttonView, isChecked) -> {
            maskMode = isChecked;
            adapter.setGlobalMaskMode(maskMode);
            updateCountText(adapter.getItemCount());
        });

        reloadData(true);
        return v;
    }

    private void reloadData(boolean scrollToTop) {
        styleTab(btnShort, "short".equals(currentCategory));
        styleTab(btnCalc, "calc".equals(currentCategory));
        styleTab(btnTerms, "terms".equals(currentCategory));

        List<Question> list = QuestionBankRepository.getInstance(requireContext())
                .getSubjectiveQuestions(currentCategory, currentKeyword);
        adapter.submitData(list, maskMode);
        updateCountText(list.size());
        if (scrollToTop && !list.isEmpty()) {
            rvSubjective.scrollToPosition(0);
        }
    }

    private void updateCountText(int count) {
        String catName;
        if ("calc".equals(currentCategory)) {
            catName = "计算题";
        } else if ("terms".equals(currentCategory)) {
            catName = "名词解释";
        } else {
            catName = "简答题";
        }
        String modeDesc = maskMode ? "自测遮挡模式（点击卡片展开解答）" : "直接展示完整分步解题过程";
        tvCount.setText(String.format(Locale.CHINA, "当前显示 %d 道%s · %s", count, catName, modeDesc));
    }

    private void styleTab(MaterialButton btn, boolean active) {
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
