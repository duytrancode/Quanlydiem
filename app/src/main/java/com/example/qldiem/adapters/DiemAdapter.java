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
import com.example.qldiem.models.Diem;
import com.example.qldiem.utils.SessionManager;
import java.util.List;

/**
 * Adapter cho RecyclerView hiển thị danh sách điểm số
 *
 * CÔNG DỤNG:
 * - Kết nối dữ liệu điểm với RecyclerView trong giao diện người dùng
 * - Tạo và cấu hình các viewholder để hiển thị thông tin từng bản ghi điểm
 * - Xử lý sự kiện click cho từng mục điểm (sửa và xóa)
 * - Hiển thị thông tin chi tiết: mã sinh viên, tên sinh viên, mã môn học, tên môn học, học kỳ, năm học
 * - Hiển thị ba loại điểm: chuyên cần, giữa kỳ, cuối kỳ và các điểm quy đổi
 * - Phân biệt màu sắc cho điểm theo mức độ
 * - Ẩn nút sửa/xóa nếu người dùng là sinh viên
 *
 * CÁC THÀNH PHẦN CHÍNH:
 * - context: Context của activity để tạo view và truy cập tài nguyên
 * - list: Danh sách điểm để hiển thị trong RecyclerView
 * - listener: Interface xử lý sự kiện click cho từng mục điểm
 * - session: SessionManager để kiểm tra vai trò người dùng
 * - ViewHolder: Lớp nội tại để ánh xạ các thành phần giao diện trong mỗi mục
 *
 * NẾU KHÔNG CÓ ADAPTER NÀY:
 * - Không thể hiển thị danh sách điểm trong RecyclerView
 * - Người dùng không thể thấy thông tin điểm trên giao diện
 * - Không thể thực hiện thao tác sửa/xóa điểm
 */
public class DiemAdapter extends RecyclerView.Adapter<DiemAdapter.ViewHolder> {
    // Context của activity để tạo view và truy cập tài nguyên
    private Context context;
    
    // Danh sách điểm để hiển thị trong RecyclerView
    private List<Diem> list;
    
    // Interface xử lý sự kiện click cho từng mục điểm
    private OnItemClickListener listener;
    
    // SessionManager để kiểm tra vai trò người dùng
    private SessionManager session;
    
    // DatabaseHelper để truy vấn thông tin điểm danh
    private com.example.qldiem.database.DatabaseHelper db;

    /**
     * Interface định nghĩa các sự kiện click cho adapter điểm
     *
     * CÔNG DỤNG:
     * - Xác định các phương thức xử lý sự kiện click cho mục điểm
     * - Cho phép activity xử lý các hành động khi người dùng tương tác với điểm
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - Diem diem: đối tượng điểm được click
     *
     * NẾU KHÔNG CÓ INTERFACE NÀY:
     * - Không thể xử lý sự kiện click cho từng mục điểm
     * - Người dùng không thể tương tác với danh sách điểm
     */
    public interface OnItemClickListener {
        /**
         * Hàm xử lý sự kiện khi người dùng click nút sửa của một bản ghi điểm
         *
         * CÔNG DỤNG:
         * - Xử lý hành động khi người dùng nhấn nút sửa của một mục điểm
         * - Thường được dùng để mở giao diện chỉnh sửa thông tin điểm
         *
         * CÁC BIẾN TRONG HÀM:
         * - Không có biến cục bộ
         *
         * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
         * - Diem diem: đối tượng điểm cần sửa
         *
         * NẾU KHÔNG CÓ HÀM NÀY:
         * - Không thể mở giao diện sửa khi click nút sửa
         * - Tính năng sửa thông tin điểm sẽ không hoạt động
         */
        void onEditClick(Diem diem);
        
        /**
         * Hàm xử lý sự kiện khi người dùng click nút xóa của một bản ghi điểm
         *
         * CÔNG DỤNG:
         * - Xử lý hành động khi người dùng nhấn nút xóa của một mục điểm
         * - Thường được dùng để mở dialog xác nhận xóa điểm
         *
         * CÁC BIẾN TRONG HÀM:
         * - Không có biến cục bộ
         *
         * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
         * - Diem diem: đối tượng điểm cần xóa
         *
         * NẾU KHÔNG CÓ HÀM NÀY:
         * - Không thể xóa điểm khi click nút xóa
         * - Tính năng xóa điểm sẽ không hoạt động
         */
        void onDeleteClick(Diem diem);
    }

    /**
     * Hàm khởi tạo adapter cho danh sách điểm
     *
     * CÔNG DỤNG:
     * - Khởi tạo adapter với context, danh sách điểm và interface xử lý sự kiện
     * - Gán các tham số truyền vào cho các thuộc tính của lớp
     * - Tạo SessionManager để kiểm tra vai trò người dùng
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - Context context: context của activity để tạo view và truy cập tài nguyên
     * - List<Diem> list: danh sách điểm để hiển thị
     * - OnItemClickListener listener: interface xử lý sự kiện click
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Không thể tạo adapter để hiển thị danh sách điểm
     * - RecyclerView sẽ không có dữ liệu để hiển thị
     */
    public DiemAdapter(Context context, List<Diem> list, OnItemClickListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
        this.session = new SessionManager(context);
        this.db = new com.example.qldiem.database.DatabaseHelper(context);
    }

    /**
     * Hàm tạo viewholder mới khi RecyclerView cần hiển thị một mục mới
     *
     * CÔNG DỤNG:
     * - Tạo và trả về ViewHolder mới với layout item_diem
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
     * - ViewHolder: ViewHolder mới được tạo từ layout item_diem
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - RecyclerView không thể tạo các mục mới để hiển thị
     * - Danh sách sẽ trống không có mục nào được hiển thị
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.item_diem, parent, false));
    }

    /**
     * Hàm liên kết dữ liệu điểm với các thành phần giao diện trong ViewHolder
     *
     * CÔNG DỤNG:
     * - Ánh xạ dữ liệu từ điểm vào các thành phần TextView
     * - Hiển thị thông tin chi tiết của điểm: sinh viên, môn học, học kỳ, năm học
     * - Hiển thị ba loại điểm thành phần và các điểm quy đổi (tổng kết, hệ 4, chữ)
     * - Phân biệt màu sắc cho điểm theo mức độ
     * - Ẩn nút sửa/xóa nếu người dùng là sinh viên
     *
     * CÁC BIẾN TRONG HÀM:
     * - d: đối tượng điểm tại vị trí position
     * - diemText: chuỗi chứa thông tin chi tiết về điểm
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - ViewHolder holder: ViewHolder chứa các thành phần giao diện
     * - int position: vị trí của điểm trong danh sách
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Dữ liệu điểm sẽ không được hiển thị trong các mục
     * - Người dùng sẽ không thấy thông tin điểm trên giao diện
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Diem d = list.get(position);
        holder.tvSV.setText(d.getMaSv() + " - " + d.getTenSV());
        holder.tvMH.setText(d.getMaMH() + " - " + d.getTenMonHoc() + 
                           " (HK" + d.getHocKy() + "/" + d.getNamHoc() + ")");
        
        // Hiển thị 3 loại điểm + tổng kết
        String diemText = String.format("CC: %.1f | GK: %.1f | CK: %.1f\n" +
                                        "📊 Tổng kết: %.2f | Hệ 4: %.2f | Chữ: %s",
                d.getDiemChuyenCan(), d.getDiemGiuaKy(), d.getDiemCuoiKy(),
                d.getDiemTongKet(), d.getDiemHe4(), d.getDiemChu());
        
        holder.tvDiem.setText(diemText);
        
        // Hiển thị thông tin điểm danh nếu là giảng viên/admin
        if (!session.isStudent()) {
            int tongTiet = db.getTongSoBuoiHoc(d.getMaSv(), d.getMaMH());
            int soTietVang = db.getSoBuoiVang(d.getMaSv(), d.getMaMH());
            float tyLe = db.getTyLeDiemDanh(d.getMaSv(), d.getMaMH());
            
            if (tongTiet > 0) {
                holder.tvDiemDanhInfo.setVisibility(View.VISIBLE);
                holder.tvDiemDanhInfo.setText(String.format("📊 Vắng: %d/%d tiết (%.1f%%)", soTietVang, tongTiet, tyLe));
            } else {
                holder.tvDiemDanhInfo.setVisibility(View.GONE);
            }
        } else {
            holder.tvDiemDanhInfo.setVisibility(View.GONE);
        }
        
        // Màu sắc theo điểm tổng kết
        if (d.getDiemTongKet() >= 8.5) {
            holder.tvDiem.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
        } else if (d.getDiemTongKet() >= 5.0) {
            holder.tvDiem.setTextColor(context.getResources().getColor(android.R.color.holo_blue_dark));
        } else {
            holder.tvDiem.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
        }
        
        // Ẩn nút edit/delete nếu là Student
        if (session.isStudent()) {
            holder.btnEdit.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.GONE);
        } else {
            holder.btnEdit.setOnClickListener(v -> listener.onEditClick(d));
            holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(d));
        }
    }

    /**
     * Hàm trả về số lượng mục trong danh sách điểm
     *
     * CÔNG DỤNG:
     * - Trả về kích thước của danh sách điểm
     * - RecyclerView sử dụng giá trị này để biết cần bao nhiêu mục để hiển thị
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - Không có đối số đầu vào
     *
     * GIÁ TRỊ TRẢ VỀ:
     * - int: số lượng điểm trong danh sách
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
     * - Giúp quản lý các thành phần giao diện trong mỗi mục điểm
     *
     * CÁC THÀNH PHẦN CHÍNH:
     * - tvSV: TextView hiển thị mã và tên sinh viên
     * - tvMH: TextView hiển thị mã và tên môn học, học kỳ, năm học
     * - tvDiem: TextView hiển thị các loại điểm (chuyên cần, giữa kỳ, cuối kỳ và quy đổi)
     * - btnEdit: ImageView nút sửa điểm
     * - btnDelete: ImageView nút xóa điểm
     *
     * NẾU KHÔNG CÓ LỚP NÀY:
     * - Không thể ánh xạ các thành phần giao diện trong mỗi mục
     * - RecyclerView sẽ không thể hiển thị đúng thông tin cho mỗi điểm
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        // TextView hiển thị thông tin điểm
        TextView tvSV, tvMH, tvDiem, tvDiemDanhInfo;
        // ImageView nút sửa và xóa điểm
        ImageView btnEdit, btnDelete;
        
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
         * - View v: view của một mục điểm đã được inflate
         *
         * NẾU KHÔNG CÓ HÀM NÀY:
         * - Không thể ánh xạ các thành phần giao diện
         * - Dữ liệu điểm sẽ không được hiển thị đúng vị trí
         */
        ViewHolder(View v) {
            super(v);
            tvSV = v.findViewById(R.id.tvSinhVien);
            tvMH = v.findViewById(R.id.tvMonHoc);
            tvDiem = v.findViewById(R.id.tvDiem);
            tvDiemDanhInfo = v.findViewById(R.id.tvDiemDanhInfo);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}
