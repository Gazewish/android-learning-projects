package com.example.register;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * 登录态与「记住我」的本地存储。
 * Token 存在 SharedPreferences，重启 App 后首页仍然能读到。
 */
final class Session {

    private static final String FILE = "session";
    private static final String KEY_ACCOUNT = "account";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_REMEMBERED = "remembered_account";

    private Session() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    static void save(Context context, String account, String token) {
        prefs(context).edit()
                .putString(KEY_ACCOUNT, account)
                .putString(KEY_TOKEN, token)
                .apply();
    }

    static String account(Context context) {
        return prefs(context).getString(KEY_ACCOUNT, "");
    }

    static String token(Context context) {
        return prefs(context).getString(KEY_TOKEN, "");
    }

    static void clear(Context context) {
        prefs(context).edit().remove(KEY_ACCOUNT).remove(KEY_TOKEN).apply();
    }

    static void setRemembered(Context context, String account) {
        prefs(context).edit().putString(KEY_REMEMBERED, account == null ? "" : account).apply();
    }

    static String remembered(Context context) {
        return prefs(context).getString(KEY_REMEMBERED, "");
    }
}
