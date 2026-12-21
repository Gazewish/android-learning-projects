package com.exam.waterpollution.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.exam.waterpollution.R;
import com.exam.waterpollution.model.OptionItem;
import com.exam.waterpollution.model.Question;
import com.exam.waterpollution.model.QuestionRecord;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class WrongQuestionAdapter extends RecyclerView.Adapter<WrongQuestionAdapter.VH> {

    public interface OnRemoveClickListener {
        void onRemove(Question question);
    }

    private final List<Question> items = new ArrayList<>();
    private Map<String, QuestionRecord> recordsMap;
    private final OnRemoveClickListener removeListener;

    public WrongQuestionAdapter(OnRemoveClickListener removeListener) {
        this.removeListener = removeListener;
    }

    public void submitData(List<Question> list, Map<String, QuestionRecord> recordsMap) {
        this.items.clear();
        this.items.addAll(list);
        this.recordsMap = recordsMap;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_wrong_question, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Question q = items.get(position);
        QuestionRecord rec = recordsMap != null ? recordsMap.get(q.uid) : null;

        holder.tvBadge.setText(q.getDisplayNumberLabel());
        int wrongTimes = (rec != null && rec.wrongCount > 0) ? rec.wrongCount : 1;
        holder.tvTimes.setText(String.format(Locale.CHINA, "错 %d 次", wrongTimes));
        holder.tvStem.setText(q.stem);

        if (!q.options.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < q.options.size(); i++) {
                OptionItem o = q.options.get(i);
                sb.append(o.key).append(". ").append(o.text);
                if (i < q.options.size() - 1) sb.append("\n");
            }
            holder.tvOptions.setText(sb.toString());
            holder.tvOptions.setVisibility(View.VISIBLE);
        } else {
            holder.tvOptions.setVisibility(View.GONE);
        }

        holder.tvAnswer.setText("【标准答案】 " + q.answerText);
        holder.tvExp.setText("【解析】 " + q.explanation);
        holder.btnRemove.setOnClickListener(v -> {
            if (removeListener != null) {
                removeListener.onRemove(q);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvBadge;
        final TextView tvTimes;
        final TextView btnRemove;
        final TextView tvStem;
        final TextView tvOptions;
        final TextView tvAnswer;
        final TextView tvExp;

        VH(@NonNull View itemView) {
            super(itemView);
            tvBadge = itemView.findViewById(R.id.tv_wrong_item_badge);
            tvTimes = itemView.findViewById(R.id.tv_wrong_item_times);
            btnRemove = itemView.findViewById(R.id.btn_remove_wrong_item);
            tvStem = itemView.findViewById(R.id.tv_wrong_item_stem);
            tvOptions = itemView.findViewById(R.id.tv_wrong_item_options);
            tvAnswer = itemView.findViewById(R.id.tv_wrong_item_answer);
            tvExp = itemView.findViewById(R.id.tv_wrong_item_exp);
        }
    }
}
