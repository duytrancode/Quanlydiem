package com.example.qldiem.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qldiem.R;
import com.example.qldiem.models.SinhVien;
import com.example.qldiem.utils.ImageUtils;
import java.util.List;

/**
 * Adapter cho RecyclerView hiển thị danh sách sinh viên
 *
 * CÔNG DỤNG:
 * - Kết nối dữ liệu sinh viên với RecyclerView trong giao diện người dùng
 * - Tạo và cấu hình các viewholder để hiển thị thông tin từng sinh viên
 * - Xử lý sự kiện click cho từng mục sinh viên (xem/sửa và xóa)
 * - Hiển thị ảnh đại diện của sinh viên nếu có
 *
 * CÁC THÀNH PHẦN CHÍNH:
 * - context: Context của activity để tạo view và truy cập tài nguyên
 * - list: Danh sách sinh viên để hiển thị trong RecyclerView
 * - listener: Interface xử lý sự kiện click cho từng mục sinh viên
 * - ViewHolder: Lớp nội tại để ánh xạ các thành phần giao diện trong mỗi mục
 *
 * NẾU KHÔNG CÓ ADAPTER NÀY:
 * - Không thể hiển thị danh sách sinh viên trong RecyclerView
 * - Người dùng không thể thấy thông tin sinh viên trên giao diện
 * - Không thể thực hiện thao tác xem/sửa/xóa sinh viên
 */
public class SinhVienAdapter extends RecyclerView.Adapter<SinhVienAdapter.ViewHolder> {
    // Context của activity để tạo view và truy cập tài nguyên
    private Context context;
    
    // Danh sách sinh viên để hiển thị trong RecyclerView
    private List<SinhVien> list;
    
    // Interface xử lý sự kiện click cho từng mục sinh viên
    private OnItemClickListener listener;

    /**
     * Interface định nghĩa các sự kiện click cho adapter sinh viên
     *
     * CÔNG DỤNG:
     * - Xác định các phương thức xử lý sự kiện click cho mục sinh viên
     * - Cho phép activity xử lý các hành động khi người dùng tương tác với sinh viên
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - SinhVien sinhVien: đối tượng sinh viên được click
     *
     * NẾU KHÔNG CÓ INTERFACE NÀY:
     * - Không thể xử lý sự kiện click cho từng mục sinh viên
     * - Người dùng không thể tương tác với danh sách sinh viên
     */
    public interface OnItemClickListener {
        /**
         * Hàm xử lý sự kiện khi người dùng click vào một sinh viên
         *
         * CÔNG DỤNG:
         * - Xử lý hành động khi người dùng nhấn vào một mục sinh viên
         * - Thường được dùng để mở giao diện xem chi tiết hoặc chỉnh sửa sinh viên
         *
         * CÁC BIẾN TRONG HÀM:
         * - Không có biến cục bộ
         *
         * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
         * - SinhVien sinhVien: đối tượng sinh viên được người dùng click
         *
         * NẾU KHÔNG CÓ HÀM NÀY:
         * - Không thể mở giao diện xem/sửa khi click vào sinh viên
         * - Tính năng tương tác với sinh viên sẽ không hoạt động
         */
        void onItemClick(SinhVien sinhVien);
        
        /**
         * Hàm xử lý sự kiện khi người dùng click nút xóa của một sinh viên
         *
         * CÔNG DỤNG:
         * - Xử lý hành động khi người dùng nhấn nút xóa của một mục sinh viên
         * - Thường được dùng để mở dialog xác nhận xóa sinh viên
         *
         * CÁC BIẾN TRONG HÀM:
         * - Không có biến cục bộ
         *
         * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
         * - SinhVien sinhVien: đối tượng sinh viên cần xóa
         *
         * NẾU KHÔNG CÓ HÀM NÀY:
         * - Không thể xóa sinh viên khi click nút xóa
         * - Tính năng xóa sinh viên sẽ không hoạt động
         */
        void onDeleteClick(SinhVien sinhVien);
    }

    /**
     * Hàm khởi tạo adapter cho danh sách sinh viên
     *
     * CÔNG DỤNG:
     * - Khởi tạo adapter với context, danh sách sinh viên và interface xử lý sự kiện
     * - Gán các tham số truyền vào cho các thuộc tính của lớp
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - Context context: context của activity để tạo view và truy cập tài nguyên
     * - List<SinhVien> list: danh sách sinh viên để hiển thị
     * - OnItemClickListener listener: interface xử lý sự kiện click
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Không thể tạo adapter để hiển thị danh sách sinh viên
     * - RecyclerView sẽ không có dữ liệu để hiển thị
     */
    public SinhVienAdapter(Context context, List<SinhVien> list, OnItemClickListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    /**
     * Hàm tạo viewholder mới khi RecyclerView cần hiển thị một mục mới
     *
     * CÔNG DỤNG:
     * - Tạo và trả về ViewHolder mới với layout item_sinh_vien
     * - LayoutInflater được sử dụng để chuyển layout XML thành view
     * - ViewHolder mới được tạo sẽ được onBindViewHolder liên kết dữ liệu
     *
     * CÁC BIẾN TRONG HÀM:
     * - view: View được tạo từ layout item_sinh_vien
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - ViewGroup parent: ViewGroup chứa item view
     * - int viewType: loại view để xác định layout nào sử dụng
     *
     * GIÁ TRỊ TRẢ VỀ:
     * - ViewHolder: ViewHolder mới được tạo từ layout item_sinh_vien
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - RecyclerView không thể tạo các mục mới để hiển thị
     * - Danh sách sẽ trống không có mục nào được hiển thị
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_sinh_vien, parent, false);
        return new ViewHolder(view);
    }

    /**
     * Hàm liên kết dữ liệu sinh viên với các thành phần giao diện trong ViewHolder
     *
     * CÔNG DỤNG:
     * - Ánh xạ dữ liệu từ sinh viên vào các thành phần TextView, ImageView
     * - Hiển thị ảnh đại diện nếu có, nếu không thì dùng ảnh mặc định
     * - Gán sự kiện click cho item view và nút xóa
     *
     * CÁC BIẾN TRONG HÀM:
     * - sv: đối tượng sinh viên tại vị trí position
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - ViewHolder holder: ViewHolder chứa các thành phần giao diện
     * - int position: vị trí của sinh viên trong danh sách
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Dữ liệu sinh viên sẽ không được hiển thị trong các mục
     * - Người dùng sẽ không thấy thông tin sinh viên trên giao diện
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SinhVien sv = list.get(position);
        holder.tvMaSV.setText(sv.getMaSv());
        holder.tvTenSV.setText(sv.getTenSV());
        holder.tvEmail.setText(sv.getEmail());
        holder.tvLop.setText("Lớp: " + (sv.getTenLop() != null ? sv.getTenLop() : "N/A"));
        holder.tvChuyenNganh.setText("CN: " + (sv.getTenChuyenNganh() != null ? sv.getTenChuyenNganh() : "N/A"));
        
        if (sv.getHinh() != null && !sv.getHinh().isEmpty()) {
            holder.imgAvatar.setImageBitmap(ImageUtils.base64ToBitmap(sv.getHinh()));
        } else {
            holder.imgAvatar.setImageResource(R.drawable.ic_person);
        }

        holder.itemView.setOnClickListener(v -> listener.onItemClick(sv));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(sv));
    }

    /**
     * Hàm trả về số lượng mục trong danh sách sinh viên
     *
     * CÔNG DỤNG:
     * - Trả về kích thước của danh sách sinh viên
     * - RecyclerView sử dụng giá trị này để biết cần bao nhiêu mục để hiển thị
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - Không có đối số đầu vào
     *
     * GIÁ TRỊ TRẢ VỀ:
     * - int: số lượng sinh viên trong danh sách
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - RecyclerView không biết có bao nhiêu mục để hiển thị
     * - Danh sách sẽ không hiển thị bất kỳ mục nào
     */
    @Override
    public int getItemCount() { return list.size(); }

    /**
     * Lớp ViewHolder để ánh xạ và giữ tham chiếu đến các view trong mỗi mục danh sách
     *
     * CÔNG DỤNG:
     * - Tối ưu hóa hiệu suất bằng cách giữ tham chiếu đến các view
     * - Tránh việc tìm kiếm view nhiều lần trong onBindViewHolder
     * - Giúp quản lý các thành phần giao diện trong mỗi mục sinh viên
     *
     * CÁC THÀNH PHẦN CHÍNH:
     * - tvMaSV: TextView hiển thị mã sinh viên
     * - tvTenSV: TextView hiển thị tên sinh viên
     * - tvEmail: TextView hiển thị email sinh viên
     * - tvLop: TextView hiển thị lớp của sinh viên
     * - tvChuyenNganh: TextView hiển thị chuyên ngành của sinh viên
     * - imgAvatar: ImageView hiển thị ảnh đại diện của sinh viên
     * - btnDelete: ImageView nút xóa sinh viên
     *
     * NẾU KHÔNG CÓ LỚP NÀY:
     * - Không thể ánh xạ các thành phần giao diện trong mỗi mục
     * - RecyclerView sẽ không thể hiển thị đúng thông tin cho mỗi sinh viên
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        // TextView hiển thị mã sinh viên
        TextView tvMaSV, tvTenSV, tvEmail, tvLop, tvChuyenNganh;
        // ImageView hiển thị ảnh đại diện và nút xóa của sinh viên
        ImageView imgAvatar, btnDelete;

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
         * - View itemView: view của một mục sinh viên đã được inflate
         *
         * NẾU KHÔNG CÓ HÀM NÀY:
         * - Không thể ánh xạ các thành phần giao diện
         * - Dữ liệu sinh viên sẽ không được hiển thị đúng vị trí
         */
        ViewHolder(View itemView) {
            super(itemView);
            tvMaSV = itemView.findViewById(R.id.tvMaSV);
            tvTenSV = itemView.findViewById(R.id.tvTenSV);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvLop = itemView.findViewById(R.id.tvLop);
            tvChuyenNganh = itemView.findViewById(R.id.tvChuyenNganh);
            imgAvatar = itemView.findViewById(R.id.imgAvatar);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
