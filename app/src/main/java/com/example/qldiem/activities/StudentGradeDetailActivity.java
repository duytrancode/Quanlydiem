package com.example.qldiem.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qldiem.R;
import com.example.qldiem.adapters.DiemAdapter;
import com.example.qldiem.database.DatabaseHelper;
import com.example.qldiem.models.Diem;
import com.example.qldiem.models.MonHoc;
import com.example.qldiem.utils.SessionManager;
import com.example.qldiem.utils.ValidationUtils;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class StudentGradeDetailActivity extends AppCompatActivity implements DiemAdapter.OnItemClickListener {
    
    private RecyclerView recyclerView;
    private DiemAdapter adapter;
    private DatabaseHelper db;
    private List<Diem> diemList;
    private List<MonHoc> mhList;
    private SessionManager session;
    private FloatingActionButton fabAdd;
    private String maSv;
    private String tenSv;
    private String maLop;
    // TextViews for GPA display
    private TextView tvTongTinChi;
    private TextView tvGPA;
    private TextView tvDiemTB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_grade_detail);
        
        maSv = getIntent().getStringExtra("maSv");
        tenSv = getIntent().getStringExtra("tenSv");
        maLop = getIntent().getStringExtra("maLop");
        
        session = new SessionManager(this);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Điểm - " + tenSv);
        }
        
        db = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerViewDiem);
        fabAdd = findViewById(R.id.fabAddDiem);

        // Initialize GPA TextViews
        tvTongTinChi = findViewById(R.id.tvTongTinChi);
        tvGPA = findViewById(R.id.tvGPA);
        tvDiemTB = findViewById(R.id.tvDiemTB);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        diemList = new ArrayList<>();
        adapter = new DiemAdapter(this, diemList, this);
        recyclerView.setAdapter(adapter);
        
        mhList = db.getAllMonHoc();
        
        fabAdd.setOnClickListener(v -> showAddDialog());
        
        loadData();
    }

    private void loadData() {
        diemList.clear();
        diemList.addAll(db.getDiemBySinhVien(maSv));
        adapter.notifyDataSetChanged();
        updateGPADisplay(maSv);
    }

    private void updateGPADisplay(String maSv) {
        double[] gpaData = db.calculateGPA(maSv);

        double totalCredits = gpaData[0];
        double gpa = gpaData[1];
        double avgGrade10 = gpaData[2];

        // Display total credits
        tvTongTinChi.setText(String.format("%.0f", totalCredits));

        // Display GPA (4.0 scale)
        tvGPA.setText(String.format("%.2f", gpa));

        // Display average grade (10.0 scale)
        tvDiemTB.setText(String.format("%.2f", avgGrade10));

        // Change GPA color based on value
        if (gpa >= 3.6) {
            tvGPA.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        } else if (gpa >= 3.0) {
            tvGPA.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
        } else if (gpa >= 2.0) {
            tvGPA.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
        } else {
            tvGPA.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        }
    }

    private void showAddDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_diem_simple, null);
        Spinner spinnerMH = view.findViewById(R.id.spinnerMonHoc);
        Spinner spinnerHocKy = view.findViewById(R.id.spinnerHocKy);
        EditText edtNamHoc = view.findViewById(R.id.edtNamHoc);
        EditText edtDiemChuyenCan = view.findViewById(R.id.edtDiemChuyenCan);
        EditText edtDiemGiuaKy = view.findViewById(R.id.edtDiemGiuaKy);
        EditText edtDiemCuoiKy = view.findViewById(R.id.edtDiemCuoiKy);
        
        android.widget.LinearLayout layoutDiemDanhInfo = view.findViewById(R.id.layoutDiemDanhInfoEdit);
        android.widget.TextView tvDiemDanhInfo = view.findViewById(R.id.tvDiemDanhInfoEdit);
        android.widget.TextView tvDiemChuyenCanAuto = view.findViewById(R.id.tvDiemChuyenCanAutoEdit);
        
        spinnerMH.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, mhList));
        
        String[] hocKyOptions = {"Học kỳ 1", "Học kỳ 2"};
        spinnerHocKy.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, hocKyOptions));
        
        edtNamHoc.setText(String.valueOf(java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)));
        
        // Tự động cập nhật điểm chuyên cần khi chọn môn học
        spinnerMH.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                MonHoc mh = (MonHoc) spinnerMH.getSelectedItem();
                if (mh != null) {
                    // Tính điểm chuyên cần tự động
                    float diemCC = db.tinhDiemChuyenCan(maSv, mh.getMaMH());
                    String thongTinDD = db.getThongTinDiemDanh(maSv, mh.getMaMH());
                    float tyLe = db.getTyLeDiemDanh(maSv, mh.getMaMH());
                    
                    edtDiemChuyenCan.setText(String.valueOf(diemCC));
                    
                    if (layoutDiemDanhInfo != null) {
                        layoutDiemDanhInfo.setVisibility(View.VISIBLE);
                        tvDiemDanhInfo.setText(thongTinDD);
                        tvDiemChuyenCanAuto.setText(String.format("→ Điểm chuyên cần tự động: %.1f (Tỷ lệ: %.1f%%)", diemCC, tyLe));
                    }
                }
            }
            
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        
        new AlertDialog.Builder(this)
                .setTitle("Nhập điểm cho " + tenSv)
                .setView(view)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    MonHoc mh = (MonHoc) spinnerMH.getSelectedItem();
                    String hocKyStr = spinnerHocKy.getSelectedItem().toString();
                    String namHocStr = edtNamHoc.getText().toString().trim();
                    String ccStr = edtDiemChuyenCan.getText().toString().trim();
                    String gkStr = edtDiemGiuaKy.getText().toString().trim();
                    String ckStr = edtDiemCuoiKy.getText().toString().trim();
                    
                    if (mh == null || hocKyStr.isEmpty() || namHocStr.isEmpty()) {
                        Toast.makeText(this, "Vui lòng chọn môn học, học kỳ và năm học", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    if (session.isLecturer()) {
                        boolean isHomeroom = db.isLecturerHomeroomTeacher(session.getUsername(), maLop);
                        if (!isHomeroom) {
                            Toast.makeText(this, "Bạn không có quyền thêm điểm cho sinh viên này", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                    
                    int hocKy = hocKyStr.equals("Học kỳ 1") ? 1 : 2;
                    int namHoc = Integer.parseInt(namHocStr);
                    
                    if (!ValidationUtils.isValidDiem(gkStr) || 
                        !ValidationUtils.isValidDiem(ckStr)) {
                        Toast.makeText(this, "Vui lòng nhập điểm giữa kỳ và cuối kỳ hợp lệ (0-10)", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    // Điểm chuyên cần đã được tính tự động
                    float cc = Float.parseFloat(ccStr);
                    float gk = Float.parseFloat(gkStr);
                    float ck = Float.parseFloat(ckStr);
                    
                    Diem diem = new Diem(maSv, mh.getMaMH(), hocKy, namHoc);
                    diem.setDiemChuyenCan(cc);
                    diem.setDiemGiuaKy(gk);
                    diem.setDiemCuoiKy(ck);
                    
                    long result = db.addDiem(diem);
                    if(result > 0) {
                        Toast.makeText(this, "Thêm điểm thành công", Toast.LENGTH_SHORT).show();
                        loadData();
                    } else {
                        Toast.makeText(this, "Lỗi khi thêm điểm", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    public void onEditClick(Diem diem) {
        if (session.isLecturer()) {
            boolean isHomeroom = db.isLecturerHomeroomTeacher(session.getUsername(), maLop);
            if (!isHomeroom) {
                Toast.makeText(this, "Bạn không có quyền sửa điểm cho sinh viên này", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_diem, null);
        EditText edtDiemChuyenCan = view.findViewById(R.id.edtDiemChuyenCanEdit);
        EditText edtDiemGiuaKy = view.findViewById(R.id.edtDiemGiuaKyEdit);
        EditText edtDiemCuoiKy = view.findViewById(R.id.edtDiemCuoiKyEdit);
        
        android.widget.LinearLayout layoutDiemDanhInfo = view.findViewById(R.id.layoutDiemDanhInfoEdit);
        android.widget.TextView tvDiemDanhInfo = view.findViewById(R.id.tvDiemDanhInfoEdit);
        android.widget.TextView tvDiemChuyenCanAuto = view.findViewById(R.id.tvDiemChuyenCanAutoEdit);
        
        // Tự động tính điểm chuyên cần
        float diemCC = db.tinhDiemChuyenCan(maSv, diem.getMaMH());
        String thongTinDD = db.getThongTinDiemDanh(maSv, diem.getMaMH());
        float tyLe = db.getTyLeDiemDanh(maSv, diem.getMaMH());
        
        edtDiemChuyenCan.setText(String.valueOf(diemCC));
        edtDiemGiuaKy.setText(String.valueOf(diem.getDiemGiuaKy()));
        edtDiemCuoiKy.setText(String.valueOf(diem.getDiemCuoiKy()));
        
        if (layoutDiemDanhInfo != null) {
            layoutDiemDanhInfo.setVisibility(View.VISIBLE);
            tvDiemDanhInfo.setText(thongTinDD);
            tvDiemChuyenCanAuto.setText(String.format("→ Điểm chuyên cần tự động: %.1f (Tỷ lệ: %.1f%%)", diemCC, tyLe));
        }
        
        new AlertDialog.Builder(this)
                .setTitle("Sửa điểm")
                .setView(view)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String ccStr = edtDiemChuyenCan.getText().toString().trim();
                    String gkStr = edtDiemGiuaKy.getText().toString().trim();
                    String ckStr = edtDiemCuoiKy.getText().toString().trim();
                    
                    if (!ValidationUtils.isValidDiem(gkStr) || 
                        !ValidationUtils.isValidDiem(ckStr)) {
                        Toast.makeText(this, "Vui lòng nhập điểm giữa kỳ và cuối kỳ hợp lệ (0-10)", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    // Điểm chuyên cần đã được tính tự động
                    float cc = Float.parseFloat(ccStr);
                    float gk = Float.parseFloat(gkStr);
                    float ck = Float.parseFloat(ckStr);
                    
                    diem.setDiemChuyenCan(cc);
                    diem.setDiemGiuaKy(gk);
                    diem.setDiemCuoiKy(ck);
                    
                    int result = db.updateDiem(diem);
                    if(result > 0) {
                        Toast.makeText(this, "Cập nhật điểm thành công", Toast.LENGTH_SHORT).show();
                        loadData();
                    } else {
                        Toast.makeText(this, "Lỗi khi cập nhật điểm", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    public void onDeleteClick(Diem diem) {
        if (session.isLecturer()) {
            boolean isHomeroom = db.isLecturerHomeroomTeacher(session.getUsername(), maLop);
            if (!isHomeroom) {
                Toast.makeText(this, "Bạn không có quyền xóa điểm cho sinh viên này", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Xóa điểm này?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    Toast.makeText(this, db.deleteDiem(diem.getMaSv(), diem.getMaMH()) > 0 ? "Đã xóa" : "Thất bại", Toast.LENGTH_SHORT).show();
                    loadData();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) {
            db.close();
        }
    }
}
