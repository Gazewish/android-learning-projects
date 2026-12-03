package com.example.meituanmenu;

import android.graphics.Paint;
import android.os.Bundle;
import android.util.SparseIntArray;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meituanmenu.databinding.ActivityMainBinding;

import java.util.ArrayList;
import java.util.List;

/**
 * 作业二主界面：仿美团外卖菜单（顶部菜单 + 左侧分类菜单 + 右侧菜品菜单 + 底部购物车）
 * 并通过 OnBackPressedCallback 拦截系统返回键，弹出自定义退出确认对话框 ExitConfirmDialog。
 */
public class MainActivity extends AppCompatActivity {

    private static final double MIN_DELIVERY_PRICE = 15.0;

    private ActivityMainBinding binding;
    private List<MenuModels.Category> categories;
    private List<MenuModels.Dish> dishes;
    private final List<MenuModels.RightRow> rightRows = new ArrayList<>();
    private final SparseIntArray categoryFirstRowPos = new SparseIntArray();
    private final SparseIntArray dishQuantities = new SparseIntArray();

    private CategoryAdapter categoryAdapter;
    private DishAdapter dishAdapter;
    private LinearLayoutManager rightLayoutManager;
    private boolean isFav = false;
    private boolean scrollingFromCategoryClick = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        fitSystemBars();
        initMenuData();
        initMenuLists();
        initTopAndCartActions();
        initBackExitDialog();
        updateCartBar();
    }

    /** 沉浸式状态栏与底部手势条避让 */
    private void fitSystemBars() {
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightNavigationBars(true);

        final int headerTop = binding.headerBg.getPaddingTop();
        final int cartBottom = binding.cartContainer.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(binding.root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            binding.headerBg.setPadding(
                    binding.headerBg.getPaddingLeft(),
                    headerTop + bars.top,
                    binding.headerBg.getPaddingRight(),
                    binding.headerBg.getPaddingBottom());
            binding.cartContainer.setPadding(
                    binding.cartContainer.getPaddingLeft(),
                    binding.cartContainer.getPaddingTop(),
                    binding.cartContainer.getPaddingRight(),
                    cartBottom + bars.bottom);
            return insets;
        });
    }

    /** 组装左侧分类与右侧分组菜品行，并记录每个分类对应的右侧首行下标 */
    private void initMenuData() {
        categories = MenuModels.createCategories();
        dishes = MenuModels.createDishes();

        for (int catIdx = 0; catIdx < categories.size(); catIdx++) {
            MenuModels.Category cat = categories.get(catIdx);
            categoryFirstRowPos.put(catIdx, rightRows.size());
            rightRows.add(MenuModels.RightRow.section(catIdx, cat));
            for (MenuModels.Dish dish : dishes) {
                if (dish.categoryId == cat.id) {
                    rightRows.add(MenuModels.RightRow.dish(catIdx, dish));
                }
            }
        }
    }

    /** 初始化左侧分类菜单与右侧菜品菜单的双向联动 */
    private void initMenuLists() {
        categoryAdapter = new CategoryAdapter(categories, position -> {
            int targetRow = categoryFirstRowPos.get(position, 0);
            scrollingFromCategoryClick = true;
            rightLayoutManager.scrollToPositionWithOffset(targetRow, 0);
            binding.rvDishes.post(() -> scrollingFromCategoryClick = false);
        });
        binding.rvCategories.setLayoutManager(new LinearLayoutManager(this));
        binding.rvCategories.setAdapter(categoryAdapter);

        dishAdapter = new DishAdapter(rightRows, dishQuantities, (dish, delta) -> {
            int next = Math.max(0, dishQuantities.get(dish.id, 0) + delta);
            if (next == 0) {
                dishQuantities.delete(dish.id);
            } else {
                dishQuantities.put(dish.id, next);
            }
            updateCartBar();
        });
        rightLayoutManager = new LinearLayoutManager(this);
        binding.rvDishes.setLayoutManager(rightLayoutManager);
        binding.rvDishes.setAdapter(dishAdapter);

        // 右侧列表滚动时，自动同步左侧选中分类
        binding.rvDishes.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (scrollingFromCategoryClick) return;
                int first = rightLayoutManager.findFirstVisibleItemPosition();
                if (first >= 0 && first < rightRows.size()) {
                    int catIdx = rightRows.get(first).categoryIndex;
                    if (catIdx != categoryAdapter.getSelectedPosition()) {
                        categoryAdapter.setSelectedPosition(catIdx);
                        binding.rvCategories.smoothScrollToPosition(catIdx);
                    }
                }
            }
        });
    }

    private void initTopAndCartActions() {
        binding.btnBack.setOnClickListener(v -> showExitConfirmDialog());
        binding.searchBar.setOnClickListener(v ->
                Toast.makeText(this, "店内搜索：支持按菜名快速检索", Toast.LENGTH_SHORT).show());
        binding.btnFav.setOnClickListener(v -> {
            isFav = !isFav;
            binding.btnFav.setImageResource(isFav ? R.drawable.ic_star_filled : R.drawable.ic_star_outline);
            Toast.makeText(this, isFav ? R.string.toast_fav : R.string.desc_fav, Toast.LENGTH_SHORT).show();
        });
        binding.btnMore.setOnClickListener(v ->
                Toast.makeText(this, "店铺营业中 · 配送保障", Toast.LENGTH_SHORT).show());

        // 本作业仅展示一个「点菜」菜单界面，其它顶部入口给予轻提示
        View.OnClickListener onlyOrderTip = v ->
                Toast.makeText(this, R.string.toast_tab_only, Toast.LENGTH_SHORT).show();
        binding.tabReview.setOnClickListener(onlyOrderTip);
        binding.tabShop.setOnClickListener(onlyOrderTip);
        binding.btnGroupOrder.setOnClickListener(onlyOrderTip);

        binding.btnCheckout.setOnClickListener(v -> {
            CartSummary s = computeCart();
            if (s.totalCount > 0 && s.payablePrice >= MIN_DELIVERY_PRICE) {
                Toast.makeText(this,
                        getString(R.string.toast_checkout, s.totalCount, DishAdapter.formatPrice(s.payablePrice)),
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "请先选购满 ¥15 起送商品", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /** 程序 1 核心：拦截系统返回键，弹出自定义退出确认对话框 */
    private void initBackExitDialog() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                showExitConfirmDialog();
            }
        });
    }

    private void showExitConfirmDialog() {
        CartSummary s = computeCart();
        String msg = s.totalCount > 0
                ? getString(R.string.dialog_exit_msg_cart, s.totalCount, DishAdapter.formatPrice(s.payablePrice))
                : getString(R.string.dialog_exit_msg_empty);

        ExitConfirmDialog dialog = new ExitConfirmDialog(
                this,
                getString(R.string.dialog_exit_title),
                msg,
                this::finish,
                null
        );
        dialog.show();
    }

    /** 刷新左侧分类红点与底部悬浮购物车总价、满减和结算按钮 */
    private void updateCartBar() {
        CartSummary s = computeCart();
        categoryAdapter.updateCategoryCounts(s.categoryCounts);

        if (s.totalCount == 0) {
            binding.ivCartIcon.setBackgroundResource(R.drawable.bg_cart_icon_empty);
            binding.tvCartBadge.setVisibility(View.GONE);
            binding.tvCartPrice.setText(R.string.cart_empty);
            binding.tvCartPrice.setTextColor(0xFFB5B5B8);
            binding.tvCartPrice.setTextSize(15f);
            binding.tvCartOriginPrice.setVisibility(View.GONE);
            binding.tvCartSub.setText(R.string.cart_delivery_fee);
            binding.btnCheckout.setBackgroundResource(R.drawable.bg_cart_btn_disabled);
            binding.btnCheckout.setText(R.string.cart_min_price);
            binding.btnCheckout.setTextColor(0xFFB5B5B8);
            return;
        }

        binding.ivCartIcon.setBackgroundResource(R.drawable.bg_cart_icon_full);
        binding.tvCartBadge.setVisibility(View.VISIBLE);
        binding.tvCartBadge.setText(String.valueOf(s.totalCount));
        binding.tvCartPrice.setText("¥" + DishAdapter.formatPrice(s.payablePrice));
        binding.tvCartPrice.setTextColor(ContextCompat.getColor(this, R.color.white));
        binding.tvCartPrice.setTextSize(19f);

        if (s.originTotal > s.payablePrice) {
            binding.tvCartOriginPrice.setVisibility(View.VISIBLE);
            binding.tvCartOriginPrice.setText("¥" + DishAdapter.formatPrice(s.originTotal));
            binding.tvCartOriginPrice.setPaintFlags(
                    binding.tvCartOriginPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            binding.tvCartOriginPrice.setVisibility(View.GONE);
        }

        if (s.discount > 0) {
            binding.tvCartSub.setText("已享满减 ¥" + DishAdapter.formatPrice(s.discount) + " · 另需配送费 ¥2");
        } else {
            binding.tvCartSub.setText(R.string.cart_delivery_fee);
        }

        if (s.payablePrice >= MIN_DELIVERY_PRICE) {
            binding.btnCheckout.setBackgroundResource(R.drawable.bg_cart_btn_enabled);
            binding.btnCheckout.setText(R.string.cart_checkout);
            binding.btnCheckout.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        } else {
            double diff = MIN_DELIVERY_PRICE - s.payablePrice;
            binding.btnCheckout.setBackgroundResource(R.drawable.bg_cart_btn_disabled);
            binding.btnCheckout.setText(getString(R.string.cart_diff_fmt, DishAdapter.formatPrice(diff)));
            binding.btnCheckout.setTextColor(0xFFD0D0D3);
        }
    }

    private CartSummary computeCart() {
        CartSummary s = new CartSummary();
        for (MenuModels.Dish d : dishes) {
            int qty = dishQuantities.get(d.id, 0);
            if (qty > 0) {
                s.totalCount += qty;
                s.rawTotal += d.price * qty;
                s.originTotal += d.originPrice * qty;
                s.categoryCounts.put(d.categoryId, s.categoryCounts.get(d.categoryId, 0) + qty);
            }
        }
        if (s.rawTotal >= 50.0) {
            s.discount = 12.0;
        } else if (s.rawTotal >= 30.0) {
            s.discount = 5.0;
        }
        s.payablePrice = Math.max(0, s.rawTotal - s.discount);
        return s;
    }

    private static class CartSummary {
        int totalCount;
        double rawTotal;
        double originTotal;
        double discount;
        double payablePrice;
        final SparseIntArray categoryCounts = new SparseIntArray();
    }
}
