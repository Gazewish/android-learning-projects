package cn.itcast.message;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_CURRENT_MESSAGE = "extra_current_message";
    private static final String STATE_MESSAGE = "state_message";
    private static final String STATE_SYNCED = "state_synced";

    private View cardMessage;
    private TextView tvMessage;
    private TextView tvSyncStatus;
    private TextView tvSourceTag;
    private TextView tvMsgMeta;

    private String currentMessage;
    private boolean hasReturnedMessage;

    private final ActivityResultLauncher<Intent> writeMessageLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            String newMessage = result.getData()
                                    .getStringExtra(WriteMessageActivity.EXTRA_NEW_MESSAGE);
                            if (!TextUtils.isEmpty(newMessage)) {
                                currentMessage = newMessage;
                                hasReturnedMessage = true;
                                renderMessage(true);
                            }
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        cardMessage = findViewById(R.id.cardMessage);
        tvMessage = findViewById(R.id.tvMessage);
        tvSyncStatus = findViewById(R.id.tvSyncStatus);
        tvSourceTag = findViewById(R.id.tvSourceTag);
        tvMsgMeta = findViewById(R.id.tvMsgMeta);
        Button btnGoWrite = findViewById(R.id.btnGoWrite);

        if (savedInstanceState != null) {
            currentMessage = savedInstanceState.getString(STATE_MESSAGE, getString(R.string.default_message));
            hasReturnedMessage = savedInstanceState.getBoolean(STATE_SYNCED, false);
        } else {
            currentMessage = getString(R.string.default_message);
            hasReturnedMessage = false;
        }
        renderMessage(false);

        btnGoWrite.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, WriteMessageActivity.class);
            intent.putExtra(EXTRA_CURRENT_MESSAGE, currentMessage);
            writeMessageLauncher.launch(intent);
        });
    }

    private void renderMessage(boolean animate) {
        tvMessage.setText(getString(R.string.message_received_format, currentMessage));
        int len = currentMessage != null ? currentMessage.length() : 0;
        if (hasReturnedMessage) {
            tvSyncStatus.setText(R.string.status_synced);
            tvSourceTag.setText(R.string.source_returned);
            tvMsgMeta.setText(getString(R.string.meta_returned_format, len));
        } else {
            tvSyncStatus.setText(R.string.status_initial);
            tvSourceTag.setText(R.string.source_initial);
            tvMsgMeta.setText(getString(R.string.meta_initial_format, len));
        }

        if (animate && cardMessage != null) {
            cardMessage.setScaleX(0.97f);
            cardMessage.setScaleY(0.97f);
            cardMessage.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(220)
                    .start();
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_MESSAGE, currentMessage);
        outState.putBoolean(STATE_SYNCED, hasReturnedMessage);
    }
}
