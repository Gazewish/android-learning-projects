package cn.itcast.countduck;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

public class DuckThreeReceiver extends BroadcastReceiver {

    private final OnDuckCountListener listener;

    public DuckThreeReceiver(OnDuckCountListener listener) {
        this.listener = listener;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        Bundle extras = getResultExtras(true);
        int count = extras.getInt(DuckOneReceiver.KEY_COUNT, 0) + 1;
        extras.putInt(DuckOneReceiver.KEY_COUNT, count);
        setResultExtras(extras);

        Log.i(DuckOneReceiver.TAG, "监听器3号收到广播，报数：" + count);
        if (listener != null) {
            listener.onDuckCounted(3, count);
        }
    }
}
