package cn.itcast.modularcontacts.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import cn.itcast.modularcontacts.data.ContactsContractSchema.Contacts;
import cn.itcast.modularcontacts.data.ContactsContractSchema.Notes;
import cn.itcast.modularcontacts.data.ContactsContractSchema.Phones;

/**
 * Modular 3-table SQLite database helper storing contacts, phones, and notes linked by contact_id.
 */
public class ContactsDbHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "modular_contacts.db";
    public static final int DB_VERSION = 1;

    public ContactsDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + Contacts.TABLE + " ("
                + Contacts.COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + Contacts.COL_NAME + " TEXT NOT NULL, "
                + Contacts.COL_DEPARTMENT + " TEXT NOT NULL DEFAULT '默认分组'"
                + ")");

        db.execSQL("CREATE TABLE " + Phones.TABLE + " ("
                + Phones.COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + Phones.COL_CONTACT_ID + " INTEGER NOT NULL, "
                + Phones.COL_PHONE_TYPE + " TEXT NOT NULL DEFAULT '手机', "
                + Phones.COL_PHONE_NUMBER + " TEXT NOT NULL, "
                + "FOREIGN KEY(" + Phones.COL_CONTACT_ID + ") REFERENCES "
                + Contacts.TABLE + "(" + Contacts.COL_ID + ") ON DELETE CASCADE"
                + ")");

        db.execSQL("CREATE TABLE " + Notes.TABLE + " ("
                + Notes.COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + Notes.COL_CONTACT_ID + " INTEGER NOT NULL, "
                + Notes.COL_EMAIL + " TEXT, "
                + Notes.COL_REMARK + " TEXT, "
                + "FOREIGN KEY(" + Notes.COL_CONTACT_ID + ") REFERENCES "
                + Contacts.TABLE + "(" + Contacts.COL_ID + ") ON DELETE CASCADE"
                + ")");

        seedSampleContacts(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + Notes.TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + Phones.TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + Contacts.TABLE);
        onCreate(db);
    }

    public static void seedSampleContacts(SQLiteDatabase db) {
        db.beginTransaction();
        try {
            long id1 = insertContact(db, "DemoUser", "CS24-Demo");
            insertPhone(db, id1, "手机", "138-0000-0001");
            insertPhone(db, id1, "校园短号", "660001");
            insertNote(db, id1, "demo@example.edu", "学号 [REDACTED_ID] · 实验组长");

            long id2 = insertContact(db, "林知夏", "移动开发项目组");
            insertPhone(db, id2, "手机", "139-1420-8835");
            insertPhone(db, id2, "工作", "025-8431-2099");
            insertNote(db, id2, "linzx@mobilelab.cn", "负责 UI 设计与原型走查");

            long id3 = insertContact(db, "陈思远", "CS24-Demo");
            insertPhone(db, id3, "手机", "152-9551-3042");
            insertNote(db, id3, "chensy@cs2403.edu.cn", "负责 SQLite 数据库脚本测试");

            long id4 = insertContact(db, "苏晚晴", "教研室导师");
            insertPhone(db, id4, "办公", "025-8431-7710");
            insertPhone(db, id4, "手机", "189-5166-4129");
            insertNote(db, id4, "suwq@njit.edu.cn", "《移动应用程序开发》指导教师");

            long id5 = insertContact(db, "周子墨", "后端接口协作");
            insertPhone(db, id5, "手机", "177-6802-9914");
            insertNote(db, id5, "zhouzm@api-team.cn", "Tomcat 联调与接口测试");

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private static long insertContact(SQLiteDatabase db, String name, String dept) {
        ContentValues cv = new ContentValues();
        cv.put(Contacts.COL_NAME, name);
        cv.put(Contacts.COL_DEPARTMENT, dept);
        return db.insert(Contacts.TABLE, null, cv);
    }

    private static void insertPhone(SQLiteDatabase db, long contactId, String type, String number) {
        ContentValues cv = new ContentValues();
        cv.put(Phones.COL_CONTACT_ID, contactId);
        cv.put(Phones.COL_PHONE_TYPE, type);
        cv.put(Phones.COL_PHONE_NUMBER, number);
        db.insert(Phones.TABLE, null, cv);
    }

    private static void insertNote(SQLiteDatabase db, long contactId, String email, String remark) {
        ContentValues cv = new ContentValues();
        cv.put(Notes.COL_CONTACT_ID, contactId);
        cv.put(Notes.COL_EMAIL, email);
        cv.put(Notes.COL_REMARK, remark);
        db.insert(Notes.TABLE, null, cv);
    }
}
