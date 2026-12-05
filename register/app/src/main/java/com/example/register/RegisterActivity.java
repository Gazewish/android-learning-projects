package com.example.register;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.register.databinding.ActivityRegisterBinding;

import org.json.JSONObject;

/**
 * 注册页。字段、密码强度条、协议勾选都与 uni-app 的 pages/register/register.vue 对齐。
 */
public class RegisterActivity extends AppCompatActivity {

    static final String EXTRA_ACCOUNT = "extra_account";

    private ActivityRegisterBinding binding;
    private boolean passwordVisible;
    private boolean agreed;
    private boolean loading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Ui.applyInsets(binding.root);

        binding.rowBack.setOnClickListener(v -> finish());
        binding.btnTogglePassword.setOnClickListener(v -> togglePassword());
        binding.rowAgree.setOnClickListener(v -> {
            agreed = !agreed;
            renderAgree();
        });
        binding.btnRegister.setOnClickListener(v -> submit());
        binding.tvGoLogin.setOnClickListener(v -> finish());

        setupAgreement();
        renderAgree();
        clearErrorOnType(binding.etAccount, binding.tvAccountError);
        clearErrorOnType(binding.etPassword, binding.tvPasswordError);

        binding.etPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                updateStrength();
            }
        });
    }

    /** 协议那行要在一行里混排两种颜色，只能用 Spannable 拼 */
    private void setupAgreement() {
        String prefix = getString(R.string.register_agree_prefix);
        String user = getString(R.string.register_agree_user);
        String and = getString(R.string.register_agree_and);
        String privacy = getString(R.string.register_agree_privacy);

        SpannableString text = new SpannableString(prefix + user + and + privacy);
        int brand = ContextCompat.getColor(this, R.color.brand);
        int userStart = prefix.length();
        int userEnd = userStart + user.length();
        int privacyStart = userEnd + and.length();
        int privacyEnd = privacyStart + privacy.length();

        text.setSpan(new ForegroundColorSpan(brand), userStart, userEnd,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.setSpan(new ForegroundColorSpan(brand), privacyStart, privacyEnd,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        binding.tvAgree.setText(text);
    }

    private void renderAgree() {        binding.ivAgreeTick.setVisibility(agreed ? View.VISIBLE : View.GONE);
        binding.rowAgree.getChildAt(0).setBackgroundResource(
                agreed ? R.drawable.bg_checkbox_on : R.drawable.bg_checkbox_off);
    }

    private void togglePassword() {
        passwordVisible = !passwordVisible;
        int start = binding.etPassword.getSelectionStart();
        binding.etPassword.setInputType(passwordVisible
                ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                : YOUR_SECRET_HERE | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        binding.etPassword.setTypeface(Typeface.DEFAULT);
        if (start >= 0) {
            binding.etPassword.setSelection(start);
        }
        binding.btnTogglePassword.setImageResource(
                passwordVisible ? R.drawable.ic_eye_off : R.drawable.ic_eye);
    }

    /** 与前端 computed.strength 的判定保持一致 */
    private void updateStrength() {
        String value = binding.etPassword.getText().toString();
        if (value.length() < 6) {
            setBars(0, 0);
            binding.tvStrength.setText("");
            return;
        }
        boolean mixed = value.matches(".*[a-zA-Z].*") && value.matches(".*\\d.*");
        String prefix = getString(R.string.strength_prefix);
        if (value.length() >= 10 || (mixed && value.length() >= 8)) {
            setBars(3, R.color.ok);
            binding.tvStrength.setText(prefix + getString(R.string.strength_high));
        } else if (value.length() >= 8 || mixed) {
            setBars(2, R.color.warn);
            binding.tvStrength.setText(prefix + getString(R.string.strength_mid));
        } else {
            setBars(1, R.color.bad);
            binding.tvStrength.setText(prefix + getString(R.string.strength_low));
        }
    }

    private void setBars(int filled, int colorRes) {
        View[] bars = {binding.bar1, binding.bar2, binding.bar3};
        int color = colorRes == 0
                ? ContextCompat.getColor(this, R.color.rule_soft)
                : ContextCompat.getColor(this, colorRes);
        for (int i = 0; i < bars.length; i++) {
            bars[i].setBackgroundColor(i < filled
                    ? color
                    : ContextCompat.getColor(this, R.color.rule_soft));
        }
    }

    private void submit() {
        if (loading) {
            return;
        }
        String account = binding.etAccount.getText().toString().trim();
        String password = YOUR_SECRET_HERE;

        boolean valid = true;
        if (account.isEmpty()) {
            showError(binding.etAccount, binding.tvAccountError, getString(R.string.error_account_empty));
            valid = false;
        } else if (account.length() < 3 || account.length() > 50) {
            showError(binding.etAccount, binding.tvAccountError, getString(R.string.error_account_length));
            valid = false;
        }
        if (password.length() < 6) {
            showError(binding.etPassword, binding.tvPasswordError, getString(R.string.error_password_short));
            valid = false;
        } else if (password.length() > 32) {
            showError(binding.etPassword, binding.tvPasswordError, getString(R.string.error_password_long));
            valid = false;
        }
        if (!valid) {
            return;
        }
        if (!agreed) {
            toast(getString(R.string.register_need_agree));
            return;
        }

        setLoading(true);

        if (!ApiClient.USE_BACKEND) {
            // 界面阶段：不连后端，停顿一下直接当注册成功
            binding.getRoot().postDelayed(() -> {
                setLoading(false);
                toast("注册成功，请登录");
                Intent result = new Intent();
                result.putExtra(EXTRA_ACCOUNT, account);
                setResult(RESULT_OK, result);
                finish();
            }, 600);
            return;
        }

        ApiClient.register(account, password, new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject data) {
                setLoading(false);
                toast("注册成功，请登录");
                Intent result = new Intent();
                result.putExtra(EXTRA_ACCOUNT, account);
                setResult(RESULT_OK, result);
                finish();
            }

            @Override
            public void onFailure(String message) {
                setLoading(false);
                showError(binding.etAccount, binding.tvAccountError, message);
            }
        });
    }

    private void setLoading(boolean value) {
        loading = value;
        binding.btnRegister.setEnabled(!value);
        binding.btnRegister.setText(value ? R.string.register_submitting : R.string.register_submit);
    }

    private void showError(EditText field, TextView label, String message) {
        field.setBackgroundResource(R.drawable.bg_input_error);
        label.setText(message);
        label.setVisibility(View.VISIBLE);
    }

    private void clearErrorOnType(EditText field, TextView label) {
        field.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (label.getVisibility() == View.VISIBLE) {
                    label.setVisibility(View.GONE);
                    field.setBackgroundResource(R.drawable.bg_input);
                }
            }
        });
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
