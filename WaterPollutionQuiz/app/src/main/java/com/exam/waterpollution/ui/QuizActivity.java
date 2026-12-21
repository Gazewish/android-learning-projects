package com.exam.waterpollution.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.exam.waterpollution.R;
import com.exam.waterpollution.data.QuestionBankRepository;
import com.exam.waterpollution.data.QuizDatabaseHelper;
import com.exam.waterpollution.logic.QuizGrader;
import com.exam.waterpollution.model.OptionItem;
import com.exam.waterpollution.model.Question;
import com.exam.waterpollution.model.QuestionRecord;
import com.exam.waterpollution.widget.OxygenCurveView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 选择题与填空题统一交互作答页面（支持单选、多空匹配选择、曲线识图题、容错填空题、背题模式及答题卡跳题）。
 */
public class QuizActivity extends AppCompatActivity {

    public static final String EXTRA_UID_LIST = "extra_uid_list";
    public static final String EXTRA_TITLE = "extra_title";
    public static final String EXTRA_STUDY_MODE = "extra_study_mode";
    public static final String EXTRA_WRONG_RETRY = "extra_wrong_retry";
    public static final String EXTRA_PROGRESS_KEY = "extra_progress_key";

    private static class SessionAnswerState {
        boolean submitted;
        boolean correct;
        List<String> userInputs;

        SessionAnswerState(boolean submitted, boolean correct, List<String> userInputs) {
            this.submitted = submitted;
            this.correct = correct;
            this.userInputs = userInputs;
        }
    }

    private QuestionBankRepository repo;
    private QuizDatabaseHelper db;

    private final List<Question> questions = new ArrayList<>();
    private final Map<String, SessionAnswerState> sessionStates = new HashMap<>();

    private int currentIndex = 0;
    private boolean studyMode = false;
    private boolean wrongBookRetry = false;
    private String progressKey = null;

    private ScrollView scrollQuiz;
    private TextView tvQuizTitle;
    private SwitchCompat switchStudyMode;
    private TextView tvTypeBadge;
    private TextView tvQuestionNo;
    private TextView btnToggleWrong;
    private TextView tvStem;
    private OxygenCurveView curveView;
    private LinearLayout containerInteraction;
    private MaterialCardView cardFeedback;
    private TextView tvVerdict;
    private TextView tvStandardAnswer;
    private TextView tvExplanation;
    private MaterialButton btnOverrideCorrect;
    private MaterialButton btnPrev;
    private MaterialButton btnNext;
    private TextView tvBottomCounter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        repo = QuestionBankRepository.getInstance(this);
        db = QuizDatabaseHelper.getInstance(this);

        ArrayList<String> uids = getIntent().getStringArrayListExtra(EXTRA_UID_LIST);
        String title = getIntent().getStringExtra(EXTRA_TITLE);
        studyMode = getIntent().getBooleanExtra(EXTRA_STUDY_MODE, false);
        wrongBookRetry = getIntent().getBooleanExtra(EXTRA_WRONG_RETRY, false);
        progressKey = getIntent().getStringExtra(EXTRA_PROGRESS_KEY);

        if (uids != null) {
            for (String uid : uids) {
                Question q = repo.getByUid(uid);
                if (q != null) {
                    questions.add(q);
                }
            }
        }
        if (questions.isEmpty()) {
            Toast.makeText(this, "未找到可练习题目", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (progressKey != null) {
            int saved = db.getLastIndex(progressKey);
            if (saved >= 0 && saved < questions.size()) {
                currentIndex = saved;
            }
        }

        bindViews(title);
        renderCurrentQuestion();
    }

    private void bindViews(String title) {
        View topBar = findViewById(R.id.layout_quiz_top_bar);
        final int topPad = topBar.getPaddingTop();
        final int topBottomPad = topBar.getPaddingBottom();
        final int topStart = topBar.getPaddingStart();
        final int topEnd = topBar.getPaddingEnd();
        ViewCompat.setOnApplyWindowInsetsListener(topBar, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPaddingRelative(topStart, topPad + bars.top, topEnd, topBottomPad);
            return windowInsets;
        });

        View bottomBar = findViewById(R.id.layout_quiz_bottom_bar);
        final int botTop = bottomBar.getPaddingTop();
        final int botBottom = bottomBar.getPaddingBottom();
        final int botStart = bottomBar.getPaddingStart();
        final int botEnd = bottomBar.getPaddingEnd();
        ViewCompat.setOnApplyWindowInsetsListener(bottomBar, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPaddingRelative(botStart, botTop, botEnd, botBottom + bars.bottom);
            return windowInsets;
        });

        scrollQuiz = findViewById(R.id.scroll_quiz);
        tvQuizTitle = findViewById(R.id.tv_quiz_title);
        switchStudyMode = findViewById(R.id.switch_study_mode);
        tvTypeBadge = findViewById(R.id.tv_type_badge);
        tvQuestionNo = findViewById(R.id.tv_question_no);
        btnToggleWrong = findViewById(R.id.btn_toggle_wrong);
        tvStem = findViewById(R.id.tv_stem);
        curveView = findViewById(R.id.curve_view);
        containerInteraction = findViewById(R.id.container_interaction);
        cardFeedback = findViewById(R.id.card_feedback);
        tvVerdict = findViewById(R.id.tv_verdict);
        tvStandardAnswer = findViewById(R.id.tv_standard_answer);
        tvExplanation = findViewById(R.id.tv_explanation);
        btnOverrideCorrect = findViewById(R.id.btn_override_correct);
        btnPrev = findViewById(R.id.btn_prev);
        btnNext = findViewById(R.id.btn_next);
        tvBottomCounter = findViewById(R.id.tv_bottom_counter);

        tvQuizTitle.setText(title != null ? title : "刷题练习");
        switchStudyMode.setChecked(studyMode);
        switchStudyMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            studyMode = isChecked;
            hideKeyboard();
            renderCurrentQuestion();
        });

        findViewById(R.id.btn_quiz_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_answer_sheet).setOnClickListener(v -> showAnswerSheetDialog());

        btnToggleWrong.setOnClickListener(v -> {
            Question q = questions.get(currentIndex);
            QuestionRecord rec = db.getRecord(q.uid);
            boolean target = !rec.inWrongBook;
            db.setInWrongBook(q.uid, target);
            updateWrongBookBadge(q.uid);
            Toast.makeText(this, target ? "已加入错题本" : "已从错题本移出", Toast.LENGTH_SHORT).show();
        });

        btnPrev.setOnClickListener(v -> {
            if (currentIndex > 0) {
                hideKeyboard();
                currentIndex--;
                saveCurrentProgressIndex();
                renderCurrentQuestion();
            }
        });

        btnNext.setOnClickListener(v -> {
            hideKeyboard();
            if (currentIndex < questions.size() - 1) {
                currentIndex++;
                saveCurrentProgressIndex();
                renderCurrentQuestion();
            } else {
                Toast.makeText(this, "已是最后一题！可打开右上角答题卡回顾。", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveCurrentProgressIndex() {
        if (progressKey != null) {
            db.saveLastIndex(progressKey, currentIndex);
        }
    }

    private void updateWrongBookBadge(String uid) {
        QuestionRecord rec = db.getRecord(uid);
        if (rec.inWrongBook) {
            btnToggleWrong.setText("★ 已在错题本");
            btnToggleWrong.setBackgroundResource(R.drawable.bg_badge_red);
            btnToggleWrong.setTextColor(ContextCompat.getColor(this, R.color.wrong_red));
        } else {
            btnToggleWrong.setText("☆ 加入错题本");
            btnToggleWrong.setBackgroundResource(R.drawable.bg_badge_amber);
            btnToggleWrong.setTextColor(ContextCompat.getColor(this, R.color.amber_accent));
        }
    }

    private void renderCurrentQuestion() {
        Question q = questions.get(currentIndex);
        tvTypeBadge.setText(q.getTypeDisplayName());
        tvQuestionNo.setText(q.getDisplayNumberLabel());
        tvStem.setText(q.stem);
        curveView.setVisibility(q.hasCustomDiagram ? View.VISIBLE : View.GONE);
        updateWrongBookBadge(q.uid);

        tvBottomCounter.setText(String.format(Locale.CHINA, "%d / %d", currentIndex + 1, questions.size()));
        btnPrev.setEnabled(currentIndex > 0);
        btnPrev.setAlpha(currentIndex > 0 ? 1.0f : 0.45f);
        btnNext.setText(currentIndex == questions.size() - 1 ? "完成回顾" : "下一题 →");

        containerInteraction.removeAllViews();
        cardFeedback.setVisibility(View.GONE);
        btnOverrideCorrect.setVisibility(View.GONE);

        SessionAnswerState state = sessionStates.get(q.uid);

        if ("single".equals(q.subType)) {
            renderSingleChoice(q, state);
        } else if ("multi_blank_choice".equals(q.subType) || "curve_match".equals(q.subType)) {
            renderMultiBlankChoice(q, state);
        } else if ("fill".equals(q.subType)) {
            renderFillBlank(q, state);
        }

        scrollQuiz.post(() -> scrollQuiz.scrollTo(0, 0));
    }

    private void renderSingleChoice(Question q, SessionAnswerState state) {
        boolean locked = studyMode || (state != null && state.submitted);
        String chosen = (state != null && !state.userInputs.isEmpty()) ? state.userInputs.get(0) : "";
        String expected = q.answers.get(0);

        for (OptionItem opt : q.options) {
            TextView optView = new TextView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(10);
            optView.setLayoutParams(lp);
            optView.setPadding(dp(14), dp(12), dp(14), dp(12));
            optView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
            optView.setLineSpacing(dp(3), 1.0f);
            optView.setText(opt.key + ".  " + opt.text);

            if (locked) {
                if (opt.key.equalsIgnoreCase(expected)) {
                    optView.setBackgroundResource(R.drawable.bg_option_correct);
                    optView.setTextColor(ContextCompat.getColor(this, R.color.correct_green));
                    optView.setTypeface(null, Typeface.BOLD);
                } else if (opt.key.equalsIgnoreCase(chosen)) {
                    optView.setBackgroundResource(R.drawable.bg_option_wrong);
                    optView.setTextColor(ContextCompat.getColor(this, R.color.wrong_red));
                    optView.setTypeface(null, Typeface.BOLD);
                } else {
                    optView.setBackgroundResource(R.drawable.bg_option_normal);
                    optView.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
                }
            } else {
                optView.setBackgroundResource(R.drawable.bg_option_normal);
                optView.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
                optView.setOnClickListener(v -> {
                    List<String> userSel = Arrays.asList(opt.key);
                    boolean ok = QuizGrader.gradeMcq(q, userSel);
                    sessionStates.put(q.uid, new SessionAnswerState(true, ok, userSel));
                    db.recordAttempt(q.uid, ok, opt.key, wrongBookRetry);
                    renderCurrentQuestion();
                    scrollToFeedback();
                });
            }
            containerInteraction.addView(optView);
        }

        if (studyMode) {
            showFeedbackCard(q, true, true, "");
        } else if (state != null && state.submitted) {
            showFeedbackCard(q, state.correct, false, "你的选择：" + chosen);
        }
    }

    private void renderMultiBlankChoice(Question q, SessionAnswerState state) {
        // 先展示候选选项说明区
        TextView optBoard = new TextView(this);
        optBoard.setBackgroundResource(R.drawable.bg_option_normal);
        optBoard.setPadding(dp(12), dp(10), dp(12), dp(10));
        optBoard.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        optBoard.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        optBoard.setLineSpacing(dp(3), 1.0f);
        StringBuilder sb = new StringBuilder("【候选选项】\n");
        for (int i = 0; i < q.options.size(); i++) {
            OptionItem o = q.options.get(i);
            sb.append(o.key).append(". ").append(o.text);
            if (i < q.options.size() - 1) sb.append("\n");
        }
        optBoard.setText(sb.toString());
        LinearLayout.LayoutParams boardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        boardLp.bottomMargin = dp(12);
        optBoard.setLayoutParams(boardLp);
        containerInteraction.addView(optBoard);

        int blankCount = q.answers.size();
        boolean locked = studyMode || (state != null && state.submitted);
        final String[] currentSelections = new String[blankCount];
        if (studyMode) {
            for (int i = 0; i < blankCount; i++) {
                currentSelections[i] = q.answers.get(i);
            }
        } else if (state != null && state.userInputs.size() == blankCount) {
            for (int i = 0; i < blankCount; i++) {
                currentSelections[i] = state.userInputs.get(i);
            }
        } else {
            Arrays.fill(currentSelections, "");
        }

        for (int b = 0; b < blankCount; b++) {
            final int blankIdx = b;
            String label = (b < q.blankLabels.size()) ? q.blankLabels.get(b) : ("第 " + (b + 1) + " 空");

            TextView lblView = new TextView(this);
            lblView.setText(label);
            lblView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            lblView.setTypeface(null, Typeface.BOLD);
            lblView.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            LinearLayout.LayoutParams lblLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lblLp.topMargin = dp(4);
            lblLp.bottomMargin = dp(6);
            lblView.setLayoutParams(lblLp);
            containerInteraction.addView(lblView);

            LinearLayout chipRow = new LinearLayout(this);
            chipRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.bottomMargin = dp(8);
            chipRow.setLayoutParams(rowLp);

            final List<TextView> rowButtons = new ArrayList<>();
            for (OptionItem opt : q.options) {
                TextView chip = new TextView(this);
                LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(0, dp(38), 1f);
                chipLp.setMarginEnd(dp(6));
                chip.setLayoutParams(chipLp);
                chip.setGravity(Gravity.CENTER);
                chip.setText(opt.key);
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                chip.setTypeface(null, Typeface.BOLD);

                styleMultiChip(chip, opt.key, currentSelections[blankIdx], q.answers.get(blankIdx), locked);

                if (!locked) {
                    chip.setOnClickListener(v -> {
                        currentSelections[blankIdx] = opt.key;
                        for (int k = 0; k < q.options.size(); k++) {
                            styleMultiChip(
                                    rowButtons.get(k),
                                    q.options.get(k).key,
                                    currentSelections[blankIdx],
                                    q.answers.get(blankIdx),
                                    false);
                        }
                    });
                }
                rowButtons.add(chip);
                chipRow.addView(chip);
            }
            containerInteraction.addView(chipRow);
        }

        if (!locked) {
            MaterialButton submitBtn = new MaterialButton(this);
            submitBtn.setText("提交本题答案");
            submitBtn.setAllCaps(false);
            submitBtn.setCornerRadius(dp(10));
            submitBtn.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.ocean_primary));
            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(44));
            btnLp.topMargin = dp(8);
            submitBtn.setLayoutParams(btnLp);
            submitBtn.setOnClickListener(v -> {
                for (int i = 0; i < blankCount; i++) {
                    if (currentSelections[i].isEmpty()) {
                        Toast.makeText(this, "请先为第 " + (i + 1) + " 项选择字母", Toast.LENGTH_SHORT).show();
                        return;
                    }
                }
                List<String> selList = new ArrayList<>(Arrays.asList(currentSelections));
                boolean ok = QuizGrader.gradeMcq(q, selList);
                sessionStates.put(q.uid, new SessionAnswerState(true, ok, selList));
                db.recordAttempt(q.uid, ok, String.join(",", selList), wrongBookRetry);
                renderCurrentQuestion();
                scrollToFeedback();
            });
            containerInteraction.addView(submitBtn);
        }

        if (studyMode) {
            showFeedbackCard(q, true, true, "");
        } else if (state != null && state.submitted) {
            showFeedbackCard(q, state.correct, false, "你的作答：" + String.join(" / ", state.userInputs));
        }
    }

    private void styleMultiChip(TextView chip, String key, String selectedKey, String expectedKey, boolean locked) {
        if (locked) {
            if (key.equalsIgnoreCase(expectedKey)) {
                chip.setBackgroundResource(R.drawable.bg_option_correct);
                chip.setTextColor(ContextCompat.getColor(this, R.color.correct_green));
            } else if (key.equalsIgnoreCase(selectedKey)) {
                chip.setBackgroundResource(R.drawable.bg_option_wrong);
                chip.setTextColor(ContextCompat.getColor(this, R.color.wrong_red));
            } else {
                chip.setBackgroundResource(R.drawable.bg_option_normal);
                chip.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            }
        } else {
            if (key.equalsIgnoreCase(selectedKey)) {
                chip.setBackgroundResource(R.drawable.bg_option_selected);
                chip.setTextColor(ContextCompat.getColor(this, R.color.ocean_primary_dark));
            } else {
                chip.setBackgroundResource(R.drawable.bg_option_normal);
                chip.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            }
        }
    }

    private void renderFillBlank(Question q, SessionAnswerState state) {
        int blankCount = q.answers.size();
        boolean locked = studyMode || (state != null && state.submitted);
        final List<EditText> inputs = new ArrayList<>(blankCount);

        for (int i = 0; i < blankCount; i++) {
            EditText et = new EditText(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(44));
            lp.bottomMargin = dp(10);
            et.setLayoutParams(lp);
            et.setBackgroundResource(R.drawable.bg_input_box);
            et.setPadding(dp(12), dp(8), dp(12), dp(8));
            et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
            et.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            et.setHintTextColor(ContextCompat.getColor(this, R.color.text_muted));
            et.setInputType(InputType.TYPE_CLASS_TEXT);
            et.setSingleLine(true);

            String hint = "请输入第 " + (i + 1) + " 空答案" + (q.unorderedBlanks ? "（各空顺序可互换）" : "");
            et.setHint(hint);

            if (studyMode) {
                et.setText("第 " + (i + 1) + " 空：" + q.answers.get(i));
                et.setEnabled(false);
                et.setBackgroundResource(R.drawable.bg_option_correct);
                et.setTextColor(ContextCompat.getColor(this, R.color.teal_secondary_dark));
                et.setTypeface(null, Typeface.BOLD);
            } else if (locked && state != null && i < state.userInputs.size()) {
                et.setText(state.userInputs.get(i));
                et.setEnabled(false);
                et.setBackgroundResource(state.correct ? R.drawable.bg_option_correct : R.drawable.bg_option_wrong);
            }

            inputs.add(et);
            containerInteraction.addView(et);
        }

        if (!locked) {
            LinearLayout btnRow = new LinearLayout(this);
            btnRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.topMargin = dp(4);
            btnRow.setLayoutParams(rowLp);

            MaterialButton submitBtn = new MaterialButton(this);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(0, dp(44), 1.3f);
            submitBtn.setLayoutParams(subLp);
            submitBtn.setText("提交判分");
            submitBtn.setCornerRadius(dp(10));
            submitBtn.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.teal_secondary));

            MaterialButton giveUpBtn = new MaterialButton(
                    this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
            LinearLayout.LayoutParams giveLp = new LinearLayout.LayoutParams(0, dp(44), 1f);
            giveLp.setMarginStart(dp(8));
            giveUpBtn.setLayoutParams(giveLp);
            giveUpBtn.setText("看答案记错题");
            giveUpBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            giveUpBtn.setTextColor(ContextCompat.getColor(this, R.color.amber_accent));
            giveUpBtn.setStrokeColor(ContextCompat.getColorStateList(this, R.color.amber_accent));
            giveUpBtn.setCornerRadius(dp(10));

            submitBtn.setOnClickListener(v -> {
                List<String> typed = new ArrayList<>(blankCount);
                for (int i = 0; i < blankCount; i++) {
                    String val = inputs.get(i).getText().toString().trim();
                    if (val.isEmpty()) {
                        Toast.makeText(this, "请填写第 " + (i + 1) + " 空（若不会可点“看答案记错题”）", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    typed.add(val);
                }
                hideKeyboard();
                boolean ok = QuizGrader.gradeFill(q, typed);
                sessionStates.put(q.uid, new SessionAnswerState(true, ok, typed));
                db.recordAttempt(q.uid, ok, String.join(" | ", typed), wrongBookRetry);
                renderCurrentQuestion();
                scrollToFeedback();
            });

            giveUpBtn.setOnClickListener(v -> {
                hideKeyboard();
                List<String> emptyList = new ArrayList<>(blankCount);
                for (int i = 0; i < blankCount; i++) {
                    String val = inputs.get(i).getText().toString().trim();
                    emptyList.add(val.isEmpty() ? "（未填）" : val);
                }
                sessionStates.put(q.uid, new SessionAnswerState(true, false, emptyList));
                db.recordAttempt(q.uid, false, "未作答查看解析", wrongBookRetry);
                renderCurrentQuestion();
                scrollToFeedback();
            });

            btnRow.addView(submitBtn);
            btnRow.addView(giveUpBtn);
            containerInteraction.addView(btnRow);
        }

        if (studyMode) {
            showFeedbackCard(q, true, true, "");
        } else if (state != null && state.submitted) {
            showFeedbackCard(q, state.correct, false, "你的填写：" + String.join("  |  ", state.userInputs));
            if (!state.correct) {
                btnOverrideCorrect.setVisibility(View.VISIBLE);
                btnOverrideCorrect.setOnClickListener(v -> {
                    String joined = String.join(" | ", state.userInputs);
                    db.overrideAsCorrect(q.uid, joined);
                    sessionStates.put(q.uid, new SessionAnswerState(true, true, state.userInputs));
                    Toast.makeText(this, "已改判为答对，并从错题本移出", Toast.LENGTH_SHORT).show();
                    renderCurrentQuestion();
                });
            }
        }
    }

    private void showFeedbackCard(Question q, boolean correct, boolean isStudy, String userSummary) {
        cardFeedback.setVisibility(View.VISIBLE);
        updateWrongBookBadge(q.uid);

        if (isStudy) {
            tvVerdict.setText("背题模式 · 标准答案与详解");
            tvVerdict.setTextColor(ContextCompat.getColor(this, R.color.ocean_primary_dark));
        } else if (correct) {
            tvVerdict.setText("回答正确 ✓  " + userSummary);
            tvVerdict.setTextColor(ContextCompat.getColor(this, R.color.correct_green));
        } else {
            tvVerdict.setText("回答有误 ✗（已自动加入错题本）\n" + userSummary);
            tvVerdict.setTextColor(ContextCompat.getColor(this, R.color.wrong_red));
        }

        tvStandardAnswer.setText("【标准答案】 " + q.answerText);
        tvExplanation.setText("【解析】 " + q.explanation);
    }

    private void scrollToFeedback() {
        scrollQuiz.postDelayed(() -> scrollQuiz.smoothScrollTo(0, cardFeedback.getTop()), 100);
    }

    private void showAnswerSheetDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        ScrollView sv = new ScrollView(this);
        sv.setPadding(dp(16), dp(16), dp(16), dp(20));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        TextView header = new TextView(this);
        header.setText("答题卡（绿=答对 · 红=答错 · 灰=未做，点击题号跳转）");
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        header.setTypeface(null, Typeface.BOLD);
        header.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hLp.bottomMargin = dp(12);
        header.setLayoutParams(hLp);
        root.addView(header);

        Map<String, QuestionRecord> dbRecords = db.getAllRecordsMap();
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(5);

        for (int i = 0; i < questions.size(); i++) {
            final int targetIdx = i;
            Question q = questions.get(i);
            QuestionRecord r = dbRecords.get(q.uid);
            SessionAnswerState s = sessionStates.get(q.uid);

            TextView cell = new TextView(this);
            GridLayout.LayoutParams glp = new GridLayout.LayoutParams();
            glp.width = 0;
            glp.height = dp(40);
            glp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            glp.setMargins(dp(4), dp(4), dp(4), dp(4));
            cell.setLayoutParams(glp);
            cell.setGravity(Gravity.CENTER);
            cell.setText(String.valueOf(q.number));
            cell.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            cell.setTypeface(null, Typeface.BOLD);

            boolean answered = (s != null && s.submitted) || (r != null && r.answered);
            boolean ok = (s != null && s.submitted) ? s.correct : (r != null && r.isCorrect);

            if (i == currentIndex) {
                cell.setBackgroundResource(R.drawable.bg_option_selected);
                cell.setTextColor(ContextCompat.getColor(this, R.color.ocean_primary_dark));
            } else if (answered && ok) {
                cell.setBackgroundResource(R.drawable.bg_option_correct);
                cell.setTextColor(ContextCompat.getColor(this, R.color.correct_green));
            } else if (answered) {
                cell.setBackgroundResource(R.drawable.bg_option_wrong);
                cell.setTextColor(ContextCompat.getColor(this, R.color.wrong_red));
            } else {
                cell.setBackgroundResource(R.drawable.bg_option_normal);
                cell.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            }

            cell.setOnClickListener(v -> {
                currentIndex = targetIdx;
                saveCurrentProgressIndex();
                renderCurrentQuestion();
                dialog.dismiss();
            });
            grid.addView(cell);
        }

        root.addView(grid);
        sv.addView(root);
        dialog.setContentView(sv);
        dialog.show();
    }

    private void hideKeyboard() {
        View focus = getCurrentFocus();
        if (focus != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
            }
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
