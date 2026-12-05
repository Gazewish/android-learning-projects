package com.example.listview;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.ListView;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {
    ListView listView;
    List<Map<String,Object>> data = new ArrayList<>();
    ListAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        listView = findViewById(R.id.listView);

        addItem(android.R.drawable.ic_menu_add, "添加");
        addItem(android.R.drawable.ic_menu_delete, "删除");
        addItem(android.R.drawable.ic_menu_edit, "编辑");
        addItem(android.R.drawable.ic_menu_search, "搜索");
        addItem(android.R.drawable.ic_menu_info_details, "详情");
        addItem(android.R.drawable.ic_menu_share, "分享");

        adapter = new ListAdapter(this, data);
        listView.setAdapter(adapter);
    }

    void addItem(int iconRes, String name){
        Map<String,Object> map = new HashMap<>();
        map.put("icon",iconRes);
        map.put("name",name);
        data.add(map);
    }
}