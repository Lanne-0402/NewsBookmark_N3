package com.example.newsbookmark_n3.sqlite;


import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DbHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "NewsReader.db";
    private static final int DB_VERSION = 1;

    public DbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE danh_muc (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "ten_danh_muc TEXT NOT NULL UNIQUE)");
        db.execSQL("CREATE TABLE tin_da_luu(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "tieu_de TEXT NOT NULL, " +
                "ngay_dang TEXT, " +
                "link_anh TEXT, " +
                "link_bai_viet TEXT NOT NULL UNIQUE, " +
                "ghi_chu TEXT, " +
                "danh_muc_id INTEGER, " +
                "FOREIGN KEY (danh_muc_id) REFERENCES danh_muc(id))" );
        db.execSQL("INSERT INTO danh_muc(ten_danh_muc) VALUES ('Đọc sau'), ('Tin công nghệ'), ('Tài liệu')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS tin_da_luu");
        db.execSQL("DROP TABLE IF EXISTS danh_muc");
        onCreate(db);
    }
}
