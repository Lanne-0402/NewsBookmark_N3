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
    private final Context context;
    private final List<BaiBao> newsList;

    public NewsOnlineAdapter(Context context, List<BaiBao> newsList) {
        this.context = context;
        this.newsList = newsList;
    }

    @Override
    public int getCount() { return newsList.size(); }

    @Override
    public BaiBao getItem(int position) { return newsList.get(position); }

    @Override
    public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_news_online, parent, false);
        }
            ImageView imgThumbnail = convertView.findViewById(R.id.imgThumbnail);
            TextView txtTitle = convertView.findViewById(R.id.txtTitle);
            TextView txtDescription = convertView.findViewById(R.id.txtDescription);
            TextView txtPublished = convertView.findViewById(R.id.txtPublished);

            BaiBao baiBao = getItem(position);
            txtTitle.setText(baiBao.getTieuDe());
            txtPublished.setText(baiBao.getNgayDang());

            if (baiBao.getMoTa() == null || baiBao.getMoTa().isEmpty()) {
                txtDescription.setVisibility(View.GONE);
            } else {
                txtDescription.setVisibility(View.VISIBLE);
                txtDescription.setText(baiBao.getMoTa());
            }

            Picasso.get().cancelRequest(imgThumbnail);
            imgThumbnail.setImageResource(R.drawable.ic_news_placeholder);
            if (baiBao.getLinkAnh() != null && !baiBao.getLinkAnh().isEmpty()) {
                Picasso.get().load(baiBao.getLinkAnh()).fit().centerCrop()
                        .placeholder(R.drawable.ic_news_placeholder)
                        .error(R.drawable.ic_news_placeholder).into(imgThumbnail);
            }
        return convertView;
    }
}
