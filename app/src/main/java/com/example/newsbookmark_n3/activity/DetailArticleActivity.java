package com.example.newsbookmark_n3.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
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

import com.example.newsbookmark_n3.R;
import com.example.newsbookmark_n3.model.DanhMuc;
import com.example.newsbookmark_n3.sqlite.DanhMucDAO;

import java.util.List;
import com.example.newsbookmark_n3.model.BaiBao;
import com.example.newsbookmark_n3.sqlite.BaiBaoDAO;
import androidx.activity.OnBackPressedCallback;

public class DetailArticleActivity extends AppCompatActivity {
    public static final String EXTRA_TITLE = "EXTRA_TITLE";  // xem lai ca 4 cai
    public static final String EXTRA_LINK = "EXTRA_LINK";
    public static final String EXTRA_IMAGE = "EXTRA_IMAGE";
    public static final String EXTRA_DATE = "EXTRA_DATE";

    private WebView webViewDetail;
    private ProgressBar progressBarWeb;
    private Button btnLuuBai;
    private String tieuDe, linkBaiViet, linkAnh, ngayDang;
    private int currentZoom = 100;
    private DanhMucDAO danhMucDAO;
    private BaiBaoDAO baiBaoDAO;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail_article);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        Intent intent = getIntent();
        tieuDe = intent.getStringExtra(EXTRA_TITLE);
        linkBaiViet = intent.getStringExtra(EXTRA_LINK);
        linkAnh = intent.getStringExtra(EXTRA_IMAGE);
        ngayDang = intent.getStringExtra(EXTRA_DATE);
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
        settings.setJavaScriptEnabled(true);   //xem lai
        settings.setDomStorageEnabled(true);   //xem lai

        webViewDetail.setWebViewClient(new WebViewClient(){
            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    Toast.makeText(DetailArticleActivity.this, "Không thể tải trang. Kiểm tra kết nối mạng!", Toast.LENGTH_LONG).show();
                }
            }
        });
        webViewDetail.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBarWeb.setProgress(newProgress);
                progressBarWeb.setVisibility(newProgress == 100 ? View.GONE : View.VISIBLE);  //xem lai

            }
        });
        if (linkBaiViet != null && !linkBaiViet.isEmpty()) {   // xem lai
            webViewDetail.loadUrl(linkBaiViet);
        }
    }

    private void moTrinhDuyetNgoai() {
        if (linkBaiViet != null && !linkBaiViet.isEmpty()) {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(linkBaiViet)));  // xem lai
        }
    }

    private void chiaSeBaiBao() {  // xem lai ky
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, tieuDe);
        shareIntent.putExtra(Intent.EXTRA_TEXT, tieuDe + "\n" + linkBaiViet);
        startActivity(Intent.createChooser(shareIntent, "Chia sẻ bài báo qua"));
    }

    private void hienDialogLuuBai() {  // xem ky
        if (linkBaiViet == null || linkBaiViet.isEmpty()) return;
        if (baiBaoDAO.checkTonTai(linkBaiViet)) {
            Toast.makeText(this, "Bài viết này đã được lưu trước đó!", Toast.LENGTH_SHORT).show();
            return;
        }
        List<DanhMuc> dsDanhMuc = danhMucDAO.getAll();
        if (dsDanhMuc.isEmpty()) {
            Toast.makeText(this, "Hãy tạo ít nhất 1 danh mục ở Tab Danh mục trước!", Toast.LENGTH_SHORT).show();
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

                    BaiBao baiBao = new BaiBao(0, tieuDe, ngayDang, linkAnh,linkBaiViet, ghiChu, dmChon.getId());
                    if (baiBaoDAO.insert(baiBao) > 0) {
                        Toast.makeText(this, "Đã lưu vào \"" + dmChon.getTenDanhMuc() + "\"", Toast.LENGTH_SHORT).show();
                        capNhatTrangThaiNutLuu();
                    }
                })
                .setNegativeButton("Huỷ", null)
                .show();
    }

    private void doiCoChu(int i) {  // test lai
        int nextZoom = currentZoom + i;
        if (nextZoom >= 70 && nextZoom <= 160) {
            currentZoom = nextZoom;
            webViewDetail.getSettings().setTextZoom(currentZoom);
        }
    }

    private void capNhatTrangThaiNutLuu() {
        if (linkBaiViet != null && baiBaoDAO.checkTonTai(linkBaiViet)) {
            btnLuuBai.setText("Đã lưu");
            btnLuuBai.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FF9800")));
        } else {
            btnLuuBai.setText("Lưu bài");
            btnLuuBai.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#09940B")));
        }
    }
}