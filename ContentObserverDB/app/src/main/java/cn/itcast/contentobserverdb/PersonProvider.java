package cn.itcast.contentobserverdb;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class PersonProvider extends ContentProvider {

    public static final String AUTHORITY = "cn.itcast.contentobserverdb.personprovider";
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/info");

    private static final int INFO_DIR = 1;
    private static final int INFO_ITEM = 2;

    private static final UriMatcher sUriMatcher = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        sUriMatcher.addURI(AUTHORITY, "info", INFO_DIR);
        sUriMatcher.addURI(AUTHORITY, "info/#", INFO_ITEM);
    }

    private PersonDBOpenHelper dbHelper;

    @Override
    public boolean onCreate() {
        dbHelper = new PersonDBOpenHelper(getContext());
        return true;
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection,
                        @Nullable String selection, @Nullable String[] selectionArgs,
                        @Nullable String sortOrder) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor;
        switch (sUriMatcher.match(uri)) {
            case INFO_DIR:
                cursor = db.query(PersonDBOpenHelper.TABLE_INFO, projection,
                        selection, selectionArgs, null, null, sortOrder);
                break;
            case INFO_ITEM:
                long id = ContentUris.parseId(uri);
                cursor = db.query(PersonDBOpenHelper.TABLE_INFO, projection,
                        "_id=?", new String[]{String.valueOf(id)}, null, null, sortOrder);
                break;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }
        if (getContext() != null) {
            cursor.setNotificationUri(getContext().getContentResolver(), uri);
        }
        return cursor;
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        switch (sUriMatcher.match(uri)) {
            case INFO_DIR:
                return "vnd.android.cursor.dir/vnd." + AUTHORITY + ".info";
            case INFO_ITEM:
                return "vnd.android.cursor.item/vnd." + AUTHORITY + ".info";
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        if (sUriMatcher.match(uri) != INFO_DIR) {
            throw new IllegalArgumentException("Unsupported insert URI: " + uri);
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long rowId = db.insert(PersonDBOpenHelper.TABLE_INFO, null, values);
        if (rowId > 0) {
            Uri insertedUri = ContentUris.withAppendedId(CONTENT_URI, rowId);
            if (getContext() != null) {
                getContext().getContentResolver().notifyChange(insertedUri, null);
            }
            return insertedUri;
        }
        return null;
    }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int count;
        switch (sUriMatcher.match(uri)) {
            case INFO_DIR:
                count = db.delete(PersonDBOpenHelper.TABLE_INFO, selection, selectionArgs);
                break;
            case INFO_ITEM:
                long id = ContentUris.parseId(uri);
                count = db.delete(PersonDBOpenHelper.TABLE_INFO, "_id=?",
                        new String[]{String.valueOf(id)});
                break;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }
        if (count > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return count;
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values,
                      @Nullable String selection, @Nullable String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int count;
        switch (sUriMatcher.match(uri)) {
            case INFO_DIR:
                count = db.update(PersonDBOpenHelper.TABLE_INFO, values, selection, selectionArgs);
                break;
            case INFO_ITEM:
                long id = ContentUris.parseId(uri);
                count = db.update(PersonDBOpenHelper.TABLE_INFO, values, "_id=?",
                        new String[]{String.valueOf(id)});
                break;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }
        if (count > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return count;
    }
}
