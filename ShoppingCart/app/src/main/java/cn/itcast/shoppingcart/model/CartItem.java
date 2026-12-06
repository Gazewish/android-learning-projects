package cn.itcast.shoppingcart.model;

/**
 * Represents a single product entry stored in the shopping cart SQLite table.
 */
public class CartItem {
    public static final String IMG_KEYBOARD = "keyboard";
    public static final String IMG_HEADPHONES = "headphones";
    public static final String IMG_BLUEBERRY = "blueberry";
    public static final String IMG_THERMOS = "thermos";
    public static final String IMG_MOUSEPAD = "mousepad";
    public static final String IMG_GENERAL = "general";

    private final long id;
    private final String name;
    private final String category;
    private final double price;
    private final int quantity;
    private final String imageKey;
    private final long updatedAt;

    public CartItem(long id, String name, String category, double price, int quantity, long updatedAt) {
        this(id, name, category, price, quantity, resolveImageKey(name, category), updatedAt);
    }

    public CartItem(long id, String name, String category, double price, int quantity,
                    String imageKey, long updatedAt) {
        this.id = id;
        this.name = name;
        this.category = category == null || category.trim().isEmpty() ? "默认分类" : category.trim();
        this.price = price;
        this.quantity = quantity;
        this.imageKey = (imageKey == null || imageKey.trim().isEmpty())
                ? resolveImageKey(name, category) : imageKey.trim();
        this.updatedAt = updatedAt;
    }

    public static String resolveImageKey(String name, String category) {
        String text = ((name == null ? "" : name) + " " + (category == null ? "" : category));
        if (text.contains("键盘")) {
            return IMG_KEYBOARD;
        }
        if (text.contains("耳机") || text.contains("音响") || text.contains("影音")) {
            return IMG_HEADPHONES;
        }
        if (text.contains("蓝莓") || text.contains("果") || text.contains("生鲜")) {
            return IMG_BLUEBERRY;
        }
        if (text.contains("杯") || text.contains("壶") || text.contains("水")) {
            return IMG_THERMOS;
        }
        if (text.contains("鼠标") || text.contains("垫") || text.contains("办公")) {
            return IMG_MOUSEPAD;
        }
        return IMG_GENERAL;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getImageKey() {
        return imageKey;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public double getSubtotal() {
        return price * quantity;
    }
}
