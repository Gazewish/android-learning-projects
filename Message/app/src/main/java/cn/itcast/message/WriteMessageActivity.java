package cn.itcast.message;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class WriteMessageActivity extends AppCompatActivity {

    public static final String EXTRA_NEW_MESSAGE = "extra_new_message";
    private static final int MAX_LEN = 200;

    private EditText etMessage;
    private TextView tvCharCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_write_message);

        ImageButton btnBackTop = findViewById(R.id.btnBackTop);
        TextView tvCurrentTip = findViewById(R.id.tvCurrentTip);
        tvCharCount = findViewById(R.id.tvCharCount);
        etMessage = findViewById(R.id.etMessage);
        Button btnSend = findViewById(R.id.btnSend);
        Button btnCancel = findViewById(R.id.btnCancel);

        String currentMessage = getIntent().getStringExtra(MainActivity.EXTRA_CURRENT_MESSAGE);
        if (!TextUtils.isEmpty(currentMessage)) {
            tvCurrentTip.setText(getString(R.string.current_message_tip_format, currentMessage));
        }

        etMessage.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int len = s != null ? s.length() : 0;
                tvCharCount.setText(len + " / " + MAX_LEN);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        bindPhraseChip(R.id.chipPhrase1);
        bindPhraseChip(R.id.chipPhrase2);
        bindPhraseChip(R.id.chipPhrase3);

        btnSend.setOnClickListener(v -> {
            String message = etMessage.getText().toString().trim();
            if (TextUtils.isEmpty(message)) {
                Toast.makeText(this, R.string.err_empty_message, Toast.LENGTH_SHORT).show();
                return;
            }
            Intent resultIntent = new Intent();
            resultIntent.putExtra(EXTRA_NEW_MESSAGE, message);
            setResult(RESULT_OK, resultIntent);
            finish();
        });

        btnCancel.setOnClickListener(v -> cancelAndFinish());
        btnBackTop.setOnClickListener(v -> cancelAndFinish());
    }

    private void bindPhraseChip(int viewId) {
        TextView chip = findViewById(viewId);
        chip.setOnClickListener(v -> {
            String text = chip.getText().toString();
            etMessage.setText(text);
            etMessage.setSelection(text.length());
        });
    }

    private void cancelAndFinish() {
        setResult(RESULT_CANCELED);
        finish();
    }
}
