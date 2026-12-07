package com.ptithcm.newsbookmark_n3.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import com.ptithcm.newsbookmark_n3.R;
import com.ptithcm.newsbookmark_n3.model.DanhMuc;
import com.ptithcm.newsbookmark_n3.sqlite.DanhMucDAO;

import java.util.List;

public class DanhMucAdapter extends BaseAdapter {
    public interface OnEditClickListener {
        void onEdit(DanhMuc danhMuc); //xem lai
    }
    private final Context context;
    private final List<DanhMuc> list;
    private final DanhMucDAO danhMucDAO;
    private final OnEditClickListener editListener; //xem lai
    public DanhMucAdapter(Context context, List<DanhMuc> list, DanhMucDAO dao, OnEditClickListener editListener){
        this.context = context;
        this.list = list;
        this.danhMucDAO = dao;
        this.editListener = editListener;
    }

    @Override
    public int getCount() {
        return list.size();
    }
    @Override
    public Object getItem(int position) {
        return list.get(position);
    }
    @Override
    public long getItemId(int position) {
        return list.get(position).getId();   //xem lai
    }
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_danh_muc, parent, false);
        }
        DanhMuc dm = list.get(position);
        TextView txtTen = convertView.findViewById(R.id.txtTenDanhMuc);
        TextView txtSoBai = convertView.findViewById(R.id.txtSoBaiViet);
        ImageButton btnSua = convertView.findViewById(R.id.btnSuaDanhMuc);

        txtTen.setText(dm.getTenDanhMuc());
        txtSoBai.setText(danhMucDAO.countBaiBao(dm.getId()) + " bài viết");
        btnSua.setFocusable(false);  //xem lai: tranh chan su kien LongClick cua ListView
        btnSua.setOnClickListener(v -> editListener.onEdit(dm)); //xem lai

        return convertView;
    }
}
