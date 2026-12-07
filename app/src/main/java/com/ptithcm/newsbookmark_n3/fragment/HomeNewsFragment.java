package com.ptithcm.newsbookmark_n3.fragment;

import android.content.Intent;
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
    private int selectedCategory = 0;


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

        newsAdapter = new NewsOnlineAdapter(requireContext(), newsList);
        lvNews.setAdapter(newsAdapter);

        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.online_categories, android.R.layout.simple_spinner_item);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spNewsCategory.setAdapter(categoryAdapter);

        spNewsCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View selectedView, int position, long id) {
                selectedCategory = position;
                getData(position);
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
        String url = "https://api.rss2json.com/v1/api.json?rss_url=https://vnexpress.net/rss/"
                + RSS_FILES[category];

        lvNews.setVisibility(View.GONE);
        statusPanel.setVisibility(View.VISIBLE);
        progressNews.setVisibility(View.VISIBLE);
        btnRetry.setVisibility(View.GONE);
        txtNewsStatus.setText(R.string.news_loading);

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url,  null,
                response -> {
                    if (!isAdded()) return;
                    progressNews.setVisibility(View.GONE);
                    try {
                        newsList.clear();
                        newsList.addAll(NewsParser.parse(response));
                        newsAdapter.notifyDataSetChanged();
                        txtNewsCount.setText(newsList.size() + " bài viết · VnExpress");
                        if (newsList.isEmpty()) {
                            hienLoi(R.string.news_empty);
                        } else {
                            statusPanel.setVisibility(View.GONE);
                            lvNews.setVisibility(View.VISIBLE);
                        }
                    } catch (JSONException e) {
                        hienLoi(R.string.news_data_error);
                    }
                },
                error -> {
            if (!isAdded()) return;
            progressNews.setVisibility(View.GONE);
            hienLoi(R.string.news_network_error);
                });
        queue.add(request);
    }

    private void hienLoi(int messageRes) {
        lvNews.setVisibility(View.GONE);
        statusPanel.setVisibility(View.VISIBLE);
        txtNewsStatus.setText(messageRes);
        btnRetry.setVisibility(View.VISIBLE);
    }
}
