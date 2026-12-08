package cn.itcast.zodiacsign;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import static org.junit.Assert.assertEquals;

@RunWith(AndroidJUnit4.class)
public class ZodiacFlowTest {

    private void capture(String filename) throws Exception {
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        Thread.sleep(700);
        Bitmap bitmap = InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot();
        Context ctx = InstrumentationRegistry.getInstrumentation().getTargetContext();
        File outDir = ctx.getExternalFilesDir("screenshots");
        if (outDir != null && !outDir.exists()) {
            outDir.mkdirs();
        }
        File outFile = new File(outDir, filename);
        try (FileOutputStream fos = new FileOutputStream(outFile)) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testZodiacUiFlowAndCapture() throws Exception {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            // 1. 初始状态
            scenario.onActivity(activity -> {
                assertEquals(View.VISIBLE, activity.findViewById(R.id.layoutPlaceholder).getVisibility());
                assertEquals(View.GONE, activity.findViewById(R.id.layoutResultCard).getVisibility());
            });
            capture("zodiac_01_initial.png");

            // 2. 题目示例：1月12日 -> 摩羯座
            scenario.onActivity(activity -> {
                EditText etMonth = activity.findViewById(R.id.etMonth);
                EditText etDay = activity.findViewById(R.id.etDay);
                Button btnQuery = activity.findViewById(R.id.btnQuery);
                etMonth.setText("1");
                etDay.setText("12");
                btnQuery.performClick();
            });
            Thread.sleep(450);
            scenario.onActivity(activity -> {
                TextView tvResult = activity.findViewById(R.id.tvResult);
                assertEquals("你的星座是：摩羯座", tvResult.getText().toString());
                assertEquals(View.VISIBLE, activity.findViewById(R.id.layoutResultCard).getVisibility());
            });
            capture("zodiac_02_capricorn.png");

            // 3. 边界值测试：3月21日 -> 白羊座
            scenario.onActivity(activity -> {
                EditText etMonth = activity.findViewById(R.id.etMonth);
                EditText etDay = activity.findViewById(R.id.etDay);
                Button btnQuery = activity.findViewById(R.id.btnQuery);
                etMonth.setText("3");
                etDay.setText("21");
                btnQuery.performClick();
            });
            Thread.sleep(450);
            scenario.onActivity(activity -> {
                TextView tvResult = activity.findViewById(R.id.tvResult);
                assertEquals("你的星座是：白羊座", tvResult.getText().toString());
            });
            capture("zodiac_03_aries.png");

            // 4. 非法日期测试：2月30日
            scenario.onActivity(activity -> {
                EditText etMonth = activity.findViewById(R.id.etMonth);
                EditText etDay = activity.findViewById(R.id.etDay);
                Button btnQuery = activity.findViewById(R.id.btnQuery);
                etMonth.setText("2");
                etDay.setText("30");
                btnQuery.performClick();
            });
            Thread.sleep(300);
            scenario.onActivity(activity -> {
                TextView tvError = activity.findViewById(R.id.tvError);
                assertEquals("2月的日期范围应为 1-29", tvError.getText().toString());
                assertEquals(View.VISIBLE, activity.findViewById(R.id.layoutError).getVisibility());
            });
            capture("zodiac_04_invalid.png");
        }
    }
}
