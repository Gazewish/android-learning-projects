package com.lab.sqliteuser;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite 数据库管理助手，封装 user_manage.db 的建表与增删改查操作
 */
public class UserDbHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "user_manage.db";
    public static final int DB_VERSION = 1;
    public static final String TABLE_USERS = "users";
    public static final String COL_ID = "_id";
    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD = "YOUR_SECRET_HERE";

    public static class UserRecord {
        public final int id;
        public final String username;
        public final String password;

        public UserRecord(int id, String username, String password) {
            this.id = id;
            this.username = username;
            this.password = YOUR_SECRET_HERE;
        }

        public String toDisplayString() {
            return "ID:" + id + " 用户名:" + username + " 密码:" + password;
        }
    }

    public UserDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createSql = "CREATE TABLE " + TABLE_USERS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USERNAME + " TEXT NOT NULL UNIQUE, "
                + COL_PASSWORD + " TEXT NOT NULL)";
        db.execSQL(createSql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    public long insertUser(String username, String password) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username);
        values.put(COL_PASSWORD, password);
        return db.insert(TABLE_USERS, null, values);
    }

    public int deleteUserByUsername(String username) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_USERS, COL_USERNAME + "=?", new String[]{username});
    }

    public int updatePasswordByUsername(String username, String newPassword) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PASSWORD, newPassword);
        return db.update(TABLE_USERS, values, COL_USERNAME + "=?", new String[]{username});
    }

    public List<UserRecord> queryUsers(String usernameFilter) {
        List<UserRecord> result = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor;
        if (usernameFilter == null || usernameFilter.trim().isEmpty()) {
            cursor = db.query(TABLE_USERS, null, null, null, null, null, COL_ID + " ASC");
        } else {
            cursor = db.query(
                    TABLE_USERS,
                    null,
                    COL_USERNAME + " LIKE ?",
                    new String[]{"%" + usernameFilter.trim() + "%"},
                    null,
                    null,
                    COL_ID + " ASC"
            );
        }
        try {
            int idxId = cursor.getColumnIndexOrThrow(COL_ID);
            int idxName = cursor.getColumnIndexOrThrow(COL_USERNAME);
            int idxPwd = cursor.getColumnIndexOrThrow(COL_PASSWORD);
            while (cursor.moveToNext()) {
                result.add(new UserRecord(
                        cursor.getInt(idxId),
                        cursor.getString(idxName),
                        cursor.getString(idxPwd)
                ));
            }
        } finally {
            cursor.close();
        }
        return result;
    }
}
