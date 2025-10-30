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
import com.example.qldiem.models.MonHoc;
import java.util.List;

/**
 * Adapter cho RecyclerView hiển thị danh sách môn học
 *
 * CÔNG DỤNG:
 * - Kết nối dữ liệu môn học với RecyclerView trong giao diện người dùng
 * - Tạo và cấu hình các viewholder để hiển thị thông tin từng môn học
 * - Xử lý sự kiện click cho từng mục môn học (sửa và xóa)
 * - Hiển thị mã môn học và tên môn học
 *
 * CÁC THÀNH PHẦN CHÍNH:
 * - context: Context của activity để tạo view và truy cập tài nguyên
 * - list: Danh sách môn học để hiển thị trong RecyclerView
 * - listener: Interface xử lý sự kiện click cho từng mục môn học
 * - ViewHolder: Lớp nội tại để ánh xạ các thành phần giao diện trong mỗi mục
 *
 * NẾU KHÔNG CÓ ADAPTER NÀY:
 * - Không thể hiển thị danh sách môn học trong RecyclerView
 * - Người dùng không thể thấy thông tin môn học trên giao diện
 * - Không thể thực hiện thao tác sửa/xóa môn học
 */
public class MonHocAdapter extends RecyclerView.Adapter<MonHocAdapter.ViewHolder> {
    // Context của activity để tạo view và truy cập tài nguyên
    private Context context;
    
    // Danh sách môn học để hiển thị trong RecyclerView
    private List<MonHoc> list;
    
    // Interface xử lý sự kiện click cho từng mục môn học
    private OnItemClickListener listener;

    /**
     * Interface định nghĩa các sự kiện click cho adapter môn học
     *
     * CÔNG DỤNG:
     * - Xác định các phương thức xử lý sự kiện click cho mục môn học
     * - Cho phép activity xử lý các hành động khi người dùng tương tác với môn học
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - MonHoc mh: đối tượng môn học được click
     *
     * NẾU KHÔNG CÓ INTERFACE NÀY:
     * - Không thể xử lý sự kiện click cho từng mục môn học
     * - Người dùng không thể tương tác với danh sách môn học
     */
    public interface OnItemClickListener {
        /**
         * Hàm xử lý sự kiện khi người dùng click nút sửa của một môn học
         *
         * CÔNG DỤNG:
         * - Xử lý hành động khi người dùng nhấn nút sửa của một mục môn học
         * - Thường được dùng để mở giao diện chỉnh sửa thông tin môn học
         *
         * CÁC BIẾN TRONG HÀM:
         * - Không có biến cục bộ
         *
         * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
         * - MonHoc mh: đối tượng môn học cần sửa
         *
         * NẾU KHÔNG CÓ HÀM NÀY:
         * - Không thể mở giao diện sửa khi click nút sửa
         * - Tính năng sửa thông tin môn học sẽ không hoạt động
         */
        void onEditClick(MonHoc mh);
        
        /**
         * Hàm xử lý sự kiện khi người dùng click nút xóa của một môn học
         *
         * CÔNG DỤNG:
         * - Xử lý hành động khi người dùng nhấn nút xóa của một mục môn học
         * - Thường được dùng để mở dialog xác nhận xóa môn học
         *
         * CÁC BIẾN TRONG HÀM:
         * - Không có biến cục bộ
         *
         * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
         * - MonHoc mh: đối tượng môn học cần xóa
         *
         * NẾU KHÔNG CÓ HÀM NÀY:
         * - Không thể xóa môn học khi click nút xóa
         * - Tính năng xóa môn học sẽ không hoạt động
         */
        void onDeleteClick(MonHoc mh);
    }

    /**
     * Hàm khởi tạo adapter cho danh sách môn học
     *
     * CÔNG DỤNG:
     * - Khởi tạo adapter với context, danh sách môn học và interface xử lý sự kiện
     * - Gán các tham số truyền vào cho các thuộc tính của lớp
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - Context context: context của activity để tạo view và truy cập tài nguyên
     * - List<MonHoc> list: danh sách môn học để hiển thị
     * - OnItemClickListener listener: interface xử lý sự kiện click
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Không thể tạo adapter để hiển thị danh sách môn học
     * - RecyclerView sẽ không có dữ liệu để hiển thị
     */
    public MonHocAdapter(Context context, List<MonHoc> list, OnItemClickListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    /**
     * Hàm tạo viewholder mới khi RecyclerView cần hiển thị một mục mới
     *
     * CÔNG DỤNG:
     * - Tạo và trả về ViewHolder mới với layout item_mon_hoc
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
     * - ViewHolder: ViewHolder mới được tạo từ layout item_mon_hoc
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - RecyclerView không thể tạo các mục mới để hiển thị
     * - Danh sách sẽ trống không có mục nào được hiển thị
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.item_mon_hoc, parent, false));
    }

    /**
     * Hàm liên kết dữ liệu môn học với các thành phần giao diện trong ViewHolder
     *
     * CÔNG DỤNG:
     * - Ánh xạ dữ liệu từ môn học vào các thành phần TextView
     * - Hiển thị mã môn học và tên môn học
     * - Gán sự kiện click cho nút sửa và nút xóa
     *
     * CÁC BIẾN TRONG HÀM:
     * - mh: đối tượng môn học tại vị trí position
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - ViewHolder holder: ViewHolder chứa các thành phần giao diện
     * - int position: vị trí của môn học trong danh sách
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Dữ liệu môn học sẽ không được hiển thị trong các mục
     * - Người dùng sẽ không thấy thông tin môn học trên giao diện
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MonHoc mh = list.get(position);
        holder.tvMa.setText(mh.getMaMH());
        holder.tvTen.setText(mh.getTenMonHoc());
        holder.tvTin.setText(mh.getTc());
        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(mh));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(mh));
    }

    /**
     * Hàm trả về số lượng mục trong danh sách môn học
     *
     * CÔNG DỤNG:
     * - Trả về kích thước của danh sách môn học
     * - RecyclerView sử dụng giá trị này để biết cần bao nhiêu mục để hiển thị
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - Không có đối số đầu vào
     *
     * GIÁ TRỊ TRẢ VỀ:
     * - int: số lượng môn học trong danh sách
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
     * - Giúp quản lý các thành phần giao diện trong mỗi mục môn học
     *
     * CÁC THÀNH PHẦN CHÍNH:
     * - tvMa: TextView hiển thị mã môn học
     * - tvTen: TextView hiển thị tên môn học
     * - btnEdit: ImageView nút sửa môn học
     * - btnDelete: ImageView nút xóa môn học
     *
     * NẾU KHÔNG CÓ LỚP NÀY:
     * - Không thể ánh xạ các thành phần giao diện trong mỗi mục
     * - RecyclerView sẽ không thể hiển thị đúng thông tin cho mỗi môn học
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        // TextView hiển thị mã và tên môn học
        TextView tvMa, tvTen, tvTin;
        // ImageView nút sửa và xóa môn học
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
         * - View v: view của một mục môn học đã được inflate
         *
         * NẾU KHÔNG CÓ HÀM NÀY:
         * - Không thể ánh xạ các thành phần giao diện
         * - Dữ liệu môn học sẽ không được hiển thị đúng vị trí
         */
        ViewHolder(View v) {
            super(v);
            tvMa = v.findViewById(R.id.tvMaMH);
            tvTen = v.findViewById(R.id.tvTenMH);
            tvTin = v.findViewById(R.id.tvTC);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}
