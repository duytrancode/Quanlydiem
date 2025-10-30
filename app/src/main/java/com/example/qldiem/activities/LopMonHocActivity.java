package com.example.qldiem.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qldiem.R;
import com.example.qldiem.adapters.MonHocManageAdapter;
import com.example.qldiem.database.DatabaseHelper;
import com.example.qldiem.models.Lop;
import com.example.qldiem.models.MonHoc;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class LopMonHocActivity extends AppCompatActivity implements MonHocManageAdapter.OnItemClickListener {
    
    private RecyclerView recyclerView;
    private MonHocManageAdapter adapter;
    private DatabaseHelper db;
    private FloatingActionButton fabAdd;
    private String maLop;
    private String tenLop;
    private List<MonHoc> monHocList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lop_mon_hoc);

        maLop = getIntent().getStringExtra("maLop");
        tenLop = getIntent().getStringExtra("tenLop");

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Môn Học - " + tenLop);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerView);
        fabAdd = findViewById(R.id.fabAdd);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        fabAdd.setOnClickListener(v -> showAddMonHocDialog());

        loadMonHoc();
    }

    private void loadMonHoc() {
        monHocList = db.getMonHocByLop(maLop);
        adapter = new MonHocManageAdapter(this, monHocList, this);
        recyclerView.setAdapter(adapter);
    }

    private void showAddMonHocDialog() {
        List<MonHoc> availableMonHoc = db.getMonHocNotInLop(maLop);
        
        if (availableMonHoc.isEmpty()) {
            Toast.makeText(this, "Tất cả môn học đã được thêm vào lớp", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Thêm Môn Học Vào Lớp");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        CheckBox[] checkBoxes = new CheckBox[availableMonHoc.size()];
        
        for (int i = 0; i < availableMonHoc.size(); i++) {
            MonHoc mh = availableMonHoc.get(i);
            checkBoxes[i] = new CheckBox(this);
            checkBoxes[i].setText(mh.getTenMonHoc() + " (" + mh.getMaMH() + ") - " + mh.getTc() + " tín chỉ");
            checkBoxes[i].setTag(mh.getMaMH());
            layout.addView(checkBoxes[i]);
        }

        builder.setView(layout);

        builder.setPositiveButton("Thêm", (dialog, which) -> {
            int count = 0;
            for (CheckBox cb : checkBoxes) {
                if (cb.isChecked()) {
                    String maMH = (String) cb.getTag();
                    db.addMonHocToLop(maLop, maMH);
                    count++;
                }
            }
            if (count > 0) {
                Toast.makeText(this, "Đã thêm " + count + " môn học", Toast.LENGTH_SHORT).show();
                loadMonHoc();
            }
        });

        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    @Override
    public void onDeleteClick(MonHoc monHoc) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc muốn xóa môn " + monHoc.getTenMonHoc() + " khỏi lớp?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    int result = db.removeMonHocFromLop(maLop, monHoc.getMaMH());
                    if (result > 0) {
                        Toast.makeText(this, "Đã xóa môn học khỏi lớp", Toast.LENGTH_SHORT).show();
                        loadMonHoc();
                    } else {
                        Toast.makeText(this, "Xóa thất bại", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
