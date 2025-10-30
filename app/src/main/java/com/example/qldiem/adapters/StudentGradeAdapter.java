package com.example.qldiem.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qldiem.R;
import com.example.qldiem.models.SinhVien;

import java.util.List;

public class StudentGradeAdapter extends RecyclerView.Adapter<StudentGradeAdapter.ViewHolder> {
    
    private Context context;
    private List<SinhVien> list;
    private OnStudentClickListener listener;

    public interface OnStudentClickListener {
        void onStudentClick(SinhVien sinhVien);
    }

    public StudentGradeAdapter(Context context, List<SinhVien> list, OnStudentClickListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_student_grade, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SinhVien sv = list.get(position);
        
        holder.tvMaSv.setText(sv.getMaSv());
        holder.tvTenSV.setText(sv.getTenSV());
        holder.tvEmail.setText(sv.getEmail());
        
        holder.cardView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onStudentClick(sv);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvMaSv, tvTenSV, tvEmail;

        ViewHolder(View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            tvMaSv = itemView.findViewById(R.id.tvMaSv);
            tvTenSV = itemView.findViewById(R.id.tvTenSV);
            tvEmail = itemView.findViewById(R.id.tvEmail);
        }
    }
}
