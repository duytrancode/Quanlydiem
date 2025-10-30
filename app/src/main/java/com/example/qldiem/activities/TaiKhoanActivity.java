package com.example.qldiem.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qldiem.R;
import com.example.qldiem.adapters.TaiKhoanAdapter;
import com.example.qldiem.database.DatabaseHelper;
import com.example.qldiem.models.TaiKhoan;
import com.example.qldiem.models.SinhVien;
import com.example.qldiem.models.Lop;
import com.example.qldiem.models.ChuyenNganh;
import com.example.qldiem.utils.PasswordUtils;
import com.example.qldiem.utils.SessionManager;
import com.example.qldiem.utils.ValidationUtils;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

/**
 * Activity quản lý tài khoản - nơi Admin quản lý tất cả tài khoản trong hệ thống
 *
 * CÔNG DỤNG:
 * - Hiển thị danh sách tất cả tài khoản trong hệ thống
 * - Cho phép Admin tạo tài khoản mới (Student hoặc Lecturer)
 * - Cho phép Admin sửa thông tin tài khoản (trừ tài khoản Admin khác)
 * - Cho phép Admin xóa tài khoản (trừ tài khoản Admin khác)
 * - Khi tạo tài khoản Student, tự động tạo hồ sơ sinh viên tương ứng
 * - Phân quyền chặt chẽ: chỉ Admin mới được truy cập
 *
 * CÁC THÀNH PHẦN CHÍNH:
 * - recyclerView: hiển thị danh sách tài khoản
 * - adapter: adapter để hiển thị tài khoản trong RecyclerView
 * - db: DatabaseHelper để truy vấn cơ sở dữ liệu
 * - list: danh sách tài khoản để hiển thị
 * - session: SessionManager để kiểm tra quyền Admin
 *
 * NẾU KHÔNG CÓ ACTIVITY NÀY:
 * - Admin không thể quản lý tài khoản người dùng
 * - Không thể tạo tài khoản mới cho giảng viên hoặc sinh viên
 * - Không thể cập nhật hoặc xóa tài khoản không cần thiết
 */
public class TaiKhoanActivity extends AppCompatActivity implements TaiKhoanAdapter.OnItemClickListener {
    // RecyclerView để hiển thị danh sách tài khoản
    private RecyclerView recyclerView;
    
    // Adapter để kết nối dữ liệu tài khoản với RecyclerView
    private TaiKhoanAdapter adapter;
    
    // Quản lý truy cập cơ sở dữ liệu
    private DatabaseHelper db;
    
    // Danh sách tài khoản để hiển thị trong RecyclerView (đã lọc)
    private List<TaiKhoan> list;
    
    // Danh sách tài khoản đầy đủ (không lọc)
    private List<TaiKhoan> fullList;
    
    // Quản lý phiên đăng nhập của người dùng
    private SessionManager session;
    
    // Danh sách lớp học đầy đủ (để sử dụng khi cần reset spinner lớp)
    private List<Lop> allLopList;
    
    // Adapter cho spinner lớp (để có thể cập nhật nội dung mà không tạo mới)
    private ArrayAdapter<String> lopAdapter;
    
    // ChipGroup để lọc tài khoản theo vai trò
    private ChipGroup chipGroupFilter;
    
    // Vai trò hiện đang lọc
    private String currentFilter = "All";

    /**
     * Hàm khởi tạo activity quản lý tài khoản, thiết lập giao diện và kiểm tra quyền truy cập
     *
     * CÔNG DỤNG:
     * - Thiết lập layout cho activity (activity_tai_khoan.xml)
     * - Khởi tạo SessionManager để kiểm tra quyền Admin
     * - Kiểm tra nếu người dùng không phải Admin thì từ chối truy cập
     * - Thiết lập tiêu đề và nút back cho ActionBar
     * - Khởi tạo DatabaseHelper và các thành phần UI
     * - Thiết lập RecyclerView với adapter
     * - Tải danh sách tài khoản để hiển thị
     * - Gán sự kiện click cho nút thêm tài khoản
     *
     * CÁC BIẾN TRONG HÀM:
     * - savedInstanceState: bundle chứa dữ liệu lưu trước đó khi activity bị hủy (nếu có)
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - savedInstanceState: chứa trạng thái trước đó của activity, giúp khôi phục dữ liệu nếu activity bị hủy do hệ thống
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Activity quản lý tài khoản sẽ không được khởi tạo đúng cách
     * - Giao diện quản lý tài khoản sẽ không hiển thị
     * - Không thể kiểm tra quyền Admin trước khi cho phép truy cập
     * - Ứng dụng sẽ bị lỗi khi mở activity quản lý tài khoản
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tai_khoan);

        session = new SessionManager(this);
        
        // Chỉ Admin mới được vào
        if (!session.isAdmin()) {
            Toast.makeText(this, "Chỉ Admin mới có quyền quản lý tài khoản!", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Quản lý tài khoản");
        }

        db = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerViewTaiKhoan);
        FloatingActionButton fabAdd = findViewById(R.id.fabAddTaiKhoan);
        chipGroupFilter = findViewById(R.id.chipGroupFilter);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        list = new ArrayList<>();
        fullList = new ArrayList<>();
        adapter = new TaiKhoanAdapter(this, list, this);
        recyclerView.setAdapter(adapter);

        loadData();
        setupFilterChips();
        fabAdd.setOnClickListener(v -> showAddDialog());
    }
    
    /**
     * Thiết lập các chip để lọc tài khoản theo vai trò
     */
    private void setupFilterChips() {
        Chip chipAll = findViewById(R.id.chipAll);
        Chip chipAdmin = findViewById(R.id.chipAdmin);
        Chip chipLecturer = findViewById(R.id.chipLecturer);
        Chip chipStudent = findViewById(R.id.chipStudent);
        
        chipGroupFilter.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chipAll) {
                filterByRole("All");
            } else if (checkedId == R.id.chipAdmin) {
                filterByRole("Admin");
            } else if (checkedId == R.id.chipLecturer) {
                filterByRole("Lecturer");
            } else if (checkedId == R.id.chipStudent) {
                filterByRole("Student");
            }
        });
    }
    
    /**
     * Lọc danh sách tài khoản theo vai trò
     */
    private void filterByRole(String role) {
        currentFilter = role;
        list.clear();
        
        if ("All".equals(role)) {
            list.addAll(fullList);
        } else {
            for (TaiKhoan tk : fullList) {
                if (role.equals(tk.getVaiTro())) {
                    list.add(tk);
                }
            }
        }
        
        adapter.notifyDataSetChanged();
    }

    /**
     * Hàm tải danh sách tài khoản từ cơ sở dữ liệu và cập nhật cho RecyclerView
     *
     * CÔNG DỤNG:
     * - Làm mới danh sách tài khoản để hiển thị
     * - Gọi phương thức database để lấy tất cả tài khoản
     * - Cập nhật adapter để hiển thị dữ liệu mới trên giao diện
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - Không có đối số đầu vào, vì hàm sử dụng các thành viên của class (db, list, adapter)
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Danh sách tài khoản sẽ không được tải và hiển thị
     * - Người dùng không thấy bất kỳ dữ liệu tài khoản nào
     * - Giao diện sẽ trống không có thông tin
     */
    private void loadData() {
        fullList.clear();
        fullList.addAll(db.getAllTaiKhoan());
        filterByRole(currentFilter);
    }

    /**
     * Hàm hiển thị dialog để tạo tài khoản mới và tự động tạo hồ sơ sinh viên nếu cần
     *
     * CÔNG DỤNG:
     * - Hiển thị dialog với các trường nhập: tên đăng nhập, mật khẩu, họ tên, email, vai trò
     * - Tạo Spinner để chọn vai trò (Student hoặc Lecturer)
     * - Tải danh sách lớp và chuyên ngành để chọn khi tạo tài khoản Student
     * - Thực hiện validation để đảm bảo thông tin hợp lệ
     * - Kiểm tra tên đăng nhập đã tồn tại chưa
     * - Tạo tài khoản mới trong cơ sở dữ liệu
     * - Nếu tạo tài khoản Student, tự động tạo hồ sơ sinh viên tương ứng
     * - Hiển thị thông báo kết quả và tải lại danh sách
     *
     * CÁC BIẾN TRONG HÀM:
     * - view: layout của dialog tạo tài khoản
     * - edtUsername, edtPassword, edtFullName, edtEmail: các EditText để nhập thông tin
     * - spinnerRole, spinnerLop, spinnerChuyenNganh: các Spinner để chọn vai trò, lớp, chuyên ngành
     * - roles: mảng các vai trò có thể chọn
     * - roleAdapter: ArrayAdapter cho vai trò
     * - lopList: danh sách lớp học từ database
     * - lopNames: danh sách tên lớp để hiển thị trong Spinner
     * - lopAdapter: ArrayAdapter cho lớp học
     * - cnList: danh sách chuyên ngành từ database
     * - cnNames: danh sách tên chuyên ngành để hiển thị trong Spinner
     * - cnAdapter: ArrayAdapter cho chuyên ngành
     * - username, password, fullName, email, role: chuỗi giá trị từ các trường nhập
     * - taiKhoan: đối tượng tài khoản mới tạo
     * - result: kết quả từ thao tác thêm tài khoản vào database
     * - lopPos, cnPos: vị trí được chọn trong Spinner lớp và chuyên ngành
     * - maLop, maChuyenNganh: mã lớp và chuyên ngành được chọn
     * - sv: đối tượng sinh viên mới tạo
     * - svResult: kết quả từ thao tác thêm sinh viên vào database
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - Không có đối số đầu vào, vì hàm sử dụng các thành viên của class (db)
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Không thể tạo tài khoản mới trong hệ thống
     * - Admin không thể thêm người dùng mới (Student hoặc Lecturer)
     * - Không thể tự động tạo hồ sơ sinh viên khi tạo tài khoản Student
     * - Tính năng quản lý tài khoản sẽ không đầy đủ
     */
    private void showAddDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_tai_khoan, null);
        EditText edtUsername = view.findViewById(R.id.edtUsername);
        EditText edtPassword = view.findViewById(R.id.edtPassword);
        EditText edtFullName = view.findViewById(R.id.edtFullName);
        EditText edtEmail = view.findViewById(R.id.edtEmail);
        Spinner spinnerRole = view.findViewById(R.id.spinnerRole);
        Spinner spinnerLop = view.findViewById(R.id.spinnerLop);
        Spinner spinnerChuyenNganh = view.findViewById(R.id.spinnerChuyenNganh);

        // Chỉ cho phép tạo Student và Lecturer
        String[] roles = {"Student", "Lecturer"};
        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, roles);
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(roleAdapter);

        // Load danh sách chuyên ngành
        List<ChuyenNganh> cnList = db.getAllChuyenNganh();
        List<String> cnNames = new ArrayList<>();
        cnNames.add("-- Chọn chuyên ngành --");
        for (ChuyenNganh cn : cnList) {
            cnNames.add(cn.getMaChuyenNganh() + " - " + cn.getTenChuyenNganh());
        }
        ArrayAdapter<String> cnAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, cnNames);
        cnAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerChuyenNganh.setAdapter(cnAdapter);

        // Load và thiết lập ban đầu cho danh sách lớp (tất cả lớp)
        this.allLopList = db.getAllLop();
        List<String> allLopNames = new ArrayList<>();
        allLopNames.add("-- Chọn lớp --");
        for (Lop l : this.allLopList) {
            allLopNames.add(l.getMaLop() + " - " + l.getTenLop());
        }
        this.lopAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, allLopNames);
        this.lopAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLop.setAdapter(this.lopAdapter);

        // Thiết lập listener để cập nhật lớp khi chuyên ngành thay đổi
        spinnerChuyenNganh.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Sử dụng post để đảm bảo UI được cập nhật đúng cách trong dialog
                spinnerLop.post(() -> {
                    try {
                        if (position == 0) { // "-- Chọn chuyên ngành --"
                            // Hiển thị tất cả lớp
                            List<String> allLopNames = new ArrayList<>();
                            allLopNames.add("-- Chọn lớp --");
                            if (allLopList != null) {
                                for (Lop l : allLopList) {
                                    allLopNames.add(l.getMaLop() + " - " + l.getTenLop());
                                }
                            }
                            // Sử dụng runOnUiThread nếu vẫn còn crash
                            runOnUiThread(() -> {
                                if (lopAdapter != null) {
                                    lopAdapter.clear();
                                    lopAdapter.addAll(allLopNames);
                                    lopAdapter.notifyDataSetChanged();
                                }
                            });
                        } else {
                            // Lọc lớp theo chuyên ngành được chọn
                            String selectedCnText = parent.getItemAtPosition(position).toString();
                            String maChuyenNganh = selectedCnText.split(" - ")[0]; // Lấy mã chuyên ngành
                            
                            List<Lop> filteredLopList = db.getLopByChuyenNganh(maChuyenNganh);
                            
                            List<String> filteredLopNames = new ArrayList<>();
                            filteredLopNames.add("-- Chọn lớp --");
                            if (filteredLopList != null) {
                                for (Lop l : filteredLopList) {
                                    filteredLopNames.add(l.getMaLop() + " - " + l.getTenLop());
                                }
                            }
                            
                            // Sử dụng runOnUiThread để đảm bảo an toàn
                            runOnUiThread(() -> {
                                if (lopAdapter != null) {
                                    lopAdapter.clear();
                                    lopAdapter.addAll(filteredLopNames);
                                    lopAdapter.notifyDataSetChanged();
                                }
                            });
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        // Log lỗi nếu cần thiết
                        android.util.Log.e("TaiKhoanActivity", "Lỗi khi cập nhật spinner lớp: " + e.getMessage());
                    }
                });
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Không làm gì cả
            }
        });

        new AlertDialog.Builder(this)
                .setTitle("Tạo tài khoản mới")
                .setView(view)
                .setPositiveButton("Tạo", (dialog, which) -> {
                    String username = edtUsername.getText().toString().trim();
                    String password = edtPassword.getText().toString().trim();
                    String fullName = edtFullName.getText().toString().trim();
                    String email = edtEmail.getText().toString().trim();
                    String role = spinnerRole.getSelectedItem().toString();

                    // Validation
                    if (!ValidationUtils.isValidUsername(username)) {
                        Toast.makeText(this, "Tên đăng nhập không hợp lệ (3-20 ký tự)", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (!PasswordUtils.isValidPassword(password)) {
                        Toast.makeText(this, "Mật khẩu phải có ít nhất 6 ký tự", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (!ValidationUtils.isValidName(fullName)) {
                        Toast.makeText(this, "Họ tên không hợp lệ", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (db.checkTaiKhoanExists(username)) {
                        Toast.makeText(this, "Tên đăng nhập đã tồn tại", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Tạo tài khoản
                    TaiKhoan taiKhoan = new TaiKhoan(username, password, role, fullName);
                    long result = db.addTaiKhoan(taiKhoan);

                    if (result > 0) {
                        // Nếu là Student thì tạo luôn hồ sơ sinh viên
                        if ("Student".equals(role)) {
                            int lopPos = spinnerLop.getSelectedItemPosition();
                            int cnPos = spinnerChuyenNganh.getSelectedItemPosition();

                            if (lopPos == 0 || cnPos == 0) {
                                Toast.makeText(this, "Vui lòng chọn lớp và chuyên ngành cho sinh viên", Toast.LENGTH_LONG).show();
                                return;
                            }

                            if (!ValidationUtils.isValidEmail(email)) {
                                Toast.makeText(this, "Email không hợp lệ", Toast.LENGTH_SHORT).show();
                                return;
                            }

                            // Lấy mã chuyên ngành từ spinner text
                            String selectedCnText = spinnerChuyenNganh.getSelectedItem().toString();
                            String maChuyenNganh = selectedCnText.split(" - ")[0]; // Lấy mã chuyên ngành

                            // Lấy mã lớp từ spinner text
                            String selectedLopText = spinnerLop.getSelectedItem().toString();
                            String maLop = selectedLopText.split(" - ")[0]; // Lấy mã lớp

                            // Tạo hồ sơ sinh viên (maSV = username)
                            SinhVien sv = new SinhVien();
                            sv.setMaSv(username); // Mã SV = tên đăng nhập
                            sv.setTenSV(fullName);
                            sv.setEmail(email);
                            sv.setMaLop(maLop);
                            sv.setMaChuyenNganh(maChuyenNganh);
                            sv.setHinh(""); // Chưa có hình

                            long svResult = db.addSinhVien(sv);
                            if (svResult > 0) {
                                Toast.makeText(this, "Tạo tài khoản và hồ sơ sinh viên thành công!", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(this, "Tạo tài khoản thành công nhưng lỗi khi tạo hồ sơ sinh viên", Toast.LENGTH_LONG).show();
                            }
                        } else {
                            Toast.makeText(this, "Tạo tài khoản Lecturer thành công!", Toast.LENGTH_SHORT).show();
                        }
                        loadData();
                    } else {
                        Toast.makeText(this, "Tạo tài khoản thất bại", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    /**
     * Hàm xử lý sự kiện khi người dùng nhấn nút sửa tài khoản
     *
     * CÔNG DỤNG:
     * - Hiển thị dialog chỉnh sửa thông tin tài khoản với giá trị hiện tại
     * - Ngăn không cho sửa tài khoản Admin (bảo vệ tài khoản hệ thống)
     * - Cho phép chỉnh sửa họ tên, vai trò và mật khẩu (nếu muốn đổi)
     * - Thực hiện validation để đảm bảo thông tin hợp lệ
     * - Cập nhật tài khoản trong cơ sở dữ liệu nếu validation pass
     * - Tải lại danh sách để cập nhật giao diện
     *
     * CÁC BIẾN TRONG HÀM:
     * - view: layout của dialog sửa tài khoản
     * - edtPassword, edtFullName: các EditText để nhập mật khẩu mới và họ tên
     * - spinnerRole: Spinner để chọn vai trò mới
     * - roles: mảng các vai trò có thể chọn
     * - roleAdapter: ArrayAdapter cho vai trò
     * - newPassword, newFullName, newRole: chuỗi giá trị từ các trường nhập
     * - result: kết quả từ thao tác cập nhật tài khoản vào database
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - TaiKhoan taiKhoan: đối tượng tài khoản cần sửa thông tin
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Không thể chỉnh sửa thông tin tài khoản đã tạo
     * - Admin không thể cập nhật thông tin người dùng khi cần thiết
     * - Tính năng quản lý tài khoản sẽ không đầy đủ
     */
    @Override
    public void onEditClick(TaiKhoan taiKhoan) {
        // Không cho sửa tài khoản admin
        if ("Admin".equals(taiKhoan.getVaiTro())) {
            Toast.makeText(this, "Không thể sửa tài khoản Admin", Toast.LENGTH_SHORT).show();
            return;
        }

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_tai_khoan, null);
        EditText edtPassword = view.findViewById(R.id.edtPasswordEdit);
        EditText edtFullName = view.findViewById(R.id.edtFullNameEdit);
        Spinner spinnerRole = view.findViewById(R.id.spinnerRoleEdit);

        edtFullName.setText(taiKhoan.getHoTen());

        String[] roles = {"Student", "Lecturer"};
        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, roles);
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(roleAdapter);

        // Set vai trò hiện tại
        spinnerRole.setSelection(taiKhoan.getVaiTro().equals("Student") ? 0 : 1);

        new AlertDialog.Builder(this)
                .setTitle("Sửa tài khoản: " + taiKhoan.getTenTaiKhoan())
                .setView(view)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String newPassword = edtPassword.getText().toString().trim();
                    String newFullName = edtFullName.getText().toString().trim();
                    String newRole = spinnerRole.getSelectedItem().toString();

                    // Validation
                    if (!ValidationUtils.isValidName(newFullName)) {
                        Toast.makeText(this, "Họ tên không hợp lệ", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Cập nhật thông tin
                    taiKhoan.setHoTen(newFullName);
                    taiKhoan.setVaiTro(newRole);

                    // Nếu có đổi mật khẩu
                    if (!newPassword.isEmpty()) {
                        if (!PasswordUtils.isValidPassword(newPassword)) {
                            Toast.makeText(this, "Mật khẩu phải có ít nhất 6 ký tự", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        taiKhoan.setMatKhau(PasswordUtils.hashPassword(newPassword));
                    }

                    int result = db.updateTaiKhoan(taiKhoan);
                    if (result > 0) {
                        Toast.makeText(this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                        loadData();
                    } else {
                        Toast.makeText(this, "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    /**
     * Hàm xử lý sự kiện khi người dùng nhấn nút xóa tài khoản
     *
     * CÔNG DỤNG:
     * - Hiển thị dialog xác nhận xóa tài khoản
     * - Ngăn không cho xóa tài khoản Admin (bảo vệ tài khoản hệ thống)
     * - Cảnh báo người dùng về hậu quả khi xóa tài khoản Student (xóa cả hồ sơ và điểm)
     * - Xóa tài khoản khỏi cơ sở dữ liệu nếu người dùng xác nhận
     * - Nếu là tài khoản Student thì xóa cả hồ sơ sinh viên (và điểm tự động theo cascade)
     * - Hiển thị thông báo kết quả và tải lại danh sách
     *
     * CÁC BIẾN TRONG HÀM:
     * - result: kết quả từ thao tác xóa tài khoản khỏi database (số bản ghi bị ảnh hưởng)
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - TaiKhoan taiKhoan: đối tượng tài khoản cần xóa
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Không thể xóa tài khoản không cần thiết khỏi hệ thống
     * - Admin không thể dọn dẹp tài khoản cũ hoặc không hợp lệ
     * - Tính năng quản lý tài khoản sẽ không đầy đủ
     */
    @Override
    public void onDeleteClick(TaiKhoan taiKhoan) {
        // Không cho xóa tài khoản admin
        if ("Admin".equals(taiKhoan.getVaiTro())) {
            Toast.makeText(this, "Không thể xóa tài khoản Admin", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc muốn xóa tài khoản " + taiKhoan.getTenTaiKhoan() + "?" +
                        ("Student".equals(taiKhoan.getVaiTro()) ? 
                        "\n\n⚠️ Hồ sơ sinh viên và điểm sẽ bị xóa!" : ""))
                .setPositiveButton("Xóa", (dialog, which) -> {
                    // Nếu là Student thì xóa cả hồ sơ sinh viên
                    if ("Student".equals(taiKhoan.getVaiTro())) {
                        // Xóa sinh viên (sẽ cascade xóa điểm)
                        db.deleteSinhVien(taiKhoan.getTenTaiKhoan());
                    }
                    
                    // Xóa tài khoản
                    int result = db.deleteTaiKhoan(taiKhoan.getTenTaiKhoan());
                    if (result > 0) {
                        Toast.makeText(this, "Đã xóa tài khoản" + 
                            ("Student".equals(taiKhoan.getVaiTro()) ? " và hồ sơ sinh viên" : ""), 
                            Toast.LENGTH_SHORT).show();
                        loadData();
                    } else {
                        Toast.makeText(this, "Xóa thất bại", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    /**
     * Hàm xử lý sự kiện khi người dùng nhấn nút back/up trên ActionBar
     *
     * CÔNG DỤNG:
     * - Kích hoạt hành động quay lại màn hình trước đó
     * - Trả về true để báo hiệu rằng sự kiện đã được xử lý
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - Không có đối số đầu vào
     *
     * GIÁ TRỊ TRẢ VỀ:
     * - boolean: true để báo hiệu rằng sự kiện đã được xử lý
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Nút back/up trên ActionBar sẽ không hoạt động
     * - Người dùng không thể quay lại màn hình trước đó qua nút này
     * - Trải nghiệm người dùng bị ảnh hưởng tiêu cực
     */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    /**
     * Hàm được gọi khi activity bị hủy, dùng để giải phóng tài nguyên
     *
     * CÔNG DỤNG:
     * - Đảm bảo đóng kết nối cơ sở dữ liệu nếu còn mở
     * - Giải phóng tài nguyên để tránh rò rỉ bộ nhớ
     *
     * CÁC BIẾN TRONG HÀM:
     * - Không có biến cục bộ
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - Không có đối số đầu vào
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Kết nối cơ sở dữ liệu có thể không được đóng đúng cách
     * - Có thể xảy ra rò rỉ tài nguyên/bộ nhớ
     * - Ứng dụng có thể gặp lỗi khi chạy lâu dài
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_sort_accounts, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.sort_by_role) {
            sortAccountsByRole();
            return true;
        } else if (id == R.id.sort_by_username) {
            sortAccountsByUsername();
            return true;
        } else if (id == android.R.id.home) {
            finish();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }

    private void sortAccountsByRole() {
        // Sắp xếp tài khoản theo vai trò (Admin, Lecturer, Student)
        list.sort((t1, t2) -> {
            // Define priority: Admin > Lecturer > Student
            int priority1 = getRolePriority(t1.getVaiTro());
            int priority2 = getRolePriority(t2.getVaiTro());
            return Integer.compare(priority1, priority2);
        });
        adapter.notifyDataSetChanged();
    }

    private void sortAccountsByUsername() {
        // Sắp xếp tài khoản theo tên đăng nhập
        list.sort((t1, t2) -> t1.getTenTaiKhoan().compareToIgnoreCase(t2.getTenTaiKhoan()));
        adapter.notifyDataSetChanged();
    }

    private int getRolePriority(String role) {
        switch (role) {
            case "Admin": return 0;
            case "Lecturer": return 1;
            case "Student": return 2;
            default: return 3;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) db.close();
    }
}
