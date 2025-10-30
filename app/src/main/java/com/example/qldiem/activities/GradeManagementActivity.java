package com.example.qldiem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qldiem.R;
import com.example.qldiem.adapters.ClassCardAdapter;
import com.example.qldiem.database.DatabaseHelper;
import com.example.qldiem.models.Lop;
import com.example.qldiem.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class GradeManagementActivity extends AppCompatActivity implements ClassCardAdapter.OnClassClickListener {

    private RecyclerView recyclerView;
    private ClassCardAdapter adapter;
    private DatabaseHelper db;
    private List<Lop> lopList;
    private SessionManager session;
    private TextView tvEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_class_selection);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Chọn lớp để quản lý điểm");
        }

        session = new SessionManager(this);
        db = new DatabaseHelper(this);

        recyclerView = findViewById(R.id.recyclerViewClasses);
        tvEmptyState = findViewById(R.id.tvEmptyClasses);
        
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        
        lopList = new ArrayList<>();
        adapter = new ClassCardAdapter(this, lopList, this);
        recyclerView.setAdapter(adapter);

        loadData();
    }

    private void loadData() {
        lopList.clear();
        
        if (session.isLecturer()) {
            lopList.addAll(db.getLopByHomeroomTeacher(session.getUsername()));
        } else {
            lopList.addAll(db.getAllLop());
        }
        
        adapter.notifyDataSetChanged();
        
        if (lopList.isEmpty()) {
            if (tvEmptyState != null) {
                tvEmptyState.setText("Không có lớp nào để quản lý");
                tvEmptyState.setVisibility(View.VISIBLE);
            }
            recyclerView.setVisibility(View.GONE);
            Toast.makeText(this, "Không có lớp nào", Toast.LENGTH_SHORT).show();
        } else {
            if (tvEmptyState != null) {
                tvEmptyState.setVisibility(View.GONE);
            }
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onClassClick(Lop lop) {
        Intent intent = new Intent(this, StudentGradeListActivity.class);
        intent.putExtra("maLop", lop.getMaLop());
        intent.putExtra("tenLop", lop.getTenLop());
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
