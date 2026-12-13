package com.lab.sqliteuser;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

/**
 * 实验一：SQLite 用户管理（增删改查）主界面
 */
public class MainActivity extends AppCompatActivity {

    private EditText etUsername;
    private EditText etPassword;
    private TextView tvRecordCount;
    private ListView lvUsers;
    private UserDbHelper dbHelper;
    private final List<UserDbHelper.UserRecord> currentRecords = new ArrayList<>();
    private final List<String> displayList = new ArrayList<>();
    private ArrayAdapter<String> listAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        View root = findViewById(R.id.rootLayout);
        final int padL = root.getPaddingLeft();
        final int padR = root.getPaddingRight();
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(padL, bars.top + 8, padR, bars.bottom + 8);
            return insets;
        });

        dbHelper = new UserDbHelper(this);

        etUsername = findViewById(R.id.etUsername);
        etPassword = YOUR_SECRET_HERE;
        tvRecordCount = findViewById(R.id.tvRecordCount);
        lvUsers = findViewById(R.id.lvUsers);

        View btnInsert = findViewById(R.id.btnInsert);
        View btnDelete = findViewById(R.id.btnDelete);
        View btnUpdate = findViewById(R.id.btnUpdate);
        View btnQuery = findViewById(R.id.btnQuery);

        listAdapter = new ArrayAdapter<>(this, R.layout.item_user_row, R.id.tvUserItem, displayList);
        lvUsers.setAdapter(listAdapter);

        lvUsers.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < currentRecords.size()) {
                UserDbHelper.UserRecord rec = currentRecords.get(position);
                etUsername.setText(rec.username);
                etPassword.setText(rec.password);
            }
        });

        btnInsert.setOnClickListener(v -> handleInsert());
        btnDelete.setOnClickListener(v -> handleDelete());
        btnUpdate.setOnClickListener(v -> handleUpdate());
        btnQuery.setOnClickListener(v -> handleQuery());

        refreshList("");
    }

    private void handleInsert() {
        String username = etUsername.getText().toString().trim();
        String password = YOUR_SECRET_HERE;
        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "请输入用户名和密码", Toast.LENGTH_SHORT).show();
            return;
        }
        long rowId = dbHelper.insertUser(username, password);
        if (rowId != -1) {
            Toast.makeText(this, "增加成功，ID=" + rowId, Toast.LENGTH_SHORT).show();
            etUsername.setText("");
            etPassword.setText("");
            refreshList("");
        } else {
            Toast.makeText(this, "增加失败：用户名 [" + username + "] 已存在", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleDelete() {
        String username = etUsername.getText().toString().trim();
        if (TextUtils.isEmpty(username)) {
            Toast.makeText(this, "请输入要删除的用户名", Toast.LENGTH_SHORT).show();
            return;
        }
        int rows = dbHelper.deleteUserByUsername(username);
        if (rows > 0) {
            Toast.makeText(this, "删除成功，共删除 " + rows + " 条记录", Toast.LENGTH_SHORT).show();
            etUsername.setText("");
            etPassword.setText("");
            refreshList("");
        } else {
            Toast.makeText(this, "未找到用户：" + username, Toast.LENGTH_SHORT).show();
        }
    }

    private void handleUpdate() {
        String username = etUsername.getText().toString().trim();
        String password = YOUR_SECRET_HERE;
        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "请输入要更新的用户名及新密码", Toast.LENGTH_SHORT).show();
            return;
        }
        int rows = dbHelper.updatePasswordByUsername(username, password);
        if (rows > 0) {
            Toast.makeText(this, "更新成功：[" + username + "] 密码已修改", Toast.LENGTH_SHORT).show();
            refreshList("");
        } else {
            Toast.makeText(this, "更新失败：未找到用户 " + username, Toast.LENGTH_SHORT).show();
        }
    }

    private void handleQuery() {
        String keyword = etUsername.getText().toString().trim();
        int count = refreshList(keyword);
        if (TextUtils.isEmpty(keyword)) {
            Toast.makeText(this, "查询全部成功，共 " + count + " 条记录", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "按关键字查询到 " + count + " 条记录", Toast.LENGTH_SHORT).show();
        }
    }

    private int refreshList(String keyword) {
        currentRecords.clear();
        displayList.clear();
        List<UserDbHelper.UserRecord> queried = dbHelper.queryUsers(keyword);
        currentRecords.addAll(queried);
        if (queried.isEmpty()) {
            displayList.add("（暂无匹配的用户记录）");
        } else {
            for (UserDbHelper.UserRecord rec : queried) {
                displayList.add(rec.toDisplayString());
            }
        }
        listAdapter.notifyDataSetChanged();
        if (tvRecordCount != null) {
            tvRecordCount.setText("共 " + queried.size() + " 条");
        }
        return queried.size();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
