package com.example.qldiem.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qldiem.R;
import com.example.qldiem.adapters.SinhVienAdapter;
import com.example.qldiem.database.DatabaseHelper;
import com.example.qldiem.models.SinhVien;
import com.example.qldiem.utils.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class StudentListActivity extends AppCompatActivity implements SinhVienAdapter.OnItemClickListener {

    private RecyclerView recyclerView;
    private SinhVienAdapter adapter;
    private DatabaseHelper db;
    private List<SinhVien> sinhVienList;
    private FloatingActionButton fabAdd;
    private SearchView searchView;
    private SessionManager session;
    private String maLop;
    private String tenLop;
    private TextView tvEmptyState;
    private List<SinhVien> allStudentsInClass;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_list);

        maLop = getIntent().getStringExtra("maLop");
        tenLop = getIntent().getStringExtra("tenLop");

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Sinh viên - " + tenLop);
        }

        session = new SessionManager(this);
        db = new DatabaseHelper(this);

        recyclerView = findViewById(R.id.recyclerViewStudents);
        fabAdd = findViewById(R.id.fabAddStudent);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        sinhVienList = new ArrayList<>();
        allStudentsInClass = new ArrayList<>();
        adapter = new SinhVienAdapter(this, sinhVienList, this);
        recyclerView.setAdapter(adapter);

        loadData();

        if (session.isLecturer()) {
            fabAdd.setOnClickListener(v -> showSelectExistingStudentDialog());
        } else {
            fabAdd.setOnClickListener(v -> {
                Intent intent = new Intent(StudentListActivity.this, AddEditSinhVienActivity.class);
                intent.putExtra("maLop", maLop);
                startActivity(intent);
            });
        }
    }

    private void loadData() {
        sinhVienList.clear();
        allStudentsInClass.clear();
        
        List<SinhVien> students = db.getSinhVienByClass(maLop);
        allStudentsInClass.addAll(students);
        sinhVienList.addAll(students);
        
        adapter.notifyDataSetChanged();
        
        if (sinhVienList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_search, menu);
        
        MenuItem searchItem = menu.findItem(R.id.action_search);
        searchView = (SearchView) searchItem.getActionView();
        
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                searchSinhVien(newText);
                return true;
            }
        });
        
        return true;
    }

    private void searchSinhVien(String keyword) {
        if (keyword.isEmpty()) {
            sinhVienList.clear();
            sinhVienList.addAll(allStudentsInClass);
        } else {
            sinhVienList.clear();
            for (SinhVien sv : allStudentsInClass) {
                if (sv.getMaSv().toLowerCase().contains(keyword.toLowerCase()) ||
                    sv.getTenSV().toLowerCase().contains(keyword.toLowerCase()) ||
                    sv.getEmail().toLowerCase().contains(keyword.toLowerCase())) {
                    sinhVienList.add(sv);
                }
            }
        }
        adapter.notifyDataSetChanged();
        
        if (sinhVienList.isEmpty()) {
            tvEmptyState.setText("Không tìm thấy sinh viên phù hợp");
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onItemClick(SinhVien sinhVien) {
        Intent intent = new Intent(this, AddEditSinhVienActivity.class);
        intent.putExtra("maSv", sinhVien.getMaSv());
        
        if (session.isLecturer()) {
            intent.putExtra("isHomeroomTeacher", true);
        }
        
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(SinhVien sinhVien) {
        if (session.isLecturer()) {
            boolean isHomeroom = db.isLecturerHomeroomTeacher(session.getUsername(), sinhVien.getMaLop());
            if (!isHomeroom) {
                Toast.makeText(this, "Bạn không có quyền xóa sinh viên này", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc muốn xóa sinh viên " + sinhVien.getTenSV() + "?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    int result = db.deleteSinhVien(sinhVien.getMaSv());
                    if (result > 0) {
                        Toast.makeText(this, "Đã xóa sinh viên", Toast.LENGTH_SHORT).show();
                        loadData();
                    } else {
                        Toast.makeText(this, "Xóa thất bại", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showSelectExistingStudentDialog() {
        List<SinhVien> allStudents = db.getAllSinhVien();
        
        List<SinhVien> filteredStudents = new ArrayList<>();
        for (SinhVien sv : allStudents) {
            if (!maLop.equals(sv.getMaLop())) {
                filteredStudents.add(sv);
            }
        }
        
        if (filteredStudents.isEmpty()) {
            Toast.makeText(this, "Không có sinh viên nào có thể thêm vào lớp này", Toast.LENGTH_LONG).show();
            return;
        }
        
        List<String> studentNames = new ArrayList<>();
        for (SinhVien sv : filteredStudents) {
            String currentClass = sv.getMaLop() != null ? " (" + sv.getMaLop() + ")" : " (Chưa có lớp)";
            studentNames.add(sv.getMaSv() + " - " + sv.getTenSV() + currentClass);
        }
        
        new AlertDialog.Builder(this)
                .setTitle("Chọn sinh viên để thêm vào " + tenLop)
                .setItems(studentNames.toArray(new String[0]), (dialog, which) -> {
                    SinhVien selectedStudent = filteredStudents.get(which);
                    assignStudentToClass(selectedStudent);
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
    
    private void assignStudentToClass(SinhVien student) {
        student.setMaLop(maLop);
        
        int result = db.updateSinhVien(student);
        
        if (result > 0) {
            Toast.makeText(this, "Đã thêm sinh viên " + student.getTenSV() + " vào lớp " + tenLop, Toast.LENGTH_LONG).show();
            loadData();
        } else {
            Toast.makeText(this, "Lỗi khi thêm sinh viên vào lớp", Toast.LENGTH_SHORT).show();
        }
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
