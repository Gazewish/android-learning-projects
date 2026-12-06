package cn.itcast.shoppingcart.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import cn.itcast.shoppingcart.model.CartItem;

/**
 * Data Access Object providing CRUD operations for cart items in SQLite.
 */
public class CartDao {

    private final CartDbHelper dbHelper;

    public CartDao(Context context) {
        this.dbHelper = new CartDbHelper(context.getApplicationContext());
    }

    public long insert(String name, String category, double price, int quantity) {
        return insert(name, category, price, quantity, CartItem.resolveImageKey(name, category));
    }

    public long insert(String name, String category, double price, int quantity, String imageKey) {
        if (name == null || name.trim().isEmpty()
                || Double.isNaN(price) || Double.isInfinite(price) || price <= 0.0 || quantity < 1) {
            return -1L;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = buildValues(name, category, price, quantity, imageKey);
        return db.insert(CartDbHelper.TABLE_CART, null, values);
    }

    public int update(long id, String name, String category, double price, int quantity) {
        return update(id, name, category, price, quantity, CartItem.resolveImageKey(name, category));
    }

    public int update(long id, String name, String category, double price, int quantity, String imageKey) {
        if (id <= 0 || name == null || name.trim().isEmpty()
                || Double.isNaN(price) || Double.isInfinite(price) || price <= 0.0 || quantity < 1) {
            return 0;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = buildValues(name, category, price, quantity, imageKey);
        return db.update(CartDbHelper.TABLE_CART, values, CartDbHelper.COL_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public int updateQuantity(long id, int quantity) {
        if (id <= 0 || quantity < 1) {
            return 0;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(CartDbHelper.COL_QUANTITY, quantity);
        values.put(CartDbHelper.COL_UPDATED_AT, System.currentTimeMillis());
        return db.update(CartDbHelper.TABLE_CART, values, CartDbHelper.COL_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public int deleteById(long id) {
        if (id <= 0) {
            return 0;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(CartDbHelper.TABLE_CART, CartDbHelper.COL_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public List<CartItem> queryAll() {
        return queryInternal(null, null);
    }

    public List<CartItem> queryByName(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return queryAll();
        }
        String escaped = keyword.trim()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return queryInternal(CartDbHelper.COL_NAME + " LIKE ? ESCAPE '\\'",
                new String[]{"%" + escaped + "%"});
    }

    public void resetSampleData() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(CartDbHelper.TABLE_CART, null, null);
        CartDbHelper.seedDefaultItems(db);
    }

    private ContentValues buildValues(String name, String category, double price, int quantity, String imageKey) {
        ContentValues values = new ContentValues();
        values.put(CartDbHelper.COL_NAME, name.trim());
        values.put(CartDbHelper.COL_CATEGORY,
                category == null || category.trim().isEmpty() ? "日用好物" : category.trim());
        values.put(CartDbHelper.COL_PRICE, price);
        values.put(CartDbHelper.COL_QUANTITY, quantity);
        values.put(CartDbHelper.COL_IMAGE_KEY,
                imageKey == null || imageKey.trim().isEmpty()
                        ? CartItem.resolveImageKey(name, category) : imageKey.trim());
        values.put(CartDbHelper.COL_UPDATED_AT, System.currentTimeMillis());
        return values;
    }

    private List<CartItem> queryInternal(String selection, String[] selectionArgs) {
        List<CartItem> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                CartDbHelper.TABLE_CART,
                null,
                selection,
                selectionArgs,
                null,
                null,
                CartDbHelper.COL_UPDATED_AT + " DESC, " + CartDbHelper.COL_ID + " DESC"
        )) {
            int idxId = cursor.getColumnIndexOrThrow(CartDbHelper.COL_ID);
            int idxName = cursor.getColumnIndexOrThrow(CartDbHelper.COL_NAME);
            int idxCat = cursor.getColumnIndexOrThrow(CartDbHelper.COL_CATEGORY);
            int idxPrice = cursor.getColumnIndexOrThrow(CartDbHelper.COL_PRICE);
            int idxQty = cursor.getColumnIndexOrThrow(CartDbHelper.COL_QUANTITY);
            int idxImg = cursor.getColumnIndexOrThrow(CartDbHelper.COL_IMAGE_KEY);
            int idxUpdated = cursor.getColumnIndexOrThrow(CartDbHelper.COL_UPDATED_AT);
            while (cursor.moveToNext()) {
                list.add(new CartItem(
                        cursor.getLong(idxId),
                        cursor.getString(idxName),
                        cursor.getString(idxCat),
                        cursor.getDouble(idxPrice),
                        cursor.getInt(idxQty),
                        cursor.getString(idxImg),
                        cursor.getLong(idxUpdated)
                ));
            }
        }
        return list;
    }
}
