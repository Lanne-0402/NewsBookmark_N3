package com.ptithcm.newsbookmark_n3.model;

import java.io.Serializable;

public class BaiBao implements Serializable {
    private int id;
    private String tieuDe, ngayDang, linkAnh, linkBaiViet, ghiChu;
    private int danhMucId;

    public BaiBao(){}

    public BaiBao(String tieuDe, String ngayDang, String linkAnh, String linkBaiViet, String ghiChu, int danhMucId) {
        this.tieuDe = tieuDe;
        this.ngayDang = ngayDang;
        this.linkAnh = linkAnh;
        this.linkBaiViet = linkBaiViet;
        this.ghiChu = ghiChu;
        this.danhMucId = danhMucId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTieuDe() {
        return tieuDe;
    }

    public void setTieuDe(String tieuDe) {
        this.tieuDe = tieuDe;
    }

    public String getNgayDang() {
        return ngayDang;
    }

    public void setNgayDang(String ngayDang) {
        this.ngayDang = ngayDang;
    }

    public String getLinkAnh() {
        return linkAnh;
    }

    public void setLinkAnh(String linkAnh) {
        this.linkAnh = linkAnh;
    }

    public String getLinkBaiViet() {
        return linkBaiViet;
    }

    public void setLinkBaiViet(String linkBaiViet) {
        this.linkBaiViet = linkBaiViet;
    }

    public String getGhiChuCaNhan() {
        return ghiChu;
    }

    public void setGhiChuCaNhan(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public int getDanhMucId() {
        return danhMucId;
    }

    public void setDanhMucId(int danhMucId) {
        this.danhMucId = danhMucId;
    }
}
