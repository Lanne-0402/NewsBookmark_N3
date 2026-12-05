package com.ptithcm.newsbookmark_n3;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.ptithcm.newsbookmark_n3.sqlite.DbHelper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class DbHelperTest {
    private SQLiteDatabase db;
    private DbHelper helper;

    @Before
    public void createInMemoryDatabase() {
        helper = new DbHelper(InstrumentationRegistry.getInstrumentation().getTargetContext());
        db = SQLiteDatabase.create(null);
        helper.onConfigure(db);
        helper.onCreate(db);
    }

    @After
    public void closeDatabase() {
        db.close();
        helper.close();
    }

    @Test
    public void requiresExistingCategoryAndPreventsDuplicateLinks() {
        long categoryId = insertCategory("Đọc cuối tuần");
        ContentValues article = article(categoryId);
        assertTrue(db.insertOrThrow(DbHelper.TABLE_TIN_DA_LUU, null, article) > 0);
        assertThrows(SQLiteConstraintException.class,
                () -> db.insertOrThrow(DbHelper.TABLE_TIN_DA_LUU, null, article));

        article.put(DbHelper.COL_LINK_BAI_VIET, "https://vnexpress.net/b.html");
        article.put(DbHelper.COL_DANH_MUC_ID, categoryId + 100);
        assertThrows(SQLiteConstraintException.class,
                () -> db.insertOrThrow(DbHelper.TABLE_TIN_DA_LUU, null, article));
    }

    @Test
    public void categoryWithArticlesCannotBeDeletedAndNotesCanBeUpdated() {
        long categoryId = insertCategory("Tin công nghệ");
        long articleId = db.insertOrThrow(DbHelper.TABLE_TIN_DA_LUU, null, article(categoryId));
        assertThrows(SQLiteConstraintException.class, () -> db.delete(DbHelper.TABLE_DANH_MUC,
                "id = ?", new String[]{String.valueOf(categoryId)}));

        long newCategoryId = insertCategory("Tài liệu học tập");
        ContentValues changes = new ContentValues();
        changes.put(DbHelper.COL_GHI_CHU, "Đọc để chuẩn bị bài thuyết trình");
        changes.put(DbHelper.COL_DANH_MUC_ID, newCategoryId);
        assertEquals(1, db.update(DbHelper.TABLE_TIN_DA_LUU, changes,
                "id = ?", new String[]{String.valueOf(articleId)}));
        assertEquals(1, db.delete(DbHelper.TABLE_DANH_MUC,
                "id = ?", new String[]{String.valueOf(categoryId)}));

        try (Cursor cursor = db.rawQuery("SELECT * FROM tin_da_luu WHERE danh_muc_id = ?",
                new String[]{String.valueOf(newCategoryId)})) {
            assertTrue(cursor.moveToFirst());
            assertEquals("Đọc để chuẩn bị bài thuyết trình",
                    cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.COL_GHI_CHU)));
            assertTrue(cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.COL_NGAY_LUU))
                    .matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));
            assertEquals("Tóm tắt bài viết",
                    cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.COL_MO_TA)));
        }
    }

    @Test
    public void rejectsBlankNamesAndArticlesWithoutCategory() {
        ContentValues category = new ContentValues();
        category.put(DbHelper.COL_TEN_DANH_MUC, "   ");
        assertThrows(SQLiteConstraintException.class,
                () -> db.insertOrThrow(DbHelper.TABLE_DANH_MUC, null, category));
        ContentValues article = article(insertCategory("Đọc sau"));
        article.remove(DbHelper.COL_DANH_MUC_ID);
        assertThrows(SQLiteConstraintException.class,
                () -> db.insertOrThrow(DbHelper.TABLE_TIN_DA_LUU, null, article));
    }

    private long insertCategory(String name) {
        ContentValues values = new ContentValues();
        values.put(DbHelper.COL_TEN_DANH_MUC, name);
        return db.insertOrThrow(DbHelper.TABLE_DANH_MUC, null, values);
    }

    private ContentValues article(long categoryId) {
        ContentValues values = new ContentValues();
        values.put(DbHelper.COL_TIEU_DE, "Bài báo mẫu");
        values.put(DbHelper.COL_MO_TA, "Tóm tắt bài viết");
        values.put(DbHelper.COL_LINK_BAI_VIET, "https://vnexpress.net/a.html");
        values.put(DbHelper.COL_DANH_MUC_ID, categoryId);
        return values;
    }
}
