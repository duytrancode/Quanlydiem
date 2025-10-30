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
import com.example.qldiem.models.Lop;
import java.util.List;

/**
 * Adapter cho RecyclerView hiển thị danh sách lớp học
 *
 * CÔNG DỤNG:
 * - Kết nối dữ liệu lớp học với RecyclerView trong giao diện người dùng
 * - Tạo và cấu hình các viewholder để hiển thị thông tin từng lớp học
 * - Xử lý sự kiện click cho từng mục lớp học (sửa và xóa)
 * - Hiển thị mã lớp và tên lớp
 *
 * CÁC THÀNH PHẦN CHÍNH:
 * - context: Context của activity để tạo view và truy cập tài nguyên
 * - list: Danh sách lớp học để hiển thị trong RecyclerView
 * - listener: Interface xử lý sự kiện click cho từng mục lớp học
 * - ViewHolder: Lớp nội tại để ánh xạ các thành phần giao diện trong mỗi mục
 *
 * NẾU KHÔNG CÓ ADAPTER NÀY:
 * - Không thể hiển thị danh sách lớp học trong RecyclerView
 * - Người dùng không thể thấy thông tin lớp học trên giao diện
 * - Không thể thực hiện thao tác sửa/xóa lớp học
 */
public class LopAdapter extends RecyclerView.Adapter<LopAdapter.ViewHolder> {
    // Context của activity để tạo view và truy cập tài nguyên
    private Context context;
    
    // Danh sách lớp học để hiển thị trong RecyclerView
    private List<Lop> list;
    
    // Interface xử lý sự kiện click cho từng mục lớp học
    private OnItemClickListener listener;

    /**
     * Interface định nghĩa các sự kiện click cho adapter lớp học
     *
     * CÔNG DỤNG:
     * - Xác định các phương thức xử lý sự kiện click cho mục lớp học
     * - Cho phép activity xử lý các hành động khi người dùng tương tác với lớp học
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - Lop lop: đối tượng lớp học được click
     *
     * NẾU KHÔNG CÓ INTERFACE NÀY:
     * - Không thể xử lý sự kiện click cho từng mục lớp học
     * - Người dùng không thể tương tác với danh sách lớp học
     */
    public interface OnItemClickListener {
        /**
         * Hàm xử lý sự kiện khi người dùng click nút sửa của một lớp học
         *
         * CÔNG DỤNG:
         * - Xử lý hành động khi người dùng nhấn nút sửa của một mục lớp học
         * - Thường được dùng để mở giao diện chỉnh sửa thông tin lớp học
         *
         * CÁC BIẾN TRONG HÀM:
         * - Không có biến cục bộ
         *
         * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
         * - Lop lop: đối tượng lớp học cần sửa
         *
         * NẾU KHÔNG CÓ HÀM NÀY:
         * - Không thể mở giao diện sửa khi click nút sửa
         * - Tính năng sửa thông tin lớp học sẽ không hoạt động
         */
        void onEditClick(Lop lop);
        
        void onDeleteClick(Lop lop);
        
        void onMonHocClick(Lop lop);
    }

    /**
     * Hàm khởi tạo adapter cho danh sách lớp học
     *
     * CÔNG DỤNG:
     * - Khởi tạo adapter với context, danh sách lớp học và interface xử lý sự kiện
     * - Gán các tham số truyền vào cho các thuộc tính của lớp
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - Context context: context của activity để tạo view và truy cập tài nguyên
     * - List<Lop> list: danh sách lớp học để hiển thị
     * - OnItemClickListener listener: interface xử lý sự kiện click
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Không thể tạo adapter để hiển thị danh sách lớp học
     * - RecyclerView sẽ không có dữ liệu để hiển thị
     */
    public LopAdapter(Context context, List<Lop> list, OnItemClickListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    /**
     * Hàm tạo viewholder mới khi RecyclerView cần hiển thị một mục mới
     *
     * CÔNG DỤNG:
     * - Tạo và trả về ViewHolder mới với layout item_lop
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
     * - ViewHolder: ViewHolder mới được tạo từ layout item_lop
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - RecyclerView không thể tạo các mục mới để hiển thị
     * - Danh sách sẽ trống không có mục nào được hiển thị
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.item_lop, parent, false));
    }

    /**
     * Hàm liên kết dữ liệu lớp học với các thành phần giao diện trong ViewHolder
     *
     * CÔNG DỤNG:
     * - Ánh xạ dữ liệu từ lớp học vào các thành phần TextView
     * - Hiển thị mã lớp và tên lớp
     * - Gán sự kiện click cho nút sửa và nút xóa
     *
     * CÁC BIẾN TRONG HÀM:
     * - lop: đối tượng lớp học tại vị trí position
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - ViewHolder holder: ViewHolder chứa các thành phần giao diện
     * - int position: vị trí của lớp học trong danh sách
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Dữ liệu lớp học sẽ không được hiển thị trong các mục
     * - Người dùng sẽ không thấy thông tin lớp học trên giao diện
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Lop lop = list.get(position);
        holder.tvMa.setText(lop.getMaLop());
        holder.tvTen.setText(lop.getTenLop());
        holder.btnMonHoc.setOnClickListener(v -> listener.onMonHocClick(lop));
        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(lop));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(lop));
    }

    /**
     * Hàm trả về số lượng mục trong danh sách lớp học
     *
     * CÔNG DỤNG:
     * - Trả về kích thước của danh sách lớp học
     * - RecyclerView sử dụng giá trị này để biết cần bao nhiêu mục để hiển thị
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - Không có đối số đầu vào
     *
     * GIÁ TRỊ TRẢ VỀ:
     * - int: số lượng lớp học trong danh sách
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
     * - Giúp quản lý các thành phần giao diện trong mỗi mục lớp học
     *
     * CÁC THÀNH PHẦN CHÍNH:
     * - tvMa: TextView hiển thị mã lớp
     * - tvTen: TextView hiển thị tên lớp
     * - btnEdit: ImageView nút sửa lớp
     * - btnDelete: ImageView nút xóa lớp
     *
     * NẾU KHÔNG CÓ LỚP NÀY:
     * - Không thể ánh xạ các thành phần giao diện trong mỗi mục
     * - RecyclerView sẽ không thể hiển thị đúng thông tin cho mỗi lớp học
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMa, tvTen;
        ImageView btnMonHoc, btnEdit, btnDelete;
        
        ViewHolder(View v) {
            super(v);
            tvMa = v.findViewById(R.id.tvMaLop);
            tvTen = v.findViewById(R.id.tvTenLop);
            btnMonHoc = v.findViewById(R.id.btnMonHoc);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}