package com.ptithcm.newsbookmark_n3;

import static org.junit.Assert.assertEquals;

import com.ptithcm.newsbookmark_n3.model.BaiBao;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class BaiBaoTest {
    @Test
    public void bookmarkConstructorAndBothNoteNamesShareTheSameData() {
        BaiBao article = new BaiBao("Tin đã lưu", "2026-12-03", "",
                "https://vnexpress.net/a.html", "Ghi chú ban đầu", 3);
        assertEquals("Ghi chú ban đầu", article.getGhiChuCaNhan());
        assertEquals("", article.getMoTa());
        article.setGhiChuCaNhan("Toàn cập nhật");
        assertEquals("Toàn cập nhật", article.getGhiChu());
        article.setGhiChu("Lan cập nhật");
        assertEquals("Lan cập nhật", article.getGhiChuCaNhan());
        assertEquals(3, article.getDanhMucId());
    }

    @Test
    public void sharedArticleSurvivesSerializationForDetailIntent() throws Exception {
        BaiBao article = new BaiBao("Tin mới", "Tóm tắt", "2026-12-03 08:00:00",
                "https://example.com/image.jpg", "https://vnexpress.net/a.html");
        article.setId(12);
        article.setDanhMucId(3);
        article.setGhiChu("Đọc lại cuối tuần");
        article.setNgayLuu("2026-12-03 09:00:00");

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            output.writeObject(article);
        }
        BaiBao restored;
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            restored = (BaiBao) input.readObject();
        }
        assertEquals(article.getTieuDe(), restored.getTieuDe());
        assertEquals(article.getMoTa(), restored.getMoTa());
        assertEquals(article.getNgayDang(), restored.getNgayDang());
        assertEquals(article.getLinkAnh(), restored.getLinkAnh());
        assertEquals(article.getLinkBaiViet(), restored.getLinkBaiViet());
        assertEquals(article.getNgayLuu(), restored.getNgayLuu());
        assertEquals(article.getGhiChu(), restored.getGhiChu());
        assertEquals(article.getId(), restored.getId());
        assertEquals(article.getDanhMucId(), restored.getDanhMucId());
    }
}
