package com.ptithcm.newsbookmark_n3.fragment;

import android.content.Intent;
import android.content.Context;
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

import com.android.volley.DefaultRetryPolicy;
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

    private Spinner spNewsCategory;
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
    private int loadedCategory = -1;
    private boolean loading;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home_news, container, false);
        spNewsCategory = view.findViewById(R.id.spNewsCategory);
        lvNews = view.findViewById(R.id.lvNews);
        progressNews = view.findViewById(R.id.progressNews);
        txtNewsStatus = view.findViewById(R.id.txtNewsStatus);
        txtNewsCount = view.findViewById(R.id.txtNewsCount);
        statusPanel = view.findViewById(R.id.statusPanel);
        btnRetry = view.findViewById(R.id.btnRetry);

        requestQueue = createRequestQueue(requireContext().getApplicationContext());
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
                boolean changed = selectedCategory != position;
                selectedCategory = position;
                if (changed || loadedCategory != position) {
                    getData(position);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        btnRetry.setOnClickListener(v -> getData(selectedCategory));
        view.findViewById(R.id.btnRefresh).setOnClickListener(v -> getData(selectedCategory));
        lvNews.setOnItemClickListener((parent, itemView, position, id) -> {
            BaiBao baiBao = newsList.get(position);
            Intent intent = new Intent(requireContext(), DetailArticleActivity.class);
            intent.putExtra(BaiBao.EXTRA_BAI_BAO, baiBao);
            startActivity(intent);
        });
        return view;
    }

    private void getData(int category) {
        cancelCurrentRequest();
        final int version = ++requestVersion;
        loading = true;
        loadedCategory = category;
        newsList.clear();
        newsAdapter.notifyDataSetChanged();
        txtNewsCount.setText(R.string.news_source);
        showStatus(R.string.news_loading, false);
        progressNews.setVisibility(View.VISIBLE);

        String rssUrl = "https://vnexpress.net/rss/" + RSS_FILES[category];
        String url = Uri.parse("https://api.rss2json.com/v1/api.json").buildUpon()
                .appendQueryParameter("rss_url", rssUrl).build().toString();
        currentRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    if (version != requestVersion || getView() == null) {
                        return;
                    }
                    loading = false;
                    progressNews.setVisibility(View.GONE);
                    try {
                        newsList.clear();
                        newsList.addAll(NewsParser.parse(response));
                        newsAdapter.notifyDataSetChanged();
                        txtNewsCount.setText(getResources().getQuantityString(
                                R.plurals.news_count, newsList.size(), newsList.size()));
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
                    loading = false;
                    progressNews.setVisibility(View.GONE);
                    int message = R.string.news_network_error;
                    if (error instanceof ParseError) {
                        message = R.string.news_data_error;
                    } else if (error.networkResponse != null && error.networkResponse.statusCode == 429) {
                        message = R.string.news_rate_limit;
                    }
                    showStatus(message, true);
                });
        currentRequest.setRetryPolicy(new DefaultRetryPolicy(15000, 0, 1f));
        // Lấy kết quả một lần để cache cũ không ghi đè danh sách đang hiển thị.
        currentRequest.setShouldCache(false);
        requestQueue.add(currentRequest);
    }

    private void showStatus(int message, boolean retry) {
        lvNews.setVisibility(View.GONE);
        statusPanel.setVisibility(View.VISIBLE);
        txtNewsStatus.setText(message);
        btnRetry.setVisibility(retry ? View.VISIBLE : View.GONE);
    }

    // Tách một điểm tạo queue để kiểm thử phản hồi mạng; ứng dụng vẫn dùng Volley như bài mẫu.
    protected RequestQueue createRequestQueue(Context context) {
        return Volley.newRequestQueue(context);
    }

    private void cancelCurrentRequest() {
        if (currentRequest != null) {
            currentRequest.cancel();
            currentRequest = null;
        }
    }

    @Override
    public void onStop() {
        if (loading) {
            cancelCurrentRequest();
            requestVersion++;
            loading = false;
            loadedCategory = -1;
        }
        super.onStop();
    }

    @Override
    public void onStart() {
        super.onStart();
        if (loadedCategory == -1 && !loading && getView() != null) {
            getData(selectedCategory);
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
        loading = false;
        loadedCategory = -1;
        if (requestQueue != null) {
            requestQueue.stop();
            requestQueue = null;
        }
        lvNews.setAdapter(null);
        spNewsCategory = null;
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
