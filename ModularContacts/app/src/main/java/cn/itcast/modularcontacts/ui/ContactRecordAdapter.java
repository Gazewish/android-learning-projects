package cn.itcast.modularcontacts.ui;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import cn.itcast.modularcontacts.R;
import cn.itcast.modularcontacts.model.ContactRecord;

/**
 * Adapter rendering modular contact summary cards or single-table records.
 */
public class ContactRecordAdapter extends RecyclerView.Adapter<ContactRecordAdapter.ViewHolder> {

    private static final int[][] AVATAR_PALETTE = new int[][]{
            {Color.parseColor("#DBEAFE"), Color.parseColor("#1D4ED8")},
            {Color.parseColor("#CCFBF1"), Color.parseColor("#0F766E")},
            {Color.parseColor("#EDE9FE"), Color.parseColor("#6D28D9")},
            {Color.parseColor("#FEF3C7"), Color.parseColor("#B45309")},
            {Color.parseColor("#FFE4E6"), Color.parseColor("#BE123C")}
    };

    private final List<ContactRecord> records = new ArrayList<>();

    public void submitList(List<ContactRecord> newRecords) {
        records.clear();
        if (newRecords != null) {
            records.addAll(newRecords);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_contact_record, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ContactRecord record = records.get(position);
        holder.tvPrimaryTitle.setText(record.getPrimaryTitle());
        holder.tvIdBadge.setText(record.getBadgeText());
        holder.tvSubtitle.setText(record.getSubtitle());

        String title = record.getPrimaryTitle();
        String initial = (title == null || title.isEmpty()) ? "联" : title.substring(0, 1);
        if (record.getRowType() == ContactRecord.RowType.PHONE_TABLE) {
            initial = "话";
        } else if (record.getRowType() == ContactRecord.RowType.NOTE_TABLE) {
            initial = "注";
        }
        holder.tvAvatar.setText(initial);

        int paletteIdx = (int) (Math.abs(record.getContactId()) % AVATAR_PALETTE.length);
        holder.tvAvatar.setBackgroundTintList(ColorStateList.valueOf(AVATAR_PALETTE[paletteIdx][0]));
        holder.tvAvatar.setTextColor(AVATAR_PALETTE[paletteIdx][1]);

        holder.layoutPhoneRows.removeAllViews();
        List<String> phones = record.getPhoneLines();
        if (phones.isEmpty()) {
            holder.layoutPhoneRows.setVisibility(View.GONE);
        } else {
            holder.layoutPhoneRows.setVisibility(View.VISIBLE);
            for (String phoneLine : phones) {
                holder.layoutPhoneRows.addView(buildPhoneRow(holder.itemView, phoneLine));
            }
        }

        String extra = record.getExtraText();
        if (extra == null || extra.trim().isEmpty()) {
            holder.tvExtraInfo.setVisibility(View.GONE);
        } else {
            holder.tvExtraInfo.setVisibility(View.VISIBLE);
            holder.tvExtraInfo.setText(extra);
        }
    }

    private View buildPhoneRow(View parentView, String phoneText) {
        LinearLayout row = new LinearLayout(parentView.getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = dp(parentView, 4);
        row.setLayoutParams(rowLp);

        ImageView icon = new ImageView(parentView.getContext());
        icon.setImageResource(R.drawable.ic_phone);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                dp(parentView, 15), dp(parentView, 15));
        icon.setLayoutParams(iconLp);

        TextView tv = new TextView(parentView.getContext());
        tv.setText(phoneText);
        tv.setTextColor(Color.parseColor("#0F172A"));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        LinearLayout.LayoutParams tvLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tvLp.setMarginStart(dp(parentView, 6));
        tv.setLayoutParams(tvLp);

        row.addView(icon);
        row.addView(tv);
        return row;
    }

    private int dp(View v, int dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, v.getResources().getDisplayMetrics());
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvAvatar;
        final TextView tvPrimaryTitle;
        final TextView tvIdBadge;
        final TextView tvSubtitle;
        final LinearLayout layoutPhoneRows;
        final TextView tvExtraInfo;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAvatar = itemView.findViewById(R.id.tv_avatar_circle);
            tvPrimaryTitle = itemView.findViewById(R.id.tv_primary_title);
            tvIdBadge = itemView.findViewById(R.id.tv_id_badge);
            tvSubtitle = itemView.findViewById(R.id.tv_subtitle);
            layoutPhoneRows = itemView.findViewById(R.id.layout_phone_rows);
            tvExtraInfo = itemView.findViewById(R.id.tv_extra_info);
        }
    }
}
