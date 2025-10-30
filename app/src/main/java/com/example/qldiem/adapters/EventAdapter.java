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
import com.example.qldiem.models.EventCalendar;
import java.util.List;

/**
 * Adapter cho RecyclerView hiển thị danh sách sự kiện lịch
 *
 * CÔNG DỤNG:
 * - Kết nối dữ liệu sự kiện lịch với RecyclerView trong giao diện người dùng
 * - Tạo và cấu hình các viewholder để hiển thị thông tin từng sự kiện
 * - Xử lý sự kiện click cho từng mục sự kiện (sửa và xóa)
 * - Hiển thị ngày và nội dung sự kiện
 *
 * CÁC THÀNH PHẦN CHÍNH:
 * - context: Context của activity để tạo view và truy cập tài nguyên
 * - list: Danh sách sự kiện để hiển thị trong RecyclerView
 * - listener: Interface xử lý sự kiện click cho từng mục sự kiện
 * - ViewHolder: Lớp nội tại để ánh xạ các thành phần giao diện trong mỗi mục
 *
 * NẾU KHÔNG CÓ ADAPTER NÀY:
 * - Không thể hiển thị danh sách sự kiện trong RecyclerView
 * - Người dùng không thể thấy thông tin sự kiện trên giao diện
 * - Không thể thực hiện thao tác sửa/xóa sự kiện
 */
public class EventAdapter extends RecyclerView.Adapter<EventAdapter.ViewHolder> {
    // Context của activity để tạo view và truy cập tài nguyên
    private Context context;
    
    // Danh sách sự kiện để hiển thị trong RecyclerView
    private List<EventCalendar> list;
    
    // Interface xử lý sự kiện click cho từng mục sự kiện
    private OnItemClickListener listener;

    /**
     * Interface định nghĩa các sự kiện click cho adapter sự kiện
     *
     * CÔNG DỤNG:
     * - Xác định các phương thức xử lý sự kiện click cho mục sự kiện
     * - Cho phép activity xử lý các hành động khi người dùng tương tác với sự kiện
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - EventCalendar event: đối tượng sự kiện được click
     *
     * NẾU KHÔNG CÓ INTERFACE NÀY:
     * - Không thể xử lý sự kiện click cho từng mục sự kiện
     * - Người dùng không thể tương tác với danh sách sự kiện
     */
    public interface OnItemClickListener {
        /**
         * Hàm xử lý sự kiện khi người dùng click nút sửa của một sự kiện
         *
         * CÔNG DỤNG:
         * - Xử lý hành động khi người dùng nhấn nút sửa của một mục sự kiện
         * - Thường được dùng để mở giao diện chỉnh sửa thông tin sự kiện
         *
         * CÁC BIẾN TRONG HÀM:
         * - Không có biến cục bộ
         *
         * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
         * - EventCalendar event: đối tượng sự kiện cần sửa
         *
         * NẾU KHÔNG CÓ HÀM NÀY:
         * - Không thể mở giao diện sửa khi click nút sửa
         * - Tính năng sửa thông tin sự kiện sẽ không hoạt động
         */
        void onEditClick(EventCalendar event);
        
        /**
         * Hàm xử lý sự kiện khi người dùng click nút xóa của một sự kiện
         *
         * CÔNG DỤNG:
         * - Xử lý hành động khi người dùng nhấn nút xóa của một mục sự kiện
         * - Thường được dùng để mở dialog xác nhận xóa sự kiện
         *
         * CÁC BIẾN TRONG HÀM:
         * - Không có biến cục bộ
         *
         * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
         * - EventCalendar event: đối tượng sự kiện cần xóa
         *
         * NẾU KHÔNG CÓ HÀM NÀY:
         * - Không thể xóa sự kiện khi click nút xóa
         * - Tính năng xóa sự kiện sẽ không hoạt động
         */
        void onDeleteClick(EventCalendar event);
    }

    /**
     * Hàm khởi tạo adapter cho danh sách sự kiện
     *
     * CÔNG DỤNG:
     * - Khởi tạo adapter với context, danh sách sự kiện và interface xử lý sự kiện
     * - Gán các tham số truyền vào cho các thuộc tính của lớp
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - Context context: context của activity để tạo view và truy cập tài nguyên
     * - List<EventCalendar> list: danh sách sự kiện để hiển thị
     * - OnItemClickListener listener: interface xử lý sự kiện click
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Không thể tạo adapter để hiển thị danh sách sự kiện
     * - RecyclerView sẽ không có dữ liệu để hiển thị
     */
    public EventAdapter(Context context, List<EventCalendar> list, OnItemClickListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    /**
     * Hàm tạo viewholder mới khi RecyclerView cần hiển thị một mục mới
     *
     * CÔNG DỤNG:
     * - Tạo và trả về ViewHolder mới với layout item_event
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
     * - ViewHolder: ViewHolder mới được tạo từ layout item_event
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - RecyclerView không thể tạo các mục mới để hiển thị
     * - Danh sách sẽ trống không có mục nào được hiển thị
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.item_event, parent, false));
    }

    /**
     * Hàm liên kết dữ liệu sự kiện với các thành phần giao diện trong ViewHolder
     *
     * CÔNG DỤNG:
     * - Ánh xạ dữ liệu từ sự kiện vào các thành phần TextView
     * - Hiển thị ngày và nội dung sự kiện
     * - Gán sự kiện click cho nút sửa và nút xóa
     *
     * CÁC BIẾN TRONG HÀM:
     * - e: đối tượng sự kiện tại vị trí position
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - ViewHolder holder: ViewHolder chứa các thành phần giao diện
     * - int position: vị trí của sự kiện trong danh sách
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Dữ liệu sự kiện sẽ không được hiển thị trong các mục
     * - Người dùng sẽ không thấy thông tin sự kiện trên giao diện
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EventCalendar e = list.get(position);
        holder.tvDate.setText(e.getDate());
        holder.tvEvent.setText(e.getEvent());
        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(e));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(e));
    }

    /**
     * Hàm trả về số lượng mục trong danh sách sự kiện
     *
     * CÔNG DỤNG:
     * - Trả về kích thước của danh sách sự kiện
     * - RecyclerView sử dụng giá trị này để biết cần bao nhiêu mục để hiển thị
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - Không có đối số đầu vào
     *
     * GIÁ TRỊ TRẢ VỀ:
     * - int: số lượng sự kiện trong danh sách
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
     * - Giúp quản lý các thành phần giao diện trong mỗi mục sự kiện
     *
     * CÁC THÀNH PHẦN CHÍNH:
     * - tvDate: TextView hiển thị ngày sự kiện
     * - tvEvent: TextView hiển thị nội dung sự kiện
     * - btnEdit: ImageView nút sửa sự kiện
     * - btnDelete: ImageView nút xóa sự kiện
     *
     * NẾU KHÔNG CÓ LỚP NÀY:
     * - Không thể ánh xạ các thành phần giao diện trong mỗi mục
     * - RecyclerView sẽ không thể hiển thị đúng thông tin cho mỗi sự kiện
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        // TextView hiển thị ngày và nội dung sự kiện
        TextView tvDate, tvEvent;
        // ImageView nút sửa và xóa sự kiện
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
         * - View v: view của một mục sự kiện đã được inflate
         *
         * NẾU KHÔNG CÓ HÀM NÀY:
         * - Không thể ánh xạ các thành phần giao diện
         * - Dữ liệu sự kiện sẽ không được hiển thị đúng vị trí
         */
        ViewHolder(View v) {
            super(v);
            tvDate = v.findViewById(R.id.tvEventDate);
            tvEvent = v.findViewById(R.id.tvEventName);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}