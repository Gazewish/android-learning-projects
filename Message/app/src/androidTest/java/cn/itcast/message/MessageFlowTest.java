package cn.itcast.message;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Context;
import android.graphics.Bitmap;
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
import static org.junit.Assert.assertNotNull;

@RunWith(AndroidJUnit4.class)
public class MessageFlowTest {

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
    public void testMessageIntentRoundTripAndCancel() throws Exception {
        Instrumentation inst = InstrumentationRegistry.getInstrumentation();
        Instrumentation.ActivityMonitor writeMonitor =
                inst.addMonitor(WriteMessageActivity.class.getName(), null, false);

        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            // 1. 验证初始状态：“收到留言：你好”
            scenario.onActivity(activity -> {
                TextView tvTitle = activity.findViewById(R.id.tvTitle);
                TextView tvMessage = activity.findViewById(R.id.tvMessage);
                assertEquals("留言查看", tvTitle.getText().toString());
                assertEquals("收到留言：你好", tvMessage.getText().toString());
            });
            capture("msg_01_initial.png");

            // 2. 点击“去写留言”，跳转到 WriteMessageActivity
            scenario.onActivity(activity -> {
                Button btnGoWrite = activity.findViewById(R.id.btnGoWrite);
                btnGoWrite.performClick();
            });

            Activity writeActivity = inst.waitForMonitorWithTimeout(writeMonitor, 5000);
            assertNotNull("WriteMessageActivity should be launched via Intent", writeActivity);

            inst.runOnMainSync(() -> {
                TextView tvWriteTitle = writeActivity.findViewById(R.id.tvWriteTitle);
                TextView tvCurrentTip = writeActivity.findViewById(R.id.tvCurrentTip);
                assertEquals("写留言", tvWriteTitle.getText().toString());
                assertEquals("当前留言：你好", tvCurrentTip.getText().toString());
            });
            capture("msg_02_write_empty.png");

            // 3. 输入“天天向上”并截图
            inst.runOnMainSync(() -> {
                EditText etMessage = writeActivity.findViewById(R.id.etMessage);
                etMessage.setText("天天向上");
                etMessage.setSelection(etMessage.getText().length());
            });
            capture("msg_03_write_filled.png");

            // 4. 点击“发送留言”，通过 Intent 回传并更新 MainActivity
            inst.runOnMainSync(() -> {
                Button btnSend = writeActivity.findViewById(R.id.btnSend);
                btnSend.performClick();
            });
            inst.waitForIdleSync();
            Thread.sleep(600);

            scenario.onActivity(activity -> {
                TextView tvMessage = activity.findViewById(R.id.tvMessage);
                assertEquals("收到留言：天天向上", tvMessage.getText().toString());
            });
            capture("msg_04_updated.png");

            // 5. 验证“取消返回”不会覆盖原留言
            Instrumentation.ActivityMonitor cancelMonitor =
                    inst.addMonitor(WriteMessageActivity.class.getName(), null, false);
            scenario.onActivity(activity -> {
                Button btnGoWrite = activity.findViewById(R.id.btnGoWrite);
                btnGoWrite.performClick();
            });
            Activity writeActivity2 = inst.waitForMonitorWithTimeout(cancelMonitor, 5000);
            assertNotNull(writeActivity2);
            inst.runOnMainSync(() -> {
                TextView tvCurrentTip = writeActivity2.findViewById(R.id.tvCurrentTip);
                assertEquals("当前留言：天天向上", tvCurrentTip.getText().toString());
                EditText etMessage = writeActivity2.findViewById(R.id.etMessage);
                etMessage.setText("草稿不保存");
                Button btnCancel = writeActivity2.findViewById(R.id.btnCancel);
                btnCancel.performClick();
            });
            inst.waitForIdleSync();
            Thread.sleep(400);

            scenario.onActivity(activity -> {
                TextView tvMessage = activity.findViewById(R.id.tvMessage);
                assertEquals("收到留言：天天向上", tvMessage.getText().toString());
            });
        }
    }
}
