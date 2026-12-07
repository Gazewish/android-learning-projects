package cn.itcast.modularcontacts;

import static org.junit.Assert.assertEquals;

import android.view.View;
import android.widget.EditText;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class MainActivityLookupUiTest {

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void emptyIdLookup_showsInlineErrorOnInputField() {
        activityRule.getScenario().onActivity(activity -> {
            EditText etLookupId = activity.findViewById(R.id.et_lookup_id);
            etLookupId.setText("");
            View btnQuery = activity.findViewById(R.id.btn_query_by_id);
            btnQuery.performClick();

            assertEquals("请输入要查询的联系人 ID", etLookupId.getError());
        });
    }
}
