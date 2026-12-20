package com.exam.waterpollution.data;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.exam.waterpollution.model.QuestionRecord;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 本地 SQLite 数据库：持久化保存每道客观题的作答状态、正误结果以及错题本记录。
 */
public class QuizDatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "water_pollution_quiz.db";
    private static final int DB_VERSION = 1;

    private static final String TABLE_PROGRESS = "question_progress";
    private static final String PREFS_NAME = "quiz_prefs";
    private static final String KEY_AUTO_REMOVE_WRONG = "auto_remove_wrong";

    private static QuizDatabaseHelper instance;
    private final SharedPreferences prefs;

    private QuizDatabaseHelper(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized QuizDatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new QuizDatabaseHelper(context);
        }
        return instance;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_PROGRESS + " ("
                + "uid TEXT PRIMARY KEY, "
                + "answered INTEGER NOT NULL DEFAULT 0, "
                + "is_correct INTEGER NOT NULL DEFAULT 0, "
                + "in_wrong_book INTEGER NOT NULL DEFAULT 0, "
                + "wrong_count INTEGER NOT NULL DEFAULT 0, "
                + "user_answer TEXT, "
                + "updated_at INTEGER NOT NULL DEFAULT 0"
                + ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PROGRESS);
        onCreate(db);
    }

    public QuestionRecord getRecord(String uid) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(
                TABLE_PROGRESS,
                null,
                "uid = ?",
                new String[]{uid},
                null,
                null,
                null)) {
            if (c.moveToFirst()) {
                return readRow(c);
            }
        }
        return new QuestionRecord(uid, false, false, false, 0, "", 0L);
    }

    public Map<String, QuestionRecord> getAllRecordsMap() {
        Map<String, QuestionRecord> map = new HashMap<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(TABLE_PROGRESS, null, null, null, null, null, null)) {
            while (c.moveToNext()) {
                QuestionRecord r = readRow(c);
                map.put(r.uid, r);
            }
        }
        return map;
    }

    /**
     * 记录用户答题结果：
     * - 答错时自动加入错题本并累加错误次数；
     * - 答对时若处于错题重练模式且开启“答对自动移出”，则移出错题本。
     */
    public void recordAttempt(String uid, boolean correct, String userAnswerSummary, boolean isWrongBookRetry) {
        QuestionRecord prev = getRecord(uid);
        long now = System.currentTimeMillis();

        int newWrongCount = correct ? prev.wrongCount : (prev.wrongCount + 1);
        boolean newInWrongBook;
        if (!correct) {
            newInWrongBook = true;
        } else if (isWrongBookRetry && isAutoRemoveWrongOnCorrect()) {
            newInWrongBook = false;
        } else {
            newInWrongBook = prev.inWrongBook;
        }

        ContentValues cv = new ContentValues();
        cv.put("uid", uid);
        cv.put("answered", 1);
        cv.put("is_correct", correct ? 1 : 0);
        cv.put("in_wrong_book", newInWrongBook ? 1 : 0);
        cv.put("wrong_count", newWrongCount);
        cv.put("user_answer", userAnswerSummary != null ? userAnswerSummary : "");
        cv.put("updated_at", now);

        getWritableDatabase().insertWithOnConflict(
                TABLE_PROGRESS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }

    /**
     * 填空题同义表述一键改判为答对并移出错题本。
     */
    public void overrideAsCorrect(String uid, String userAnswerSummary) {
        QuestionRecord prev = getRecord(uid);
        int fixedWrongCount = Math.max(0, prev.wrongCount - 1);
        ContentValues cv = new ContentValues();
        cv.put("uid", uid);
        cv.put("answered", 1);
        cv.put("is_correct", 1);
        cv.put("in_wrong_book", 0);
        cv.put("wrong_count", fixedWrongCount);
        cv.put("user_answer", userAnswerSummary != null ? userAnswerSummary : prev.userAnswer);
        cv.put("updated_at", System.currentTimeMillis());

        getWritableDatabase().insertWithOnConflict(
                TABLE_PROGRESS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }

    /**
     * 手动添加或移出错题本。
     */
    public void setInWrongBook(String uid, boolean inWrongBook) {
        QuestionRecord prev = getRecord(uid);
        ContentValues cv = new ContentValues();
        cv.put("uid", uid);
        cv.put("answered", prev.answered ? 1 : 0);
        cv.put("is_correct", prev.isCorrect ? 1 : 0);
        cv.put("in_wrong_book", inWrongBook ? 1 : 0);
        cv.put("wrong_count", inWrongBook && prev.wrongCount == 0 ? 1 : prev.wrongCount);
        cv.put("user_answer", prev.userAnswer);
        cv.put("updated_at", System.currentTimeMillis());

        getWritableDatabase().insertWithOnConflict(
                TABLE_PROGRESS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public List<String> getWrongBookUids() {
        List<String> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(
                TABLE_PROGRESS,
                new String[]{"uid"},
                "in_wrong_book = 1",
                null,
                null,
                null,
                "updated_at DESC")) {
            while (c.moveToNext()) {
                list.add(c.getString(0));
            }
        }
        return list;
    }

    public void clearAllWrongBook() {
        ContentValues cv = new ContentValues();
        cv.put("in_wrong_book", 0);
        getWritableDatabase().update(TABLE_PROGRESS, cv, "in_wrong_book = 1", null);
    }

    public void resetAllProgress() {
        getWritableDatabase().delete(TABLE_PROGRESS, null, null);
        prefs.edit().clear().apply();
    }

    public boolean isAutoRemoveWrongOnCorrect() {
        return prefs.getBoolean(KEY_AUTO_REMOVE_WRONG, true);
    }

    public void setAutoRemoveWrongOnCorrect(boolean autoRemove) {
        prefs.edit().putBoolean(KEY_AUTO_REMOVE_WRONG, autoRemove).apply();
    }

    public int getLastIndex(String quizKey) {
        return prefs.getInt("last_idx_" + quizKey, 0);
    }

    public void saveLastIndex(String quizKey, int index) {
        prefs.edit().putInt("last_idx_" + quizKey, index).apply();
    }

    private QuestionRecord readRow(Cursor c) {
        String uid = c.getString(c.getColumnIndexOrThrow("uid"));
        boolean answered = c.getInt(c.getColumnIndexOrThrow("answered")) == 1;
        boolean isCorrect = c.getInt(c.getColumnIndexOrThrow("is_correct")) == 1;
        boolean inWrong = c.getInt(c.getColumnIndexOrThrow("in_wrong_book")) == 1;
        int wrongCnt = c.getInt(c.getColumnIndexOrThrow("wrong_count"));
        String userAns = c.getString(c.getColumnIndexOrThrow("user_answer"));
        long updatedAt = c.getLong(c.getColumnIndexOrThrow("updated_at"));
        return new QuestionRecord(uid, answered, isCorrect, inWrong, wrongCnt, userAns, updatedAt);
    }
}
