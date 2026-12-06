package com.ptithcm.newsbookmark_n3.helper;

import android.net.Uri;
import android.text.Html;

import com.ptithcm.newsbookmark_n3.model.BaiBao;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class NewsParser {
    private NewsParser() {
    }

    public static List<BaiBao> parse(JSONObject response) throws JSONException {
        if (!"ok".equals(response.optString("status"))) {
            throw new JSONException("RSS service returned an error");
        }
        JSONArray items = response.getJSONArray("items");
        List<BaiBao> articles = new ArrayList<>();
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) {
                continue;
            }
            String title = plainText(item.optString("title", ""));
            String link = item.optString("link", "").trim();
            if (title.isEmpty() || !isWebUrl(link)) {
                continue;
            }
            String description = item.optString("description", "");
            String image = item.optString("thumbnail", "").trim();
            if (image.isEmpty()) {
                // RSS2JSON có thể trả ảnh VnExpress trong enclosure.link.
                JSONObject enclosure = item.optJSONObject("enclosure");
                if (enclosure != null) {
                    image = enclosure.optString("link", "").trim();
                }
            }
            if (image.startsWith("//")) {
                image = "https:" + image;
            }
            if (!isWebUrl(image)) {
                image = "";
            }
            articles.add(new BaiBao(title, plainText(description),
                    item.optString("pubDate", ""), image, link));
        }
        return articles;
    }

    private static String plainText(String html) {
        return Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY).toString()
                .replace('\uFFFC', ' ').trim();
    }

    public static boolean isWebUrl(String value) {
        if (value == null || value.trim().isEmpty() || value.matches(".*\\s.*")) {
            return false;
        }
        Uri uri = Uri.parse(value);
        return ("https".equalsIgnoreCase(uri.getScheme())
                || "http".equalsIgnoreCase(uri.getScheme()))
                && uri.getHost() != null && !uri.getHost().isEmpty();
    }
}
