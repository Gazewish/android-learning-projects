package cn.itcast.shoppingcart.model;

import java.util.List;

/**
 * Aggregated cart totals and input validation helpers.
 */
public class CartSummary {
    private final int kindCount;
    private final int totalQuantity;
    private final double totalAmount;

    public CartSummary(int kindCount, int totalQuantity, double totalAmount) {
        this.kindCount = kindCount;
        this.totalQuantity = totalQuantity;
        this.totalAmount = totalAmount;
    }

    public int getKindCount() {
        return kindCount;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    /** Computes total product kinds, total unit count, and total amount. */
    public static CartSummary compute(List<CartItem> items) {
        if (items == null || items.isEmpty()) {
            return new CartSummary(0, 0, 0.0);
        }
        int totalQty = 0;
        double totalAmt = 0.0;
        for (CartItem item : items) {
            totalQty += item.getQuantity();
            totalAmt += item.getSubtotal();
        }
        return new CartSummary(items.size(), totalQty, totalAmt);
    }

    /**
     * Validates product form inputs. Returns an error message or null when valid.
     */
    public static String validateInput(String name, String priceStr, String qtyStr) {
        if (name == null || name.trim().isEmpty()) {
            return "请输入商品名称";
        }
        if (priceStr == null || priceStr.trim().isEmpty()) {
            return "请输入商品单价";
        }
        double price;
        try {
            price = Double.parseDouble(priceStr.trim());
        } catch (NumberFormatException e) {
            return "单价格式不正确";
        }
        if (Double.isNaN(price) || Double.isInfinite(price) || price <= 0.0) {
            return "单价必须大于 0";
        }
        if (qtyStr == null || qtyStr.trim().isEmpty()) {
            return "请输入商品数量";
        }
        int qty;
        try {
            qty = Integer.parseInt(qtyStr.trim());
        } catch (NumberFormatException e) {
            return "数量必须为正整数";
        }
        if (qty < 1) {
            return "数量至少为 1";
        }
        return null;
    }
}
