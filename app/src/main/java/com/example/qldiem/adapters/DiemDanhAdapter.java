package com.example.qldiem.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qldiem.R;
import com.example.qldiem.models.DiemDanh;

import java.util.List;

public class DiemDanhAdapter extends RecyclerView.Adapter<DiemDanhAdapter.ViewHolder> {
    private Context context;
    private List<DiemDanh> diemDanhList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(DiemDanh diemDanh);
        void onItemLongClick(DiemDanh diemDanh);
    }

    public DiemDanhAdapter(Context context, List<DiemDanh> diemDanhList) {
        this.context = context;
        this.diemDanhList = diemDanhList;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_diem_danh, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DiemDanh diemDanh = diemDanhList.get(position);
        
        holder.tvMaSv.setText("MSSV: " + diemDanh.getMaSv());
        holder.tvTenSV.setText(diemDanh.getTenSV());
        holder.tvNgay.setText(diemDanh.getNgayDiemDanh());
        holder.tvTrangThai.setText(diemDanh.getTrangThai());
        holder.tvMonHoc.setText(diemDanh.getTenMonHoc());
        
        // Màu sắc theo trạng thái
        if (diemDanh.getTrangThai().equals("Có mặt")) {
            holder.tvTrangThai.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
        } else if (diemDanh.getTrangThai().equals("Vắng có phép")) {
            holder.tvTrangThai.setTextColor(context.getResources().getColor(android.R.color.holo_orange_dark));
        } else {
            holder.tvTrangThai.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
        }
        
        if (diemDanh.getGhiChu() != null && !diemDanh.getGhiChu().isEmpty()) {
            holder.tvGhiChu.setVisibility(View.VISIBLE);
            holder.tvGhiChu.setText("Ghi chú: " + diemDanh.getGhiChu());
        } else {
            holder.tvGhiChu.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(diemDanh);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onItemLongClick(diemDanh);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return diemDanhList.size();
    }

    public void updateData(List<DiemDanh> newList) {
        this.diemDanhList = newList;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMaSv, tvTenSV, tvNgay, tvTrangThai, tvMonHoc, tvGhiChu;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMaSv = itemView.findViewById(R.id.tvMaSv);
            tvTenSV = itemView.findViewById(R.id.tvTenSV);
            tvNgay = itemView.findViewById(R.id.tvNgay);
            tvTrangThai = itemView.findViewById(R.id.tvTrangThai);
            tvMonHoc = itemView.findViewById(R.id.tvMonHoc);
            tvGhiChu = itemView.findViewById(R.id.tvGhiChu);
        }
    }
}
