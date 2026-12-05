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
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE danh_muc ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "ten_danh_muc TEXT NOT NULL CHECK(length(trim(ten_danh_muc)) > 0))");

        db.execSQL("CREATE TABLE tin_da_luu ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "tieu_de TEXT NOT NULL CHECK(length(trim(tieu_de)) > 0), "
                + "mo_ta TEXT, ngay_dang TEXT, link_anh TEXT, "
                + "link_bai_viet TEXT NOT NULL UNIQUE CHECK(length(trim(link_bai_viet)) > 0), "
                + "ngay_luu TEXT NOT NULL DEFAULT (datetime('now', 'localtime')), "
                + "ghi_chu_ca_nhan TEXT, danh_muc_id INTEGER NOT NULL, "
                + "FOREIGN KEY (danh_muc_id) REFERENCES danh_muc(id) ON DELETE RESTRICT)");

        db.execSQL("CREATE INDEX idx_tin_da_luu_danh_muc ON tin_da_luu(danh_muc_id)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Khi thay đổi schema, thêm migration ALTER TABLE để giữ các bài đã lưu.
        // Phiên bản 1 là schema đầu tiên, chưa có phiên bản cũ cần chuyển đổi.
        throw new IllegalStateException("Chưa có migration từ " + oldVersion + " đến " + newVersion);
    }
}
