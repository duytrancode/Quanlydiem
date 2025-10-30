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
import com.example.qldiem.database.DatabaseHelper;
import com.example.qldiem.models.TaiKhoan;
import com.example.qldiem.models.SinhVien;
import java.util.List;

/**
 * Adapter cho RecyclerView hiển thị danh sách tài khoản người dùng
 *
 * CÔNG DỤNG:
 * - Kết nối dữ liệu tài khoản với RecyclerView trong giao diện người dùng
 * - Tạo và cấu hình các viewholder để hiển thị thông tin từng tài khoản
 * - Xử lý sự kiện click cho từng mục tài khoản (sửa và xóa)
 * - Hiển thị thông tin chi tiết cho tài khoản sinh viên
 * - Không cho phép xóa tài khoản Admin
 *
 * CÁC THÀNH PHẦN CHÍNH:
 * - context: Context của activity để tạo view và truy cập tài nguyên
 * - list: Danh sách tài khoản để hiển thị trong RecyclerView
 * - listener: Interface xử lý sự kiện click cho từng mục tài khoản
 * - db: DatabaseHelper để lấy thông tin sinh viên liên quan
 * - ViewHolder: Lớp nội tại để ánh xạ các thành phần giao diện trong mỗi mục
 *
 * NẾU KHÔNG CÓ ADAPTER NÀY:
 * - Không thể hiển thị danh sách tài khoản trong RecyclerView
 * - Người dùng không thể thấy thông tin tài khoản trên giao diện
 * - Không thể thực hiện thao tác sửa/xóa tài khoản
 */
public class TaiKhoanAdapter extends RecyclerView.Adapter<TaiKhoanAdapter.ViewHolder> {
    // Context của activity để tạo view và truy cập tài nguyên
    private Context context;
    
    // Danh sách tài khoản để hiển thị trong RecyclerView
    private List<TaiKhoan> list;
    
    // Interface xử lý sự kiện click cho từng mục tài khoản
    private OnItemClickListener listener;
    
    // DatabaseHelper để lấy thông tin sinh viên liên quan đến tài khoản
    private DatabaseHelper db;

    /**
     * Interface định nghĩa các sự kiện click cho adapter tài khoản
     *
     * CÔNG DỤNG:
     * - Xác định các phương thức xử lý sự kiện click cho mục tài khoản
     * - Cho phép activity xử lý các hành động khi người dùng tương tác với tài khoản
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - TaiKhoan taiKhoan: đối tượng tài khoản được click
     *
     * NẾU KHÔNG CÓ INTERFACE NÀY:
     * - Không thể xử lý sự kiện click cho từng mục tài khoản
     * - Người dùng không thể tương tác với danh sách tài khoản
     */
    public interface OnItemClickListener {
        /**
         * Hàm xử lý sự kiện khi người dùng click nút sửa của một tài khoản
         *
         * CÔNG DỤNG:
         * - Xử lý hành động khi người dùng nhấn nút sửa của một mục tài khoản
         * - Thường được dùng để mở giao diện chỉnh sửa thông tin tài khoản
         *
         * CÁC BIẾN TRONG HÀM:
         * - Không có biến cục bộ
         *
         * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
         * - TaiKhoan taiKhoan: đối tượng tài khoản cần sửa
         *
         * NẾU KHÔNG CÓ HÀM NÀY:
         * - Không thể mở giao diện sửa khi click nút sửa
         * - Tính năng sửa thông tin tài khoản sẽ không hoạt động
         */
        void onEditClick(TaiKhoan taiKhoan);
        
        /**
         * Hàm xử lý sự kiện khi người dùng click nút xóa của một tài khoản
         *
         * CÔNG DỤNG:
         * - Xử lý hành động khi người dùng nhấn nút xóa của một mục tài khoản
         * - Thường được dùng để mở dialog xác nhận xóa tài khoản
         *
         * CÁC BIẾN TRONG HÀM:
         * - Không có biến cục bộ
         *
         * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
         * - TaiKhoan taiKhoan: đối tượng tài khoản cần xóa
         *
         * NẾU KHÔNG CÓ HÀM NÀY:
         * - Không thể xóa tài khoản khi click nút xóa
         * - Tính năng xóa tài khoản sẽ không hoạt động
         */
        void onDeleteClick(TaiKhoan taiKhoan);
    }

    /**
     * Hàm khởi tạo adapter cho danh sách tài khoản
     *
     * CÔNG DỤNG:
     * - Khởi tạo adapter với context, danh sách tài khoản và interface xử lý sự kiện
     * - Gán các tham số truyền vào cho các thuộc tính của lớp
     * - Tạo DatabaseHelper để lấy thông tin sinh viên liên quan
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - Context context: context của activity để tạo view và truy cập tài nguyên
     * - List<TaiKhoan> list: danh sách tài khoản để hiển thị
     * - OnItemClickListener listener: interface xử lý sự kiện click
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Không thể tạo adapter để hiển thị danh sách tài khoản
     * - RecyclerView sẽ không có dữ liệu để hiển thị
     */
    public TaiKhoanAdapter(Context context, List<TaiKhoan> list, OnItemClickListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
        this.db = new DatabaseHelper(context);
    }

    /**
     * Hàm tạo viewholder mới khi RecyclerView cần hiển thị một mục mới
     *
     * CÔNG DỤNG:
     * - Tạo và trả về ViewHolder mới với layout item_tai_khoan
     * - LayoutInflater được sử dụng để chuyển layout XML thành view
     * - ViewHolder mới được tạo sẽ được onBindViewHolder liên kết dữ liệu
     *
     * CÁC BIẾN TRONG HÀM:
     * - view: View được tạo từ layout item_tai_khoan
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - ViewGroup parent: ViewGroup chứa item view
     * - int viewType: loại view để xác định layout nào sử dụng
     *
     * GIÁ TRỊ TRẢ VỀ:
     * - ViewHolder: ViewHolder mới được tạo từ layout item_tai_khoan
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - RecyclerView không thể tạo các mục mới để hiển thị
     * - Danh sách sẽ trống không có mục nào được hiển thị
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_tai_khoan, parent, false);
        return new ViewHolder(view);
    }

    /**
     * Hàm liên kết dữ liệu tài khoản với các thành phần giao diện trong ViewHolder
     *
     * CÔNG DỤNG:
     * - Ánh xạ dữ liệu từ tài khoản vào các thành phần TextView
     * - Hiển thị thông tin chi tiết cho tài khoản sinh viên
     * - Không cho phép xóa tài khoản Admin
     * - Gán sự kiện click cho nút sửa và nút xóa
     *
     * CÁC BIẾN TRONG HÀM:
     * - tk: đối tượng tài khoản tại vị trí position
     * - sv: đối tượng sinh viên liên quan nếu tài khoản là Student
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - ViewHolder holder: ViewHolder chứa các thành phần giao diện
     * - int position: vị trí của tài khoản trong danh sách
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Dữ liệu tài khoản sẽ không được hiển thị trong các mục
     * - Người dùng sẽ không thấy thông tin tài khoản trên giao diện
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TaiKhoan tk = list.get(position);
        holder.tvUsername.setText(tk.getTenTaiKhoan());
        holder.tvFullName.setText(tk.getHoTen());
        
        // Hiển thị thông tin sinh viên nếu là Student
        if ("Student".equals(tk.getVaiTro())) {
            SinhVien sv = db.getSinhVienByMa(tk.getTenTaiKhoan());
            if (sv != null) {
                holder.tvRole.setText("Vai trò: " + tk.getVaiTro() + 
                    "\n📧 " + sv.getEmail() +
                    "\n🏫 Lớp: " + sv.getMaLop() +
                    "\n🎓 Ngành: " + sv.getMaChuyenNganh());
                holder.tvRole.setTextColor(context.getResources().getColor(android.R.color.holo_blue_dark));
            } else {
                holder.tvRole.setText("Vai trò: " + tk.getVaiTro() + " ⚠️ Chưa có hồ sơ");
                holder.tvRole.setTextColor(context.getResources().getColor(android.R.color.holo_orange_dark));
            }
        } else if ("Admin".equals(tk.getVaiTro())) {
            holder.tvRole.setText("Vai trò: " + tk.getVaiTro());
            holder.tvRole.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
            holder.btnDelete.setVisibility(View.GONE); // Không cho xóa admin
        } else {
            holder.tvRole.setText("Vai trò: " + tk.getVaiTro());
            holder.tvRole.setTextColor(context.getResources().getColor(android.R.color.holo_orange_dark));
        }

        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(tk));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(tk));
    }

    /**
     * Hàm trả về số lượng mục trong danh sách tài khoản
     *
     * CÔNG DỤNG:
     * - Trả về kích thước của danh sách tài khoản
     * - RecyclerView sử dụng giá trị này để biết cần bao nhiêu mục để hiển thị
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - Không có đối số đầu vào
     *
     * GIÁ TRỊ TRẢ VỀ:
     * - int: số lượng tài khoản trong danh sách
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
     * - Giúp quản lý các thành phần giao diện trong mỗi mục tài khoản
     *
     * CÁC THÀNH PHẦN CHÍNH:
     * - tvUsername: TextView hiển thị tên đăng nhập
     * - tvFullName: TextView hiển thị họ tên đầy đủ
     * - tvRole: TextView hiển thị vai trò và thông tin liên quan
     * - btnEdit: ImageView nút sửa tài khoản
     * - btnDelete: ImageView nút xóa tài khoản
     *
     * NẾU KHÔNG CÓ LỚP NÀY:
     * - Không thể ánh xạ các thành phần giao diện trong mỗi mục
     * - RecyclerView sẽ không thể hiển thị đúng thông tin cho mỗi tài khoản
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        // TextView hiển thị thông tin tài khoản
        TextView tvUsername, tvFullName, tvRole;
        // ImageView nút sửa và xóa tài khoản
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
         * - View v: view của một mục tài khoản đã được inflate
         *
         * NẾU KHÔNG CÓ HÀM NÀY:
         * - Không thể ánh xạ các thành phần giao diện
         * - Dữ liệu tài khoản sẽ không được hiển thị đúng vị trí
         */
        ViewHolder(View v) {
            super(v);
            tvUsername = v.findViewById(R.id.tvUsername);
            tvFullName = v.findViewById(R.id.tvFullName);
            tvRole = v.findViewById(R.id.tvRole);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}
