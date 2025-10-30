package com.example.qldiem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qldiem.R;
import com.example.qldiem.adapters.StudentGradeAdapter;
import com.example.qldiem.database.DatabaseHelper;
import com.example.qldiem.models.SinhVien;
import com.example.qldiem.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class StudentGradeListActivity extends AppCompatActivity implements StudentGradeAdapter.OnStudentClickListener {

    private RecyclerView recyclerView;
    private StudentGradeAdapter adapter;
    private DatabaseHelper db;
    private List<SinhVien> sinhVienList;
    private SessionManager session;
    private String maLop;
    private String tenLop;
    private TextView tvEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_grade_list);

        maLop = getIntent().getStringExtra("maLop");
        tenLop = getIntent().getStringExtra("tenLop");

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Quản lý điểm - " + tenLop);
        }

        session = new SessionManager(this);
        db = new DatabaseHelper(this);

        recyclerView = findViewById(R.id.recyclerViewStudentGrades);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        sinhVienList = new ArrayList<>();
        adapter = new StudentGradeAdapter(this, sinhVienList, this);
        recyclerView.setAdapter(adapter);

        loadData();
    }

    private void loadData() {
        sinhVienList.clear();
        
        List<SinhVien> students = db.getSinhVienByClass(maLop);
        sinhVienList.addAll(students);
        
        adapter.notifyDataSetChanged();
        
        if (sinhVienList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            tvEmptyState.setText("Không có sinh viên nào trong lớp này");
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
    public void onStudentClick(SinhVien sinhVien) {
        Intent intent = new Intent(this, StudentGradeDetailActivity.class);
        intent.putExtra("maSv", sinhVien.getMaSv());
        intent.putExtra("tenSv", sinhVien.getTenSV());
        intent.putExtra("maLop", maLop);
        startActivity(intent);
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
