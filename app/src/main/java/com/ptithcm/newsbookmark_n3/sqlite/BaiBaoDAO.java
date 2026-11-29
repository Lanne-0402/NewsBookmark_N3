package com.ptithcm.newsbookmark_n3.sqlite;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ptithcm.newsbookmark_n3.model.BaiBao;

import java.util.ArrayList;
import java.util.List;

public class BaiBaoDAO {
    private SQLiteDatabase db;

    public BaiBaoDAO(Context context){
        DbHelper dbHelper = new DbHelper(context);
        this.db = dbHelper.getWritableDatabase();
    }

    public long insert(BaiBao baiBao){
        ContentValues values = new ContentValues();
        values.put("tieu_de", baiBao.getTieuDe());
        values.put("ngay_dang", baiBao.getNgayDang());
        values.put("link_bai_viet", baiBao.getLinkBaiViet());
        values.put("link_anh", baiBao.getLinkAnh());
        values.put("ghi_chu_ca_nhan", baiBao.getGhiChuCaNhan());
        values.put("danh_muc_id", baiBao.getDanhMucId());
        return db.insert("tin_da_luu", null, values);
    }

    public int updateGhiChu(int id, String ghiChuMoi, int danhMucIdMoi){
        ContentValues values = new ContentValues();
        values.put("ghi_chu_ca_nhan", ghiChuMoi);
        values.put("danh_muc_id", danhMucIdMoi);
        return db.update("tin_da_luu", values, "id = ? ", new String[]{String.valueOf(id)});
    }

    public int delete(int id){
        return db.delete("tin_da_luu", "id = ?", new String[]{String.valueOf(id)});
    }

    public boolean checkTonTai(String linkBaiViet){
        if(linkBaiViet == null) return false;
        Cursor cursor = db.rawQuery("SELECT id FROM tin_da_luu WHERE link_bai_viet = ?", new String[]{linkBaiViet});
        boolean tonTai = cursor.moveToFirst();
        cursor.close();
        return tonTai;
    }

    private List<BaiBao> get(String sql, String... selectionArgs) {
        List<BaiBao> list = new ArrayList<>();
        Cursor cursor = db.rawQuery(sql, selectionArgs);
        int idIndex = cursor.getColumnIndex("id");
        int tieuDeIndex = cursor.getColumnIndex("tieu_de");
        int ngayDangIndex = cursor.getColumnIndex("ngay_dang");
        int linkAnhIndex = cursor.getColumnIndex("link_anh");
        int linkBaiVietIndex = cursor.getColumnIndex("link_bai_viet");
        int ghiChuCaNhanIndex = cursor.getColumnIndex("ghi_chu_ca_nhan");
        int danhMucIdIndex = cursor.getColumnIndex("danh_muc_id");

        while (cursor.moveToNext()){
            BaiBao baiBao = new BaiBao();
            baiBao.setId(cursor.getInt(idIndex));
            baiBao.setTieuDe(cursor.getString(tieuDeIndex));
            baiBao.setNgayDang(cursor.getString(ngayDangIndex));
            baiBao.setLinkBaiViet(cursor.getString(linkBaiVietIndex));
            baiBao.setLinkAnh(cursor.getString(linkAnhIndex));
            baiBao.setGhiChuCaNhan(cursor.getString(ghiChuCaNhanIndex));
            baiBao.setDanhMucId(cursor.getInt(danhMucIdIndex));
            list.add(baiBao);
        }
        cursor.close();
        return list;
    }

    public List<BaiBao> getAll() {
        String sql = "SELECT * FROM tin_da_luu ORDER BY id DESC";
        return get(sql);
    }

    public List<BaiBao> getByDanhMuc(int danhMucId) {
        String sql = "SELECT * FROM tin_da_luu WHERE danh_muc_id = ? ORDER BY id DESC";
        return get(sql, String.valueOf(danhMucId));
    }

    public List<BaiBao> searchByKeyword(String keyword) {
        String key = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String sql = "SELECT * FROM tin_da_luu WHERE tieu_de LIKE ? OR ghi_chu_ca_nhan LIKE ? ORDER BY id DESC";
        return get(sql, key, key);
    }
}
