package cn.itcast.modularcontacts.provider;

import android.content.ContentProvider;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import cn.itcast.modularcontacts.data.ContactsContractSchema;
import cn.itcast.modularcontacts.data.ContactsContractSchema.Contacts;
import cn.itcast.modularcontacts.data.ContactsContractSchema.Notes;
import cn.itcast.modularcontacts.data.ContactsContractSchema.Phones;
import cn.itcast.modularcontacts.data.ContactsContractSchema.SummaryColumns;
import cn.itcast.modularcontacts.data.ContactsDbHelper;

/**
 * Custom ContentProvider routing modular contact tables and ID-joined summary URIs.
 */
public class ModularContactProvider extends ContentProvider {

    private static final int CODE_CONTACTS = 1;
    private static final int CODE_PHONES = 2;
    private static final int CODE_NOTES = 3;
    private static final int CODE_CONTACT_SUMMARY = 4;
    private static final int CODE_CONTACT_SUMMARY_ID = 5;

    private static final UriMatcher URI_MATCHER = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        URI_MATCHER.addURI(ContactsContractSchema.AUTHORITY, ContactsContractSchema.PATH_CONTACTS, CODE_CONTACTS);
        URI_MATCHER.addURI(ContactsContractSchema.AUTHORITY, ContactsContractSchema.PATH_PHONES, CODE_PHONES);
        URI_MATCHER.addURI(ContactsContractSchema.AUTHORITY, ContactsContractSchema.PATH_NOTES, CODE_NOTES);
        URI_MATCHER.addURI(ContactsContractSchema.AUTHORITY, ContactsContractSchema.PATH_CONTACT_SUMMARY, CODE_CONTACT_SUMMARY);
        URI_MATCHER.addURI(ContactsContractSchema.AUTHORITY, ContactsContractSchema.PATH_CONTACT_SUMMARY + "/#", CODE_CONTACT_SUMMARY_ID);
    }

    private ContactsDbHelper dbHelper;

    @Override
    public boolean onCreate() {
        dbHelper = new ContactsDbHelper(getContext());
        return true;
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection,
                        @Nullable String[] selectionArgs, @Nullable String sortOrder) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor;
        int match = URI_MATCHER.match(uri);
        switch (match) {
            case CODE_CONTACTS:
                cursor = db.query(Contacts.TABLE, projection, selection, selectionArgs, null, null,
                        sortOrder != null ? sortOrder : Contacts.COL_ID + " ASC");
                break;
            case CODE_PHONES:
                cursor = db.query(Phones.TABLE, projection, selection, selectionArgs, null, null,
                        sortOrder != null ? sortOrder : Phones.COL_CONTACT_ID + " ASC, " + Phones.COL_ID + " ASC");
                break;
            case CODE_NOTES:
                cursor = db.query(Notes.TABLE, projection, selection, selectionArgs, null, null,
                        sortOrder != null ? sortOrder : Notes.COL_CONTACT_ID + " ASC, " + Notes.COL_ID + " ASC");
                break;
            case CODE_CONTACT_SUMMARY:
                cursor = queryJoinedSummary(db, null);
                break;
            case CODE_CONTACT_SUMMARY_ID:
                long contactId = ContentUris.parseId(uri);
                cursor = queryJoinedSummary(db, contactId);
                break;
            default:
                throw new IllegalArgumentException("Unsupported URI: " + uri);
        }
        Context context = getContext();
        if (context != null) {
            cursor.setNotificationUri(context.getContentResolver(), uri);
        }
        return cursor;
    }

    private Cursor queryJoinedSummary(SQLiteDatabase db, @Nullable Long contactId) {
        String sql = "SELECT "
                + "c." + Contacts.COL_ID + " AS " + SummaryColumns.COL_CONTACT_ID + ", "
                + "c." + Contacts.COL_NAME + " AS " + SummaryColumns.COL_NAME + ", "
                + "c." + Contacts.COL_DEPARTMENT + " AS " + SummaryColumns.COL_DEPARTMENT + ", "
                + "p." + Phones.COL_PHONE_TYPE + " AS " + SummaryColumns.COL_PHONE_TYPE + ", "
                + "p." + Phones.COL_PHONE_NUMBER + " AS " + SummaryColumns.COL_PHONE_NUMBER + ", "
                + "n." + Notes.COL_EMAIL + " AS " + SummaryColumns.COL_EMAIL + ", "
                + "n." + Notes.COL_REMARK + " AS " + SummaryColumns.COL_REMARK + " "
                + "FROM " + Contacts.TABLE + " c "
                + "LEFT JOIN " + Phones.TABLE + " p ON c." + Contacts.COL_ID + " = p." + Phones.COL_CONTACT_ID + " "
                + "LEFT JOIN " + Notes.TABLE + " n ON c." + Contacts.COL_ID + " = n." + Notes.COL_CONTACT_ID + " ";
        if (contactId != null) {
            sql += "WHERE c." + Contacts.COL_ID + " = ? ";
        }
        sql += "ORDER BY c." + Contacts.COL_ID + " ASC, p." + Phones.COL_ID + " ASC";

        String[] args = contactId == null ? null : new String[]{String.valueOf(contactId)};
        return db.rawQuery(sql, args);
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        switch (URI_MATCHER.match(uri)) {
            case CODE_CONTACTS:
                return "vnd.android.cursor.dir/vnd." + ContactsContractSchema.AUTHORITY + ".contacts";
            case CODE_PHONES:
                return "vnd.android.cursor.dir/vnd." + ContactsContractSchema.AUTHORITY + ".phones";
            case CODE_NOTES:
                return "vnd.android.cursor.dir/vnd." + ContactsContractSchema.AUTHORITY + ".notes";
            case CODE_CONTACT_SUMMARY:
                return "vnd.android.cursor.dir/vnd." + ContactsContractSchema.AUTHORITY + ".contact_summary";
            case CODE_CONTACT_SUMMARY_ID:
                return "vnd.android.cursor.item/vnd." + ContactsContractSchema.AUTHORITY + ".contact_summary";
            default:
                throw new IllegalArgumentException("Unsupported URI: " + uri);
        }
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        if (values == null) {
            return null;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long rowId;
        switch (URI_MATCHER.match(uri)) {
            case CODE_CONTACTS:
                rowId = db.insert(Contacts.TABLE, null, values);
                break;
            case CODE_PHONES:
                rowId = db.insert(Phones.TABLE, null, values);
                break;
            case CODE_NOTES:
                rowId = db.insert(Notes.TABLE, null, values);
                break;
            default:
                throw new IllegalArgumentException("Insert not supported for URI: " + uri);
        }
        if (rowId <= 0) {
            return null;
        }
        notifyUriChanges(uri);
        return ContentUris.withAppendedId(uri, rowId);
    }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection, @Nullable String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows;
        switch (URI_MATCHER.match(uri)) {
            case CODE_CONTACTS:
                rows = db.delete(Contacts.TABLE, selection, selectionArgs);
                break;
            case CODE_PHONES:
                rows = db.delete(Phones.TABLE, selection, selectionArgs);
                break;
            case CODE_NOTES:
                rows = db.delete(Notes.TABLE, selection, selectionArgs);
                break;
            default:
                throw new IllegalArgumentException("Delete not supported for URI: " + uri);
        }
        if (rows > 0) {
            notifyUriChanges(uri);
        }
        return rows;
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values, @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        if (values == null) {
            return 0;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows;
        switch (URI_MATCHER.match(uri)) {
            case CODE_CONTACTS:
                rows = db.update(Contacts.TABLE, values, selection, selectionArgs);
                break;
            case CODE_PHONES:
                rows = db.update(Phones.TABLE, values, selection, selectionArgs);
                break;
            case CODE_NOTES:
                rows = db.update(Notes.TABLE, values, selection, selectionArgs);
                break;
            default:
                throw new IllegalArgumentException("Update not supported for URI: " + uri);
        }
        if (rows > 0) {
            notifyUriChanges(uri);
        }
        return rows;
    }

    private void notifyUriChanges(Uri uri) {
        Context context = getContext();
        if (context != null) {
            ContentResolver resolver = context.getContentResolver();
            resolver.notifyChange(uri, null);
            resolver.notifyChange(ContactsContractSchema.getContactSummaryUri(), null);
        }
    }
}
