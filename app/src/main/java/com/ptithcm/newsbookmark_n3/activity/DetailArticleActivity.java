package com.ptithcm.newsbookmark_n3.activity;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import java.io.File;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ptithcm.newsbookmark_n3.R;
import com.ptithcm.newsbookmark_n3.helper.NewsParser;
import com.ptithcm.newsbookmark_n3.model.DanhMuc;
import com.ptithcm.newsbookmark_n3.sqlite.DanhMucDAO;

import java.util.List;
import com.ptithcm.newsbookmark_n3.model.BaiBao;
import com.ptithcm.newsbookmark_n3.sqlite.BaiBaoDAO;
import androidx.activity.OnBackPressedCallback;

public class DetailArticleActivity extends AppCompatActivity {

    private WebView webViewDetail;
    private ProgressBar progressBarWeb;
    private Button btnLuuBai;
    private int currentZoom = 100;
    private DanhMucDAO danhMucDAO;
    private BaiBaoDAO baiBaoDAO;
    private BaiBao baiBao;
    private boolean isLoadingOffline = false;


    @Override
    @SuppressWarnings("deprecation")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail_article);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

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

        danhMucDAO = new DanhMucDAO(this);
        baiBaoDAO = new BaiBaoDAO(this);
        webViewDetail = findViewById(R.id.webViewDetail);
        progressBarWeb = findViewById(R.id.progressBarWeb);
        btnLuuBai = findViewById(R.id.btnLuuBai);

        cauHinhWebView();
        capNhatTrangThaiNutLuu();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnZoomIn).setOnClickListener(v -> doiCoChu(15));
        findViewById(R.id.btnZoomOut).setOnClickListener(v -> doiCoChu(-15));
        btnLuuBai.setOnClickListener(v -> hienDialogLuuBai());
        findViewById(R.id.btnChiaSe).setOnClickListener(v -> chiaSeBaiBao());
        findViewById(R.id.btnMoChrome).setOnClickListener(v -> moTrinhDuyetNgoai());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webViewDetail.canGoBack()){
                    webViewDetail.goBack();
                } else {
                    finish();
                }
            }
        });
    }

    private void cauHinhWebView() {
        WebSettings settings = webViewDetail.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        File offlineFile = baiBao.getId() > 0 ? getOfflineFile(baiBao.getId()) : null;

        webViewDetail.setWebViewClient(new WebViewClient(){
            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame() && !isLoadingOffline) {
                    if (offlineFile != null && offlineFile.exists()) {
                        isLoadingOffline = true;
                        webViewDetail.loadUrl("file://" + offlineFile.getAbsolutePath());
                        Toast.makeText(DetailArticleActivity.this, "Mất mạng — đang đọc bản lưu Offline!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(DetailArticleActivity.this, "Không thể tải trang. Kiểm tra kết nối mạng!", Toast.LENGTH_LONG).show();
                    }
                }
            }
        });
        webViewDetail.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBarWeb.setProgress(newProgress);
                progressBarWeb.setVisibility(newProgress == 100 ? View.GONE : View.VISIBLE);

            }
        });
        if (!coKetNoiMang() && offlineFile != null && offlineFile.exists()) {
            isLoadingOffline = true;
            webViewDetail.loadUrl("file://" + offlineFile.getAbsolutePath());
            Toast.makeText(this, "Đang đọc bản lưu Offline", Toast.LENGTH_SHORT).show();
        } else {
            webViewDetail.loadUrl(baiBao.getLinkBaiViet());
        }
    }

    private void moTrinhDuyetNgoai() {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(baiBao.getLinkBaiViet())));
    }

    private void chiaSeBaiBao() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, baiBao.getTieuDe());
        shareIntent.putExtra(Intent.EXTRA_TEXT, baiBao.getTieuDe() + "\n" + baiBao.getLinkBaiViet());
        startActivity(Intent.createChooser(shareIntent, "Chia sẻ bài viết qua"));
    }

    private void hienDialogLuuBai() {
        if (baiBao.getLinkBaiViet() == null || baiBao.getLinkBaiViet().isEmpty()) return;
        if (baiBaoDAO.checkTonTai(baiBao.getLinkBaiViet())) {
            Toast.makeText(this, "Bài viết này đã được lưu trước đó!", Toast.LENGTH_SHORT).show();
            return;
        }
        List<DanhMuc> dsDanhMuc = danhMucDAO.getAll();
        if (dsDanhMuc.isEmpty()) {
            Toast.makeText(this, "Hãy tạo ít nhất 1 danh mục ở Tab Tủ danh mục trước!", Toast.LENGTH_SHORT).show();
            return;
        }
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_luu_bai_bao, null);
        Spinner spDanhMuc = dialogView.findViewById(R.id.spChonDanhMuc);
        EditText edtGhiChu = dialogView.findViewById(R.id.edtGhiChu);

        spDanhMuc.setAdapter(new ArrayAdapter<>(this, androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, dsDanhMuc));
        new AlertDialog.Builder(this)
                .setTitle("Lưu bài viết")
                .setView(dialogView)
                .setPositiveButton("Lưu", (d, w) -> {
                    DanhMuc dmChon = (DanhMuc) spDanhMuc.getSelectedItem();
                    String ghiChu = edtGhiChu.getText().toString().trim();

                    baiBao.setGhiChuCaNhan(ghiChu);
                    baiBao.setDanhMucId(dmChon.getId());
                    long newId = baiBaoDAO.insert(baiBao);
                    if (newId > 0) {
                        baiBao.setId((int) newId);
                        File offlineFile = getOfflineFile((int) newId);
                        webViewDetail.saveWebArchive(offlineFile.getAbsolutePath(), false, savePath -> {
                            if (savePath != null) {
                                Toast.makeText(this, "Đã lưu Offline vào \"" + dmChon.getTenDanhMuc() + "\"", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(this, "Đã lưu bài viết (chưa lưu được file offline)", Toast.LENGTH_SHORT).show();
                            }
                        });
                        capNhatTrangThaiNutLuu();
                    } else {
                        Toast.makeText(this, "Lưu bài viết thất bại!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void doiCoChu(int i) {
        int nextZoom = currentZoom + i;
        if (nextZoom >= 70 && nextZoom <= 160) {
            currentZoom = nextZoom;
            webViewDetail.getSettings().setTextZoom(currentZoom);
        }
    }

    private void capNhatTrangThaiNutLuu() {
        if (baiBao.getLinkBaiViet() != null && baiBaoDAO.checkTonTai(baiBao.getLinkBaiViet())) {
            btnLuuBai.setText("Đã lưu");
            btnLuuBai.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF9800")));
        } else {
            btnLuuBai.setText("Lưu bài");
            btnLuuBai.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#09940B")));
        }
    }
    private File getOfflineFile(int articleId) {
        return new File(getFilesDir(), "article_" + articleId + ".mht");
    }
    private boolean coKetNoiMang() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        NetworkCapabilities caps = cm.getNetworkCapabilities(cm.getActiveNetwork());
        return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }
}
