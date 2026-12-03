package com.example.meituanmenu;

import android.graphics.Typeface;
import android.util.SparseIntArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meituanmenu.databinding.ItemCategoryBinding;

import java.util.List;

/** 左侧商品分类菜单适配器 */
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.VH> {

    public interface OnCategoryClickListener {
        void onCategoryClick(int position);
    }

    private final List<MenuModels.Category> categories;
    private final OnCategoryClickListener listener;
    private final SparseIntArray categoryCounts = new SparseIntArray();
    private int selectedPosition = 0;

    public CategoryAdapter(List<MenuModels.Category> categories, OnCategoryClickListener listener) {
        this.categories = categories;
        this.listener = listener;
    }

    public void setSelectedPosition(int position) {
        if (position == selectedPosition || position < 0 || position >= categories.size()) {
            return;
        }
        int prev = selectedPosition;
        selectedPosition = position;
        notifyItemChanged(prev);
        notifyItemChanged(selectedPosition);
    }

    public int getSelectedPosition() {
        return selectedPosition;
    }

    public void updateCategoryCounts(SparseIntArray counts) {
        categoryCounts.clear();
        for (int i = 0; i < counts.size(); i++) {
            categoryCounts.put(counts.keyAt(i), counts.valueAt(i));
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCategoryBinding binding = ItemCategoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        MenuModels.Category cat = categories.get(position);
        boolean selected = (position == selectedPosition);

        holder.binding.tvCatName.setText(cat.name);
        holder.binding.tvCatName.setTypeface(null, selected ? Typeface.BOLD : Typeface.NORMAL);
        holder.binding.tvCatName.setTextColor(ContextCompat.getColor(
                holder.itemView.getContext(),
                selected ? R.color.text_primary : R.color.text_secondary));
        holder.binding.catRoot.setBackgroundColor(ContextCompat.getColor(
                holder.itemView.getContext(),
                selected ? R.color.white : R.color.bg_category));
        holder.binding.viewCatBar.setVisibility(selected ? View.VISIBLE : View.INVISIBLE);

        if (cat.iconRes != 0) {
            holder.binding.ivCatIcon.setVisibility(View.VISIBLE);
            holder.binding.ivCatIcon.setImageResource(cat.iconRes);
        } else {
            holder.binding.ivCatIcon.setVisibility(View.GONE);
        }

        int count = categoryCounts.get(cat.id, 0);
        if (count > 0) {
            holder.binding.tvCatBadge.setVisibility(View.VISIBLE);
            holder.binding.tvCatBadge.setText(String.valueOf(count));
        } else {
            holder.binding.tvCatBadge.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            setSelectedPosition(position);
            if (listener != null) {
                listener.onCategoryClick(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemCategoryBinding binding;

        VH(ItemCategoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
