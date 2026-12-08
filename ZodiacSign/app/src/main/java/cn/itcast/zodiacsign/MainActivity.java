package cn.itcast.zodiacsign;

import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText etMonth;
    private EditText etDay;
    private Button btnQuery;

    private LinearLayout layoutError;
    private TextView tvError;
    private LinearLayout layoutPlaceholder;
    private LinearLayout layoutResultCard;

    private TextView tvElementBadge;
    private TextView tvDateRange;
    private TextView tvEnglishName;
    private TextView tvResult;
    private TextView tvTrait1;
    private TextView tvTrait2;
    private TextView tvTrait3;
    private TextView tvSummary;
    private TextView tvRulingPlanet;
    private TextView tvLuckyColor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etMonth = findViewById(R.id.etMonth);
        etDay = findViewById(R.id.etDay);
        btnQuery = findViewById(R.id.btnQuery);

        layoutError = findViewById(R.id.layoutError);
        tvError = findViewById(R.id.tvError);
        layoutPlaceholder = findViewById(R.id.layoutPlaceholder);
        layoutResultCard = findViewById(R.id.layoutResultCard);

        tvElementBadge = findViewById(R.id.tvElementBadge);
        tvDateRange = findViewById(R.id.tvDateRange);
        tvEnglishName = findViewById(R.id.tvEnglishName);
        tvResult = findViewById(R.id.tvResult);
        tvTrait1 = findViewById(R.id.tvTrait1);
        tvTrait2 = findViewById(R.id.tvTrait2);
        tvTrait3 = findViewById(R.id.tvTrait3);
        tvSummary = findViewById(R.id.tvSummary);
        tvRulingPlanet = findViewById(R.id.tvRulingPlanet);
        tvLuckyColor = findViewById(R.id.tvLuckyColor);

        btnQuery.setOnClickListener(v -> queryZodiac());

        etDay.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                queryZodiac();
                return true;
            }
            return false;
        });

        bindQuickChip(R.id.chipSample1, 1, 12);
        bindQuickChip(R.id.chipSample2, 3, 21);
        bindQuickChip(R.id.chipSample3, 8, 8);
    }

    private void bindQuickChip(int viewId, int month, int day) {
        TextView chip = findViewById(viewId);
        chip.setOnClickListener(v -> {
            etMonth.setText(String.valueOf(month));
            etDay.setText(String.valueOf(day));
            etDay.setSelection(etDay.getText().length());
            queryZodiac();
        });
    }

    private void queryZodiac() {
        hideKeyboard();

        String monthStr = etMonth.getText().toString().trim();
        String dayStr = etDay.getText().toString().trim();

        if (TextUtils.isEmpty(monthStr) || TextUtils.isEmpty(dayStr)) {
            showError(getString(R.string.err_empty_input));
            return;
        }

        int month;
        int day;
        try {
            month = Integer.parseInt(monthStr);
            day = Integer.parseInt(dayStr);
        } catch (NumberFormatException e) {
            showError(getString(R.string.err_invalid_number));
            return;
        }

        if (month < 1 || month > 12) {
            showError(getString(R.string.err_invalid_month));
            return;
        }

        if (!ZodiacCalculator.isValidDate(month, day)) {
            int maxDay = ZodiacCalculator.getMaxDayOfMonth(month);
            showError(month + "月的日期范围应为 1-" + maxDay);
            return;
        }

        ZodiacCalculator.ZodiacProfile profile = ZodiacCalculator.getZodiacProfile(month, day);
        showResult(profile);
    }

    private void showResult(ZodiacCalculator.ZodiacProfile profile) {
        layoutError.setVisibility(View.GONE);
        layoutPlaceholder.setVisibility(View.GONE);

        tvElementBadge.setText(profile.element);
        tvDateRange.setText(profile.dateRange);
        tvEnglishName.setText(profile.englishName);
        tvResult.setText(getString(R.string.result_prefix, profile.name));
        tvTrait1.setText(profile.traits[0]);
        tvTrait2.setText(profile.traits[1]);
        tvTrait3.setText(profile.traits[2]);
        tvSummary.setText(profile.summary);
        tvRulingPlanet.setText(profile.rulingPlanet);
        tvLuckyColor.setText(profile.luckyColor);

        layoutResultCard.setAlpha(0f);
        layoutResultCard.setTranslationY(18f);
        layoutResultCard.setVisibility(View.VISIBLE);
        layoutResultCard.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(260)
                .start();
    }

    private void showError(String message) {
        tvError.setText(message);
        layoutError.setVisibility(View.VISIBLE);
        layoutResultCard.setVisibility(View.GONE);
        layoutPlaceholder.setVisibility(View.VISIBLE);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void hideKeyboard() {
        View currentFocus = getCurrentFocus();
        if (currentFocus != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(currentFocus.getWindowToken(), 0);
            }
        }
    }
}
