package com.exam.waterpollution.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.exam.waterpollution.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private TextView tvToolbarTitle;
    private String pendingSubjectiveCategory = "short";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        View topBar = findViewById(R.id.layout_top_bar);
        final int baseTopPad = topBar.getPaddingTop();
        final int baseBottomPad = topBar.getPaddingBottom();
        final int baseStartPad = topBar.getPaddingStart();
        final int baseEndPad = topBar.getPaddingEnd();
        ViewCompat.setOnApplyWindowInsetsListener(topBar, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPaddingRelative(baseStartPad, baseTopPad + bars.top, baseEndPad, baseBottomPad);
            return windowInsets;
        });

        tvToolbarTitle = findViewById(R.id.tv_toolbar_title);
        bottomNav = findViewById(R.id.bottom_nav);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_practice) {
                tvToolbarTitle.setText("《水污染控制工程》期末题库");
                switchFragment(new PracticeHomeFragment());
                return true;
            } else if (id == R.id.nav_wrong) {
                tvToolbarTitle.setText("我的错题本");
                switchFragment(new WrongBookFragment());
                return true;
            } else if (id == R.id.nav_subjective) {
                tvToolbarTitle.setText("主观题解析专区（简答·计算·名词）");
                switchFragment(SubjectiveFragment.newInstance(pendingSubjectiveCategory));
                return true;
            } else if (id == R.id.nav_stats) {
                tvToolbarTitle.setText("复习进度与必考公式");
                switchFragment(new StatsFragment());
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_practice);
        }
    }

    private void switchFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    public void openSubjectiveCategory(String category) {
        this.pendingSubjectiveCategory = category;
        bottomNav.setSelectedItemId(R.id.nav_subjective);
    }

    public void openWrongBookTab() {
        bottomNav.setSelectedItemId(R.id.nav_wrong);
    }
}
