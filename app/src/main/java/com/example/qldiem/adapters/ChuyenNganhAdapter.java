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
import com.example.qldiem.models.ChuyenNganh;
import java.util.List;

/**
 * Adapter cho RecyclerView hiển thị danh sách chuyên ngành
 *
 * CÔNG DỤNG:
 * - Kết nối dữ liệu chuyên ngành với RecyclerView trong giao diện người dùng
 * - Tạo và cấu hình các viewholder để hiển thị thông tin từng chuyên ngành
 * - Xử lý sự kiện click cho từng mục chuyên ngành (sửa và xóa)
 * - Hiển thị mã chuyên ngành và tên chuyên ngành
 *
 * CÁC THÀNH PHẦN CHÍNH:
 * - context: Context của activity để tạo view và truy cập tài nguyên
 * - list: Danh sách chuyên ngành để hiển thị trong RecyclerView
 * - listener: Interface xử lý sự kiện click cho từng mục chuyên ngành
 * - ViewHolder: Lớp nội tại để ánh xạ các thành phần giao diện trong mỗi mục
 *
 * NẾU KHÔNG CÓ ADAPTER NÀY:
 * - Không thể hiển thị danh sách chuyên ngành trong RecyclerView
 * - Người dùng không thể thấy thông tin chuyên ngành trên giao diện
 * - Không thể thực hiện thao tác sửa/xóa chuyên ngành
 */
public class ChuyenNganhAdapter extends RecyclerView.Adapter<ChuyenNganhAdapter.ViewHolder> {
    // Context của activity để tạo view và truy cập tài nguyên
    private Context context;
    
    // Danh sách chuyên ngành để hiển thị trong RecyclerView
    private List<ChuyenNganh> list;
    
    // Interface xử lý sự kiện click cho từng mục chuyên ngành
    private OnItemClickListener listener;

    /**
     * Interface định nghĩa các sự kiện click cho adapter chuyên ngành
     *
     * CÔNG DỤNG:
     * - Xác định các phương thức xử lý sự kiện click cho mục chuyên ngành
     * - Cho phép activity xử lý các hành động khi người dùng tương tác với chuyên ngành
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - ChuyenNganh cn: đối tượng chuyên ngành được click
     *
     * NẾU KHÔNG CÓ INTERFACE NÀY:
     * - Không thể xử lý sự kiện click cho từng mục chuyên ngành
     * - Người dùng không thể tương tác với danh sách chuyên ngành
     */
    public interface OnItemClickListener {
        /**
         * Hàm xử lý sự kiện khi người dùng click nút sửa của một chuyên ngành
         *
         * CÔNG DỤNG:
         * - Xử lý hành động khi người dùng nhấn nút sửa của một mục chuyên ngành
         * - Thường được dùng để mở giao diện chỉnh sửa thông tin chuyên ngành
         *
         * CÁC BIẾN TRONG HÀM:
         * - Không có biến cục bộ
         *
         * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
         * - ChuyenNganh cn: đối tượng chuyên ngành cần sửa
         *
         * NẾU KHÔNG CÓ HÀM NÀY:
         * - Không thể mở giao diện sửa khi click nút sửa
         * - Tính năng sửa thông tin chuyên ngành sẽ không hoạt động
         */
        void onEditClick(ChuyenNganh cn);
        
        /**
         * Hàm xử lý sự kiện khi người dùng click nút xóa của một chuyên ngành
         *
         * CÔNG DỤNG:
         * - Xử lý hành động khi người dùng nhấn nút xóa của một mục chuyên ngành
         * - Thường được dùng để mở dialog xác nhận xóa chuyên ngành
         *
         * CÁC BIẾN TRONG HÀM:
         * - Không có biến cục bộ
         *
         * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
         * - ChuyenNganh cn: đối tượng chuyên ngành cần xóa
         *
         * NẾU KHÔNG CÓ HÀM NÀY:
         * - Không thể xóa chuyên ngành khi click nút xóa
         * - Tính năng xóa chuyên ngành sẽ không hoạt động
         */
        void onDeleteClick(ChuyenNganh cn);
    }

    /**
     * Hàm khởi tạo adapter cho danh sách chuyên ngành
     *
     * CÔNG DỤNG:
     * - Khởi tạo adapter với context, danh sách chuyên ngành và interface xử lý sự kiện
     * - Gán các tham số truyền vào cho các thuộc tính của lớp
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - Context context: context của activity để tạo view và truy cập tài nguyên
     * - List<ChuyenNganh> list: danh sách chuyên ngành để hiển thị
     * - OnItemClickListener listener: interface xử lý sự kiện click
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Không thể tạo adapter để hiển thị danh sách chuyên ngành
     * - RecyclerView sẽ không có dữ liệu để hiển thị
     */
    public ChuyenNganhAdapter(Context context, List<ChuyenNganh> list, OnItemClickListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    /**
     * Hàm tạo viewholder mới khi RecyclerView cần hiển thị một mục mới
     *
     * CÔNG DỤNG:
     * - Tạo và trả về ViewHolder mới với layout item_chuyen_nganh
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
     * - ViewHolder: ViewHolder mới được tạo từ layout item_chuyen_nganh
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - RecyclerView không thể tạo các mục mới để hiển thị
     * - Danh sách sẽ trống không có mục nào được hiển thị
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.item_chuyen_nganh, parent, false));
    }

    /**
     * Hàm liên kết dữ liệu chuyên ngành với các thành phần giao diện trong ViewHolder
     *
     * CÔNG DỤNG:
     * - Ánh xạ dữ liệu từ chuyên ngành vào các thành phần TextView
     * - Hiển thị mã chuyên ngành và tên chuyên ngành
     * - Gán sự kiện click cho nút sửa và nút xóa
     *
     * CÁC BIẾN TRONG HÀM:
     * - cn: đối tượng chuyên ngành tại vị trí position
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - ViewHolder holder: ViewHolder chứa các thành phần giao diện
     * - int position: vị trí của chuyên ngành trong danh sách
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Dữ liệu chuyên ngành sẽ không được hiển thị trong các mục
     * - Người dùng sẽ không thấy thông tin chuyên ngành trên giao diện
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChuyenNganh cn = list.get(position);
        holder.tvMa.setText(cn.getMaChuyenNganh());
        holder.tvTen.setText(cn.getTenChuyenNganh());
        holder.tvTinChi.setText("Tổng TC: " + cn.getTongSoTinChi());
        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(cn));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(cn));
    }

    /**
     * Hàm trả về số lượng mục trong danh sách chuyên ngành
     *
     * CÔNG DỤNG:
     * - Trả về kích thước của danh sách chuyên ngành
     * - RecyclerView sử dụng giá trị này để biết cần bao nhiêu mục để hiển thị
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - Không có đối số đầu vào
     *
     * GIÁ TRỊ TRẢ VỀ:
     * - int: số lượng chuyên ngành trong danh sách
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
     * - Giúp quản lý các thành phần giao diện trong mỗi mục chuyên ngành
     *
     * CÁC THÀNH PHẦN CHÍNH:
     * - tvMa: TextView hiển thị mã chuyên ngành
     * - tvTen: TextView hiển thị tên chuyên ngành
     * - btnEdit: ImageView nút sửa chuyên ngành
     * - btnDelete: ImageView nút xóa chuyên ngành
     *
     * NẾU KHÔNG CÓ LỚP NÀY:
     * - Không thể ánh xạ các thành phần giao diện trong mỗi mục
     * - RecyclerView sẽ không thể hiển thị đúng thông tin cho mỗi chuyên ngành
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        // TextView hiển thị mã, tên chuyên ngành và tổng tín chỉ
        TextView tvMa, tvTen, tvTinChi;
        // ImageView nút sửa và xóa chuyên ngành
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
         * - View v: view của một mục chuyên ngành đã được inflate
         *
         * NẾU KHÔNG CÓ HÀM NÀY:
         * - Không thể ánh xạ các thành phần giao diện
         * - Dữ liệu chuyên ngành sẽ không được hiển thị đúng vị trí
         */
        ViewHolder(View v) {
            super(v);
            tvMa = v.findViewById(R.id.tvMaChuyenNganh);
            tvTen = v.findViewById(R.id.tvTenChuyenNganh);
            tvTinChi = v.findViewById(R.id.tvTinChiChuyenNganh);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}