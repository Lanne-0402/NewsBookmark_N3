package com.ptithcm.newsbookmark_n3.model;

import java.io.Serializable;

public class BaiBao implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final String EXTRA_BAI_BAO = "bai_bao";

    private int id;
    private String tieuDe = "";
    private String moTa = "";
    private String ngayDang = "";
    private String linkAnh = "";
    private String linkBaiViet = "";
    private String ngayLuu = "";
    private String ghiChu = "";
    private int danhMucId;

    public BaiBao() {
    }

    public BaiBao(String tieuDe, String moTa, String ngayDang,
                  String linkAnh, String linkBaiViet) {
        this.tieuDe = tieuDe;
        this.moTa = moTa;
        this.ngayDang = ngayDang;
        this.linkAnh = linkAnh;
        this.linkBaiViet = linkBaiViet;
    }

    // Giữ constructor đang được phần bookmark của nhóm sử dụng.
    public BaiBao(String tieuDe, String ngayDang, String linkAnh,
                  String linkBaiViet, String ghiChu, int danhMucId) {
        this(tieuDe, "", ngayDang, linkAnh, linkBaiViet);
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

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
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

    public String getNgayLuu() {
        return ngayLuu;
    }

    public void setNgayLuu(String ngayLuu) {
        this.ngayLuu = ngayLuu;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    // Nhánh toan/bookmark dùng tên này; cả hai cặp hàm cùng đọc/ghi một trường.
    public String getGhiChuCaNhan() {
        return ghiChu;
    }

    public void setGhiChuCaNhan(String ghiChuCaNhan) {
        this.ghiChu = ghiChuCaNhan;
    }

    public int getDanhMucId() {
        return danhMucId;
    }

    public void setDanhMucId(int danhMucId) {
        this.danhMucId = danhMucId;
    }
}
