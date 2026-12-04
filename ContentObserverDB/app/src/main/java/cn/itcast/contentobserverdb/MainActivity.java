package cn.itcast.contentobserverdb;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String TAG = "数据库应用";
    private ContentResolver resolver;
    private TextView tvRecordBadge;
    private TextView tvLastAction;
    private TextView tvEmptyState;
    private LinearLayout llDbRows;
    private int insertIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        View root = findViewById(R.id.root_scroll);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, insets.top, 0, insets.bottom);
            return windowInsets;
        });

        resolver = getContentResolver();
        tvRecordBadge = findViewById(R.id.tv_record_badge);
        tvLastAction = findViewById(R.id.tv_last_action);
        tvEmptyState = findViewById(R.id.tv_empty_state);
        llDbRows = findViewById(R.id.ll_db_rows);

        findViewById(R.id.btn_insert).setOnClickListener(this);
        findViewById(R.id.btn_update).setOnClickListener(this);
        findViewById(R.id.btn_delete).setOnClickListener(this);
        findViewById(R.id.btn_query).setOnClickListener(this);

        refreshPreview();
    }

    private void pulseCard(View v) {
        v.animate()
                .scaleX(0.95f)
                .scaleY(0.95f)
                .setDuration(75)
                .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(110).start())
                .start();
    }

    @Override
    public void onClick(View v) {
        pulseCard(v);
        int id = v.getId();
        if (id == R.id.btn_insert) {
            insertIndex++;
            ContentValues values = new ContentValues();
            values.put("name", "itcast_" + insertIndex);
            values.put("number", "1000" + insertIndex);
            Uri result = resolver.insert(PersonProvider.CONTENT_URI, values);
            if (result != null) {
                Toast.makeText(this, "添加成功", Toast.LENGTH_SHORT).show();
                tvLastAction.setText("✓ 已添加 1 行");
                tvLastAction.setTextColor(0xFF15803D);
                Log.i(TAG, "添加");
            }
            refreshPreview();
        } else if (id == R.id.btn_update) {
            ContentValues values = new ContentValues();
            values.put("name", "updated_itcast");
            values.put("number", "888888");
            int count = resolver.update(
                    PersonProvider.CONTENT_URI,
                    values,
                    "_id = (SELECT MAX(_id) FROM info)",
                    null
            );
            String msg = "成功更新了" + count + "行";
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            tvLastAction.setText("✎ " + msg);
            tvLastAction.setTextColor(0xFFB45309);
            Log.i(TAG, "更新");
            refreshPreview();
        } else if (id == R.id.btn_delete) {
            int count = resolver.delete(
                    PersonProvider.CONTENT_URI,
                    "_id = (SELECT MAX(_id) FROM info)",
                    null
            );
            String msg = "成功删除了" + count + "行";
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            tvLastAction.setText("✕ " + msg);
            tvLastAction.setTextColor(0xFFC81E1E);
            Log.i(TAG, "删除");
            refreshPreview();
        } else if (id == R.id.btn_query) {
            String snapshot = refreshPreview();
            Toast.makeText(this, snapshot, Toast.LENGTH_SHORT).show();
            tvLastAction.setText("⌕ 已查询刷新");
            tvLastAction.setTextColor(0xFF0369A1);
            Log.i(TAG, "查询 -> " + snapshot.replace("\n", "; "));
        }
    }

    private static class RowItem {
        final int id;
        final String name;
        final String number;

        RowItem(int id, String name, String number) {
            this.id = id;
            this.name = name;
            this.number = number;
        }
    }

    private String refreshPreview() {
        List<RowItem> rows = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        try (Cursor cursor = resolver.query(
                PersonProvider.CONTENT_URI,
                new String[]{"_id", "name", "number"},
                null,
                null,
                "_id DESC"
        )) {
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    int rowId = cursor.getInt(0);
                    String name = cursor.getString(1);
                    String number = cursor.getString(2);
                    rows.add(new RowItem(rowId, name, number));
                    sb.append("#").append(rowId).append(" ").append(name)
                            .append(" (").append(number).append(")\n");
                }
            }
        }

        tvRecordBadge.setText(rows.size() + " 条记录");
        llDbRows.removeAllViews();

        if (rows.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            return "数据库暂无数据";
        }

        tvEmptyState.setVisibility(View.GONE);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < rows.size(); i++) {
            RowItem item = rows.get(i);
            View rowView = inflater.inflate(R.layout.item_db_row, llDbRows, false);
            TextView tvId = rowView.findViewById(R.id.tv_row_id);
            TextView tvName = rowView.findViewById(R.id.tv_row_name);
            TextView tvNumber = rowView.findViewById(R.id.tv_row_number);
            TextView tvLatest = rowView.findViewById(R.id.tv_row_latest);

            tvId.setText("#" + item.id);
            tvName.setText(item.name);
            tvNumber.setText(item.number);

            if (i == 0) {
                rowView.setBackgroundResource(R.drawable.bg_db_row_latest);
                tvLatest.setVisibility(View.VISIBLE);
            }
            llDbRows.addView(rowView);
        }
        return sb.toString().trim();
    }
}
