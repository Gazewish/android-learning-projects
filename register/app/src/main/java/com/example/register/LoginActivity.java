package com.example.register;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.register.databinding.ActivityLoginBinding;

import org.json.JSONObject;

/**
 * 登录页。布局与配色照搬 uni-app 的 pages/login/login.vue：
 * 白纸背景、居中表单、44dp 输入框、靛蓝主按钮。
 */
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private boolean passwordVisible;
    private boolean remember;
    private boolean loading;
    private int method;

    private final ActivityResultLauncher<Intent> registerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String account = result.getData().getStringExtra(RegisterActivity.EXTRA_ACCOUNT);
                    if (account != null && !account.isEmpty()) {
                        binding.etAccount.setText(account);
                        binding.etAccount.setSelection(account.length());
                        binding.etPassword.requestFocus();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyInsets();

        String remembered = Session.remembered(this);
        if (!remembered.isEmpty()) {
            binding.etAccount.setText(remembered);
            binding.etAccount.setSelection(remembered.length());
            remember = true;
        }
        renderRemember();

        binding.btnTogglePassword.setOnClickListener(v -> togglePassword());
        binding.tabPhone.setOnClickListener(v -> selectMethod(0));
        binding.tabEmail.setOnClickListener(v -> selectMethod(1));
        binding.tabQq.setOnClickListener(v -> selectMethod(2));
        binding.rowRemember.setOnClickListener(v -> {
            remember = !remember;
            renderRemember();
        });
        binding.btnLogin.setOnClickListener(v -> submit());
        binding.tvGoRegister.setOnClickListener(v ->
                registerLauncher.launch(new Intent(this, RegisterActivity.class)));
        binding.tvForgot.setOnClickListener(v -> toast("找回密码：暂未接入"));

        clearErrorOnType(binding.etAccount, binding.tvAccountError);
        clearErrorOnType(binding.etPassword, binding.tvPasswordError);

        View.OnFocusChangeListener typingListener =
                (v, hasFocus) -> binding.characters.setTyping(hasFocus);
        binding.etAccount.setOnFocusChangeListener(typingListener);
        binding.etPassword.setOnFocusChangeListener(typingListener);

        binding.etPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                binding.characters.setPasswordState(s.length(), passwordVisible);
                binding.characters.clearError();
            }
        });
        binding.etAccount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                binding.characters.clearError();
            }
        });
    }

    /** 顶部舞台要顶到状态栏下面，所以下边距给根布局、上边距给舞台 */
    private void applyInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = windowInsets.getInsets(WindowInsetsCompat.Type.ime());
            view.setPadding(0, 0, 0, Math.max(bars.bottom, ime.bottom));
            binding.topBand.setPadding(0, bars.top, 0, 0);
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(binding.getRoot());
    }

    /** 切换登录方式：只改输入区的标签、提示和键盘类型 */
    private void selectMethod(int index) {
        method = index;
        TextView[] tabs = {binding.tvTabPhone, binding.tvTabEmail, binding.tvTabQq};
        View[] indicators = {binding.indPhone, binding.indEmail, binding.indQq};
        for (int i = 0; i < tabs.length; i++) {
            boolean active = i == index;
            tabs[i].setTextColor(ContextCompat.getColor(this,
                    active ? R.color.brand : R.color.ink_2));
            tabs[i].setTypeface(Typeface.DEFAULT, active ? Typeface.BOLD : Typeface.NORMAL);
            indicators[i].setVisibility(active ? View.VISIBLE : View.INVISIBLE);
        }

        int labelRes;
        int hintRes;
        int inputType;
        if (index == 0) {
            labelRes = R.string.account_label_phone;
            hintRes = R.string.account_hint_phone;
            inputType = InputType.TYPE_CLASS_PHONE;
        } else if (index == 1) {
            labelRes = R.string.account_label_email;
            hintRes = R.string.account_hint_email;
            inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS;
        } else {
            labelRes = R.string.account_label_qq;
            hintRes = R.string.account_hint_qq;
            inputType = InputType.TYPE_CLASS_NUMBER;
        }
        binding.tvAccountLabel.setText(labelRes);
        binding.etAccount.setHint(hintRes);
        binding.etAccount.setInputType(inputType);
        if (binding.etAccount.getText().length() > 0) {
            binding.etAccount.setText("");
        }
        binding.tvAccountError.setVisibility(View.GONE);
        binding.etAccount.setBackgroundResource(R.drawable.bg_input);
    }

    private void renderRemember() {
        binding.ivRememberTick.setVisibility(remember ? View.VISIBLE : View.GONE);
        binding.rowRemember.getChildAt(0).setBackgroundResource(
                remember ? R.drawable.bg_checkbox_on : R.drawable.bg_checkbox_off);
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
        binding.characters.setPasswordState(
                binding.etPassword.getText().length(), passwordVisible);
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
        }
        if (password.length() < 6) {
            showError(binding.etPassword, binding.tvPasswordError, getString(R.string.error_password_short));
            valid = false;
        }
        if (!valid) {
            return;
        }

        setLoading(true);

        if (!ApiClient.USE_BACKEND) {
            // 界面阶段：不连后端。账号随便填，密码用 twxtwx 判定成功，
            // 其它密码走「账号或密码错误」，好让哭脸动画有地方触发。
            binding.getRoot().postDelayed(() -> {
                setLoading(false);
                if ("twxtwx".equals(password)) {
                    String name = account.isEmpty() ? "demo" : account;
                    Session.save(LoginActivity.this, name, "local-token");
                    Session.setRemembered(LoginActivity.this, remember ? name : "");
                    startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                    finish();
                } else {
                    binding.characters.playError();
                    showError(binding.etPassword, binding.tvPasswordError, "账号或密码错误（演示密码 twxtwx）");
                }
            }, 600);
            return;
        }

        ApiClient.login(account, password, remember, new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject data) {
                setLoading(false);
                String token = data.optString("accessToken", "");
                String name = data.optString("account", account);
                Session.save(LoginActivity.this, name, token);
                Session.setRemembered(LoginActivity.this, remember ? name : "");
                startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                finish();
            }

            @Override
            public void onFailure(String message) {
                setLoading(false);
                binding.characters.playError();
                showError(binding.etPassword, binding.tvPasswordError, message);
            }
        });
    }

    private void setLoading(boolean value) {
        loading = value;
        binding.btnLogin.setEnabled(!value);
        binding.btnLogin.setText(value ? R.string.login_submitting : R.string.login_submit);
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
