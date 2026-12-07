package com.ptithcm.newsbookmark_n3.fragment;

import android.app.AlertDialog;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import com.ptithcm.newsbookmark_n3.R;
import com.ptithcm.newsbookmark_n3.adapter.BookmarkAdapter;
import com.ptithcm.newsbookmark_n3.model.BaiBao;
import com.ptithcm.newsbookmark_n3.model.DanhMuc;
import com.ptithcm.newsbookmark_n3.sqlite.BaiBaoDAO;
import com.ptithcm.newsbookmark_n3.sqlite.DanhMucDAO;
import com.ptithcm.newsbookmark_n3.activity.DetailArticleActivity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.io.File;


public class BookmarkFragment extends Fragment {
    private Spinner spLocDanhMuc;
    private EditText edtTimKiem;
    private Button btnTimKiem;
    private ListView lvBookMark;
    private TextView tvTrongBookMark;

    private BaiBaoDAO baiBaoDAO;
    private DanhMucDAO danhMucDAO;
    private List<BaiBao> baiBaoList = new ArrayList<>();
    private List<DanhMuc> danhMucList = new ArrayList<>();
    private Map<Integer, String> mapDanhMuc = new HashMap<>();
    private BookmarkAdapter adapter;

    public BookmarkFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_bookmark, container, false);
        spLocDanhMuc = view.findViewById(R.id.spLocDanhMuc);
        edtTimKiem = view.findViewById(R.id.edtTimKiem);
        btnTimKiem = view.findViewById(R.id.btnTimKiem);
        lvBookMark = view.findViewById(R.id.lvBookmark);
        tvTrongBookMark = view.findViewById(R.id.tvTrongBookmark);

        baiBaoDAO = new BaiBaoDAO(requireContext());
        danhMucDAO = new DanhMucDAO(requireContext());
        adapter = new BookmarkAdapter(requireContext(), baiBaoList, mapDanhMuc, new BookmarkAdapter.OnBookmarkActionListener() {
            @Override
            public void onSuaGhiChu(BaiBao baiBao) {
                moDialogSuaGhiChu(baiBao);
            }

            @Override
            public void onXoa(BaiBao baiBao) {
                xacNhanXoa(baiBao);
            }
        });
        lvBookMark.setAdapter(adapter);
        spLocDanhMuc.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadBaiBao();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        btnTimKiem.setOnClickListener(v -> loadBaiBao());

        lvBookMark.setOnItemClickListener((parent, v, position, id) -> {
            BaiBao baiBao = baiBaoList.get(position);
            Intent intent = new Intent(requireContext(), DetailArticleActivity.class);
            intent.putExtra(BaiBao.EXTRA_BAI_BAO, baiBao);
            startActivity(intent);
        });

        lvBookMark.setOnItemLongClickListener((parent, v, position, id) -> {
            BaiBao baiBao = baiBaoList.get(position);
            xacNhanXoa(baiBao);
            return true;
        });

        return view;
    }

    private void xacNhanXoa(BaiBao baiBao) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Xác nhận xoá")
                .setMessage("Xoá bài \"" + baiBao.getTieuDe() + "\"?")
                .setPositiveButton("Xoá", (dialog, which) -> {
                    baiBaoDAO.delete(baiBao.getId());
                    File offlineFile = new File(requireContext().getFilesDir(), "article_" + baiBao.getId() + ".mht");
                    if (offlineFile.exists()) {
                        offlineFile.delete();
                    }
                    loadBaiBao();
                    Toast.makeText(requireContext(), "Đã xoá " + baiBao.getTieuDe(), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Huỷ", null)
                .show();
    }

    public void moDialogSuaGhiChu(BaiBao baiBao){
        Spinner spDialogDanhMuc;
        EditText edtDialogGhiChu;
        List<DanhMuc> realDanhMuc = danhMucDAO.getAll();
        if(realDanhMuc.isEmpty()) {
            Toast.makeText(requireContext(), "Danh mục trống", Toast.LENGTH_SHORT).show();
            return;
        }
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_sua_ghi_chu, null);
        spDialogDanhMuc = dialogView.findViewById(R.id.spDialogDanhMuc);
        edtDialogGhiChu = dialogView.findViewById(R.id.edtDialogGhiChu);

        ArrayAdapter<DanhMuc> spinnerAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                realDanhMuc
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDialogDanhMuc.setAdapter(spinnerAdapter);
        for (int i = 0; i < realDanhMuc.size(); i++){
            if(realDanhMuc.get(i).getId() == baiBao.getDanhMucId()){
                spDialogDanhMuc.setSelection(i);
                break;
            }
        }

        edtDialogGhiChu.setText(baiBao.getGhiChuCaNhan() != null ? baiBao.getGhiChuCaNhan() : "");
        new AlertDialog.Builder(requireContext()).setView(dialogView)
                        .setPositiveButton("Lưu", ((dialog, which) -> {
                            DanhMuc dmMoi = (DanhMuc) spDialogDanhMuc.getSelectedItem();
                            if (dmMoi != null) {
                                baiBaoDAO.updateGhiChu(baiBao.getId(), edtDialogGhiChu.getText().toString().trim(), dmMoi.getId());
                                loadBaiBao();
                                Toast.makeText(requireContext(), "Đã lưu thành công ghi chú mới", Toast.LENGTH_SHORT).show();
                            }
                        }))
                        .setNegativeButton("Huỷ", null).show();


    }

    @Override
    public void onResume(){
        super.onResume();
        loadDanhMuc();
        loadBaiBao();
    }

    private void loadDanhMuc(){
        danhMucList.clear();
        mapDanhMuc.clear();
        danhMucList.add(new DanhMuc(-1, "Tất cả danh mục"));
        for (DanhMuc dm : danhMucDAO.getAll()) {
            danhMucList.add(dm);
            mapDanhMuc.put(dm.getId(), dm.getTenDanhMuc());
        }
        ArrayAdapter<DanhMuc> spinnerAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                danhMucList
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spLocDanhMuc.setAdapter(spinnerAdapter);
    }

    private void loadBaiBao(){
        if(danhMucList.isEmpty()) return;
        DanhMuc selected = (DanhMuc) spLocDanhMuc.getSelectedItem();
        if(selected == null) return;
        String keyword = edtTimKiem.getText().toString().trim();
        List<BaiBao> ketQua;
        if(!keyword.isEmpty() && selected.getId() != -1){
            ketQua = baiBaoDAO.searchByDanhMucAndKeyword(selected.getId(), keyword);
        } else if (!keyword.isEmpty()) {
            ketQua = baiBaoDAO.searchByKeyword(keyword);
        } else if (selected.getId() == -1){
            ketQua = baiBaoDAO.getAll();
        } else {
            ketQua = baiBaoDAO.getByDanhMuc(selected.getId());
        }

        baiBaoList.clear();
        baiBaoList.addAll(ketQua);
        lvBookMark.setVisibility(baiBaoList.isEmpty() ? View.GONE : View.VISIBLE);
        adapter.notifyDataSetChanged();
        tvTrongBookMark.setVisibility(baiBaoList.isEmpty() ? View.VISIBLE : View.GONE);
    }

}