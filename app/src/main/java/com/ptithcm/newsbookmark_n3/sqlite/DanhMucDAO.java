package com.ptithcm.newsbookmark_n3.sqlite;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;

import com.ptithcm.newsbookmark_n3.model.DanhMuc;

import java.util.ArrayList;
import java.util.List;

public class DanhMucDAO {
    private final SQLiteDatabase db;
    public DanhMucDAO(Context context) {
        DbHelper dbHelper = new DbHelper(context);
        db = dbHelper.getWritableDatabase();
    }
    public long insert(String tenDanhMuc) {
        ContentValues values = new ContentValues();
        values.put("ten_danh_muc", tenDanhMuc);
        return db.insert("danh_muc", null, values); //xem lai
    }
    public int update(int id, String tenMoi) {
        ContentValues values = new ContentValues();
        values.put("ten_danh_muc", tenMoi);
        try {
            return db.update("danh_muc", values, "id=?", new String[]{String.valueOf(id)}); //xem lai
        } catch (android.database.sqlite.SQLiteConstraintException e) {
            return 0;
        }

    }
    public int delete(int id) {
        String[] arg = {String.valueOf(id)};
        db.delete("tin_da_luu", "danh_muc_id=?", arg);
        return db.delete("danh_muc", "id=?", arg); //xem lai
    }
    public List<DanhMuc> getAll() {
        List<DanhMuc> list = new ArrayList<>();
        Cursor c = db.rawQuery("SELECT id, ten_danh_muc FROM danh_muc ORDER BY id ASC", null);  //xem lai cursor
        while(c.moveToNext()){
            list.add(new DanhMuc(c.getInt(0), c.getString(1)));
        }
        c.close();  //xem lai
        return list;
    }
    public int countBaiBao(int danhMucId){
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM tin_da_luu WHERE danh_muc_id=? ",
                new String[]{String.valueOf(danhMucId)});   //xem lai
        int count = c.moveToFirst() ? c.getInt(0) : 0;  //xem lai
        c.close();
        return count;
    }
}
