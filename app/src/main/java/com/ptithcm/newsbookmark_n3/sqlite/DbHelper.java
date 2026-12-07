package com.ptithcm.newsbookmark_n3.sqlite;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DbHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "NewsDatabase.db";
    public static final int DB_VERSION = 1;

    public static final String TABLE_DANH_MUC = "danh_muc";
    public static final String TABLE_TIN_DA_LUU = "tin_da_luu";
    public static final String COL_ID = "id";
    public static final String COL_TEN_DANH_MUC = "ten_danh_muc";
    public static final String COL_TIEU_DE = "tieu_de";
    public static final String COL_MO_TA = "mo_ta";
    public static final String COL_NGAY_DANG = "ngay_dang";
    public static final String COL_LINK_ANH = "link_anh";
    public static final String COL_LINK_BAI_VIET = "link_bai_viet";
    public static final String COL_NGAY_LUU = "ngay_luu";
    public static final String COL_GHI_CHU = "ghi_chu_ca_nhan";
    public static final String COL_DANH_MUC_ID = "danh_muc_id";
    public static final String NGAY_LUU_FORMAT = "yyyy-MM-dd HH:mm:ss";

    public DbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sqlDanhMuc = "CREATE TABLE " + TABLE_DANH_MUC + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TEN_DANH_MUC + " TEXT NOT NULL UNIQUE)";

        String sqlTinDaLuu = "CREATE TABLE " + TABLE_TIN_DA_LUU + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TIEU_DE + " TEXT NOT NULL, "
                + COL_MO_TA + " TEXT, "
                + COL_NGAY_DANG + " TEXT, "
                + COL_LINK_ANH + " TEXT, "
                + COL_LINK_BAI_VIET + " TEXT NOT NULL UNIQUE, "
                + COL_NGAY_LUU + " TEXT DEFAULT (datetime('now', 'localtime')), "
                + COL_GHI_CHU + " TEXT, "
                + COL_DANH_MUC_ID + " INTEGER NOT NULL, "
                + "FOREIGN KEY (" + COL_DANH_MUC_ID + ") REFERENCES " + TABLE_DANH_MUC + "(" + COL_ID + "))";

        db.execSQL(sqlDanhMuc);
        db.execSQL(sqlTinDaLuu);

        db.execSQL("INSERT INTO " +TABLE_DANH_MUC + "(" + COL_TEN_DANH_MUC + ")" + "VALUES ('Đọc sau'), ('Tin công nghệ'), ('Tài liệu học tập')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TIN_DA_LUU);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DANH_MUC);
        onCreate(db);
    }
}
