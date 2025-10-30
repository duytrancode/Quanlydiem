package com.example.qldiem.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qldiem.R;
import com.example.qldiem.models.MonHoc;
import java.util.List;

public class StudentCourseAdapter extends RecyclerView.Adapter<StudentCourseAdapter.ViewHolder> {
    
    private Context context;
    private List<MonHoc> list;

    public StudentCourseAdapter(Context context, List<MonHoc> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.item_student_course, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MonHoc mh = list.get(position);
        holder.tvMa.setText("Mã MH: " + mh.getMaMH());
        holder.tvTen.setText(mh.getTenMonHoc());
        holder.tvTinChi.setText("Số tín chỉ: " + mh.getTc());
    }

    @Override
    public int getItemCount() { 
        return list.size(); 
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMa, tvTen, tvTinChi;
        
        ViewHolder(View v) {
            super(v);
            tvMa = v.findViewById(R.id.tvMaMH);
            tvTen = v.findViewById(R.id.tvTenMH);
            tvTinChi = v.findViewById(R.id.tvTinChi);
        }
    }
}
