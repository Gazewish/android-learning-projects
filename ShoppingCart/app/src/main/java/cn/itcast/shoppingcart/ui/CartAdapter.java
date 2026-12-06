package cn.itcast.shoppingcart.ui;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import cn.itcast.shoppingcart.R;
import cn.itcast.shoppingcart.model.CartItem;

/**
 * RecyclerView adapter rendering cart product cards with studio thumbnails, stepper, edit, and delete controls.
 */
public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    public interface OnCartItemActionListener {
        void onQuantityChange(CartItem item, int newQty);
        void onEdit(CartItem item);
        void onDelete(CartItem item);
    }

    private final List<CartItem> items = new ArrayList<>();
    private final OnCartItemActionListener listener;

    public CartAdapter(OnCartItemActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<CartItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @DrawableRes
    public static int drawableForImageKey(String imageKey) {
        if (CartItem.IMG_KEYBOARD.equals(imageKey)) {
            return R.drawable.prod_keyboard;
        }
        if (CartItem.IMG_HEADPHONES.equals(imageKey)) {
            return R.drawable.prod_headphones;
        }
        if (CartItem.IMG_BLUEBERRY.equals(imageKey)) {
            return R.drawable.prod_blueberry;
        }
        if (CartItem.IMG_THERMOS.equals(imageKey)) {
            return R.drawable.prod_thermos;
        }
        if (CartItem.IMG_MOUSEPAD.equals(imageKey)) {
            return R.drawable.prod_mousepad;
        }
        return R.drawable.prod_general;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartItem item = items.get(position);
        holder.ivThumb.setImageResource(drawableForImageKey(item.getImageKey()));
        holder.tvName.setText(item.getName());
        holder.tvCategory.setText(item.getCategory());
        holder.tvUnitPrice.setText(String.format(Locale.CHINA, "单价 ¥%.2f", item.getPrice()));
        holder.tvSubtotal.setText(String.format(Locale.CHINA, "小计 ¥%.2f", item.getSubtotal()));
        holder.tvQty.setText(String.valueOf(item.getQuantity()));
        applyCategoryBadgeTint(holder.tvCategory, item.getCategory());

        boolean canMinus = item.getQuantity() > 1;
        holder.btnMinus.setAlpha(canMinus ? 1.0f : 0.35f);
        holder.btnMinus.setOnClickListener(v -> {
            if (item.getQuantity() > 1) {
                listener.onQuantityChange(item, item.getQuantity() - 1);
            }
        });
        holder.btnPlus.setOnClickListener(v -> listener.onQuantityChange(item, item.getQuantity() + 1));
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(item));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(item));
        holder.itemView.setOnClickListener(v -> listener.onEdit(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private void applyCategoryBadgeTint(TextView badge, String category) {
        int bgColor;
        int fgColor;
        if (category.contains("果") || category.contains("生鲜") || category.contains("食品")) {
            bgColor = Color.parseColor("#DCFCE7");
            fgColor = Color.parseColor("#15803D");
        } else if (category.contains("影音") || category.contains("耳机")) {
            bgColor = Color.parseColor("#EDE9FE");
            fgColor = Color.parseColor("#6D28D9");
        } else if (category.contains("数码") || category.contains("电子")) {
            bgColor = Color.parseColor("#E0F2FE");
            fgColor = Color.parseColor("#0369A1");
        } else if (category.contains("办公")) {
            bgColor = Color.parseColor("#FFE4E6");
            fgColor = Color.parseColor("#BE123C");
        } else {
            bgColor = Color.parseColor("#FFF0E8");
            fgColor = Color.parseColor("#EA580C");
        }
        badge.setBackgroundTintList(ColorStateList.valueOf(bgColor));
        badge.setTextColor(fgColor);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivThumb;
        final TextView tvName;
        final TextView tvCategory;
        final TextView tvUnitPrice;
        final TextView tvSubtotal;
        final TextView tvQty;
        final TextView btnMinus;
        final TextView btnPlus;
        final View btnEdit;
        final View btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumb = itemView.findViewById(R.id.iv_product_thumb);
            tvName = itemView.findViewById(R.id.tv_item_name);
            tvCategory = itemView.findViewById(R.id.tv_item_category);
            tvUnitPrice = itemView.findViewById(R.id.tv_item_unit_price);
            tvSubtotal = itemView.findViewById(R.id.tv_item_subtotal);
            tvQty = itemView.findViewById(R.id.tv_item_qty);
            btnMinus = itemView.findViewById(R.id.btn_qty_minus);
            btnPlus = itemView.findViewById(R.id.btn_qty_plus);
            btnEdit = itemView.findViewById(R.id.btn_edit_item);
            btnDelete = itemView.findViewById(R.id.btn_delete_item);
        }
    }
}
