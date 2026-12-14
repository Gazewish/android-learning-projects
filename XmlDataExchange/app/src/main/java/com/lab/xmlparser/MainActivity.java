package com.lab.xmlparser;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 实验三（Test6）：使用 XmlPullParser 解析与 XmlSerializer 序列化 XML 数据
 */
public class MainActivity extends AppCompatActivity {

    private ListView lvXmlUsers;
    private ScrollView svXmlRaw;
    private TextView tvXmlRaw;
    private TextView tvXmlMeta;
    private TextView tvXmlCount;
    private TextView btnParsePull;
    private TextView btnViewXml;
    private TextView btnSerializeXml;
    private List<UserXmlHelper.UserItem> parsedUsers = new ArrayList<>();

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

        lvXmlUsers = findViewById(R.id.lvXmlUsers);
        svXmlRaw = findViewById(R.id.svXmlRaw);
        tvXmlRaw = findViewById(R.id.tvXmlRaw);
        tvXmlMeta = findViewById(R.id.tvXmlMeta);
        tvXmlCount = findViewById(R.id.tvXmlCount);

        btnParsePull = findViewById(R.id.btnParsePull);
        btnViewXml = findViewById(R.id.btnViewXml);
        btnSerializeXml = findViewById(R.id.btnSerializeXml);

        btnParsePull.setOnClickListener(v -> showParsedList(true));
        btnViewXml.setOnClickListener(v -> showRawAssetsXml());
        btnSerializeXml.setOnClickListener(v -> serializeAndExportXml());

        showParsedList(false);
    }

    private void setActiveTab(TextView active) {
        for (TextView tab : new TextView[]{btnParsePull, btnViewXml, btnSerializeXml}) {
            boolean isOn = (tab == active);
            tab.setBackgroundResource(isOn ? R.drawable.bg_tab_active : R.drawable.bg_tab_idle);
            tab.setTextColor(isOn ? Color.WHITE : Color.parseColor("#CBD5E1"));
        }
    }

    private void showParsedList(boolean showToast) {
        try (InputStream is = getAssets().open("users.xml")) {
            parsedUsers = UserXmlHelper.parseUsers(is);
            lvXmlUsers.setAdapter(new UserXmlAdapter(parsedUsers));
            lvXmlUsers.setVisibility(View.VISIBLE);
            svXmlRaw.setVisibility(View.GONE);
            tvXmlMeta.setText("数据源：assets/users.xml");
            tvXmlCount.setText("已解析 " + parsedUsers.size() + " 条记录");
            setActiveTab(btnParsePull);
            if (showToast) {
                Toast.makeText(this, "XmlPullParser 解析成功，共 " + parsedUsers.size() + " 条用户", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "XML 解析失败：" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void showRawAssetsXml() {
        try (InputStream is = getAssets().open("users.xml");
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder("【assets/users.xml 原始 XML 文档】\n\n");
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            tvXmlRaw.setText(sb.toString());
            lvXmlUsers.setVisibility(View.GONE);
            svXmlRaw.setVisibility(View.VISIBLE);
            tvXmlMeta.setText("源码视图：assets/users.xml");
            setActiveTab(btnViewXml);
        } catch (Exception e) {
            Toast.makeText(this, "读取 XML 原文失败：" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void serializeAndExportXml() {
        try {
            String xmlContent = UserXmlHelper.serializeUsers(parsedUsers);
            try (FileOutputStream fos = openFileOutput("exported_users.xml", MODE_PRIVATE)) {
                fos.write(xmlContent.getBytes(StandardCharsets.UTF_8));
            }
            String path = getFilesDir().getAbsolutePath() + "/exported_users.xml";
            tvXmlRaw.setText("【XmlSerializer 反向序列化成功】\n输出路径：" + path + "\n\n" + xmlContent);
            lvXmlUsers.setVisibility(View.GONE);
            svXmlRaw.setVisibility(View.VISIBLE);
            tvXmlMeta.setText("已导出：files/exported_users.xml");
            setActiveTab(btnSerializeXml);
            Toast.makeText(this, "已序列化写入 exported_users.xml", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "XML 序列化失败：" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private class UserXmlAdapter extends BaseAdapter {
        private final List<UserXmlHelper.UserItem> items;

        UserXmlAdapter(List<UserXmlHelper.UserItem> items) {
            this.items = items;
        }

        @Override
        public int getCount() {
            return items.size();
        }

        @Override
        public Object getItem(int position) {
            return items.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(MainActivity.this)
                        .inflate(R.layout.item_xml_row, parent, false);
            }
            UserXmlHelper.UserItem item = items.get(position);
            TextView tvBadge = convertView.findViewById(R.id.tvXmlBadge);
            TextView tvRow = convertView.findViewById(R.id.tvXmlRow);
            TextView tvSub = convertView.findViewById(R.id.tvXmlSub);

            tvBadge.setText("#" + item.id);
            tvRow.setText(item.toDisplayLine());
            tvSub.setText("<user id=\"" + item.id + "\"> · XmlPullParser 节点解析成功");
            return convertView;
        }
    }
}
