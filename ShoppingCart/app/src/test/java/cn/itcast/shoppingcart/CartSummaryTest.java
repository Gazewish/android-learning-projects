package cn.itcast.shoppingcart;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import cn.itcast.shoppingcart.model.CartItem;
import cn.itcast.shoppingcart.model.CartSummary;

public class CartSummaryTest {

    @Test
    public void compute_emptyList_returnsZeros() {
        CartSummary summary = CartSummary.compute(Collections.emptyList());
        assertEquals(0, summary.getKindCount());
        assertEquals(0, summary.getTotalQuantity());
        assertEquals(0.0, summary.getTotalAmount(), 0.001);
    }

    @Test
    public void compute_multipleItems_sumsQuantitiesAndSubtotals() {
        CartItem a = new CartItem(1, "机械键盘", "数码外设", 299.50, 2, 100L);
        CartItem b = new CartItem(2, "有机蓝莓", "精品果蔬", 39.00, 3, 100L);
        CartSummary summary = CartSummary.compute(Arrays.asList(a, b));
        assertEquals(2, summary.getKindCount());
        assertEquals(5, summary.getTotalQuantity());
        assertEquals(716.0, summary.getTotalAmount(), 0.001);
        assertEquals(599.0, a.getSubtotal(), 0.001);
    }

    @Test
    public void validateInput_rejectsBlankNameZeroPriceAndInvalidQty() {
        assertNotNull(CartSummary.validateInput("   ", "19.9", "1"));
        assertNotNull(CartSummary.validateInput("耳机", "0", "1"));
        assertNotNull(CartSummary.validateInput("耳机", "-5", "1"));
        assertNotNull(CartSummary.validateInput("耳机", "abc", "1"));
        assertNotNull(CartSummary.validateInput("耳机", "99.0", "0"));
        assertNotNull(CartSummary.validateInput("耳机", "99.0", "2.5"));
        assertNull(CartSummary.validateInput("降噪耳机", "399.00", "2"));
    }

    @Test
    public void resolveImageKey_matchesProductKeywords() {
        assertEquals("keyboard", CartItem.resolveImageKey("无线机械键盘", "数码外设"));
        assertEquals("headphones", CartItem.resolveImageKey("降噪蓝牙耳机", "影音数码"));
        assertEquals("blueberry", CartItem.resolveImageKey("有机蓝莓", "精品果蔬"));
        assertEquals("thermos", CartItem.resolveImageKey("真空保温杯", "日用好物"));
        assertEquals("mousepad", CartItem.resolveImageKey("护腕鼠标垫", "办公好物"));
        assertEquals("general", CartItem.resolveImageKey("精品礼盒", "日用好物"));
    }
}
