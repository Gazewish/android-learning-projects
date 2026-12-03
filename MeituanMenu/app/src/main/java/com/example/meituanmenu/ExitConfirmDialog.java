package com.example.meituanmenu;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;

import com.example.meituanmenu.databinding.DialogExitConfirmBinding;

/**
 * 程序 1：自定义退出确认对话框
 * <p>
 * 继承 android.app.Dialog，加载自定义圆角布局 dialog_exit_confirm.xml，
 * 显示自定义插画头图、标题、提示内容以及“再逛逛（取消）”和“确定退出（确定）”按钮。
 * 当用户在主界面点击返回键时弹出，用于提示用户是否退出应用程序。
 */
public class ExitConfirmDialog extends Dialog {

    private final String title;
    private final String message;
    private final Runnable onConfirm;
    private final Runnable onCancel;

    public ExitConfirmDialog(@NonNull Context context,
                             String title,
                             String message,
                             Runnable onConfirm,
                             Runnable onCancel) {
        super(context, R.style.Theme_MeituanMenu_ConfirmDialog);
        this.title = title;
        this.message = message;
        this.onConfirm = onConfirm;
        this.onCancel = onCancel;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DialogExitConfirmBinding binding = DialogExitConfirmBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setCancelable(true);
        setCanceledOnTouchOutside(true);

        binding.tvDialogTitle.setText(title);
        binding.tvDialogMessage.setText(message);

        binding.btnDialogCancel.setOnClickListener(v -> {
            dismiss();
            if (onCancel != null) {
                onCancel.run();
            }
        });

        binding.btnDialogConfirm.setOnClickListener(v -> {
            dismiss();
            if (onConfirm != null) {
                onConfirm.run();
            }
        });

        Window window = getWindow();
        if (window != null) {
            float density = getContext().getResources().getDisplayMetrics().density;
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.gravity = Gravity.CENTER;
            lp.width = (int) (316 * density + 0.5f);
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            window.setAttributes(lp);
        }
    }
}
