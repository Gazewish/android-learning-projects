package com.example.listview;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.List;
import java.util.Map;

public class ListAdapter extends BaseAdapter {
    private Context context;
    private List<Map<String,Object>> dataList;

    public ListAdapter(Context context, List<Map<String, Object>> dataList) {
        this.context = context;
        this.dataList = dataList;
    }

    @Override
    public int getCount() {
        return dataList.size();
    }

    @Override
    public Object getItem(int position) {
        return dataList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if(convertView == null){
            convertView = LayoutInflater.from(context).inflate(R.layout.list_item,parent,false);
            holder = new ViewHolder();
            holder.iv = convertView.findViewById(R.id.iv_icon);
            holder.tv = convertView.findViewById(R.id.tv_text);
            convertView.setTag(holder);
        }else{
            holder = (ViewHolder) convertView.getTag();
        }
        Map<String,Object> map = dataList.get(position);
        holder.iv.setImageResource((Integer) map.get("icon"));
        holder.tv.setText((String) map.get("name"));
        return convertView;
    }

    static class ViewHolder{
        ImageView iv;
        TextView tv;
    }
}