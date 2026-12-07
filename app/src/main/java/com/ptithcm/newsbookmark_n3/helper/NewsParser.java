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
        List<BaiBao> list = new ArrayList<>();
        if (!"ok".equals(response.optString("status"))) {
            throw new JSONException("API lỗi");
        }

        JSONArray items = response.getJSONArray("items");
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;

            String tieuDe = item.optString("title", "").trim();
            String link = item.optString("link", "").trim();
            String ngayDang = item.optString("pubDate", "").trim();
            String moTaHtml = item.optString("description", "");
            String moTa = Html.fromHtml(moTaHtml, Html.FROM_HTML_MODE_LEGACY).toString().trim();
            String linkAnh = item.optString("thumbnail", "").trim();
            if (linkAnh.isEmpty() && item.has("enclosure")) {
                JSONObject enclosure = item.optJSONObject("enclosure");
                if (enclosure != null) {
                    linkAnh = enclosure.optString("link", "").trim();
                }
            }

            if (!tieuDe.isEmpty() && isWebUrl(link)) {
                list.add(new BaiBao(tieuDe, moTa, ngayDang, linkAnh, link));
            }
        }
        return list;
    }

    public static boolean isWebUrl(String value) {
        return value != null && (value.startsWith("http://") || value.startsWith("https://"));
    }
}
