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
        values.put(DbHelper.COL_TIEU_DE, baiBao.getTieuDe());
        values.put(DbHelper.COL_NGAY_DANG, baiBao.getNgayDang());
        values.put(DbHelper.COL_LINK_BAI_VIET, baiBao.getLinkBaiViet());
        values.put(DbHelper.COL_LINK_ANH, baiBao.getLinkAnh());
        values.put(DbHelper.COL_GHI_CHU, baiBao.getGhiChuCaNhan());
        values.put(DbHelper.COL_DANH_MUC_ID, baiBao.getDanhMucId());
        values.put(DbHelper.COL_MO_TA, baiBao.getMoTa());
        if(baiBao.getNgayLuu() != null && !baiBao.getNgayLuu().trim().isEmpty()){
            values.put(DbHelper.COL_NGAY_LUU, baiBao.getNgayLuu().trim());
        }
        return db.insert(DbHelper.TABLE_TIN_DA_LUU, null, values);
    }

    public int updateGhiChu(int id, String ghiChuMoi, int danhMucIdMoi){
        ContentValues values = new ContentValues();
        values.put(DbHelper.COL_GHI_CHU, ghiChuMoi);
        values.put(DbHelper.COL_DANH_MUC_ID, danhMucIdMoi);
        return db.update(DbHelper.TABLE_TIN_DA_LUU, values, DbHelper.COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public int delete(int id){
        return db.delete(DbHelper.TABLE_TIN_DA_LUU, DbHelper.COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public boolean checkTonTai(String linkBaiViet){
        if(linkBaiViet == null) return false;
        Cursor cursor = db.rawQuery("SELECT " + DbHelper.COL_ID + " FROM " + DbHelper.TABLE_TIN_DA_LUU + " WHERE " + DbHelper.COL_LINK_BAI_VIET + " = ?", new String[]{linkBaiViet});
        boolean tonTai = cursor.moveToFirst();
        cursor.close();
        return tonTai;
    }

    private List<BaiBao> get(String sql, String... selectionArgs) {
        List<BaiBao> list = new ArrayList<>();
        Cursor cursor = db.rawQuery(sql, selectionArgs);
        int idIndex = cursor.getColumnIndex(DbHelper.COL_ID);
        int tieuDeIndex = cursor.getColumnIndex(DbHelper.COL_TIEU_DE);
        int ngayDangIndex = cursor.getColumnIndex(DbHelper.COL_NGAY_DANG);
        int linkAnhIndex = cursor.getColumnIndex(DbHelper.COL_LINK_ANH);
        int linkBaiVietIndex = cursor.getColumnIndex(DbHelper.COL_LINK_BAI_VIET);
        int ghiChuCaNhanIndex = cursor.getColumnIndex(DbHelper.COL_GHI_CHU);
        int danhMucIdIndex = cursor.getColumnIndex(DbHelper.COL_DANH_MUC_ID);
        int moTaIndex = cursor.getColumnIndex(DbHelper.COL_MO_TA);
        int ngayLuuIndex = cursor.getColumnIndex(DbHelper.COL_NGAY_LUU);

        while (cursor.moveToNext()){
            BaiBao baiBao = new BaiBao();
            baiBao.setId(cursor.getInt(idIndex));
            baiBao.setTieuDe(cursor.getString(tieuDeIndex));
            baiBao.setNgayDang(cursor.getString(ngayDangIndex));
            baiBao.setLinkBaiViet(cursor.getString(linkBaiVietIndex));
            baiBao.setLinkAnh(cursor.getString(linkAnhIndex));
            baiBao.setGhiChuCaNhan(cursor.getString(ghiChuCaNhanIndex));
            baiBao.setDanhMucId(cursor.getInt(danhMucIdIndex));
            baiBao.setMoTa(cursor.getString(moTaIndex));
            baiBao.setNgayLuu(cursor.getString(ngayLuuIndex));
            list.add(baiBao);
        }
        cursor.close();
        return list;
    }

    public List<BaiBao> getAll() {
        String sql = "SELECT * FROM " + DbHelper.TABLE_TIN_DA_LUU + " ORDER BY " + DbHelper.COL_ID + " DESC";
        return get(sql);
    }

    public List<BaiBao> getByDanhMuc(int danhMucId) {
        String sql = "SELECT * FROM " + DbHelper.TABLE_TIN_DA_LUU + " WHERE " + DbHelper.COL_DANH_MUC_ID + " = ? ORDER BY " + DbHelper.COL_ID + " DESC";
        return get(sql, String.valueOf(danhMucId));
    }

    public List<BaiBao> searchByKeyword(String keyword) {
        String key = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String sql = "SELECT * FROM " + DbHelper.TABLE_TIN_DA_LUU + " WHERE " + DbHelper.COL_TIEU_DE + " LIKE ? OR " + DbHelper.COL_GHI_CHU + " LIKE ? ORDER BY " + DbHelper.COL_ID + " DESC";
        return get(sql, key, key);
    }

    public List<BaiBao> searchByDanhMucAndKeyword(int danhMucId, String keyword) {
        String key = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String sql = "SELECT * FROM " + DbHelper.TABLE_TIN_DA_LUU
                + " WHERE " + DbHelper.COL_DANH_MUC_ID + " = ?"
                + " AND (" + DbHelper.COL_TIEU_DE + " LIKE ? OR " + DbHelper.COL_GHI_CHU + " LIKE ?)"
                + " ORDER BY " + DbHelper.COL_ID + " DESC";
        return get(sql, String.valueOf(danhMucId), key, key);
    }
}
