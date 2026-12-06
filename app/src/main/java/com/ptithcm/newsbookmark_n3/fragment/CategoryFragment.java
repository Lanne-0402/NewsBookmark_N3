package com.ptithcm.newsbookmark_n3.fragment;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import com.ptithcm.newsbookmark_n3.R;
import com.ptithcm.newsbookmark_n3.adapter.DanhMucAdapter;
import com.ptithcm.newsbookmark_n3.model.DanhMuc;
import com.ptithcm.newsbookmark_n3.sqlite.DanhMucDAO;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;
import com.ptithcm.newsbookmark_n3.activity.LoginActivity;
import java.io.File;
import com.ptithcm.newsbookmark_n3.model.BaiBao;
import com.ptithcm.newsbookmark_n3.sqlite.BaiBaoDAO;

public class CategoryFragment extends Fragment {
    private EditText edtTenDanhMuc;
    private ListView lvDanhMuc;
    private DanhMucDAO danhMucDAO;
    private List<DanhMuc> danhMucList;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,@Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_category, container, false);

        danhMucDAO = new DanhMucDAO(requireContext());
        edtTenDanhMuc = view.findViewById(R.id.edtTenDanhMuc);
        lvDanhMuc = view.findViewById(R.id.lvDanhMuc);

        view.findViewById(R.id.btnThemDanhMuc).setOnClickListener(v -> themDanhMuc());
        view.findViewById(R.id.btnLogout).setOnClickListener(v -> xacNhanDangXuat());

        lvDanhMuc.setOnItemLongClickListener((parent, v, pos, id) -> {
            xacNhanXoa(danhMucList.get(pos));
            return true;
        });

        loadDanhMuc();
        return view;
    }
    @Override
    public void onResume() {
        super.onResume();
        loadDanhMuc();
    }

    private void loadDanhMuc() {
        danhMucList = danhMucDAO.getAll();
        lvDanhMuc.setAdapter(new DanhMucAdapter(requireContext(), danhMucList, danhMucDAO, this::hienDialogSua));
    }

    private void hienDialogSua(DanhMuc dm) {
        EditText edtMoi = new EditText(requireContext());  // xem lai requireContext
        edtMoi.setText(dm.getTenDanhMuc());
        edtMoi.setSelection(dm.getTenDanhMuc().length());

        new AlertDialog.Builder(requireContext())
                .setTitle("Sửa tên danh mục")
                .setView(edtMoi)
                .setPositiveButton("Lưu", (d, w) -> {
                    String tenMoi = edtMoi.getText().toString().trim();
                    if (!tenMoi.isEmpty() && danhMucDAO.update(dm.getId(), tenMoi) > 0) {  // xem lai > 0
                        loadDanhMuc();
                        Toast.makeText(requireContext(), "Đã cập nhật", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(requireContext(), "Tên không hợp lệ hoặc đã trùng!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void xacNhanXoa(DanhMuc dm) {
        int SoBai = danhMucDAO.countBaiBao(dm.getId());
        String msg = SoBai > 0
                ? "Danh mục \"" + dm.getTenDanhMuc() + "\" đang có " + SoBai + " bài viết. Xóa danh mục sẽ xóa toàn bộ bài viết bên trong. Tiếp tục?"
                : "Bạn có chắc muốn xóa danh mục \"" + dm.getTenDanhMuc() + "\"?";
        new AlertDialog.Builder(requireContext())
                .setTitle("Xác nhận xóa")
                .setMessage(msg)
                .setPositiveButton("Xoá", (d, w) -> {
                    BaiBaoDAO baiBaoDAO = new BaiBaoDAO(requireContext());
                    for (BaiBao b : baiBaoDAO.getByDanhMuc(dm.getId())) {
                        File offlineFile = new File(requireContext().getFilesDir(), "article_" + b.getId() + ".mht");
                        if (offlineFile.exists()) {
                            offlineFile.delete();
                        }
                    }
                    danhMucDAO.delete(dm.getId());
                    loadDanhMuc();
                    Toast.makeText(requireContext(), "Đã xóa danh mục!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void themDanhMuc() {
        String ten = edtTenDanhMuc.getText().toString().trim();
        if (ten.isEmpty()) {
            Toast.makeText(requireContext(), "Vui lòng nhập tên danh mục!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (danhMucDAO.insert(ten) > 0){
            edtTenDanhMuc.setText("");
            loadDanhMuc();
            Toast.makeText(requireContext(), "Đã thêm danh mục!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(requireContext(), "Tên danh mục đã tồn tại!", Toast.LENGTH_SHORT).show();
        }
    }

    private void xacNhanDangXuat() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.logout)
                .setMessage(R.string.logout_confirm)
                .setPositiveButton(R.string.logout, (d, w) -> {
                    requireActivity().getSharedPreferences(LoginActivity.PREFS_NAME, Context.MODE_PRIVATE)
                            .edit().clear().apply();
                    Intent intent = new Intent(requireContext(), LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
