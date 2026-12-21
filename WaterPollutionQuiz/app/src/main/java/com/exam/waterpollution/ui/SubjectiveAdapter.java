package com.exam.waterpollution.ui;

import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.exam.waterpollution.R;
import com.exam.waterpollution.model.Question;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 主观题（简答题 28 + 计算题 14 + 名词解释 31）直接展示完整解题过程适配器，支持可选遮挡背诵。
 */
public class SubjectiveAdapter extends RecyclerView.Adapter<SubjectiveAdapter.VH> {

    private final List<Question> items = new ArrayList<>();
    private final Set<String> unmaskedUids = new HashSet<>();
    private boolean globalMaskMode = false;

    public void submitData(List<Question> list, boolean maskMode) {
        this.items.clear();
        this.items.addAll(list);
        this.globalMaskMode = maskMode;
        this.unmaskedUids.clear();
        notifyDataSetChanged();
    }

    public void setGlobalMaskMode(boolean maskMode) {
        this.globalMaskMode = maskMode;
        this.unmaskedUids.clear();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_subjective_question, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Question q = items.get(position);
        holder.tvBadge.setText(q.getDisplayNumberLabel());

        if ("calc".equals(q.section)) {
            holder.tvBadge.setBackgroundResource(R.drawable.bg_badge_teal);
            holder.tvBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.teal_secondary_dark));
        } else if ("terms".equals(q.section)) {
            holder.tvBadge.setBackgroundResource(R.drawable.bg_badge_amber);
            holder.tvBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.amber_accent));
        } else {
            holder.tvBadge.setBackgroundResource(R.drawable.bg_badge_blue);
            holder.tvBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.ocean_primary_dark));
        }

        holder.tvStem.setText(q.number + ". " + q.stem);

        if ("calc".equals(q.section)) {
            holder.tvSummary.setVisibility(View.VISIBLE);
            holder.tvSummary.setText("【结果速览】 " + q.answerText);
        } else {
            holder.tvSummary.setVisibility(View.GONE);
        }

        holder.tvSteps.setText(q.explanation);
        // 若包含流程图框线符号，使用等宽字体保持流程图对齐美观
        if (q.explanation.contains("┌") || q.explanation.contains("──→")) {
            holder.tvSteps.setTypeface(Typeface.MONOSPACE);
        } else {
            holder.tvSteps.setTypeface(Typeface.SANS_SERIF);
        }

        boolean showSolution = !globalMaskMode || unmaskedUids.contains(q.uid);
        if (showSolution) {
            holder.layoutSolution.setVisibility(View.VISIBLE);
            holder.tvMaskBar.setVisibility(View.GONE);
            holder.tvToggleHint.setText(globalMaskMode ? "点击收起" : "完整解题过程");
        } else {
            holder.layoutSolution.setVisibility(View.GONE);
            holder.tvMaskBar.setVisibility(View.VISIBLE);
            holder.tvToggleHint.setText("自测遮挡中");
        }

        View.OnClickListener toggleClick = v -> {
            if (!globalMaskMode) return;
            if (unmaskedUids.contains(q.uid)) {
                unmaskedUids.remove(q.uid);
            } else {
                unmaskedUids.add(q.uid);
            }
            notifyItemChanged(holder.getAdapterPosition());
        };
        holder.tvMaskBar.setOnClickListener(toggleClick);
        holder.itemView.setOnClickListener(toggleClick);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvBadge;
        final TextView tvToggleHint;
        final TextView tvStem;
        final TextView tvMaskBar;
        final LinearLayout layoutSolution;
        final TextView tvSummary;
        final TextView tvSteps;

        VH(@NonNull View itemView) {
            super(itemView);
            tvBadge = itemView.findViewById(R.id.tv_subj_badge);
            tvToggleHint = itemView.findViewById(R.id.tv_subj_toggle_hint);
            tvStem = itemView.findViewById(R.id.tv_subj_stem);
            tvMaskBar = itemView.findViewById(R.id.tv_subj_mask_bar);
            layoutSolution = itemView.findViewById(R.id.layout_subj_solution);
            tvSummary = itemView.findViewById(R.id.tv_subj_summary);
            tvSteps = itemView.findViewById(R.id.tv_subj_steps);
        }
    }
}
