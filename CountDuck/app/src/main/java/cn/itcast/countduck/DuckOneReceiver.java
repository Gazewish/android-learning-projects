package cn.itcast.countduck;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

public class DuckOneReceiver extends BroadcastReceiver {

    public static final String TAG = "数鸭子";
    public static final String KEY_COUNT = "duck_count";

    private final OnDuckCountListener listener;

    public DuckOneReceiver(OnDuckCountListener listener) {
        this.listener = listener;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        Bundle extras = getResultExtras(true);
        int count = extras.getInt(KEY_COUNT, 0) + 1;
        extras.putInt(KEY_COUNT, count);
        setResultExtras(extras);

        Log.i(TAG, "监听器1号收到广播，报数：" + count);
        if (listener != null) {
            listener.onDuckCounted(1, count);
        }
    }
}
