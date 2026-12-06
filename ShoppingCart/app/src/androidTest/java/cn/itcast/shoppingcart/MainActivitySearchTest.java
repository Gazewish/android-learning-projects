package cn.itcast.shoppingcart;

import static org.junit.Assert.assertEquals;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class MainActivitySearchTest {

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void searchWithNoMatches_zerosTotalsAndShowsEmptyState() {
        activityRule.getScenario().onActivity(activity -> {
            EditText etSearch = activity.findViewById(R.id.et_search);
            etSearch.setText("不存在的测试商品XYZ");

            View emptyCard = activity.findViewById(R.id.card_empty_state);
            TextView tvHeroTotal = activity.findViewById(R.id.tv_hero_total);
            TextView tvBadgeCount = activity.findViewById(R.id.tv_badge_count);

            assertEquals(View.VISIBLE, emptyCard.getVisibility());
            assertEquals("¥ 0.00", tvHeroTotal.getText().toString());
            assertEquals("0 种 · 0 件", tvBadgeCount.getText().toString());
        });
    }
}
