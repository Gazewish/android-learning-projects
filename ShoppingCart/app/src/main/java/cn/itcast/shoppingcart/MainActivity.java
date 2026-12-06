package cn.itcast.shoppingcart;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import cn.itcast.shoppingcart.data.CartDao;
import cn.itcast.shoppingcart.model.CartItem;
import cn.itcast.shoppingcart.model.CartSummary;
import cn.itcast.shoppingcart.ui.CartAdapter;

/**
 * Main screen for the SQLite Shopping Cart application supporting full CRUD, product images, and live search.
 */
public class MainActivity extends AppCompatActivity implements CartAdapter.OnCartItemActionListener {

    private static final String[] IMAGE_OPTIONS = new String[]{
            CartItem.IMG_KEYBOARD,
            CartItem.IMG_HEADPHONES,
            CartItem.IMG_BLUEBERRY,
            CartItem.IMG_THERMOS,
            CartItem.IMG_MOUSEPAD,
            CartItem.IMG_GENERAL
    };

    private CartDao cartDao;
    private CartAdapter adapter;

    private TextView tvBadgeCount;
    private TextView tvHeroTotal;
    private TextView tvBottomTotal;
    private TextView tvBottomQty;
    private EditText etSearch;
    private View btnClearSearch;
    private RecyclerView rvCart;
    private View cardEmptyState;
    private TextView tvEmptyTitle;
    private TextView tvEmptyDesc;
    private MaterialButton btnEmptyAction;
    @Nullable
    private Snackbar activeUndoSnackbar;

    private String currentKeyword = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        cartDao = new CartDao(this);
        bindViews();
        setupRecycler();
        setupListeners();
        refreshCartList();
    }

    private void bindViews() {
        tvBadgeCount = findViewById(R.id.tv_badge_count);
        tvHeroTotal = findViewById(R.id.tv_hero_total);
        tvBottomTotal = findViewById(R.id.tv_bottom_total);
        tvBottomQty = findViewById(R.id.tv_bottom_qty);
        etSearch = findViewById(R.id.et_search);
        btnClearSearch = findViewById(R.id.btn_clear_search);
        rvCart = findViewById(R.id.rv_cart);
        cardEmptyState = findViewById(R.id.card_empty_state);
        tvEmptyTitle = findViewById(R.id.tv_empty_title);
        tvEmptyDesc = findViewById(R.id.tv_empty_desc);
        btnEmptyAction = findViewById(R.id.btn_empty_action);
    }

    private void setupRecycler() {
        adapter = new CartAdapter(this);
        rvCart.setLayoutManager(new LinearLayoutManager(this));
        rvCart.setAdapter(adapter);
    }

    private void setupListeners() {
        findViewById(R.id.btn_add_product).setOnClickListener(v -> showProductBottomSheet(null));
        findViewById(R.id.btn_reset_sample).setOnClickListener(v -> {
            if (activeUndoSnackbar != null) {
                activeUndoSnackbar.dismiss();
                activeUndoSnackbar = null;
            }
            cartDao.resetSampleData();
            etSearch.setText("");
            refreshCartList();
            Toast.makeText(this, "已恢复默认示例商品", Toast.LENGTH_SHORT).show();
        });
        btnClearSearch.setOnClickListener(v -> etSearch.setText(""));

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentKeyword = s == null ? "" : s.toString().trim();
                btnClearSearch.setVisibility(currentKeyword.isEmpty() ? View.GONE : View.VISIBLE);
                refreshCartList();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnEmptyAction.setOnClickListener(v -> {
            if (!currentKeyword.isEmpty()) {
                etSearch.setText("");
            } else {
                cartDao.resetSampleData();
                refreshCartList();
            }
        });
    }

    private void refreshCartList() {
        List<CartItem> items = currentKeyword.isEmpty()
                ? cartDao.queryAll()
                : cartDao.queryByName(currentKeyword);
        adapter.submitList(items);

        CartSummary summary = CartSummary.compute(items);
        String formattedTotal = String.format(Locale.CHINA, "¥ %.2f", summary.getTotalAmount());

        tvBadgeCount.setText(String.format(Locale.CHINA, "%d 种 · %d 件",
                summary.getKindCount(), summary.getTotalQuantity()));
        tvHeroTotal.setText(formattedTotal);
        tvBottomTotal.setText(formattedTotal);
        tvBottomQty.setText(String.format(Locale.CHINA, "共 %d 件商品", summary.getTotalQuantity()));

        boolean isEmpty = items.isEmpty();
        rvCart.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        cardEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        if (isEmpty) {
            if (!currentKeyword.isEmpty()) {
                tvEmptyTitle.setText("未找到相关商品");
                tvEmptyDesc.setText("没有匹配“" + currentKeyword + "”的购物车记录");
                btnEmptyAction.setText("清空搜索词");
            } else {
                tvEmptyTitle.setText("购物车暂无商品");
                tvEmptyDesc.setText("点击右下角“添加商品”或恢复示例数据");
                btnEmptyAction.setText("恢复示例商品");
            }
        }
    }

    @Override
    public void onQuantityChange(CartItem item, int newQty) {
        if (newQty < 1) {
            return;
        }
        cartDao.updateQuantity(item.getId(), newQty);
        refreshCartList();
    }

    @Override
    public void onEdit(CartItem item) {
        showProductBottomSheet(item);
    }

    @Override
    public void onDelete(CartItem item) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("移除商品")
                .setMessage("确定将“" + item.getName() + "”从购物车移除吗？")
                .setNegativeButton("取消", null)
                .setPositiveButton("确定移除", (dialog, which) -> {
                    cartDao.deleteById(item.getId());
                    refreshCartList();
                    activeUndoSnackbar = Snackbar.make(findViewById(android.R.id.content),
                                    "已移除 " + item.getName(), Snackbar.LENGTH_LONG)
                            .setAction("撤销", v -> {
                                cartDao.insert(item.getName(), item.getCategory(),
                                        item.getPrice(), item.getQuantity(), item.getImageKey());
                                refreshCartList();
                            });
                    activeUndoSnackbar.show();
                })
                .show();
    }

    private void showProductBottomSheet(@Nullable CartItem existing) {
        BottomSheetDialog sheet = new BottomSheetDialog(this);
        View formView = LayoutInflater.from(this).inflate(R.layout.dialog_product_form, null);
        sheet.setContentView(formView);
        if (formView.getParent() instanceof View) {
            ((View) formView.getParent()).setBackgroundColor(Color.TRANSPARENT);
        }

        TextView tvTitle = formView.findViewById(R.id.tv_sheet_title);
        LinearLayout picker = formView.findViewById(R.id.layout_image_picker);
        TextInputLayout tilName = formView.findViewById(R.id.til_name);
        TextInputLayout tilPrice = formView.findViewById(R.id.til_price);
        TextInputLayout tilQty = formView.findViewById(R.id.til_qty);
        TextInputEditText etName = formView.findViewById(R.id.et_product_name);
        TextInputEditText etCategory = formView.findViewById(R.id.et_product_category);
        TextInputEditText etPrice = formView.findViewById(R.id.et_product_price);
        TextInputEditText etQty = formView.findViewById(R.id.et_product_qty);
        MaterialButton btnSubmit = formView.findViewById(R.id.btn_sheet_submit);

        boolean isEdit = existing != null;
        tvTitle.setText(isEdit ? "编辑购物车商品" : "添加新商品");
        btnSubmit.setText(isEdit ? "保存修改" : "加入购物车");

        final String[] selectedKey = new String[]{
                isEdit ? existing.getImageKey() : CartItem.IMG_KEYBOARD
        };
        List<MaterialCardView> thumbCards = new ArrayList<>();
        for (String key : IMAGE_OPTIONS) {
            MaterialCardView card = buildPickerThumb(key, thumbCards, selectedKey);
            thumbCards.add(card);
            picker.addView(card);
        }
        highlightSelectedThumb(thumbCards, selectedKey[0]);

        if (isEdit) {
            etName.setText(existing.getName());
            etCategory.setText(existing.getCategory());
            etPrice.setText(String.format(Locale.US, "%.2f", existing.getPrice()));
            etQty.setText(String.valueOf(existing.getQuantity()));
        } else {
            etCategory.setText("日用好物");
            etQty.setText("1");
        }

        formView.findViewById(R.id.btn_sheet_close).setOnClickListener(v -> sheet.dismiss());
        btnSubmit.setOnClickListener(v -> {
            tilName.setError(null);
            tilPrice.setError(null);
            tilQty.setError(null);

            String name = textOf(etName);
            String category = textOf(etCategory);
            String priceStr = textOf(etPrice);
            String qtyStr = textOf(etQty);

            String error = CartSummary.validateInput(name, priceStr, qtyStr);
            if (error != null) {
                if (error.contains("名称")) {
                    tilName.setError(error);
                } else if (error.contains("单价")) {
                    tilPrice.setError(error);
                } else {
                    tilQty.setError(error);
                }
                return;
            }

            double price = Double.parseDouble(priceStr);
            int qty = Integer.parseInt(qtyStr);
            if (isEdit) {
                cartDao.update(existing.getId(), name, category, price, qty, selectedKey[0]);
                Toast.makeText(this, "已更新商品信息", Toast.LENGTH_SHORT).show();
            } else {
                cartDao.insert(name, category, price, qty, selectedKey[0]);
                Toast.makeText(this, "已加入购物车", Toast.LENGTH_SHORT).show();
            }
            refreshCartList();
            sheet.dismiss();
        });
        sheet.show();
    }

    private MaterialCardView buildPickerThumb(String key, List<MaterialCardView> allCards, String[] selectedKey) {
        MaterialCardView card = new MaterialCardView(this);
        card.setTag(key);
        int size = dp(56);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
        lp.setMarginEnd(dp(10));
        card.setLayoutParams(lp);
        card.setRadius(dp(12));
        card.setCardElevation(0);
        card.setCardBackgroundColor(Color.parseColor("#F8FAFC"));

        ImageView iv = new ImageView(this);
        iv.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT));
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        iv.setImageResource(CartAdapter.drawableForImageKey(key));
        card.addView(iv);

        card.setOnClickListener(v -> {
            selectedKey[0] = key;
            highlightSelectedThumb(allCards, key);
        });
        return card;
    }

    private void highlightSelectedThumb(List<MaterialCardView> cards, String selectedKey) {
        int activeStroke = Color.parseColor("#FF6B35");
        int normalStroke = Color.parseColor("#E2E8F0");
        for (MaterialCardView card : cards) {
            boolean selected = selectedKey.equals(card.getTag());
            card.setStrokeColor(selected ? activeStroke : normalStroke);
            card.setStrokeWidth(selected ? dp(2) : dp(1));
        }
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }

    private String textOf(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }
}
