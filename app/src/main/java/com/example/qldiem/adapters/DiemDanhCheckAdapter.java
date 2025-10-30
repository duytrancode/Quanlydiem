package com.example.qldiem.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qldiem.R;
import com.example.qldiem.models.DiemDanh;
import java.util.List;

/**
 * Adapter cho RecyclerView hiển thị danh sách điểm danh với checkbox
 *
 * CÔNG DỤNG:
 * - Kết nối dữ liệu điểm danh với RecyclerView trong giao diện người dùng
 * - Tạo và cấu hình các viewholder để hiển thị thông tin từng bản ghi điểm danh
 * - Xử lý sự kiện click checkbox để đánh dấu có mặt/vắng mặt
 * - Hiển thị thông tin chi tiết: mã sinh viên, tên sinh viên, trạng thái điểm danh
 *
 * CÁC THÀNH PHẦN CHÍNH:
 * - context: Context của activity để tạo view và truy cập tài nguyên
 * - list: Danh sách điểm danh để hiển thị trong RecyclerView
 * - ViewHolder: Lớp nội tại để ánh xạ các thành phần giao diện trong mỗi mục
 *
 * NẾU KHÔNG CÓ ADAPTER NÀY:
 * - Không thể hiển thị danh sách điểm danh trong RecyclerView
 * - Người dùng không thể thấy thông tin điểm danh trên giao diện
 * - Không thể thực hiện thao tác đánh dấu có mặt/vắng mặt
 */
public class DiemDanhCheckAdapter extends RecyclerView.Adapter<DiemDanhCheckAdapter.ViewHolder> {
    
    // Context của activity để tạo view và truy cập tài nguyên
    private Context context;
    
    // Danh sách điểm danh để hiển thị trong RecyclerView
    private List<DiemDanh> list;

    /**
     * Hàm khởi tạo adapter cho danh sách điểm danh
     *
     * CÔNG DỤNG:
     * - Khởi tạo adapter với context và danh sách điểm danh
     * - Gán các tham số truyền vào cho các thuộc tính của lớp
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - Context context: context của activity để tạo view và truy cập tài nguyên
     * - List<DiemDanh> list: danh sách điểm danh để hiển thị
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Không thể tạo adapter để hiển thị danh sách điểm danh
     * - RecyclerView sẽ không có dữ liệu để hiển thị
     */
    public DiemDanhCheckAdapter(Context context, List<DiemDanh> list) {
        this.context = context;
        this.list = list;
    }

    /**
     * Hàm tạo viewholder mới khi RecyclerView cần hiển thị một mục mới
     *
     * CÔNG DỤNG:
     * - Tạo và trả về ViewHolder mới với layout item_diem_danh_check
     * - LayoutInflater được sử dụng để chuyển layout XML thành view
     * - ViewHolder mới được tạo sẽ được onBindViewHolder liên kết dữ liệu
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - ViewGroup parent: ViewGroup chứa item view
     * - int viewType: loại view để xác định layout nào sử dụng
     *
     * GIÁ TRỊ TRẢ VỀ:
     * - ViewHolder: ViewHolder mới được tạo từ layout item_diem_danh_check
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - RecyclerView không thể tạo các mục mới để hiển thị
     * - Danh sách sẽ trống không có mục nào được hiển thị
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_diem_danh_check, parent, false);
        return new ViewHolder(v);
    }

    /**
     * Hàm liên kết dữ liệu điểm danh với các thành phần giao diện trong ViewHolder
     *
     * CÔNG DỤNG:
     * - Ánh xạ dữ liệu từ điểm danh vào các thành phần TextView và CheckBox
     * - Hiển thị thông tin chi tiết của điểm danh: mã sinh viên, tên sinh viên
     * - Thiết lập trạng thái checkbox dựa trên trạng thái điểm danh
     * - Xử lý sự kiện thay đổi checkbox để cập nhật trạng thái điểm danh
     *
     * CÁC BIẾN TRONG HÀM:
     * - dd: đối tượng điểm danh tại vị trí position
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - ViewHolder holder: ViewHolder chứa các thành phần giao diện
     * - int position: vị trí của điểm danh trong danh sách
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Dữ liệu điểm danh sẽ không được hiển thị trong các mục
     * - Người dùng sẽ không thấy thông tin điểm danh trên giao diện
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DiemDanh dd = list.get(position);
        holder.tvSinhVien.setText(dd.getMaSv() + " - " + dd.getTenSV());
        
        // Xóa listener cũ trước để tránh trigger không mong muốn
        holder.cbCoMat.setOnCheckedChangeListener(null);
        
        // Thiết lập trạng thái checkbox dựa trên trạng thái điểm danh
        boolean isPresent = "Có mặt".equals(dd.getTrangThai());
        holder.cbCoMat.setChecked(isPresent);
        
        // DEBUG: Log để kiểm tra
        android.util.Log.d("DiemDanhCheckAdapter", "Bind: " + dd.getMaSv() + " - Trạng thái: " + dd.getTrangThai() + ", isChecked: " + isPresent);
        
        // Set listener mới sau khi đã set checked
        holder.cbCoMat.setOnCheckedChangeListener((buttonView, isChecked) -> {
            String newStatus = isChecked ? "Có mặt" : "Vắng không phép";
            dd.setTrangThai(newStatus);
            android.util.Log.d("DiemDanhCheckAdapter", "Change: " + dd.getMaSv() + " -> " + newStatus);
        });
    }

    /**
     * Hàm trả về số lượng mục trong danh sách điểm danh
     *
     * CÔNG DỤNG:
     * - Trả về kích thước của danh sách điểm danh
     * - RecyclerView sử dụng giá trị này để biết cần bao nhiêu mục để hiển thị
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - Không có đối số đầu vào
     *
     * GIÁ TRỊ TRẢ VỀ:
     * - int: số lượng điểm danh trong danh sách
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - RecyclerView không biết có bao nhiêu mục để hiển thị
     * - Danh sách sẽ không hiển thị bất kỳ mục nào
     */
    @Override
    public int getItemCount() {
        return list.size();
    }

    /**
     * Lớp ViewHolder để ánh xạ và giữ tham chiếu đến các view trong mỗi mục danh sách
     *
     * CÔNG DỤNG:
     * - Tối ưu hóa hiệu suất bằng cách giữ tham chiếu đến các view
     * - Tránh việc tìm kiếm view nhiều lần trong onBindViewHolder
     * - Giúp quản lý các thành phần giao diện trong mỗi mục điểm danh
     *
     * CÁC THÀNH PHẦN CHÍNH:
     * - tvSinhVien: TextView hiển thị mã và tên sinh viên
     * - cbCoMat: CheckBox để đánh dấu có mặt/vắng mặt
     *
     * NẾU KHÔNG CÓ LỚP NÀY:
     * - Không thể ánh xạ các thành phần giao diện trong mỗi mục
     * - RecyclerView sẽ không thể hiển thị đúng thông tin cho mỗi điểm danh
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        // TextView hiển thị thông tin sinh viên
        TextView tvSinhVien;
        // CheckBox để đánh dấu có mặt/vắng mặt
        CheckBox cbCoMat;
        
        /**
         * Hàm khởi tạo ViewHolder, ánh xạ các thành phần giao diện từ view
         *
         * CÔNG DỤNG:
         * - Kết nối các thành phần giao diện trong layout item với các biến trong lớp
         * - Tạo tham chiếu đến các view để sử dụng trong onBindViewHolder
         *
         * CÁC BIẾN TRONG HÀM:
         * - Không có biến cục bộ
         *
         * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
         * - View v: view của một mục điểm danh đã được inflate
         *
         * NẾU KHÔNG CÓ HÀM NÀY:
         * - Không thể ánh xạ các thành phần giao diện
         * - Dữ liệu điểm danh sẽ không được hiển thị đúng vị trí
         */
        ViewHolder(View v) {
            super(v);
            tvSinhVien = v.findViewById(R.id.tvSinhVien);
            cbCoMat = v.findViewById(R.id.cbCoMat);
        }
    }
}