package com.ptithcm.newsbookmark_n3;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertThrows;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.ptithcm.newsbookmark_n3.helper.NewsParser;
import com.ptithcm.newsbookmark_n3.model.BaiBao;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class NewsParserTest {
    @Test
    public void parsesHtmlSummaryAndThumbnail() throws Exception {
        JSONObject item = new JSONObject()
                .put("title", "Tin &amp; công nghệ")
                .put("link", "https://vnexpress.net/tin-moi-123.html")
                .put("pubDate", "2026-12-03 10:30:00")
                .put("thumbnail", "//i1-vnexpress.vnecdn.net/photo.jpg")
                .put("description", "<p>Tóm tắt <b>bài viết</b> &amp; thông tin.</p>");
        List<BaiBao> articles = NewsParser.parse(response(new JSONArray().put(item)));

        assertEquals(1, articles.size());
        BaiBao article = articles.get(0);
        assertEquals("Tin & công nghệ", article.getTieuDe());
        assertEquals("Tóm tắt bài viết & thông tin.", article.getMoTa());
        assertEquals("https://i1-vnexpress.vnecdn.net/photo.jpg", article.getLinkAnh());
        assertEquals("2026-12-03 10:30:00", article.getNgayDang());
        assertEquals(0, article.getId());
        assertEquals(0, article.getDanhMucId());
    }

    @Test
    public void skipsInvalidArticlesButKeepsArticleWithoutOptionalFields() throws Exception {
        JSONArray items = new JSONArray()
                .put(JSONObject.NULL)
                .put(new JSONObject().put("title", "No link"))
                .put(new JSONObject().put("title", "Unsafe").put("link", "javascript:alert(1)"))
                .put(new JSONObject().put("title", "Valid").put("link", "https://vnexpress.net/a.html"));
        List<BaiBao> articles = NewsParser.parse(response(items));
        assertEquals(1, articles.size());
        assertEquals("", articles.get(0).getMoTa());
        assertEquals("", articles.get(0).getLinkAnh());
    }

    @Test
    public void handlesEmptyFeedAndRejectsApiErrors() throws Exception {
        assertTrue(NewsParser.parse(response(new JSONArray())).isEmpty());
        assertThrows(JSONException.class, () -> NewsParser.parse(
                new JSONObject().put("status", "error").put("message", "Rate limit")));
        assertThrows(JSONException.class, () -> NewsParser.parse(
                new JSONObject().put("status", "ok")));
    }

    @Test
    public void readsEnclosureLinkWhenThumbnailIsMissing() throws Exception {
        JSONObject item = new JSONObject().put("title", "Tin mới")
                .put("link", "https://vnexpress.net/a.html")
                .put("enclosure", new JSONObject().put("link", "https://example.com/image.jpg"));
        assertEquals("https://example.com/image.jpg",
                NewsParser.parse(response(new JSONArray().put(item))).get(0).getLinkAnh());
    }

    @Test
    public void leavesThumbnailEmptyWhenTheOnlyImageIsInTheDescription() throws Exception {
        JSONObject item = new JSONObject().put("title", "Tin mới")
                .put("link", "https://vnexpress.net/a.html")
                .put("description", "<img src='https://example.com/image.jpg'>Tóm tắt.");
        BaiBao article = NewsParser.parse(response(new JSONArray().put(item))).get(0);
        assertEquals("", article.getLinkAnh());
        assertEquals("Tóm tắt.", article.getMoTa());
        assertTrue(NewsParser.isWebUrl("https://vnexpress.net/a.html"));
        assertFalse(NewsParser.isWebUrl("https://vnexpress.net/a b.html"));
        assertFalse(NewsParser.isWebUrl("file:///sdcard/article.html"));
    }

    private JSONObject response(JSONArray items) throws JSONException {
        return new JSONObject().put("status", "ok").put("items", items);
    }
}
