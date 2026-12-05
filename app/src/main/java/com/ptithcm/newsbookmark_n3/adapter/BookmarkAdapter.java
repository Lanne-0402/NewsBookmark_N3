package com.ptithcm.newsbookmark_n3.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.ptithcm.newsbookmark_n3.R;
import com.ptithcm.newsbookmark_n3.model.BaiBao;
import com.squareup.picasso.Picasso;

import java.util.List;
import java.util.Map;

public class BookmarkAdapter extends BaseAdapter {
    private Context context;
    private List<BaiBao> baiBaoList;
    private Map<Integer, String> mapDanhMuc;
    private OnBookmarkActionListener listener;

    public BookmarkAdapter(Context context, List<BaiBao> baiBaoList, Map<Integer, String> mapDanhMuc, OnBookmarkActionListener listener) {
        this.context = context;
        this.baiBaoList = baiBaoList;
        this.mapDanhMuc = mapDanhMuc;
        this.listener = listener;
    }

    public interface OnBookmarkActionListener{
        void onSuaGhiChu(BaiBao baiBao);
        void onXoa(BaiBao baiBao);
    }

    @Override
    public int getCount() {
        return baiBaoList != null ? baiBaoList.size() : 0;
    }

    @Override
    public Object getItem(int i) {
        return baiBaoList.get(i);
    }

    @Override
    public long getItemId(int i) {
        return baiBaoList.get(i).getId();
    }

    @Override
    public View getView(int position, View view, ViewGroup viewGroup) {
        if (view == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_bookmark, viewGroup, false);
        }
        ImageView imgThumb = view.findViewById(R.id.imgThumb);
        TextView tvTieuDe = view.findViewById(R.id.tvTieuDe);
        TextView tvNgay = view.findViewById(R.id.tvNgay);
        TextView tvDanhMuc = view.findViewById(R.id.tvDanhMuc);
        TextView tvGhiChu = view.findViewById(R.id.tvGhiChu);
        Button btnSuaGhiChu = view.findViewById(R.id.btnSuaGhiChu);
        Button btnXoa = view.findViewById(R.id.btnXoa);
        BaiBao baiBao = baiBaoList.get(position);
        tvTieuDe.setText(baiBao.getTieuDe());
        String ngayHienThi = (baiBao.getNgayLuu() != null && !baiBao.getNgayLuu().trim().isEmpty()) ? baiBao.getNgayLuu() : baiBao.getNgayDang();
        tvNgay.setText(ngayHienThi);
        String tenDanhMuc = (mapDanhMuc != null) ? mapDanhMuc.get(baiBao.getDanhMucId()) : null;
        tvDanhMuc.setText(tenDanhMuc != null ? tenDanhMuc : "Chưa phân loại");
        if(baiBao.getGhiChuCaNhan() != null && !baiBao.getGhiChuCaNhan().trim().isEmpty()){
            tvGhiChu.setVisibility(View.VISIBLE);
            tvGhiChu.setText(baiBao.getGhiChuCaNhan());
        } else {
          tvGhiChu.setVisibility(View.GONE);
        }
        Picasso.get().cancelRequest(imgThumb);
        imgThumb.setImageResource(R.drawable.ic_news_placeholder);
        if(baiBao.getLinkAnh() != null && !baiBao.getLinkAnh().trim().isEmpty()){
            Picasso.get().load(baiBao.getLinkAnh())
                    .fit()
                    .centerCrop()
                    .placeholder(R.drawable.ic_news_placeholder)
                    .error(R.drawable.ic_news_placeholder)
                    .into(imgThumb);
        }
        btnSuaGhiChu.setOnClickListener(v -> {
            if(listener != null) listener.onSuaGhiChu(baiBao);
        });
        btnXoa.setOnClickListener(v -> {
            if(listener != null) listener.onXoa(baiBao);
        });

        return view;
    }
}
