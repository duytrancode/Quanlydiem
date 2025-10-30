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
import com.example.qldiem.database.DatabaseHelper;
import com.example.qldiem.models.Lop;

import java.util.List;
import java.util.Random;

public class ClassCardAdapter extends RecyclerView.Adapter<ClassCardAdapter.ViewHolder> {
    
    private Context context;
    private List<Lop> list;
    private OnClassClickListener listener;
    private DatabaseHelper db;
    
    private static final int[] COLORS = {
        0xFF2196F3, // Blue
        0xFF4CAF50, // Green
        0xFFFF9800, // Orange
        0xFF9C27B0, // Purple
        0xFFE91E63, // Pink
        0xFF00BCD4, // Cyan
        0xFFFF5722, // Deep Orange
        0xFF009688  // Teal
    };

    public interface OnClassClickListener {
        void onClassClick(Lop lop);
    }

    public ClassCardAdapter(Context context, List<Lop> list, OnClassClickListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
        this.db = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_class_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Lop lop = list.get(position);
        
        holder.tvMaLop.setText(lop.getMaLop());
        holder.tvTenLop.setText(lop.getTenLop());
        
        int studentCount = db.getStudentCountByClass(lop.getMaLop());
        holder.tvStudentCount.setText(studentCount + " sinh viên");
        
        int colorIndex = position % COLORS.length;
        holder.cardView.setCardBackgroundColor(COLORS[colorIndex]);
        
        holder.cardView.setOnClickListener(v -> listener.onClassClick(lop));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvMaLop, tvTenLop, tvStudentCount;
        
        ViewHolder(View v) {
            super(v);
            cardView = (CardView) v;
            tvMaLop = v.findViewById(R.id.tvMaLop);
            tvTenLop = v.findViewById(R.id.tvTenLop);
            tvStudentCount = v.findViewById(R.id.tvStudentCount);
        }
    }
}
