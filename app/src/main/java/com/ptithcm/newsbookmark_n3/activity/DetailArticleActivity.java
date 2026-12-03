package com.ptithcm.newsbookmark_n3.activity;

import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ptithcm.newsbookmark_n3.R;
import com.ptithcm.newsbookmark_n3.helper.NewsParser;
import com.ptithcm.newsbookmark_n3.model.BaiBao;

// Khung đọc online nhận model chung. Lan sẽ bổ sung chia sẻ và lưu vào SQLite.
public class DetailArticleActivity extends AppCompatActivity {
    private WebView webView;
    private ProgressBar progressArticle;
    private View articleError;
    private boolean pageFailed;

    @Override
    @SuppressWarnings("deprecation")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail_article);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets safe = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            return insets;
        });

        BaiBao baiBao;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            baiBao = getIntent().getSerializableExtra(BaiBao.EXTRA_BAI_BAO, BaiBao.class);
        } else {
            Object extra = getIntent().getSerializableExtra(BaiBao.EXTRA_BAI_BAO);
            baiBao = extra instanceof BaiBao ? (BaiBao) extra : null;
        }
        if (baiBao == null || !NewsParser.isWebUrl(baiBao.getLinkBaiViet())) {
            Toast.makeText(this, R.string.article_invalid, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        ((TextView) findViewById(R.id.txtArticleTitle)).setText(baiBao.getTieuDe());
        findViewById(R.id.btnBack).setOnClickListener(view -> finish());
        webView = findViewById(R.id.webArticle);
        progressArticle = findViewById(R.id.progressArticle);
        articleError = findViewById(R.id.articleError);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setAllowFileAccess(false);
        webView.getSettings().setAllowContentAccess(false);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return !NewsParser.isWebUrl(request.getUrl().toString());
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                pageFailed = false;
                progressArticle.setVisibility(View.VISIBLE);
                articleError.setVisibility(View.GONE);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progressArticle.setVisibility(View.GONE);
                if (!pageFailed) {
                    webView.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    pageFailed = true;
                    progressArticle.setVisibility(View.GONE);
                    webView.setVisibility(View.INVISIBLE);
                    articleError.setVisibility(View.VISIBLE);
                }
            }
        });
        findViewById(R.id.btnRetryArticle).setOnClickListener(view -> webView.loadUrl(baiBao.getLinkBaiViet()));
        if (savedInstanceState == null || webView.restoreState(savedInstanceState) == null) {
            webView.loadUrl(baiBao.getLinkBaiViet());
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack();
                } else {
                    finish();
                }
            }
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        if (webView != null) {
            webView.saveState(outState);
        }
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.stopLoading();
            webView.setWebViewClient(new WebViewClient());
            webView.destroy();
        }
        super.onDestroy();
    }
}
