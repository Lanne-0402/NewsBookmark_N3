package com.ptithcm.newsbookmark_n3.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.ptithcm.newsbookmark_n3.R;
import com.ptithcm.newsbookmark_n3.model.BaiBao;
import com.squareup.picasso.Picasso;

import java.util.List;

public class NewsOnlineAdapter extends BaseAdapter {
    private final LayoutInflater inflater;
    private final List<BaiBao> newsList;

    public NewsOnlineAdapter(Context context, List<BaiBao> newsList) {
        this.inflater = LayoutInflater.from(context);
        this.newsList = newsList;
    }

    @Override
    public int getCount() { return newsList.size(); }

    @Override
    public BaiBao getItem(int position) { return newsList.get(position); }

    @Override
    public long getItemId(int position) { return position; }

    private static class ViewHolder {
        ImageView imgThumbnail;
        TextView txtTitle, txtDescription, txtPublished;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_news_online, parent, false);
            holder = new ViewHolder();
            holder.imgThumbnail = convertView.findViewById(R.id.imgThumbnail);
            holder.txtTitle = convertView.findViewById(R.id.txtTitle);
            holder.txtDescription = convertView.findViewById(R.id.txtDescription);
            holder.txtPublished = convertView.findViewById(R.id.txtPublished);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        BaiBao baiBao = getItem(position);
        holder.txtTitle.setText(baiBao.getTieuDe());
        holder.txtDescription.setText(baiBao.getMoTa());
        holder.txtDescription.setVisibility(baiBao.getMoTa() == null
                || baiBao.getMoTa().isEmpty() ? View.GONE : View.VISIBLE);
        holder.txtPublished.setText(baiBao.getNgayDang());
        Picasso.get().cancelRequest(holder.imgThumbnail);
        holder.imgThumbnail.setImageResource(R.drawable.ic_news_placeholder);
        if (baiBao.getLinkAnh() != null && !baiBao.getLinkAnh().isEmpty()) {
            Picasso.get().load(baiBao.getLinkAnh()).fit().centerCrop()
                    .placeholder(R.drawable.ic_news_placeholder)
                    .error(R.drawable.ic_news_placeholder).into(holder.imgThumbnail);
        }
        return convertView;
    }
}
