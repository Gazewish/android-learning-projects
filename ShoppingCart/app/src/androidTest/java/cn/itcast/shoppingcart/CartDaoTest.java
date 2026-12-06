package cn.itcast.shoppingcart;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import cn.itcast.shoppingcart.data.CartDao;
import cn.itcast.shoppingcart.model.CartItem;

@RunWith(AndroidJUnit4.class)
public class CartDaoTest {

    private CartDao cartDao;

    @Before
    public void setUp() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        cartDao = new CartDao(context);
        cartDao.resetSampleData();
    }

    @Test
    public void seededDatabase_hasAtLeastFourSampleItems() {
        List<CartItem> items = cartDao.queryAll();
        assertTrue(items.size() >= 4);
    }

    @Test
    public void crudLifecycle_insertQueryUpdateAndDeleteWork() {
        long id = cartDao.insert("测试蓝牙鼠标", "数码外设", 129.5, 2);
        assertTrue(id > 0);

        List<CartItem> searched = cartDao.queryByName("蓝牙鼠标");
        assertEquals(1, searched.size());
        assertEquals(129.5, searched.get(0).getPrice(), 0.001);
        assertEquals(2, searched.get(0).getQuantity());

        int updated = cartDao.update(id, "静音蓝牙鼠标", "数码外设", 149.0, 3);
        assertEquals(1, updated);
        assertEquals(0, cartDao.updateQuantity(id, 0));
        assertEquals(1, cartDao.updateQuantity(id, 4));

        List<CartItem> afterUpdate = cartDao.queryByName("静音蓝牙鼠标");
        assertEquals(1, afterUpdate.size());
        assertEquals(4, afterUpdate.get(0).getQuantity());
        assertEquals(149.0, afterUpdate.get(0).getPrice(), 0.001);

        int deleted = cartDao.deleteById(id);
        assertEquals(1, deleted);
        assertEquals(0, cartDao.queryByName("静音蓝牙鼠标").size());
    }
}
