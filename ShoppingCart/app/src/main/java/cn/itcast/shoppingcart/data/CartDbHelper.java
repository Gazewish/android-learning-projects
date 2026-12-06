package cn.itcast.shoppingcart.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import cn.itcast.shoppingcart.model.CartItem;

/**
 * SQLite schema helper for the shopping cart database.
 */
public class CartDbHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "shopping_cart.db";
    public static final int DB_VERSION = 2;

    public static final String TABLE_CART = "cart_items";
    public static final String COL_ID = "_id";
    public static final String COL_NAME = "name";
    public static final String COL_CATEGORY = "category";
    public static final String COL_PRICE = "price";
    public static final String COL_QUANTITY = "quantity";
    public static final String COL_IMAGE_KEY = "image_key";
    public static final String COL_UPDATED_AT = "updated_at";

    public CartDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_CART + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NAME + " TEXT NOT NULL, "
                + COL_CATEGORY + " TEXT NOT NULL DEFAULT '日用好物', "
                + COL_PRICE + " REAL NOT NULL, "
                + COL_QUANTITY + " INTEGER NOT NULL, "
                + COL_IMAGE_KEY + " TEXT NOT NULL DEFAULT 'general', "
                + COL_UPDATED_AT + " INTEGER NOT NULL"
                + ")");
        seedDefaultItems(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CART);
        onCreate(db);
    }

    public static void seedDefaultItems(SQLiteDatabase db) {
        long now = System.currentTimeMillis();
        Object[][] defaults = new Object[][]{
                {"客制化无线机械键盘", "数码外设", 299.00, 1, CartItem.IMG_KEYBOARD},
                {"主动降噪蓝牙耳机 Pro", "影音数码", 459.00, 1, CartItem.IMG_HEADPHONES},
                {"云南高山有机蓝莓 (250g)", "精品果蔬", 36.80, 2, CartItem.IMG_BLUEBERRY},
                {"双层真空保温随行杯", "日用好物", 79.00, 2, CartItem.IMG_THERMOS},
                {"人体工学护腕鼠标垫", "办公好物", 45.50, 1, CartItem.IMG_MOUSEPAD}
        };
        db.beginTransaction();
        try {
            for (int i = 0; i < defaults.length; i++) {
                ContentValues cv = new ContentValues();
                cv.put(COL_NAME, (String) defaults[i][0]);
                cv.put(COL_CATEGORY, (String) defaults[i][1]);
                cv.put(COL_PRICE, (Double) defaults[i][2]);
                cv.put(COL_QUANTITY, (Integer) defaults[i][3]);
                cv.put(COL_IMAGE_KEY, (String) defaults[i][4]);
                cv.put(COL_UPDATED_AT, now - (defaults.length - i) * 1000L);
                db.insert(TABLE_CART, null, cv);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }
}
