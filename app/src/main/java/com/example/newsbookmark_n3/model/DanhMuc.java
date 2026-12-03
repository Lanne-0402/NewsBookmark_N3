package com.example.newsbookmark_n3.model;

import androidx.annotation.NonNull;

public class DanhMuc {
    private int id;
    private String tenDanhMuc;

    public DanhMuc() {}
    public DanhMuc(int id, String tenDanhMuc) {
        this.id = id;
        this.tenDanhMuc = tenDanhMuc;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setTenDanhMuc(String tenDanhMuc) {
        this.tenDanhMuc = tenDanhMuc;
    }

    public int getId() {
        return id;
    }

    public String getTenDanhMuc() {
        return tenDanhMuc;
    }

    @Override
    public String toString() {
        return tenDanhMuc;
    }   //xem lai
}
