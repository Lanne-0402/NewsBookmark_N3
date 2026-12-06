package com.ptithcm.newsbookmark_n3.fragment;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.ptithcm.newsbookmark_n3.R;
import com.ptithcm.newsbookmark_n3.activity.DetailArticleActivity;
import com.ptithcm.newsbookmark_n3.adapter.NewsOnlineAdapter;
import com.ptithcm.newsbookmark_n3.helper.NewsParser;
import com.ptithcm.newsbookmark_n3.model.BaiBao;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

public class HomeNewsFragment extends Fragment {
    private static final String[] RSS_FILES = {
            "tin-moi-nhat.rss", "so-hoa.rss", "kinh-doanh.rss", "the-thao.rss", "giao-duc.rss"
    };

    private ListView lvNews;
    private ProgressBar progressNews;
    private TextView txtNewsStatus, txtNewsCount;
    private View statusPanel;
    private Button btnRetry;
    private NewsOnlineAdapter newsAdapter;
    private final List<BaiBao> newsList = new ArrayList<>();
    private RequestQueue requestQueue;
    private JsonObjectRequest currentRequest;
    private int selectedCategory;
    private int requestVersion;
    private boolean needsLoad = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home_news, container, false);
        Spinner spNewsCategory = view.findViewById(R.id.spNewsCategory);
        lvNews = view.findViewById(R.id.lvNews);
        progressNews = view.findViewById(R.id.progressNews);
        txtNewsStatus = view.findViewById(R.id.txtNewsStatus);
        txtNewsCount = view.findViewById(R.id.txtNewsCount);
        statusPanel = view.findViewById(R.id.statusPanel);
        btnRetry = view.findViewById(R.id.btnRetry);

        requestQueue = Volley.newRequestQueue(requireContext().getApplicationContext());
        newsAdapter = new NewsOnlineAdapter(requireContext(), newsList);
        lvNews.setAdapter(newsAdapter);

        if (savedInstanceState != null) {
            selectedCategory = savedInstanceState.getInt("news_category", 0);
        }
        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.online_categories, android.R.layout.simple_spinner_item);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spNewsCategory.setAdapter(categoryAdapter);
        spNewsCategory.setSelection(selectedCategory);
        spNewsCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View selectedView, int position, long id) {
                if (selectedCategory != position) {
                    selectedCategory = position;
                    getData();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        btnRetry.setOnClickListener(v -> getData());
        view.findViewById(R.id.btnRefresh).setOnClickListener(v -> getData());
        lvNews.setOnItemClickListener((parent, itemView, position, id) -> {
            BaiBao baiBao = newsList.get(position);
            Intent intent = new Intent(requireContext(), DetailArticleActivity.class);
            intent.putExtra(BaiBao.EXTRA_BAI_BAO, baiBao);
            startActivity(intent);
        });
        return view;
    }

    private void getData() {
        cancelCurrentRequest();
        // Bỏ qua phản hồi cũ nếu người dùng đã chọn chuyên mục khác hoặc rời màn hình.
        final int version = ++requestVersion;
        needsLoad = false;
        newsList.clear();
        newsAdapter.notifyDataSetChanged();
        txtNewsCount.setText(R.string.news_source);
        showStatus(R.string.news_loading, false);
        progressNews.setVisibility(View.VISIBLE);

        String rssUrl = "https://vnexpress.net/rss/" + RSS_FILES[selectedCategory];
        String url = Uri.parse("https://api.rss2json.com/v1/api.json").buildUpon()
                .appendQueryParameter("rss_url", rssUrl).build().toString();
        currentRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    if (version != requestVersion || getView() == null) {
                        return;
                    }
                    currentRequest = null;
                    progressNews.setVisibility(View.GONE);
                    try {
                        newsList.addAll(NewsParser.parse(response));
                        newsAdapter.notifyDataSetChanged();
                        txtNewsCount.setText(getString(R.string.news_count, newsList.size()));
                        if (newsList.isEmpty()) {
                            showStatus(R.string.news_empty, true);
                        } else {
                            statusPanel.setVisibility(View.GONE);
                            lvNews.setVisibility(View.VISIBLE);
                        }
                    } catch (JSONException exception) {
                        showStatus(R.string.news_data_error, true);
                    }
                }, error -> {
                    if (version != requestVersion || getView() == null) {
                        return;
                    }
                    currentRequest = null;
                    progressNews.setVisibility(View.GONE);
                    showStatus(error instanceof ParseError
                            ? R.string.news_data_error : R.string.news_network_error, true);
                });
        // Mỗi lần tải chỉ cập nhật danh sách từ một phản hồi.
        currentRequest.setShouldCache(false);
        requestQueue.add(currentRequest);
    }

    private void showStatus(int message, boolean retry) {
        lvNews.setVisibility(View.GONE);
        statusPanel.setVisibility(View.VISIBLE);
        txtNewsStatus.setText(message);
        btnRetry.setVisibility(retry ? View.VISIBLE : View.GONE);
    }

    private void cancelCurrentRequest() {
        if (currentRequest != null) {
            currentRequest.cancel();
            currentRequest = null;
        }
    }

    @Override
    public void onStop() {
        if (currentRequest != null) {
            cancelCurrentRequest();
            requestVersion++;
            needsLoad = true;
        }
        super.onStop();
    }

    @Override
    public void onStart() {
        super.onStart();
        if (needsLoad) {
            getData();
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putInt("news_category", selectedCategory);
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onDestroyView() {
        cancelCurrentRequest();
        requestVersion++;
        needsLoad = true;
        if (requestQueue != null) {
            requestQueue.stop();
            requestQueue = null;
        }
        lvNews.setAdapter(null);
        lvNews = null;
        progressNews = null;
        txtNewsStatus = null;
        txtNewsCount = null;
        statusPanel = null;
        btnRetry = null;
        newsAdapter = null;
        super.onDestroyView();
    }
}
