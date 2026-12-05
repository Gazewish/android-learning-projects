package com.example.register;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.register.databinding.ActivityHomeBinding;

/**
 * 登录后的占位首页：显示当前账号，并提供退出登录。
 * 真正的刷题页面后续再往这里接。
 */
public class HomeActivity extends AppCompatActivity {

    private ActivityHomeBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Ui.applyInsets(binding.root);

        String account = Session.account(this);
        binding.tvAccount.setText(account.isEmpty() ? "未登录" : account);

        binding.btnLogout.setOnClickListener(v -> {
            Session.clear(this);
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
