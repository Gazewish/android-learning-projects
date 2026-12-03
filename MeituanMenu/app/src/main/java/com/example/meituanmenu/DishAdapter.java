package com.example.meituanmenu;

import android.graphics.Paint;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meituanmenu.databinding.ItemDishBinding;
import com.example.meituanmenu.databinding.ItemDishSectionBinding;

import java.util.List;
import java.util.Locale;

/** 右侧菜品菜单适配器：支持分组标题 + 菜品卡片多类型布局与数量步进器 */
public class DishAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface OnQuantityChangeListener {
        void onQuantityChanged(MenuModels.Dish dish, int delta);
    }

    private final List<MenuModels.RightRow> rows;
    private final SparseIntArray quantities;
    private final OnQuantityChangeListener listener;

    public DishAdapter(List<MenuModels.RightRow> rows,
                       SparseIntArray quantities,
                       OnQuantityChangeListener listener) {
        this.rows = rows;
        this.quantities = quantities;
        this.listener = listener;
    }

    @Override
    public int getItemViewType(int position) {
        return rows.get(position).type;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == MenuModels.RightRow.TYPE_SECTION) {
            return new SectionVH(ItemDishSectionBinding.inflate(inflater, parent, false));
        }
        return new DishVH(ItemDishBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        MenuModels.RightRow row = rows.get(position);
        if (holder instanceof SectionVH) {
            SectionVH svh = (SectionVH) holder;
            svh.binding.tvSectionTitle.setText(row.category.name);
            svh.binding.tvSectionDesc.setText(row.category.subtitle);
        } else if (holder instanceof DishVH) {
            bindDish((DishVH) holder, row.dish, position);
        }
    }

    private void bindDish(DishVH vh, MenuModels.Dish dish, int adapterPos) {
        ItemDishBinding b = vh.binding;
        b.ivDish.setImageResource(dish.imageRes);
        b.tvDishName.setText(dish.name);
        b.tvDishDesc.setText(dish.desc);
        b.tvDishSales.setText(dish.sales);

        if (dish.badge != null && !dish.badge.isEmpty()) {
            b.tvDishBadge.setVisibility(View.VISIBLE);
            b.tvDishBadge.setText(dish.badge);
            b.tvDishBadge.setBackgroundResource(
                    dish.yellowBadge ? R.drawable.bg_dish_tag_yellow : R.drawable.bg_dish_tag);
            b.tvDishBadge.setTextColor(ContextCompat.getColor(
                    vh.itemView.getContext(),
                    dish.yellowBadge ? R.color.text_primary : R.color.white));
        } else {
            b.tvDishBadge.setVisibility(View.GONE);
        }

        if (dish.discountTag != null && !dish.discountTag.isEmpty()) {
            b.tvDishDiscount.setVisibility(View.VISIBLE);
            b.tvDishDiscount.setText(dish.discountTag);
        } else {
            b.tvDishDiscount.setVisibility(View.GONE);
        }

        b.tvDishPrice.setText(formatPrice(dish.price));
        if (dish.originPrice > dish.price) {
            b.tvDishOrigin.setVisibility(View.VISIBLE);
            b.tvDishOrigin.setText("¥" + formatPrice(dish.originPrice));
            b.tvDishOrigin.setPaintFlags(b.tvDishOrigin.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            b.tvDishOrigin.setVisibility(View.GONE);
        }

        int qty = quantities.get(dish.id, 0);
        if (qty > 0) {
            b.btnMinus.setVisibility(View.VISIBLE);
            b.tvQty.setVisibility(View.VISIBLE);
            b.tvQty.setText(String.valueOf(qty));
        } else {
            b.btnMinus.setVisibility(View.GONE);
            b.tvQty.setVisibility(View.GONE);
        }

        b.btnPlus.setOnClickListener(v -> {
            if (listener != null) {
                listener.onQuantityChanged(dish, +1);
            }
            notifyItemChanged(adapterPos);
        });
        b.btnMinus.setOnClickListener(v -> {
            if (listener != null) {
                listener.onQuantityChanged(dish, -1);
            }
            notifyItemChanged(adapterPos);
        });
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static String formatPrice(double p) {
        if (Math.abs(p - Math.rint(p)) < 1e-6) {
            return String.valueOf((int) Math.rint(p));
        }
        return String.format(Locale.CHINA, "%.1f", p);
    }

    static class SectionVH extends RecyclerView.ViewHolder {
        final ItemDishSectionBinding binding;

        SectionVH(ItemDishSectionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    static class DishVH extends RecyclerView.ViewHolder {
        final ItemDishBinding binding;

        DishVH(ItemDishBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
