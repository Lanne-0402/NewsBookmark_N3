package com.ptithcm.newsbookmark_n3.activity;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ptithcm.newsbookmark_n3.R;
import com.ptithcm.newsbookmark_n3.model.BaiBao;
import com.ptithcm.newsbookmark_n3.model.DanhMuc;
import com.ptithcm.newsbookmark_n3.sqlite.BaiBaoDAO;
import com.ptithcm.newsbookmark_n3.sqlite.DanhMucDAO;

import java.util.List;

public class SuaGhiChuActivity extends AppCompatActivity {
    private Spinner spSuaDanhMuc;
    private EditText edtSuaGhiChu;
    private BaiBaoDAO baiBaoDAO;
    private DanhMucDAO danhMucDAO;
    private BaiBao baiBao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sua_ghi_chu);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets safe = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            return insets;
        });

        baiBao = (BaiBao) getIntent().getSerializableExtra(BaiBao.EXTRA_BAI_BAO);
        if (baiBao == null) {
            Toast.makeText(this, "Không tìm thấy thông tin bài viết!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        baiBaoDAO = new BaiBaoDAO(this);
        danhMucDAO = new DanhMucDAO(this);

        TextView tvTieuDeBai = findViewById(R.id.tvTieuDeBai);
        TextView tvNgayLuuBai = findViewById(R.id.tvNgayLuuBai);
        spSuaDanhMuc = findViewById(R.id.spSuaDanhMuc);
        edtSuaGhiChu = findViewById(R.id.edtSuaGhiChu);
        Button btnBack = findViewById(R.id.btnBack);
        Button btnHuy = findViewById(R.id.btnHuyGhiChu);
        Button btnLuu = findViewById(R.id.btnLuuGhiChu);

        tvTieuDeBai.setText(baiBao.getTieuDe());
        String ngay = (baiBao.getNgayLuu() != null && !baiBao.getNgayLuu().trim().isEmpty())
                ? baiBao.getNgayLuu()
                : baiBao.getNgayDang();
        tvNgayLuuBai.setText(ngay);

        List<DanhMuc> dsDanhMuc = danhMucDAO.getAll();
        if (dsDanhMuc.isEmpty()) {
            Toast.makeText(this, "Danh mục trống!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        ArrayAdapter<DanhMuc> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                dsDanhMuc
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSuaDanhMuc.setAdapter(spinnerAdapter);
        for (int i = 0; i < dsDanhMuc.size(); i++) {
            if (dsDanhMuc.get(i).getId() == baiBao.getDanhMucId()) {
                spSuaDanhMuc.setSelection(i);
                break;
            }
        }

        String ghiChuCu = baiBao.getGhiChuCaNhan() != null ? baiBao.getGhiChuCaNhan() : "";
        edtSuaGhiChu.setText(ghiChuCu);
        edtSuaGhiChu.setSelection(ghiChuCu.length());

        btnBack.setOnClickListener(v -> finish());
        btnHuy.setOnClickListener(v -> finish());
        btnLuu.setOnClickListener(v -> luuThayDoi());
    }

    private void luuThayDoi() {
        DanhMuc dmMoi = (DanhMuc) spSuaDanhMuc.getSelectedItem();
        if (dmMoi == null) return;
        String ghiChuMoi = edtSuaGhiChu.getText().toString().trim();
        baiBaoDAO.updateGhiChu(baiBao.getId(), ghiChuMoi, dmMoi.getId());
        Toast.makeText(this, "Đã lưu ghi chú mới!", Toast.LENGTH_SHORT).show();
        finish();
    }
}
