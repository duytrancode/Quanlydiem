package com.example.qldiem.activities;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qldiem.R;
import com.example.qldiem.adapters.StudentCourseAdapter;
import com.example.qldiem.database.DatabaseHelper;
import com.example.qldiem.models.MonHoc;
import com.example.qldiem.models.SinhVien;
import com.example.qldiem.utils.SessionManager;
import java.util.List;

public class StudentCourseListActivity extends AppCompatActivity {
    
    private RecyclerView recyclerView;
    private StudentCourseAdapter adapter;
    private DatabaseHelper db;
    private SessionManager session;
    private List<MonHoc> monHocList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_course_list);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Danh Sách Môn Học");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = new DatabaseHelper(this);
        session = new SessionManager(this);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadMonHoc();
    }

    private void loadMonHoc() {
        // Lấy thông tin sinh viên từ username
        String username = session.getUsername();
        SinhVien sinhVien = db.getSinhVienByMa(username);
        
        if (sinhVien != null && sinhVien.getMaLop() != null) {
            // Lấy môn học theo lớp của sinh viên
            monHocList = db.getMonHocByLop(sinhVien.getMaLop());
            
            if (monHocList.isEmpty()) {
                Toast.makeText(this, "Lớp của bạn chưa có môn học nào", Toast.LENGTH_SHORT).show();
            }
        } else {
            monHocList = db.getAllMonHoc();
            Toast.makeText(this, "Không tìm thấy thông tin lớp học", Toast.LENGTH_SHORT).show();
        }
        
        adapter = new StudentCourseAdapter(this, monHocList);
        recyclerView.setAdapter(adapter);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
