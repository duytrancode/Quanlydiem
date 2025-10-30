package com.example.qldiem.activities;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qldiem.R;
import com.example.qldiem.adapters.DiemDanhAdapter;
import com.example.qldiem.adapters.DiemDanhCheckAdapter;
import com.example.qldiem.database.DatabaseHelper;
import com.example.qldiem.models.DiemDanh;
import com.example.qldiem.models.Lop;
import com.example.qldiem.models.MonHoc;
import com.example.qldiem.models.SinhVien;
import com.example.qldiem.utils.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class DiemDanhActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private DiemDanhAdapter adapter;
    private DatabaseHelper db;
    private SessionManager session;
    private List<DiemDanh> diemDanhList;
    private FloatingActionButton fabAdd, fabThongKe;
    private Spinner spinnerLop, spinnerMonHoc;
    private Button btnChonNgay, btnDiemDanh;
    private TextView tvNgayDiemDanh, tvThongTin;
    private String selectedDate;
    private Calendar calendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_diem_danh);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Điểm danh sinh viên");
        }

        db = new DatabaseHelper(this);
        session = new SessionManager(this);
        calendar = Calendar.getInstance();

        initViews();
        setupSpinners();
        loadDiemDanh();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewDiemDanh);
        fabAdd = findViewById(R.id.fabAddDiemDanh);
        fabThongKe = findViewById(R.id.fabThongKe);
        spinnerLop = findViewById(R.id.spinnerLop);
        spinnerMonHoc = findViewById(R.id.spinnerMonHoc);
        btnChonNgay = findViewById(R.id.btnChonNgay);
        btnDiemDanh = findViewById(R.id.btnDiemDanh);
        tvNgayDiemDanh = findViewById(R.id.tvNgayDiemDanh);
        tvThongTin = findViewById(R.id.tvThongTin);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        diemDanhList = new ArrayList<>();
        adapter = new DiemDanhAdapter(this, diemDanhList);
        recyclerView.setAdapter(adapter);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        selectedDate = sdf.format(calendar.getTime());
        tvNgayDiemDanh.setText("Ngày: " + selectedDate);

        btnChonNgay.setOnClickListener(v -> showDatePicker());
        btnDiemDanh.setOnClickListener(v -> startDiemDanh());
        fabAdd.setOnClickListener(v -> startDiemDanh());
        fabThongKe.setOnClickListener(v -> showLichSuDiemDanh());
        
        // Không auto load khi chọn lớp/môn - chỉ load khi đã điểm danh xong
        spinnerLop.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                // Clear danh sách khi đổi lớp
                diemDanhList.clear();
                adapter.updateData(diemDanhList);
                tvThongTin.setText("Chọn lớp và môn, sau đó nhấn 'Điểm danh' để bắt đầu");
            }
            
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        
        spinnerMonHoc.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                // Clear danh sách khi đổi môn
                diemDanhList.clear();
                adapter.updateData(diemDanhList);
                tvThongTin.setText("Chọn lớp và môn, sau đó nhấn 'Điểm danh' để bắt đầu");
            }
            
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        adapter.setOnItemClickListener(new DiemDanhAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(DiemDanh diemDanh) {
                showEditDialog(diemDanh);
            }

            @Override
            public void onItemLongClick(DiemDanh diemDanh) {
                showDeleteConfirmation(diemDanh);
            }
        });

        if (session.isLecturer()) {
            fabAdd.setVisibility(View.VISIBLE);
            btnDiemDanh.setVisibility(View.VISIBLE);
            fabThongKe.setVisibility(View.VISIBLE);
        } else {
            fabAdd.setVisibility(View.GONE);
            btnDiemDanh.setVisibility(View.GONE);
            fabThongKe.setVisibility(View.GONE);
        }
    }

    private void setupSpinners() {
        List<Lop> lopList;
        if (session.isLecturer()) {
            lopList = db.getLopByHomeroomTeacher(session.getUsername());
        } else {
            lopList = db.getAllLop();
        }

        List<String> lopNames = new ArrayList<>();
        lopNames.add("Chọn lớp");
        for (Lop lop : lopList) {
            lopNames.add(lop.getMaLop() + " - " + lop.getTenLop());
        }

        ArrayAdapter<String> lopAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, lopNames);
        lopAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLop.setAdapter(lopAdapter);

        List<MonHoc> monHocList = db.getAllMonHoc();
        List<String> monHocNames = new ArrayList<>();
        monHocNames.add("Chọn môn học");
        for (MonHoc mh : monHocList) {
            monHocNames.add(mh.getMaMH() + " - " + mh.getTenMonHoc());
        }

        ArrayAdapter<String> monHocAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, monHocNames);
        monHocAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonHoc.setAdapter(monHocAdapter);
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    selectedDate = sdf.format(calendar.getTime());
                    tvNgayDiemDanh.setText("Ngày: " + selectedDate);
                    loadDiemDanh();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void startDiemDanh() {
        int lopPosition = spinnerLop.getSelectedItemPosition();
        int monHocPosition = spinnerMonHoc.getSelectedItemPosition();

        if (lopPosition == 0 || monHocPosition == 0) {
            Toast.makeText(this, "Vui lòng chọn lớp và môn học", Toast.LENGTH_SHORT).show();
            return;
        }

        String selectedLopText = spinnerLop.getSelectedItem().toString();
        String maLop = selectedLopText.split(" - ")[0];

        String selectedMonText = spinnerMonHoc.getSelectedItem().toString();
        String maMH = selectedMonText.split(" - ")[0];

        List<SinhVien> sinhVienList = db.getSinhVienByLop(maLop);

        if (sinhVienList.isEmpty()) {
            Toast.makeText(this, "Lớp này chưa có sinh viên", Toast.LENGTH_SHORT).show();
            return;
        }

        showDiemDanhDialog(sinhVienList, maLop, maMH);
    }

    private void showDiemDanhDialog(List<SinhVien> sinhVienList, String maLop, String maMH) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_diem_danh_list, null);
        
        // Thêm input số tiết
        android.widget.EditText edtSoTiet = dialogView.findViewById(R.id.edtSoTiet);
        RecyclerView rvSinhVien = dialogView.findViewById(R.id.rvSinhVienDiemDanh);
        rvSinhVien.setLayoutManager(new LinearLayoutManager(this));

        List<DiemDanh> diemDanhTemp = new ArrayList<>();
        for (SinhVien sv : sinhVienList) {
            DiemDanh dd = new DiemDanh();
            dd.setMaSv(sv.getMaSv());
            dd.setTenSV(sv.getTenSV());
            dd.setMaLop(maLop);
            dd.setMaMH(maMH);
            dd.setNgayDiemDanh(selectedDate);
            dd.setTrangThai("Vắng không phép"); // Mặc định là vắng, phải tích mới là có mặt
            diemDanhTemp.add(dd);
        }

        DiemDanhCheckAdapter checkAdapter = new DiemDanhCheckAdapter(this, diemDanhTemp);
        rvSinhVien.setAdapter(checkAdapter);

        builder.setTitle("Điểm danh - " + selectedDate);
        builder.setView(dialogView);
        builder.setPositiveButton("Lưu", (dialog, which) -> {
            String soTietStr = edtSoTiet.getText().toString().trim();
            if (soTietStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập số tiết", Toast.LENGTH_SHORT).show();
                return;
            }
            
            int soTiet;
            try {
                soTiet = Integer.parseInt(soTietStr);
                if (soTiet <= 0 || soTiet > 10) {
                    Toast.makeText(this, "Số tiết phải từ 1-10", Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Số tiết không hợp lệ", Toast.LENGTH_SHORT).show();
                return;
            }
            
            int countSaved = 0;
            int countCoMat = 0, countVang = 0;
            
            // DEBUG: In ra console để kiểm tra
            android.util.Log.d("DiemDanh", "=== BẮT ĐẦU LƯU ĐIỂM DANH ===");
            
            for (DiemDanh dd : diemDanhTemp) {
                dd.setGhiChu("Số tiết: " + soTiet);
                
                // DEBUG: In trạng thái
                android.util.Log.d("DiemDanh", dd.getMaSv() + " - " + dd.getTenSV() + ": " + dd.getTrangThai());
                
                // Đếm thống kê
                if ("Có mặt".equals(dd.getTrangThai())) {
                    countCoMat++;
                } else {
                    countVang++;
                }
                
                // Lưu hoặc cập nhật
                if (!db.checkDiemDanhExists(dd.getMaSv(), dd.getMaLop(), dd.getMaMH(), dd.getNgayDiemDanh())) {
                    long result = db.addDiemDanh(dd);
                    if (result > 0) countSaved++;
                } else {
                    int result = db.updateDiemDanh(dd);
                    if (result > 0) countSaved++;
                }
            }
            
            android.util.Log.d("DiemDanh", "=== KẾT QUẢ: Saved=" + countSaved + ", CoMat=" + countCoMat + ", Vang=" + countVang + " ===");
            
            String message = String.format("Đã lưu %d bản ghi (%d tiết)\nCó mặt: %d | Vắng: %d", 
                    countSaved, soTiet, countCoMat, countVang);
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            
            // Load lại để hiển thị danh sách vừa điểm danh
            loadDiemDanh();
        });
        builder.setNegativeButton("Hủy", null);
        builder.create().show();
    }

    private void loadDiemDanh() {
        int lopPosition = spinnerLop.getSelectedItemPosition();
        int monHocPosition = spinnerMonHoc.getSelectedItemPosition();
        
        if (lopPosition > 0 && monHocPosition > 0) {
            String selectedLopText = spinnerLop.getSelectedItem().toString();
            String maLop = selectedLopText.split(" - ")[0];
            
            String selectedMonText = spinnerMonHoc.getSelectedItem().toString();
            String maMH = selectedMonText.split(" - ")[0];
            
            diemDanhList = db.getDiemDanhByLopMonHocAndDate(maLop, maMH, selectedDate);
        } else if (lopPosition > 0) {
            String selectedLopText = spinnerLop.getSelectedItem().toString();
            String maLop = selectedLopText.split(" - ")[0];
            diemDanhList = db.getDiemDanhByLopAndDate(maLop, selectedDate);
        } else {
            diemDanhList = new ArrayList<>();
        }

        adapter.updateData(diemDanhList);
        
        // Thống kê chi tiết
        int coMat = 0, vangKhongPhep = 0, vangCoPhep = 0;
        for (DiemDanh dd : diemDanhList) {
            if ("Có mặt".equals(dd.getTrangThai())) {
                coMat++;
            } else if ("Vắng không phép".equals(dd.getTrangThai())) {
                vangKhongPhep++;
            } else if ("Vắng có phép".equals(dd.getTrangThai())) {
                vangCoPhep++;
            }
        }
        
        String thongKe = String.format("Tổng: %d | Có mặt: %d | Vắng KP: %d | Vắng CP: %d", 
                diemDanhList.size(), coMat, vangKhongPhep, vangCoPhep);
        tvThongTin.setText(thongKe);
    }

    private void showEditDialog(DiemDanh diemDanh) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Sửa điểm danh");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_diem_danh, null);
        TextView tvInfo = dialogView.findViewById(R.id.tvDiemDanhInfo);
        Spinner spinnerTrangThai = dialogView.findViewById(R.id.spinnerTrangThai);
        
        tvInfo.setText(diemDanh.getTenSV() + " - " + diemDanh.getMaSv());

        String[] trangThaiArray = {"Có mặt", "Vắng có phép", "Vắng không phép"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, trangThaiArray);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTrangThai.setAdapter(adapter);

        for (int i = 0; i < trangThaiArray.length; i++) {
            if (trangThaiArray[i].equals(diemDanh.getTrangThai())) {
                spinnerTrangThai.setSelection(i);
                break;
            }
        }

        builder.setView(dialogView);
        builder.setPositiveButton("Lưu", (dialog, which) -> {
            diemDanh.setTrangThai(spinnerTrangThai.getSelectedItem().toString());
            db.updateDiemDanh(diemDanh);
            Toast.makeText(this, "Đã cập nhật", Toast.LENGTH_SHORT).show();
            loadDiemDanh();
        });
        builder.setNegativeButton("Hủy", null);
        builder.create().show();
    }

    private void showDeleteConfirmation(DiemDanh diemDanh) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa điểm danh")
                .setMessage("Bạn có chắc muốn xóa bản ghi này?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    db.deleteDiemDanh(diemDanh.getId());
                    Toast.makeText(this, "Đã xóa", Toast.LENGTH_SHORT).show();
                    loadDiemDanh();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
    
    private void showLichSuDiemDanh() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_lich_su_diem_danh, null);
        
        Spinner spinnerLopLS = dialogView.findViewById(R.id.spinnerLopLichSu);
        Button btnChonNgayLS = dialogView.findViewById(R.id.btnChonNgayLichSu);
        TextView tvNgayLS = dialogView.findViewById(R.id.tvNgayLichSu);
        Button btnXemLS = dialogView.findViewById(R.id.btnXemLichSu);
        RecyclerView rvLichSu = dialogView.findViewById(R.id.rvLichSuDiemDanh);
        TextView tvKetQua = dialogView.findViewById(R.id.tvKetQuaLichSu);
        
        // Setup spinner lớp
        List<Lop> lopList;
        if (session.isLecturer()) {
            lopList = db.getLopByHomeroomTeacher(session.getUsername());
        } else {
            lopList = db.getAllLop();
        }
        
        List<String> lopNames = new ArrayList<>();
        lopNames.add("Chọn lớp");
        for (Lop lop : lopList) {
            lopNames.add(lop.getMaLop() + " - " + lop.getTenLop());
        }
        
        ArrayAdapter<String> lopAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, lopNames);
        lopAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLopLS.setAdapter(lopAdapter);
        
        // Calendar cho chọn ngày
        Calendar calendarLS = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        final String[] selectedDateLS = {sdf.format(calendarLS.getTime())};
        tvNgayLS.setText("Ngày: " + selectedDateLS[0]);
        
        btnChonNgayLS.setOnClickListener(v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                    (view, year, month, dayOfMonth) -> {
                        calendarLS.set(year, month, dayOfMonth);
                        selectedDateLS[0] = sdf.format(calendarLS.getTime());
                        tvNgayLS.setText("Ngày: " + selectedDateLS[0]);
                    },
                    calendarLS.get(Calendar.YEAR),
                    calendarLS.get(Calendar.MONTH),
                    calendarLS.get(Calendar.DAY_OF_MONTH));
            datePickerDialog.show();
        });
        
        // Setup RecyclerView
        rvLichSu.setLayoutManager(new LinearLayoutManager(this));
        List<DiemDanh> lichSuList = new ArrayList<>();
        DiemDanhAdapter lichSuAdapter = new DiemDanhAdapter(this, lichSuList);
        rvLichSu.setAdapter(lichSuAdapter);
        
        btnXemLS.setOnClickListener(v -> {
            int lopPos = spinnerLopLS.getSelectedItemPosition();
            if (lopPos == 0) {
                Toast.makeText(this, "Vui lòng chọn lớp", Toast.LENGTH_SHORT).show();
                return;
            }
            
            String selectedLopText = spinnerLopLS.getSelectedItem().toString();
            String maLop = selectedLopText.split(" - ")[0];
            
            List<DiemDanh> result = db.getDiemDanhByLopAndDate(maLop, selectedDateLS[0]);
            
            if (result.isEmpty()) {
                tvKetQua.setText("❌ Không tìm thấy lịch sử điểm danh của lớp " + maLop + " vào ngày " + selectedDateLS[0]);
                tvKetQua.setVisibility(android.view.View.VISIBLE);
                rvLichSu.setVisibility(android.view.View.GONE);
            } else {
                tvKetQua.setVisibility(android.view.View.GONE);
                rvLichSu.setVisibility(android.view.View.VISIBLE);
                lichSuList.clear();
                lichSuList.addAll(result);
                lichSuAdapter.updateData(lichSuList);
                
                // Thống kê
                int coMat = 0, vangKP = 0, vangCP = 0;
                for (DiemDanh dd : result) {
                    if ("Có mặt".equals(dd.getTrangThai())) coMat++;
                    else if ("Vắng không phép".equals(dd.getTrangThai())) vangKP++;
                    else if ("Vắng có phép".equals(dd.getTrangThai())) vangCP++;
                }
                tvKetQua.setText(String.format("✅ Tìm thấy %d bản ghi | Có mặt: %d | Vắng KP: %d | Vắng CP: %d",
                        result.size(), coMat, vangKP, vangCP));
                tvKetQua.setVisibility(android.view.View.VISIBLE);
            }
        });
        
        builder.setTitle("Xem lịch sử điểm danh");
        builder.setView(dialogView);
        builder.setNegativeButton("Đóng", null);
        builder.create().show();
    }

    private void showThongKe() {
        int lopPosition = spinnerLop.getSelectedItemPosition();
        int monHocPosition = spinnerMonHoc.getSelectedItemPosition();

        if (lopPosition == 0 || monHocPosition == 0) {
            Toast.makeText(this, "Vui lòng chọn lớp và môn học", Toast.LENGTH_SHORT).show();
            return;
        }

        String selectedLopText = spinnerLop.getSelectedItem().toString();
        String maLop = selectedLopText.split(" - ")[0];

        String selectedMonText = spinnerMonHoc.getSelectedItem().toString();
        String maMH = selectedMonText.split(" - ")[0];

        List<SinhVien> sinhVienList = db.getSinhVienByLop(maLop);
        
        StringBuilder thongKe = new StringBuilder();
        thongKe.append("THỐNG KÊ ĐIỂM DANH\n");
        thongKe.append("Lớp: ").append(selectedLopText).append("\n");
        thongKe.append("Môn: ").append(selectedMonText).append("\n\n");

        for (SinhVien sv : sinhVienList) {
            int coMat = db.getThongKeDiemDanh(sv.getMaSv(), maLop, maMH, "Có mặt");
            int vangCoPhep = db.getThongKeDiemDanh(sv.getMaSv(), maLop, maMH, "Vắng có phép");
            int vangKhongPhep = db.getThongKeDiemDanh(sv.getMaSv(), maLop, maMH, "Vắng không phép");
            int tong = coMat + vangCoPhep + vangKhongPhep;

            thongKe.append(sv.getTenSV()).append(" (").append(sv.getMaSv()).append(")\n");
            thongKe.append("  - Có mặt: ").append(coMat).append("/").append(tong).append("\n");
            thongKe.append("  - Vắng CP: ").append(vangCoPhep).append("/").append(tong).append("\n");
            thongKe.append("  - Vắng KP: ").append(vangKhongPhep).append("/").append(tong).append("\n");
            
            if (tong > 0) {
                float tyLe = (float) coMat / tong * 100;
                thongKe.append("  - Tỷ lệ: ").append(String.format("%.1f", tyLe)).append("%\n");
            }
            thongKe.append("\n");
        }

        new AlertDialog.Builder(this)
                .setTitle("Thống kê điểm danh")
                .setMessage(thongKe.toString())
                .setPositiveButton("Đóng", null)
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
