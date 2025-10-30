package com.example.qldiem.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.qldiem.models.*;
import com.example.qldiem.utils.PasswordUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Database Helper class - Quản lý SQLite database
 * Cung cấp CRUD operations cho tất cả các bảng
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // Tên tệp cơ sở dữ liệu SQLite
    private static final String DATABASE_NAME = "QuanLySinhVien.db";
    
    // Phiên bản cơ sở dữ liệu, tăng lên khi có thay đổi schema
    private static final int DATABASE_VERSION = 9;

    // Tên các bảng trong cơ sở dữ liệu
    private static final String TABLE_LOP = "LOP";              // Bảng lưu thông tin lớp học
    private static final String TABLE_CHUYEN_NGANH = "CHUYENNGANH"; // Bảng lưu thông tin chuyên ngành
    private static final String TABLE_MON_HOC = "MONHOC";       // Bảng lưu thông tin môn học
    private static final String TABLE_SINH_VIEN = "SINHVIEN";   // Bảng lưu thông tin sinh viên
    private static final String TABLE_TAI_KHOAN = "taiKhoan";   // Bảng lưu thông tin tài khoản người dùng
    private static final String TABLE_DIEM = "DIEM";            // Bảng lưu thông tin điểm số
    private static final String TABLE_EVENT = "EventCalendar";  // Bảng lưu thông tin sự kiện
    private static final String TABLE_DIEM_DANH = "DIEMDANH";   // Bảng lưu thông tin điểm danh
    private static final String TABLE_LOP_MONHOC = "LOP_MONHOC"; // Bảng quan hệ giữa lớp và môn học

    // Cột chung dùng cho tất cả bảng - ID tự động tăng
    private static final String COLUMN_ID = "id";

    // Cột cho bảng LOP (Lớp học)
    private static final String COLUMN_MA_LOP = "maLop";        // Mã lớp học
    private static final String COLUMN_TEN_LOP = "tenLop";      // Tên lớp học
    private static final String COLUMN_GVCN = "giangVienChuNhiem"; // Giảng viên chủ nhiệm
    private static final String COLUMN_MA_CHUYEN_NGANH_LOP = "maChuyenNganh"; // Mã chuyên ngành (liên kết với bảng CHUYENNGANH)

    // Cột cho bảng CHUYENNGANH (Chuyên ngành)
    private static final String COLUMN_MA_CHUYEN_NGANH = "maChuyenNganh"; // Mã chuyên ngành
    private static final String COLUMN_TEN_CHUYEN_NGANH = "tenChuyenNganh"; // Tên chuyên ngành
    private static final String COLUMN_TONG_SO_TIN_CHI = "tongSoTinChi"; // Tổng số tín chỉ yêu cầu để tốt nghiệp

    // Cột cho bảng MONHOC (Môn học)
    private static final String COLUMN_MA_MH = "maMH";          // Mã môn học
    private static final String COLUMN_TEN_MON_HOC = "tenmonhoc";// Tên môn học
    private  static  final String COLUMN_TIN_CHI = "sotc";

    // Cột cho bảng SINHVIEN (Sinh viên)
    private static final String COLUMN_MA_SV = "maSv";          // Mã sinh viên
    private static final String COLUMN_TEN_SV = "tenSV";        // Tên sinh viên
    private static final String COLUMN_EMAIL = "email";         // Email sinh viên
    private static final String COLUMN_HINH = "hinh";           // Hình ảnh sinh viên (dưới dạng base64)

    // Cột cho bảng taiKhoan (Tài khoản người dùng)
    private static final String COLUMN_TEN_TAI_KHOAN = "tenTaiKhoan"; // Tên đăng nhập
    private static final String COLUMN_MAT_KHAU = "matKhau";          // Mật khẩu (đã mã hóa)
    private static final String COLUMN_VAI_TRO = "vaiTro";            // Vai trò (Admin/Lecturer/Student)
    private static final String COLUMN_HO_TEN = "hoTen";              // Họ tên đầy đủ

    // Cột cho bảng DIEM (Điểm số) - Hệ thống điểm mới
    private static final String COLUMN_DIEM = "diem"; // Cột cũ, giữ lại để tương thích
    private static final String COLUMN_HOC_KY = "hocKy";           // Học kỳ (1 hoặc 2)
    private static final String COLUMN_NAM_HOC = "namHoc";         // Năm học
    private static final String COLUMN_DIEM_CHUYEN_CAN = "diemChuyenCan"; // Điểm chuyên cần (10%)
    private static final String COLUMN_DIEM_GIUA_KY = "diemGiuaKy";      // Điểm giữa kỳ (30%)
    private static final String COLUMN_DIEM_CUOI_KY = "diemCuoiKy";      // Điểm cuối kỳ (60%)

    // Cột cho bảng EventCalendar (Lịch sự kiện)
    private static final String COLUMN_DATE = "Date";   // Ngày sự kiện
    private static final String COLUMN_EVENT = "Event"; // Nội dung sự kiện

    // Cột cho bảng DIEMDANH (Điểm danh)
    private static final String COLUMN_NGAY_DIEM_DANH = "ngayDiemDanh";  // Ngày điểm danh
    private static final String COLUMN_TRANG_THAI = "trangThai";         // Trạng thái điểm danh
    private static final String COLUMN_GHI_CHU = "ghiChu";               // Ghi chú

    /**
     * Hàm khởi tạo DatabaseHelper để quản lý cơ sở dữ liệu SQLite
     *
     * CÔNG DỤNG:
     * - Khởi tạo SQLiteOpenHelper với tên và phiên bản cơ sở dữ liệu
     * - Chuẩn bị cho việc tạo/mở cơ sở dữ liệu khi cần thiết
     *
     * CÁC BIẾN TRONG HÀM:
     * - context: Context của ứng dụng để truy cập tài nguyên hệ thống
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - Context: cung cấp môi trường cho cơ sở dữ liệu, cần thiết để truy cập hệ thống tệp
     * - DATABASE_NAME: tên tệp cơ sở dữ liệu
     * - null: CursorFactory, không sử dụng nên truyền null
     * - DATABASE_VERSION: phiên bản cơ sở dữ liệu, dùng để upgrade khi schema thay đổi
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Không thể khởi tạo DatabaseHelper
     * - Không thể truy cập cơ sở dữ liệu SQLite
     * - Toàn bộ chức năng lưu trữ và truy xuất dữ liệu sẽ không hoạt động
     */
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Tạo bảng LOP
        String createLopTable = "CREATE TABLE " + TABLE_LOP + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_MA_LOP + " TEXT UNIQUE NOT NULL, "
                + COLUMN_TEN_LOP + " TEXT NOT NULL, "
                + COLUMN_GVCN + " TEXT, "
                + COLUMN_MA_CHUYEN_NGANH_LOP + " TEXT, "
                + "FOREIGN KEY(" + COLUMN_MA_CHUYEN_NGANH_LOP + ") REFERENCES " + TABLE_CHUYEN_NGANH + "(" + COLUMN_MA_CHUYEN_NGANH + "))";
        db.execSQL(createLopTable);

        // Tạo bảng CHUYENNGANH
        String createChuyenNganhTable = "CREATE TABLE " + TABLE_CHUYEN_NGANH + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_MA_CHUYEN_NGANH + " TEXT UNIQUE NOT NULL, "
                + COLUMN_TEN_CHUYEN_NGANH + " TEXT NOT NULL, "
                + COLUMN_TONG_SO_TIN_CHI + " INTEGER DEFAULT 120)";
        db.execSQL(createChuyenNganhTable);

        // Tạo bảng MONHOC
        String createMonHocTable = "CREATE TABLE " + TABLE_MON_HOC + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_MA_MH + " TEXT UNIQUE NOT NULL, "
                + COLUMN_TEN_MON_HOC + " TEXT NOT NULL,"
                + COLUMN_TIN_CHI + " TEXT NOT NULL)";
        db.execSQL(createMonHocTable);

        // Tạo bảng SINHVIEN
        String createSinhVienTable = "CREATE TABLE " + TABLE_SINH_VIEN + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_MA_SV + " TEXT UNIQUE NOT NULL, "
                + COLUMN_TEN_SV + " TEXT NOT NULL, "
                + COLUMN_EMAIL + " TEXT, "
                + COLUMN_HINH + " TEXT, "
                + COLUMN_MA_LOP + " TEXT, "
                + COLUMN_MA_CHUYEN_NGANH + " TEXT, "
                + "FOREIGN KEY(" + COLUMN_MA_LOP + ") REFERENCES " + TABLE_LOP + "(" + COLUMN_MA_LOP + "), "
                + "FOREIGN KEY(" + COLUMN_MA_CHUYEN_NGANH + ") REFERENCES " + TABLE_CHUYEN_NGANH + "(" + COLUMN_MA_CHUYEN_NGANH + "))";
        db.execSQL(createSinhVienTable);

        // Tạo bảng taiKhoan
        String createTaiKhoanTable = "CREATE TABLE " + TABLE_TAI_KHOAN + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_TEN_TAI_KHOAN + " TEXT UNIQUE NOT NULL, "
                + COLUMN_MAT_KHAU + " TEXT NOT NULL, "
                + COLUMN_VAI_TRO + " TEXT NOT NULL DEFAULT 'Student', "
                + COLUMN_HO_TEN + " TEXT)";
        db.execSQL(createTaiKhoanTable);

        // Tạo bảng DIEM
        // Tạo bảng DIEM với hệ thống điểm mới
        String createDiemTable = "CREATE TABLE " + TABLE_DIEM + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_MA_SV + " TEXT NOT NULL, "
                + COLUMN_MA_MH + " TEXT NOT NULL, "
                + COLUMN_HOC_KY + " INTEGER DEFAULT 1, "
                + COLUMN_NAM_HOC + " INTEGER DEFAULT 2024, "
                + COLUMN_DIEM_CHUYEN_CAN + " REAL DEFAULT 0, "
                + COLUMN_DIEM_GIUA_KY + " REAL DEFAULT 0, "
                + COLUMN_DIEM_CUOI_KY + " REAL DEFAULT 0, "
                + COLUMN_DIEM + " REAL DEFAULT 0, "
                + "FOREIGN KEY(" + COLUMN_MA_SV + ") REFERENCES " + TABLE_SINH_VIEN + "(" + COLUMN_MA_SV + "), "
                + "FOREIGN KEY(" + COLUMN_MA_MH + ") REFERENCES " + TABLE_MON_HOC + "(" + COLUMN_MA_MH + "), "
                + "UNIQUE(" + COLUMN_MA_SV + ", " + COLUMN_MA_MH + ", " + COLUMN_HOC_KY + ", " + COLUMN_NAM_HOC + "))";
        db.execSQL(createDiemTable);

        // Tạo bảng EventCalendar
        String createEventTable = "CREATE TABLE " + TABLE_EVENT + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_DATE + " TEXT NOT NULL, "
                + COLUMN_EVENT + " TEXT NOT NULL)";
        db.execSQL(createEventTable);

        // Tạo bảng DIEMDANH
        String createDiemDanhTable = "CREATE TABLE " + TABLE_DIEM_DANH + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_MA_SV + " TEXT NOT NULL, "
                + COLUMN_MA_LOP + " TEXT NOT NULL, "
                + COLUMN_MA_MH + " TEXT NOT NULL, "
                + COLUMN_NGAY_DIEM_DANH + " TEXT NOT NULL, "
                + COLUMN_TRANG_THAI + " TEXT NOT NULL, "
                + COLUMN_GHI_CHU + " TEXT, "
                + "FOREIGN KEY(" + COLUMN_MA_SV + ") REFERENCES " + TABLE_SINH_VIEN + "(" + COLUMN_MA_SV + "), "
                + "FOREIGN KEY(" + COLUMN_MA_LOP + ") REFERENCES " + TABLE_LOP + "(" + COLUMN_MA_LOP + "), "
                + "FOREIGN KEY(" + COLUMN_MA_MH + ") REFERENCES " + TABLE_MON_HOC + "(" + COLUMN_MA_MH + "))";
        db.execSQL(createDiemDanhTable);

        // Tạo bảng LOP_MONHOC (quan hệ nhiều-nhiều giữa lớp và môn học)
        String createLopMonHocTable = "CREATE TABLE " + TABLE_LOP_MONHOC + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_MA_LOP + " TEXT NOT NULL, "
                + COLUMN_MA_MH + " TEXT NOT NULL, "
                + "FOREIGN KEY(" + COLUMN_MA_LOP + ") REFERENCES " + TABLE_LOP + "(" + COLUMN_MA_LOP + "), "
                + "FOREIGN KEY(" + COLUMN_MA_MH + ") REFERENCES " + TABLE_MON_HOC + "(" + COLUMN_MA_MH + "), "
                + "UNIQUE(" + COLUMN_MA_LOP + ", " + COLUMN_MA_MH + "))";
        db.execSQL(createLopMonHocTable);

        // Thêm dữ liệu mẫu
        insertSampleData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Handle version 1 to 2 migration - upgrade to new grade system
        if (oldVersion < 2) {
            // Add new columns for the advanced grading system
            db.execSQL("ALTER TABLE " + TABLE_DIEM + " ADD COLUMN " + COLUMN_HOC_KY + " INTEGER DEFAULT 1");
            db.execSQL("ALTER TABLE " + TABLE_DIEM + " ADD COLUMN " + COLUMN_NAM_HOC + " INTEGER DEFAULT 2024");
            db.execSQL("ALTER TABLE " + TABLE_DIEM + " ADD COLUMN " + COLUMN_DIEM_CHUYEN_CAN + " REAL DEFAULT 0");
            db.execSQL("ALTER TABLE " + TABLE_DIEM + " ADD COLUMN " + COLUMN_DIEM_GIUA_KY + " REAL DEFAULT 0");
            db.execSQL("ALTER TABLE " + TABLE_DIEM + " ADD COLUMN " + COLUMN_DIEM_CUOI_KY + " REAL DEFAULT 0");
            
            // Migrate old 'diem' values to 'diemCuoiKy'
            db.execSQL("UPDATE " + TABLE_DIEM + " SET " + COLUMN_DIEM_CUOI_KY + " = " + COLUMN_DIEM);
            
            // Add GVCN column to LOP table
            db.execSQL("ALTER TABLE " + TABLE_LOP + " ADD COLUMN " + COLUMN_GVCN + " TEXT");
        }
        
        // For future upgrades beyond version 2, add more conditions as needed
        if (oldVersion < 3) {
            // Add maChuyenNganh column to LOP table to establish relationship between class and major
            db.execSQL("ALTER TABLE " + TABLE_LOP + " ADD COLUMN " + COLUMN_MA_CHUYEN_NGANH_LOP + " TEXT");
            // Add foreign key constraint reference (not directly supported in ALTER TABLE in SQLite, 
            // but we maintain the relationship in our application logic)
        }
        
        // Version 4: Ensure sample data exists (especially for accounts)
        if (oldVersion < 4) {
            // Check if sample lecturer accounts exist, if not add them
            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_TAI_KHOAN + " WHERE " + COLUMN_VAI_TRO + "='Lecturer'", null);
            int lecturerCount = 0;
            if (cursor != null && cursor.moveToFirst()) {
                lecturerCount = cursor.getInt(0);
                cursor.close();
            }
            
            // If no lecturers exist, add sample data
            if (lecturerCount == 0) {
                String lecturerPass = PasswordUtils.hashPassword("lecturer123");
                db.execSQL("INSERT OR IGNORE INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('gv001', '" + lecturerPass + "', 'Lecturer', 'Nguyễn Văn An')");
                db.execSQL("INSERT OR IGNORE INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('gv002', '" + lecturerPass + "', 'Lecturer', 'Trần Thị Bình')");
                db.execSQL("INSERT OR IGNORE INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('gv003', '" + lecturerPass + "', 'Lecturer', 'Lê Văn Cường')");
                db.execSQL("INSERT OR IGNORE INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('gv004', '" + lecturerPass + "', 'Lecturer', 'Phạm Thị Dung')");
                db.execSQL("INSERT OR IGNORE INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('gv005', '" + lecturerPass + "', 'Lecturer', 'Hoàng Văn Em')");
            }
        }
        
        // Version 5: Add sample Student accounts (DEPRECATED - use version 6)
        if (oldVersion < 5) {
            // Skip - will be handled by version 6
        }
        
        // Version 6: Add ALL 85 student accounts manually
        if (oldVersion < 6) {
            // Add student accounts if not exist
            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_TAI_KHOAN + " WHERE " + COLUMN_VAI_TRO + "='Student'", null);
            int studentCount = 0;
            if (cursor != null && cursor.moveToFirst()) {
                studentCount = cursor.getInt(0);
                cursor.close();
            }
            
            if (studentCount < 85) {
                // Add all 85 student accounts (code in insertSampleData method)
                // This will be done on first install via onCreate -> insertSampleData
            }
        }
        
        // Version 7: Add attendance table
        if (oldVersion < 7) {
            String createDiemDanhTable = "CREATE TABLE IF NOT EXISTS " + TABLE_DIEM_DANH + " ("
                    + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COLUMN_MA_SV + " TEXT NOT NULL, "
                    + COLUMN_MA_LOP + " TEXT NOT NULL, "
                    + COLUMN_MA_MH + " TEXT NOT NULL, "
                    + COLUMN_NGAY_DIEM_DANH + " TEXT NOT NULL, "
                    + COLUMN_TRANG_THAI + " TEXT NOT NULL, "
                    + COLUMN_GHI_CHU + " TEXT, "
                    + "FOREIGN KEY(" + COLUMN_MA_SV + ") REFERENCES " + TABLE_SINH_VIEN + "(" + COLUMN_MA_SV + "), "
                    + "FOREIGN KEY(" + COLUMN_MA_LOP + ") REFERENCES " + TABLE_LOP + "(" + COLUMN_MA_LOP + "), "
                    + "FOREIGN KEY(" + COLUMN_MA_MH + ") REFERENCES " + TABLE_MON_HOC + "(" + COLUMN_MA_MH + "))";
            db.execSQL(createDiemDanhTable);
        }
        
        // Version 8: Add LOP_MONHOC table for class-course relationship
        if (oldVersion < 8) {
            String createLopMonHocTable = "CREATE TABLE IF NOT EXISTS " + TABLE_LOP_MONHOC + " ("
                    + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COLUMN_MA_LOP + " TEXT NOT NULL, "
                    + COLUMN_MA_MH + " TEXT NOT NULL, "
                    + "FOREIGN KEY(" + COLUMN_MA_LOP + ") REFERENCES " + TABLE_LOP + "(" + COLUMN_MA_LOP + "), "
                    + "FOREIGN KEY(" + COLUMN_MA_MH + ") REFERENCES " + TABLE_MON_HOC + "(" + COLUMN_MA_MH + "), "
                    + "UNIQUE(" + COLUMN_MA_LOP + ", " + COLUMN_MA_MH + "))";
            db.execSQL(createLopMonHocTable);
        }
        
        // Version 9: Add tongSoTinChi column to CHUYENNGANH table
        if (oldVersion < 9) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_CHUYEN_NGANH + " ADD COLUMN " + COLUMN_TONG_SO_TIN_CHI + " INTEGER DEFAULT 120");
            } catch (Exception e) {
                // Column might already exist
                e.printStackTrace();
            }
        }
    }

    /**
     * Thêm dữ liệu mẫu khi tạo database lần đầu
     */
    private void insertSampleData(SQLiteDatabase db) {
        // Thêm chuyên ngành mẫu với tổng số tín chỉ
        db.execSQL("INSERT INTO " + TABLE_CHUYEN_NGANH + " (maChuyenNganh, tenChuyenNganh, tongSoTinChi) VALUES ('CNTT', 'Công nghệ thông tin', 120)");
        db.execSQL("INSERT INTO " + TABLE_CHUYEN_NGANH + " (maChuyenNganh, tenChuyenNganh, tongSoTinChi) VALUES ('ATTT', 'An toàn thông tin', 125)");
        db.execSQL("INSERT INTO " + TABLE_CHUYEN_NGANH + " (maChuyenNganh, tenChuyenNganh, tongSoTinChi) VALUES ('KTPM', 'Kỹ thuật phần mềm', 130)");
        db.execSQL("INSERT INTO " + TABLE_CHUYEN_NGANH + " (maChuyenNganh, tenChuyenNganh, tongSoTinChi) VALUES ('KHMT', 'Khoa học máy tính', 128)");
        db.execSQL("INSERT INTO " + TABLE_CHUYEN_NGANH + " (maChuyenNganh, tenChuyenNganh, tongSoTinChi) VALUES ('KTXD', 'Kỹ thuật xây dựng', 140)");
        db.execSQL("INSERT INTO " + TABLE_CHUYEN_NGANH + " (maChuyenNganh, tenChuyenNganh, tongSoTinChi) VALUES ('CNCT', 'Công nghệ công trình', 135)");
        db.execSQL("INSERT INTO " + TABLE_CHUYEN_NGANH + " (maChuyenNganh, tenChuyenNganh, tongSoTinChi) VALUES ('DTVT', 'Điện tử viễn thông', 122)");
        db.execSQL("INSERT INTO " + TABLE_CHUYEN_NGANH + " (maChuyenNganh, tenChuyenNganh, tongSoTinChi) VALUES ('KTDT', 'Kỹ thuật điện tử', 124)");

        // Thêm môn học mẫu với tín chỉ (2-4 tín chỉ)
        db.execSQL("INSERT INTO " + TABLE_MON_HOC + " (maMH, tenmonhoc, sotc) VALUES ('JAVA', 'Lập trình Java', '3')");
        db.execSQL("INSERT INTO " + TABLE_MON_HOC + " (maMH, tenmonhoc, sotc) VALUES ('ANDROID', 'Lập trình Android', '4')");
        db.execSQL("INSERT INTO " + TABLE_MON_HOC + " (maMH, tenmonhoc, sotc) VALUES ('CSDL', 'Cơ sở dữ liệu', '4')");
        db.execSQL("INSERT INTO " + TABLE_MON_HOC + " (maMH, tenmonhoc, sotc) VALUES ('CTDL', 'Cấu trúc dữ liệu', '4')");
        db.execSQL("INSERT INTO " + TABLE_MON_HOC + " (maMH, tenmonhoc, sotc) VALUES ('WEB', 'Lập trình Web', '3')");
        db.execSQL("INSERT INTO " + TABLE_MON_HOC + " (maMH, tenmonhoc, sotc) VALUES ('MMT', 'Mạng máy tính', '3')");

        // Thêm tài khoản admin mặc định (mật khẩu: admin123)
        String hashedPassword = PasswordUtils.hashPassword("admin123");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('admin', '" + hashedPassword + "', 'Admin', 'Quản trị viên')");

        // Thêm 5 giảng viên (lecturers)
        String lecturerPass = PasswordUtils.hashPassword("lecturer123");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('gv001', '" + lecturerPass + "', 'Lecturer', 'Nguyễn Văn An')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('gv002', '" + lecturerPass + "', 'Lecturer', 'Trần Thị Bình')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('gv003', '" + lecturerPass + "', 'Lecturer', 'Lê Văn Cường')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('gv004', '" + lecturerPass + "', 'Lecturer', 'Phạm Thị Dung')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('gv005', '" + lecturerPass + "', 'Lecturer', 'Hoàng Văn Em')");


        // Thêm tài khoản Student cho TẤT CẢ 85 sinh viên (mật khẩu: student123)
        String studentPass = PasswordUtils.hashPassword("student123");

        // Lớp 73DCTT21
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('73DCTT12001', '" + studentPass + "', 'Student', 'Nguyễn Văn A')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('73DCTT12002', '" + studentPass + "', 'Student', 'Trần Thị B')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('73DCTT12003', '" + studentPass + "', 'Student', 'Lê Văn C')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('73DCTT12004', '" + studentPass + "', 'Student', 'Phạm Thị D')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('73DCTT12005', '" + studentPass + "', 'Student', 'Hoàng Văn E')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('73DCTT12006', '" + studentPass + "', 'Student', 'Vũ Thị F')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('73DCTT12007', '" + studentPass + "', 'Student', 'Đỗ Văn G')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('73DCTT12008', '" + studentPass + "', 'Student', 'Bùi Thị H')");

        // Lớp 73DCTT22
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('73DCTT13001', '" + studentPass + "', 'Student', 'Đinh Văn I')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('73DCTT13002', '" + studentPass + "', 'Student', 'Đặng Thị K')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('73DCTT13003', '" + studentPass + "', 'Student', 'Dương Văn L')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('73DCTT13004', '" + studentPass + "', 'Student', 'Mai Thị M')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('73DCTT13005', '" + studentPass + "', 'Student', 'Cao Văn N')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('73DCTT13006', '" + studentPass + "', 'Student', 'Phan Thị O')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('73DCTT13007', '" + studentPass + "', 'Student', 'Lương Văn P')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('73DCTT13008', '" + studentPass + "', 'Student', 'Tô Thị Q')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('73DCTT13009', '" + studentPass + "', 'Student', 'Hồ Văn R')");

        // Lớp 74DCTT25
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74DCTT14501', '" + studentPass + "', 'Student', 'Võ Thị S')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74DCTT14502', '" + studentPass + "', 'Student', 'Ngô Văn T')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74DCTT14503', '" + studentPass + "', 'Student', 'Trịnh Thị U')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74DCTT14504', '" + studentPass + "', 'Student', 'Lý Văn V')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74DCTT14505', '" + studentPass + "', 'Student', 'Hà Thị W')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74DCTT14506', '" + studentPass + "', 'Student', 'Châu Văn X')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74DCTT14507', '" + studentPass + "', 'Student', 'Tạ Thị Y')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74DCTT14508', '" + studentPass + "', 'Student', 'Ung Văn Z')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74DCTT14509', '" + studentPass + "', 'Student', 'Hứa Thị Lan')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74DCTT14510', '" + studentPass + "', 'Student', 'Nhâm Văn Long')");

        // Lớp 74DCTT27
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74DCTT22550', '" + studentPass + "', 'Student', 'Trương Văn Minh')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74DCTT22551', '" + studentPass + "', 'Student', 'Phùng Thị Nga')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74DCTT22552', '" + studentPass + "', 'Student', 'Quan Văn Oai')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74DCTT22553', '" + studentPass + "', 'Student', 'Thái Thị Phương')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74DCTT22554', '" + studentPass + "', 'Student', 'Lâm Văn Quân')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74DCTT22555', '" + studentPass + "', 'Student', 'Từ Thị Rạng')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74DCTT22556', '" + studentPass + "', 'Student', 'Uông Văn Sơn')");

        // Lớp 75ATTT11
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('75ATTT10101', '" + studentPass + "', 'Student', 'Đinh Văn Tài')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('75ATTT10102', '" + studentPass + "', 'Student', 'Đoàn Thị Uyên')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('75ATTT10103', '" + studentPass + "', 'Student', 'Ân Văn Việt')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('75ATTT10104', '" + studentPass + "', 'Student', 'Âu Thị Xuân')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('75ATTT10105', '" + studentPass + "', 'Student', 'Bạch Văn Yên')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('75ATTT10106', '" + studentPass + "', 'Student', 'Bành Thị Ánh')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('75ATTT10107', '" + studentPass + "', 'Student', 'Bàng Văn Bình')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('75ATTT10108', '" + studentPass + "', 'Student', 'Bảo Thị Chi')");

        // Lớp 75ATTT12
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('75ATTT10201', '" + studentPass + "', 'Student', 'Bế Văn Danh')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('75ATTT10202', '" + studentPass + "', 'Student', 'Biện Thị Em')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('75ATTT10203', '" + studentPass + "', 'Student', 'Bình Văn Phú')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('75ATTT10204', '" + studentPass + "', 'Student', 'Cát Thị Giang')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('75ATTT10205', '" + studentPass + "', 'Student', 'Cầm Văn Hào')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('75ATTT10206', '" + studentPass + "', 'Student', 'Châu Thị Khánh')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('75ATTT10207', '" + studentPass + "', 'Student', 'Chung Văn Linh')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('75ATTT10208', '" + studentPass + "', 'Student', 'Cung Thị Mai')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('75ATTT10209', '" + studentPass + "', 'Student', 'Cừu Văn Nam')");

        // Lớp 76KTPM31
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('76KTPM30101', '" + studentPass + "', 'Student', 'Dã Thị Oanh')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('76KTPM30102', '" + studentPass + "', 'Student', 'Đan Văn Phong')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('76KTPM30103', '" + studentPass + "', 'Student', 'Dang Thị Quế')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('76KTPM30104', '" + studentPass + "', 'Student', 'Điền Văn Sáng')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('76KTPM30105', '" + studentPass + "', 'Student', 'Đông Thị Thu')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('76KTPM30106', '" + studentPass + "', 'Student', 'Đường Văn Uy')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('76KTPM30107', '" + studentPass + "', 'Student', 'Gia Thị Vân')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('76KTPM30108', '" + studentPass + "', 'Student', 'Giang Văn Xuân')");

        // Lớp 76KTPM32
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('76KTPM30201', '" + studentPass + "', 'Student', 'Giao Thị Yến')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('76KTPM30202', '" + studentPass + "', 'Student', 'Hạ Văn Bảo')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('76KTPM30203', '" + studentPass + "', 'Student', 'Hàn Thị Cúc')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('76KTPM30204', '" + studentPass + "', 'Student', 'Hậu Văn Đức')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('76KTPM30205', '" + studentPass + "', 'Student', 'Hồng Thị Hà')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('76KTPM30206', '" + studentPass + "', 'Student', 'Hùng Văn Khoa')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('76KTPM30207', '" + studentPass + "', 'Student', 'Huỳnh Thị Liên')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('76KTPM30208', '" + studentPass + "', 'Student', 'Khang Văn Mạnh')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('76KTPM30209', '" + studentPass + "', 'Student', 'Khoa Thị Nhung')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('76KTPM30210', '" + studentPass + "', 'Student', 'Khôi Văn Phúc')");

        // Lớp 74CNCT15
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74CNCT11001', '" + studentPass + "', 'Student', 'Kim Thị Quỳnh')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74CNCT11002', '" + studentPass + "', 'Student', 'La Văn Sỹ')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74CNCT11003', '" + studentPass + "', 'Student', 'Lại Thị Trang')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74CNCT11004', '" + studentPass + "', 'Student', 'Lăng Văn Vũ')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74CNCT11005', '" + studentPass + "', 'Student', 'Lệ Thị Hương')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74CNCT11006', '" + studentPass + "', 'Student', 'Lĩnh Văn Đạt')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74CNCT11007', '" + studentPass + "', 'Student', 'Lộc Thị Kiều')");

        // Lớp 74CNCT16
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74CNCT11101', '" + studentPass + "', 'Student', 'Long Văn Hiếu')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74CNCT11102', '" + studentPass + "', 'Student', 'Lục Thị Hoa')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74CNCT11103', '" + studentPass + "', 'Student', 'Lưu Văn Thắng')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74CNCT11104', '" + studentPass + "', 'Student', 'Mã Thị Duyên')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74CNCT11105', '" + studentPass + "', 'Student', 'Mạc Văn Hùng')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74CNCT11106', '" + studentPass + "', 'Student', 'Mạch Thị Lệ')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74CNCT11107', '" + studentPass + "', 'Student', 'Mạnh Văn Tùng')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74CNCT11108', '" + studentPass + "', 'Student', 'Minh Thị Nga')");
        db.execSQL("INSERT INTO " + TABLE_TAI_KHOAN + " (tenTaiKhoan, matKhau, vaiTro, hoTen) VALUES ('74CNCT11109', '" + studentPass + "', 'Student', 'Mẫn Văn Kiên')");

        // Thêm 10 lớp học (mỗi giảng viên chủ nhiệm 2 lớp)
        // Khoá 73 (năm 2023)
        db.execSQL("INSERT INTO " + TABLE_LOP + " (maLop, tenLop, giangVienChuNhiem, maChuyenNganh) VALUES ('73DCTT21', 'Công nghệ thông tin K73 - Lớp 21', 'gv001', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_LOP + " (maLop, tenLop, giangVienChuNhiem, maChuyenNganh) VALUES ('73DCTT22', 'Công nghệ thông tin K73 - Lớp 22', 'gv001', 'CNTT')");
        
        // Khoá 74 (năm 2024)
        db.execSQL("INSERT INTO " + TABLE_LOP + " (maLop, tenLop, giangVienChuNhiem, maChuyenNganh) VALUES ('74DCTT25', 'Công nghệ thông tin K74 - Lớp 25', 'gv002', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_LOP + " (maLop, tenLop, giangVienChuNhiem, maChuyenNganh) VALUES ('74DCTT27', 'Công nghệ thông tin K74 - Lớp 27', 'gv002', 'CNTT')");
        
        // Khoá 75 - An toàn thông tin
        db.execSQL("INSERT INTO " + TABLE_LOP + " (maLop, tenLop, giangVienChuNhiem, maChuyenNganh) VALUES ('75ATTT11', 'An toàn thông tin K75 - Lớp 11', 'gv003', 'ATTT')");
        db.execSQL("INSERT INTO " + TABLE_LOP + " (maLop, tenLop, giangVienChuNhiem, maChuyenNganh) VALUES ('75ATTT12', 'An toàn thông tin K75 - Lớp 12', 'gv003', 'ATTT')");
        
        // Khoá 76 - Kỹ thuật phần mềm
        db.execSQL("INSERT INTO " + TABLE_LOP + " (maLop, tenLop, giangVienChuNhiem, maChuyenNganh) VALUES ('76KTPM31', 'Kỹ thuật phần mềm K76 - Lớp 31', 'gv004', 'KTPM')");
        db.execSQL("INSERT INTO " + TABLE_LOP + " (maLop, tenLop, giangVienChuNhiem, maChuyenNganh) VALUES ('76KTPM32', 'Kỹ thuật phần mềm K76 - Lớp 32', 'gv004', 'KTPM')");
        
        // Khoá 74 - Công nghệ công trình
        db.execSQL("INSERT INTO " + TABLE_LOP + " (maLop, tenLop, giangVienChuNhiem, maChuyenNganh) VALUES ('74CNCT15', 'Công nghệ công trình K74 - Lớp 15', 'gv005', 'CNCT')");
        db.execSQL("INSERT INTO " + TABLE_LOP + " (maLop, tenLop, giangVienChuNhiem, maChuyenNganh) VALUES ('74CNCT16', 'Công nghệ công trình K74 - Lớp 16', 'gv005', 'CNCT')");

        // Thêm sinh viên cho mỗi lớp (7-10 sinh viên mỗi lớp)
        // Lớp 73DCTT21 (8 sinh viên)
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('73DCTT12001', 'Nguyễn Văn A', '73DCTT12001@student.edu.vn', '73DCTT21', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('73DCTT12002', 'Trần Thị B', '73DCTT12002@student.edu.vn', '73DCTT21', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('73DCTT12003', 'Lê Văn C', '73DCTT12003@student.edu.vn', '73DCTT21', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('73DCTT12004', 'Phạm Thị D', '73DCTT12004@student.edu.vn', '73DCTT21', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('73DCTT12005', 'Hoàng Văn E', '73DCTT12005@student.edu.vn', '73DCTT21', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('73DCTT12006', 'Vũ Thị F', '73DCTT12006@student.edu.vn', '73DCTT21', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('73DCTT12007', 'Đỗ Văn G', '73DCTT12007@student.edu.vn', '73DCTT21', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('73DCTT12008', 'Bùi Thị H', '73DCTT12008@student.edu.vn', '73DCTT21', 'CNTT')");

        // Lớp 73DCTT22 (9 sinh viên)
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('73DCTT13001', 'Đinh Văn I', '73DCTT13001@student.edu.vn', '73DCTT22', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('73DCTT13002', 'Đặng Thị K', '73DCTT13002@student.edu.vn', '73DCTT22', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('73DCTT13003', 'Dương Văn L', '73DCTT13003@student.edu.vn', '73DCTT22', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('73DCTT13004', 'Mai Thị M', '73DCTT13004@student.edu.vn', '73DCTT22', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('73DCTT13005', 'Cao Văn N', '73DCTT13005@student.edu.vn', '73DCTT22', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('73DCTT13006', 'Phan Thị O', '73DCTT13006@student.edu.vn', '73DCTT22', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('73DCTT13007', 'Lương Văn P', '73DCTT13007@student.edu.vn', '73DCTT22', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('73DCTT13008', 'Tô Thị Q', '73DCTT13008@student.edu.vn', '73DCTT22', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('73DCTT13009', 'Hồ Văn R', '73DCTT13009@student.edu.vn', '73DCTT22', 'CNTT')");

        // Lớp 74DCTT25 (10 sinh viên)
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74DCTT14501', 'Võ Thị S', '74DCTT14501@student.edu.vn', '74DCTT25', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74DCTT14502', 'Ngô Văn T', '74DCTT14502@student.edu.vn', '74DCTT25', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74DCTT14503', 'Trịnh Thị U', '74DCTT14503@student.edu.vn', '74DCTT25', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74DCTT14504', 'Lý Văn V', '74DCTT14504@student.edu.vn', '74DCTT25', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74DCTT14505', 'Hà Thị W', '74DCTT14505@student.edu.vn', '74DCTT25', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74DCTT14506', 'Châu Văn X', '74DCTT14506@student.edu.vn', '74DCTT25', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74DCTT14507', 'Tạ Thị Y', '74DCTT14507@student.edu.vn', '74DCTT25', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74DCTT14508', 'Ung Văn Z', '74DCTT14508@student.edu.vn', '74DCTT25', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74DCTT14509', 'Hứa Thị Lan', '74DCTT14509@student.edu.vn', '74DCTT25', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74DCTT14510', 'Nhâm Văn Long', '74DCTT14510@student.edu.vn', '74DCTT25', 'CNTT')");

        // Lớp 74DCTT27 (7 sinh viên)
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74DCTT22550', 'Trương Văn Minh', '74DCTT22550@student.edu.vn', '74DCTT27', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74DCTT22551', 'Phùng Thị Nga', '74DCTT22551@student.edu.vn', '74DCTT27', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74DCTT22552', 'Quan Văn Oai', '74DCTT22552@student.edu.vn', '74DCTT27', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74DCTT22553', 'Thái Thị Phương', '74DCTT22553@student.edu.vn', '74DCTT27', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74DCTT22554', 'Lâm Văn Quân', '74DCTT22554@student.edu.vn', '74DCTT27', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74DCTT22555', 'Từ Thị Rạng', '74DCTT22555@student.edu.vn', '74DCTT27', 'CNTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74DCTT22556', 'Uông Văn Sơn', '74DCTT22556@student.edu.vn', '74DCTT27', 'CNTT')");

        // Lớp 75ATTT11 (8 sinh viên)
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('75ATTT10101', 'Đinh Văn Tài', '75ATTT10101@student.edu.vn', '75ATTT11', 'ATTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('75ATTT10102', 'Đoàn Thị Uyên', '75ATTT10102@student.edu.vn', '75ATTT11', 'ATTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('75ATTT10103', 'Ân Văn Việt', '75ATTT10103@student.edu.vn', '75ATTT11', 'ATTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('75ATTT10104', 'Âu Thị Xuân', '75ATTT10104@student.edu.vn', '75ATTT11', 'ATTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('75ATTT10105', 'Bạch Văn Yên', '75ATTT10105@student.edu.vn', '75ATTT11', 'ATTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('75ATTT10106', 'Bành Thị Ánh', '75ATTT10106@student.edu.vn', '75ATTT11', 'ATTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('75ATTT10107', 'Bàng Văn Bình', '75ATTT10107@student.edu.vn', '75ATTT11', 'ATTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('75ATTT10108', 'Bảo Thị Chi', '75ATTT10108@student.edu.vn', '75ATTT11', 'ATTT')");

        // Lớp 75ATTT12 (9 sinh viên)
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('75ATTT10201', 'Bế Văn Danh', '75ATTT10201@student.edu.vn', '75ATTT12', 'ATTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('75ATTT10202', 'Biện Thị Em', '75ATTT10202@student.edu.vn', '75ATTT12', 'ATTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('75ATTT10203', 'Bình Văn Phú', '75ATTT10203@student.edu.vn', '75ATTT12', 'ATTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('75ATTT10204', 'Cát Thị Giang', '75ATTT10204@student.edu.vn', '75ATTT12', 'ATTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('75ATTT10205', 'Cầm Văn Hào', '75ATTT10205@student.edu.vn', '75ATTT12', 'ATTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('75ATTT10206', 'Châu Thị Khánh', '75ATTT10206@student.edu.vn', '75ATTT12', 'ATTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('75ATTT10207', 'Chung Văn Linh', '75ATTT10207@student.edu.vn', '75ATTT12', 'ATTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('75ATTT10208', 'Cung Thị Mai', '75ATTT10208@student.edu.vn', '75ATTT12', 'ATTT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('75ATTT10209', 'Cừu Văn Nam', '75ATTT10209@student.edu.vn', '75ATTT12', 'ATTT')");

        // Lớp 76KTPM31 (8 sinh viên)
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('76KTPM30101', 'Dã Thị Oanh', '76KTPM30101@student.edu.vn', '76KTPM31', 'KTPM')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('76KTPM30102', 'Đan Văn Phong', '76KTPM30102@student.edu.vn', '76KTPM31', 'KTPM')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('76KTPM30103', 'Dang Thị Quế', '76KTPM30103@student.edu.vn', '76KTPM31', 'KTPM')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('76KTPM30104', 'Điền Văn Sáng', '76KTPM30104@student.edu.vn', '76KTPM31', 'KTPM')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('76KTPM30105', 'Đông Thị Thu', '76KTPM30105@student.edu.vn', '76KTPM31', 'KTPM')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('76KTPM30106', 'Đường Văn Uy', '76KTPM30106@student.edu.vn', '76KTPM31', 'KTPM')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('76KTPM30107', 'Gia Thị Vân', '76KTPM30107@student.edu.vn', '76KTPM31', 'KTPM')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('76KTPM30108', 'Giang Văn Xuân', '76KTPM30108@student.edu.vn', '76KTPM31', 'KTPM')");

        // Lớp 76KTPM32 (10 sinh viên)
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('76KTPM30201', 'Giao Thị Yến', '76KTPM30201@student.edu.vn', '76KTPM32', 'KTPM')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('76KTPM30202', 'Hạ Văn Bảo', '76KTPM30202@student.edu.vn', '76KTPM32', 'KTPM')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('76KTPM30203', 'Hàn Thị Cúc', '76KTPM30203@student.edu.vn', '76KTPM32', 'KTPM')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('76KTPM30204', 'Hậu Văn Đức', '76KTPM30204@student.edu.vn', '76KTPM32', 'KTPM')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('76KTPM30205', 'Hồng Thị Hà', '76KTPM30205@student.edu.vn', '76KTPM32', 'KTPM')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('76KTPM30206', 'Hùng Văn Khoa', '76KTPM30206@student.edu.vn', '76KTPM32', 'KTPM')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('76KTPM30207', 'Huỳnh Thị Liên', '76KTPM30207@student.edu.vn', '76KTPM32', 'KTPM')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('76KTPM30208', 'Khang Văn Mạnh', '76KTPM30208@student.edu.vn', '76KTPM32', 'KTPM')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('76KTPM30209', 'Khoa Thị Nhung', '76KTPM30209@student.edu.vn', '76KTPM32', 'KTPM')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('76KTPM30210', 'Khôi Văn Phúc', '76KTPM30210@student.edu.vn', '76KTPM32', 'KTPM')");

        // Lớp 74CNCT15 (7 sinh viên)
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74CNCT11001', 'Kim Thị Quỳnh', '74CNCT11001@student.edu.vn', '74CNCT15', 'CNCT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74CNCT11002', 'La Văn Sỹ', '74CNCT11002@student.edu.vn', '74CNCT15', 'CNCT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74CNCT11003', 'Lại Thị Trang', '74CNCT11003@student.edu.vn', '74CNCT15', 'CNCT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74CNCT11004', 'Lăng Văn Vũ', '74CNCT11004@student.edu.vn', '74CNCT15', 'CNCT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74CNCT11005', 'Lệ Thị Hương', '74CNCT11005@student.edu.vn', '74CNCT15', 'CNCT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74CNCT11006', 'Lĩnh Văn Đạt', '74CNCT11006@student.edu.vn', '74CNCT15', 'CNCT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74CNCT11007', 'Lộc Thị Kiều', '74CNCT11007@student.edu.vn', '74CNCT15', 'CNCT')");

        // Lớp 74CNCT16 (9 sinh viên)
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74CNCT11101', 'Long Văn Hiếu', '74CNCT11101@student.edu.vn', '74CNCT16', 'CNCT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74CNCT11102', 'Lục Thị Hoa', '74CNCT11102@student.edu.vn', '74CNCT16', 'CNCT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74CNCT11103', 'Lưu Văn Thắng', '74CNCT11103@student.edu.vn', '74CNCT16', 'CNCT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74CNCT11104', 'Mã Thị Duyên', '74CNCT11104@student.edu.vn', '74CNCT16', 'CNCT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74CNCT11105', 'Mạc Văn Hùng', '74CNCT11105@student.edu.vn', '74CNCT16', 'CNCT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74CNCT11106', 'Mạch Thị Lệ', '74CNCT11106@student.edu.vn', '74CNCT16', 'CNCT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74CNCT11107', 'Mạnh Văn Tùng', '74CNCT11107@student.edu.vn', '74CNCT16', 'CNCT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74CNCT11108', 'Minh Thị Nga', '74CNCT11108@student.edu.vn', '74CNCT16', 'CNCT')");
        db.execSQL("INSERT INTO " + TABLE_SINH_VIEN + " (maSv, tenSV, email, maLop, maChuyenNganh) VALUES ('74CNCT11109', 'Mẫn Văn Kiên', '74CNCT11109@student.edu.vn', '74CNCT16', 'CNCT')");

        // Thêm điểm mẫu cho sinh viên (mỗi sinh viên có điểm các môn JAVA, CSDL, ANDROID)
        // Lớp 73DCTT21
        insertGrade(db, "73DCTT12001", "JAVA", 1, 2024, 8.5f, 7.5f, 8.0f);
        insertGrade(db, "73DCTT12001", "CSDL", 1, 2024, 9.0f, 8.5f, 8.5f);
        insertGrade(db, "73DCTT12001", "ANDROID", 1, 2024, 7.5f, 8.0f, 7.5f);
        
        insertGrade(db, "73DCTT12002", "JAVA", 1, 2024, 7.0f, 8.0f, 7.5f);
        insertGrade(db, "73DCTT12002", "CSDL", 1, 2024, 8.5f, 7.5f, 8.0f);
        insertGrade(db, "73DCTT12002", "ANDROID", 1, 2024, 8.0f, 7.5f, 8.5f);
        
        insertGrade(db, "73DCTT12003", "JAVA", 1, 2024, 9.0f, 9.5f, 9.0f);
        insertGrade(db, "73DCTT12003", "CSDL", 1, 2024, 9.5f, 9.0f, 9.5f);
        insertGrade(db, "73DCTT12003", "ANDROID", 1, 2024, 8.5f, 9.0f, 8.5f);
        
        insertGrade(db, "73DCTT12004", "JAVA", 1, 2024, 6.5f, 7.0f, 6.5f);
        insertGrade(db, "73DCTT12004", "CSDL", 1, 2024, 7.0f, 7.5f, 7.0f);
        insertGrade(db, "73DCTT12004", "ANDROID", 1, 2024, 7.5f, 7.0f, 7.5f);
        
        insertGrade(db, "73DCTT12005", "JAVA", 1, 2024, 8.0f, 8.5f, 8.5f);
        insertGrade(db, "73DCTT12005", "CSDL", 1, 2024, 8.5f, 8.0f, 8.0f);
        insertGrade(db, "73DCTT12005", "ANDROID", 1, 2024, 9.0f, 8.5f, 9.0f);
        
        insertGrade(db, "73DCTT12006", "JAVA", 1, 2024, 7.5f, 7.0f, 7.5f);
        insertGrade(db, "73DCTT12006", "CSDL", 1, 2024, 8.0f, 7.5f, 7.5f);
        insertGrade(db, "73DCTT12006", "ANDROID", 1, 2024, 7.0f, 8.0f, 7.5f);
        
        insertGrade(db, "73DCTT12007", "JAVA", 1, 2024, 9.5f, 9.0f, 9.5f);
        insertGrade(db, "73DCTT12007", "CSDL", 1, 2024, 9.0f, 9.5f, 9.0f);
        insertGrade(db, "73DCTT12007", "ANDROID", 1, 2024, 9.5f, 9.0f, 9.5f);
        
        insertGrade(db, "73DCTT12008", "JAVA", 1, 2024, 8.0f, 7.5f, 8.0f);
        insertGrade(db, "73DCTT12008", "CSDL", 1, 2024, 7.5f, 8.0f, 7.5f);
        insertGrade(db, "73DCTT12008", "ANDROID", 1, 2024, 8.5f, 8.0f, 8.5f);
        
        // Lớp 73DCTT22
        insertGrade(db, "73DCTT13001", "JAVA", 1, 2024, 7.5f, 8.0f, 7.5f);
        insertGrade(db, "73DCTT13001", "CSDL", 1, 2024, 8.0f, 7.5f, 8.0f);
        insertGrade(db, "73DCTT13001", "CTDL", 1, 2024, 7.0f, 7.5f, 7.0f);
        
        insertGrade(db, "73DCTT13002", "JAVA", 1, 2024, 8.5f, 8.0f, 8.5f);
        insertGrade(db, "73DCTT13002", "CSDL", 1, 2024, 9.0f, 8.5f, 8.5f);
        insertGrade(db, "73DCTT13002", "CTDL", 1, 2024, 8.0f, 8.5f, 8.0f);
        
        insertGrade(db, "73DCTT13003", "JAVA", 1, 2024, 6.0f, 6.5f, 6.5f);
        insertGrade(db, "73DCTT13003", "CSDL", 1, 2024, 6.5f, 7.0f, 6.5f);
        insertGrade(db, "73DCTT13003", "CTDL", 1, 2024, 7.0f, 6.5f, 7.0f);
        
        insertGrade(db, "73DCTT13004", "JAVA", 1, 2024, 9.0f, 9.5f, 9.0f);
        insertGrade(db, "73DCTT13004", "CSDL", 1, 2024, 9.5f, 9.0f, 9.5f);
        insertGrade(db, "73DCTT13004", "CTDL", 1, 2024, 9.0f, 9.5f, 9.0f);
        
        insertGrade(db, "73DCTT13005", "JAVA", 1, 2024, 7.0f, 7.5f, 7.5f);
        insertGrade(db, "73DCTT13005", "CSDL", 1, 2024, 7.5f, 7.0f, 7.0f);
        insertGrade(db, "73DCTT13005", "CTDL", 1, 2024, 8.0f, 7.5f, 8.0f);
        
        // Lớp 74DCTT25 - một số sinh viên
        insertGrade(db, "74DCTT14501", "JAVA", 1, 2024, 8.5f, 8.0f, 8.5f);
        insertGrade(db, "74DCTT14501", "WEB", 1, 2024, 9.0f, 8.5f, 9.0f);
        
        insertGrade(db, "74DCTT14502", "JAVA", 1, 2024, 7.5f, 8.0f, 7.5f);
        insertGrade(db, "74DCTT14502", "WEB", 1, 2024, 8.0f, 7.5f, 8.0f);
        
        insertGrade(db, "74DCTT14503", "JAVA", 1, 2024, 9.5f, 9.0f, 9.5f);
        insertGrade(db, "74DCTT14503", "WEB", 1, 2024, 9.0f, 9.5f, 9.0f);
        
        insertGrade(db, "74DCTT14504", "JAVA", 1, 2024, 6.5f, 7.0f, 7.0f);
        insertGrade(db, "74DCTT14504", "WEB", 1, 2024, 7.0f, 6.5f, 7.0f);
        
        insertGrade(db, "74DCTT14505", "JAVA", 1, 2024, 8.0f, 8.5f, 8.0f);
        insertGrade(db, "74DCTT14505", "WEB", 1, 2024, 8.5f, 8.0f, 8.5f);
        
        // Lớp 74DCTT27 - sinh viên ví dụ
        insertGrade(db, "74DCTT22550", "JAVA", 1, 2024, 9.0f, 8.5f, 9.0f);
        insertGrade(db, "74DCTT22550", "CSDL", 1, 2024, 8.5f, 9.0f, 8.5f);
        insertGrade(db, "74DCTT22550", "MMT", 1, 2024, 8.0f, 8.5f, 8.5f);
        
        insertGrade(db, "74DCTT22551", "JAVA", 1, 2024, 7.5f, 8.0f, 7.5f);
        insertGrade(db, "74DCTT22551", "CSDL", 1, 2024, 8.0f, 7.5f, 8.0f);
        
        insertGrade(db, "74DCTT22552", "JAVA", 1, 2024, 8.5f, 8.0f, 8.5f);
        insertGrade(db, "74DCTT22552", "CSDL", 1, 2024, 9.0f, 8.5f, 8.5f);
        
        // Lớp 75ATTT11 - một số sinh viên
        insertGrade(db, "75ATTT10101", "JAVA", 1, 2024, 8.0f, 8.5f, 8.0f);
        insertGrade(db, "75ATTT10101", "CSDL", 1, 2024, 8.5f, 8.0f, 8.5f);
        
        insertGrade(db, "75ATTT10102", "JAVA", 1, 2024, 9.0f, 9.5f, 9.0f);
        insertGrade(db, "75ATTT10102", "CSDL", 1, 2024, 9.5f, 9.0f, 9.5f);
        
        insertGrade(db, "75ATTT10103", "JAVA", 1, 2024, 7.0f, 7.5f, 7.5f);
        insertGrade(db, "75ATTT10103", "CSDL", 1, 2024, 7.5f, 7.0f, 7.0f);
        
        // Lớp 76KTPM31 - một số sinh viên
        insertGrade(db, "76KTPM30101", "JAVA", 1, 2024, 8.5f, 8.0f, 8.5f);
        insertGrade(db, "76KTPM30101", "WEB", 1, 2024, 9.0f, 8.5f, 9.0f);
        
        insertGrade(db, "76KTPM30102", "JAVA", 1, 2024, 7.5f, 8.0f, 7.5f);
        insertGrade(db, "76KTPM30102", "WEB", 1, 2024, 8.0f, 7.5f, 8.0f);
        
        // Lớp 74CNCT15 - một số sinh viên
        insertGrade(db, "74CNCT11001", "JAVA", 1, 2024, 7.0f, 7.5f, 7.5f);
        insertGrade(db, "74CNCT11001", "CSDL", 1, 2024, 7.5f, 7.0f, 7.0f);
        
        insertGrade(db, "74CNCT11002", "JAVA", 1, 2024, 8.0f, 8.5f, 8.0f);
        insertGrade(db, "74CNCT11002", "CSDL", 1, 2024, 8.5f, 8.0f, 8.5f);

        // Thêm sự kiện sắp tới
        db.execSQL("INSERT INTO " + TABLE_EVENT + " (Date, Event) VALUES ('2025-10-28', 'Thi giữa kỳ môn Lập trình Android')");
        db.execSQL("INSERT INTO " + TABLE_EVENT + " (Date, Event) VALUES ('2025-11-01', 'Hội thảo Công nghệ AI và Machine Learning')");
        db.execSQL("INSERT INTO " + TABLE_EVENT + " (Date, Event) VALUES ('2025-11-10', 'Thi cuối kỳ môn Cơ sở dữ liệu')");
        db.execSQL("INSERT INTO " + TABLE_EVENT + " (Date, Event) VALUES ('2025-11-15', 'Ngày hội việc làm IT 2024')");
        db.execSQL("INSERT INTO " + TABLE_EVENT + " (Date, Event) VALUES ('2025-11-20', 'Bảo vệ đồ án môn học - Nhóm Android')");
        db.execSQL("INSERT INTO " + TABLE_EVENT + " (Date, Event) VALUES ('2025-11-25', 'Khai giảng khóa học Lập trình Web nâng cao')");
        db.execSQL("INSERT INTO " + TABLE_EVENT + " (Date, Event) VALUES ('2025-12-01', 'Thi học kỳ 1 năm học 2024-2025')");
    }

    /**
     * Helper method để thêm điểm cho sinh viên
     */
    private void insertGrade(SQLiteDatabase db, String maSv, String maMH, int hocKy, int namHoc, 
                           float diemCC, float diemGK, float diemCK) {
        float diemTongKet = diemCC * 0.1f + diemGK * 0.3f + diemCK * 0.6f;
        String sql = "INSERT INTO " + TABLE_DIEM + 
                    " (maSv, maMH, hocKy, namHoc, diemChuyenCan, diemGiuaKy, diemCuoiKy, diem) " +
                    "VALUES ('" + maSv + "', '" + maMH + "', " + hocKy + ", " + namHoc + ", " +
                    diemCC + ", " + diemGK + ", " + diemCK + ", " + diemTongKet + ")";
        db.execSQL(sql);
    }

    // ========== CRUD operations cho bảng LOP ==========

    public long addLop(Lop lop) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_MA_LOP, lop.getMaLop());
        values.put(COLUMN_TEN_LOP, lop.getTenLop());
        values.put(COLUMN_GVCN, lop.getGiangVienChuNhiem());
        values.put(COLUMN_MA_CHUYEN_NGANH_LOP, lop.getMaChuyenNganh());
        long id = db.insert(TABLE_LOP, null, values);
        db.close();
        return id;
    }

    public List<Lop> getAllLop() {
        List<Lop> lopList = new ArrayList<>();
        String selectQuery = "SELECT l.*, t.hoTen as tenGVCN FROM " + TABLE_LOP + " l " +
                "LEFT JOIN " + TABLE_TAI_KHOAN + " t ON l." + COLUMN_GVCN + " = t." + COLUMN_TEN_TAI_KHOAN +
                " ORDER BY l." + COLUMN_TEN_LOP;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Lop lop = new Lop();
                lop.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                lop.setMaLop(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_LOP)));
                lop.setTenLop(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_LOP)));
                int gvcnIndex = cursor.getColumnIndex(COLUMN_GVCN);
                if (gvcnIndex >= 0) {
                    lop.setGiangVienChuNhiem(cursor.getString(gvcnIndex));
                }
                int tenGVCNIndex = cursor.getColumnIndex("tenGVCN");
                if (tenGVCNIndex >= 0) {
                    lop.setTenGVCN(cursor.getString(tenGVCNIndex));
                }
                int chuyenNganhIndex = cursor.getColumnIndex(COLUMN_MA_CHUYEN_NGANH_LOP);
                if (chuyenNganhIndex >= 0) {
                    lop.setMaChuyenNganh(cursor.getString(chuyenNganhIndex));
                }
                lopList.add(lop);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lopList;
    }

    public Lop getLopByMa(String maLop) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT l.*, t.hoTen as tenGVCN FROM " + TABLE_LOP + " l " +
                "LEFT JOIN " + TABLE_TAI_KHOAN + " t ON l." + COLUMN_GVCN + " = t." + COLUMN_TEN_TAI_KHOAN +
                " WHERE l." + COLUMN_MA_LOP + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{maLop});

        Lop lop = null;
        if (cursor != null && cursor.moveToFirst()) {
            lop = new Lop();
            lop.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
            lop.setMaLop(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_LOP)));
            lop.setTenLop(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_LOP)));
            int gvcnIndex = cursor.getColumnIndex(COLUMN_GVCN);
            if (gvcnIndex >= 0) {
                lop.setGiangVienChuNhiem(cursor.getString(gvcnIndex));
            }
            int tenGVCNIndex = cursor.getColumnIndex("tenGVCN");
            if (tenGVCNIndex >= 0) {
                lop.setTenGVCN(cursor.getString(tenGVCNIndex));
            }
            int chuyenNganhIndex = cursor.getColumnIndex(COLUMN_MA_CHUYEN_NGANH_LOP);
            if (chuyenNganhIndex >= 0) {
                lop.setMaChuyenNganh(cursor.getString(chuyenNganhIndex));
            }
            cursor.close();
        }
        db.close();
        return lop;
    }

    public int updateLop(Lop lop) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TEN_LOP, lop.getTenLop());
        values.put(COLUMN_GVCN, lop.getGiangVienChuNhiem());
        values.put(COLUMN_MA_CHUYEN_NGANH_LOP, lop.getMaChuyenNganh());
        int rowsAffected = db.update(TABLE_LOP, values, COLUMN_MA_LOP + "=?",
                new String[]{lop.getMaLop()});
        db.close();
        return rowsAffected;
    }

    public int deleteLop(String maLop) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_LOP, COLUMN_MA_LOP + "=?", new String[]{maLop});
        db.close();
        return rowsDeleted;
    }
    
    /**
     * Hàm lấy danh sách lớp theo chuyên ngành
     *
     * CÔNG DỤNG:
     * - Lấy danh sách các lớp thuộc một chuyên ngành cụ thể
     * - Dùng để lọc lớp học theo chuyên ngành khi thêm/sửa sinh viên
     *
     * CÁC BIẾN TRONG HÀM:
     * - lopList: danh sách các lớp thuộc chuyên ngành
     * - cursor: đối tượng dùng để duyệt qua kết quả truy vấn
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - String maChuyenNganh: mã chuyên ngành để lọc lớp
     *
     * GIÁ TRỊ TRẢ VỀ:
     * - List<Lop>: danh sách các lớp thuộc chuyên ngành
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Không thể lọc lớp theo chuyên ngành
     * - Không thể thực hiện chức năng chọn chuyên ngành trước rồi chọn lớp
     */
    public List<Lop> getLopByChuyenNganh(String maChuyenNganh) {
        List<Lop> lopList = new ArrayList<>();
        String query = "SELECT l.*, t.hoTen as tenGVCN FROM " + TABLE_LOP + " l " +
                "LEFT JOIN " + TABLE_TAI_KHOAN + " t ON l." + COLUMN_GVCN + " = t." + COLUMN_TEN_TAI_KHOAN +
                " WHERE l." + COLUMN_MA_CHUYEN_NGANH_LOP + "=?";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{maChuyenNganh});

        if (cursor.moveToFirst()) {
            do {
                Lop lop = new Lop();
                lop.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                lop.setMaLop(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_LOP)));
                lop.setTenLop(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_LOP)));
                int gvcnIndex = cursor.getColumnIndex(COLUMN_GVCN);
                if (gvcnIndex >= 0) {
                    lop.setGiangVienChuNhiem(cursor.getString(gvcnIndex));
                }
                int tenGVCNIndex = cursor.getColumnIndex("tenGVCN");
                if (tenGVCNIndex >= 0) {
                    lop.setTenGVCN(cursor.getString(tenGVCNIndex));
                }
                int chuyenNganhIndex = cursor.getColumnIndex(COLUMN_MA_CHUYEN_NGANH_LOP);
                if (chuyenNganhIndex >= 0) {
                    lop.setMaChuyenNganh(cursor.getString(chuyenNganhIndex));
                }
                lopList.add(lop);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lopList;
    }

    // ========== CRUD operations cho bảng CHUYENNGANH ==========

    public long addChuyenNganh(ChuyenNganh chuyenNganh) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_MA_CHUYEN_NGANH, chuyenNganh.getMaChuyenNganh());
        values.put(COLUMN_TEN_CHUYEN_NGANH, chuyenNganh.getTenChuyenNganh());
        values.put(COLUMN_TONG_SO_TIN_CHI, chuyenNganh.getTongSoTinChi());
        long id = db.insert(TABLE_CHUYEN_NGANH, null, values);
        db.close();
        return id;
    }

    public List<ChuyenNganh> getAllChuyenNganh() {
        List<ChuyenNganh> chuyenNganhList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_CHUYEN_NGANH + " ORDER BY " + COLUMN_TEN_CHUYEN_NGANH;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                ChuyenNganh cn = new ChuyenNganh();
                cn.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                cn.setMaChuyenNganh(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_CHUYEN_NGANH)));
                cn.setTenChuyenNganh(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_CHUYEN_NGANH)));
                int tinChiIndex = cursor.getColumnIndex(COLUMN_TONG_SO_TIN_CHI);
                if (tinChiIndex >= 0) {
                    cn.setTongSoTinChi(cursor.getInt(tinChiIndex));
                }
                chuyenNganhList.add(cn);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return chuyenNganhList;
    }

    public ChuyenNganh getChuyenNganhByMa(String maChuyenNganh) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CHUYEN_NGANH, null, COLUMN_MA_CHUYEN_NGANH + "=?",
                new String[]{maChuyenNganh}, null, null, null);

        ChuyenNganh cn = null;
        if (cursor != null && cursor.moveToFirst()) {
            cn = new ChuyenNganh();
            cn.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
            cn.setMaChuyenNganh(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_CHUYEN_NGANH)));
            cn.setTenChuyenNganh(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_CHUYEN_NGANH)));
            int tinChiIndex = cursor.getColumnIndex(COLUMN_TONG_SO_TIN_CHI);
            if (tinChiIndex >= 0) {
                cn.setTongSoTinChi(cursor.getInt(tinChiIndex));
            }
            cursor.close();
        }
        db.close();
        return cn;
    }

    public int updateChuyenNganh(ChuyenNganh chuyenNganh) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TEN_CHUYEN_NGANH, chuyenNganh.getTenChuyenNganh());
        values.put(COLUMN_TONG_SO_TIN_CHI, chuyenNganh.getTongSoTinChi());
        int rowsAffected = db.update(TABLE_CHUYEN_NGANH, values, COLUMN_MA_CHUYEN_NGANH + "=?",
                new String[]{chuyenNganh.getMaChuyenNganh()});
        db.close();
        return rowsAffected;
    }

    public int deleteChuyenNganh(String maChuyenNganh) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_CHUYEN_NGANH, COLUMN_MA_CHUYEN_NGANH + "=?", new String[]{maChuyenNganh});
        db.close();
        return rowsDeleted;
    }

    // ========== CRUD operations cho bảng MONHOC ==========

    public long addMonHoc(MonHoc monHoc) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_MA_MH, monHoc.getMaMH());
        values.put(COLUMN_TEN_MON_HOC, monHoc.getTenMonHoc());
        values.put(COLUMN_TIN_CHI, monHoc.getTc());
        long id = db.insert(TABLE_MON_HOC, null, values);
        db.close();
        return id;
    }

    public List<MonHoc> getAllMonHoc() {
        List<MonHoc> monHocList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_MON_HOC + " ORDER BY " + COLUMN_TEN_MON_HOC;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                MonHoc mh = new MonHoc();
                mh.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                mh.setMaMH(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_MH)));
                mh.setTenMonHoc(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_MON_HOC)));
                int tcIndex = cursor.getColumnIndex(COLUMN_TIN_CHI);
                if (tcIndex != -1) {
                    mh.setTc(cursor.getString(tcIndex));
                }
                monHocList.add(mh);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return monHocList;
    }

    public MonHoc getMonHocByMa(String maMH) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MON_HOC, null, COLUMN_MA_MH + "=?",
                new String[]{maMH}, null, null, null);

        MonHoc mh = null;
        if (cursor != null && cursor.moveToFirst()) {
            mh = new MonHoc();
            mh.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
            mh.setMaMH(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_MH)));
            mh.setTenMonHoc(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_MON_HOC)));
            int tcIndex = cursor.getColumnIndex(COLUMN_TIN_CHI);
            if (tcIndex != -1) {
                mh.setTc(cursor.getString(tcIndex));
            }
            cursor.close();
        }
        db.close();
        return mh;
    }

    public int updateMonHoc(MonHoc monHoc) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TEN_MON_HOC, monHoc.getTenMonHoc());
        values.put(COLUMN_TIN_CHI, monHoc.getTc());
        int rowsAffected = db.update(TABLE_MON_HOC, values, COLUMN_MA_MH + "=?",
                new String[]{monHoc.getMaMH()});
        db.close();
        return rowsAffected;
    }

    public int deleteMonHoc(String maMH) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_MON_HOC, COLUMN_MA_MH + "=?", new String[]{maMH});
        db.close();
        return rowsDeleted;
    }

    // ========== CRUD operations cho bảng SINHVIEN ==========

    public long addSinhVien(SinhVien sinhVien) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_MA_SV, sinhVien.getMaSv());
        values.put(COLUMN_TEN_SV, sinhVien.getTenSV());
        values.put(COLUMN_EMAIL, sinhVien.getEmail());
        values.put(COLUMN_HINH, sinhVien.getHinh());
        values.put(COLUMN_MA_LOP, sinhVien.getMaLop());
        values.put(COLUMN_MA_CHUYEN_NGANH, sinhVien.getMaChuyenNganh());
        long id = db.insert(TABLE_SINH_VIEN, null, values);
        db.close();
        return id;
    }

    public List<SinhVien> getAllSinhVien() {
        List<SinhVien> sinhVienList = new ArrayList<>();
        String selectQuery = "SELECT sv.*, l.tenLop, cn.tenChuyenNganh FROM " + TABLE_SINH_VIEN + " sv "
                + "LEFT JOIN " + TABLE_LOP + " l ON sv.maLop = l.maLop "
                + "LEFT JOIN " + TABLE_CHUYEN_NGANH + " cn ON sv.maChuyenNganh = cn.maChuyenNganh "
                + "ORDER BY sv.tenSV";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                SinhVien sv = new SinhVien();
                sv.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                sv.setMaSv(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_SV)));
                sv.setTenSV(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_SV)));
                sv.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)));
                sv.setHinh(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HINH)));
                sv.setMaLop(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_LOP)));
                sv.setMaChuyenNganh(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_CHUYEN_NGANH)));
                sv.setTenLop(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_LOP)));
                sv.setTenChuyenNganh(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_CHUYEN_NGANH)));
                sinhVienList.add(sv);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return sinhVienList;
    }

    public SinhVien getSinhVienByMa(String maSv) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT sv.*, l.tenLop, cn.tenChuyenNganh FROM " + TABLE_SINH_VIEN + " sv "
                + "LEFT JOIN " + TABLE_LOP + " l ON sv.maLop = l.maLop "
                + "LEFT JOIN " + TABLE_CHUYEN_NGANH + " cn ON sv.maChuyenNganh = cn.maChuyenNganh "
                + "WHERE sv.maSv = ?";
        Cursor cursor = db.rawQuery(query, new String[]{maSv});

        SinhVien sv = null;
        if (cursor != null && cursor.moveToFirst()) {
            sv = new SinhVien();
            sv.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
            sv.setMaSv(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_SV)));
            sv.setTenSV(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_SV)));
            sv.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)));
            sv.setHinh(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HINH)));
            sv.setMaLop(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_LOP)));
            sv.setMaChuyenNganh(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_CHUYEN_NGANH)));
            sv.setTenLop(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_LOP)));
            sv.setTenChuyenNganh(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_CHUYEN_NGANH)));
            cursor.close();
        }
        db.close();
        return sv;
    }

    // Alias method for consistency
    public SinhVien getSinhVienByMaSV(String maSv) {
        return getSinhVienByMa(maSv);
    }

    public List<SinhVien> searchSinhVien(String keyword) {
        List<SinhVien> sinhVienList = new ArrayList<>();
        String selectQuery = "SELECT sv.*, l.tenLop, cn.tenChuyenNganh FROM " + TABLE_SINH_VIEN + " sv "
                + "LEFT JOIN " + TABLE_LOP + " l ON sv.maLop = l.maLop "
                + "LEFT JOIN " + TABLE_CHUYEN_NGANH + " cn ON sv.maChuyenNganh = cn.maChuyenNganh "
                + "WHERE sv.maSv LIKE ? OR sv.tenSV LIKE ? OR sv.email LIKE ? "
                + "ORDER BY sv.tenSV";
        
        SQLiteDatabase db = this.getReadableDatabase();
        String searchPattern = "%" + keyword + "%";
        Cursor cursor = db.rawQuery(selectQuery, new String[]{searchPattern, searchPattern, searchPattern});

        if (cursor.moveToFirst()) {
            do {
                SinhVien sv = new SinhVien();
                sv.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                sv.setMaSv(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_SV)));
                sv.setTenSV(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_SV)));
                sv.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)));
                sv.setHinh(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HINH)));
                sv.setMaLop(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_LOP)));
                sv.setMaChuyenNganh(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_CHUYEN_NGANH)));
                sv.setTenLop(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_LOP)));
                sv.setTenChuyenNganh(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_CHUYEN_NGANH)));
                sinhVienList.add(sv);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return sinhVienList;
    }

    public List<SinhVien> getSinhVienByLop(String maLop) {
        List<SinhVien> sinhVienList = new ArrayList<>();
        String selectQuery = "SELECT sv.*, l.tenLop, cn.tenChuyenNganh FROM " + TABLE_SINH_VIEN + " sv "
                + "LEFT JOIN " + TABLE_LOP + " l ON sv.maLop = l.maLop "
                + "LEFT JOIN " + TABLE_CHUYEN_NGANH + " cn ON sv.maChuyenNganh = cn.maChuyenNganh "
                + "WHERE sv.maLop = ? "
                + "ORDER BY sv.tenSV";
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, new String[]{maLop});

        if (cursor.moveToFirst()) {
            do {
                SinhVien sv = new SinhVien();
                sv.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                sv.setMaSv(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_SV)));
                sv.setTenSV(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_SV)));
                sv.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)));
                sv.setHinh(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HINH)));
                sv.setMaLop(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_LOP)));
                sv.setMaChuyenNganh(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_CHUYEN_NGANH)));
                sv.setTenLop(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_LOP)));
                sv.setTenChuyenNganh(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_CHUYEN_NGANH)));
                sinhVienList.add(sv);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return sinhVienList;
    }

    public int updateSinhVien(SinhVien sinhVien) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TEN_SV, sinhVien.getTenSV());
        values.put(COLUMN_EMAIL, sinhVien.getEmail());
        values.put(COLUMN_HINH, sinhVien.getHinh());
        values.put(COLUMN_MA_LOP, sinhVien.getMaLop());
        values.put(COLUMN_MA_CHUYEN_NGANH, sinhVien.getMaChuyenNganh());
        int rowsAffected = db.update(TABLE_SINH_VIEN, values, COLUMN_MA_SV + "=?",
                new String[]{sinhVien.getMaSv()});
        db.close();
        return rowsAffected;
    }

    public int deleteSinhVien(String maSv) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Xóa điểm của sinh viên trước
        db.delete(TABLE_DIEM, COLUMN_MA_SV + "=?", new String[]{maSv});
        // Xóa sinh viên
        int rowsDeleted = db.delete(TABLE_SINH_VIEN, COLUMN_MA_SV + "=?", new String[]{maSv});
        db.close();
        return rowsDeleted;
    }

    // ========== CRUD operations cho bảng taiKhoan ==========

    public long addTaiKhoan(TaiKhoan taiKhoan) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TEN_TAI_KHOAN, taiKhoan.getTenTaiKhoan());
        // Mã hóa mật khẩu trước khi lưu
        values.put(COLUMN_MAT_KHAU, PasswordUtils.hashPassword(taiKhoan.getMatKhau()));
        values.put(COLUMN_VAI_TRO, taiKhoan.getVaiTro());
        values.put(COLUMN_HO_TEN, taiKhoan.getHoTen());
        long id = db.insert(TABLE_TAI_KHOAN, null, values);
        db.close();
        return id;
    }

    /**
     * Hàm xác thực đăng nhập người dùng
     *
     * CÔNG DỤNG:
     * - Xác minh tên đăng nhập và mật khẩu có khớp với cơ sở dữ liệu không
     * - Mã hóa mật khẩu người dùng nhập vào để so sánh với mật khẩu đã lưu
     * - Trả về đối tượng TaiKhoan nếu xác thực thành công, null nếu thất bại
     *
     * CÁC BIẾN TRONG HÀM:
     * - db: đối tượng SQLiteDatabase để thực hiện thao tác đọc
     * - hashedPassword: mật khẩu đã được mã hóa để so sánh
     * - cursor: đối tượng dùng để duyệt qua kết quả truy vấn
     * - taiKhoan: đối tượng TaiKhoan để lưu thông tin tài khoản xác thực thành công
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - String tenTaiKhoan: tên đăng nhập do người dùng nhập
     * - String matKhau: mật khẩu do người dùng nhập (sẽ được mã hóa để so sánh)
     *
     * GIÁ TRỊ TRẢ VỀ:
     * - Đối tượng TaiKhoan nếu đăng nhập thành công
     * - null nếu tên đăng nhập hoặc mật khẩu không đúng
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Người dùng không thể đăng nhập vào ứng dụng
     * - Không thể xác thực danh tính người dùng
     * - Toàn bộ hệ thống bảo mật và phân quyền sẽ không hoạt động
     */
    public TaiKhoan login(String tenTaiKhoan, String matKhau) {
        SQLiteDatabase db = this.getReadableDatabase();
        String hashedPassword = PasswordUtils.hashPassword(matKhau);
        
        Cursor cursor = db.query(TABLE_TAI_KHOAN, null, 
                COLUMN_TEN_TAI_KHOAN + "=? AND " + COLUMN_MAT_KHAU + "=?",
                new String[]{tenTaiKhoan, hashedPassword}, null, null, null);

        TaiKhoan taiKhoan = null;
        if (cursor != null && cursor.moveToFirst()) {
            taiKhoan = new TaiKhoan();
            taiKhoan.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
            taiKhoan.setTenTaiKhoan(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_TAI_KHOAN)));
            taiKhoan.setMatKhau(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MAT_KHAU)));
            taiKhoan.setVaiTro(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VAI_TRO)));
            taiKhoan.setHoTen(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HO_TEN)));
            cursor.close();
        }
        db.close();
        return taiKhoan;
    }

    public boolean checkTaiKhoanExists(String tenTaiKhoan) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TAI_KHOAN, new String[]{COLUMN_ID}, 
                COLUMN_TEN_TAI_KHOAN + "=?", new String[]{tenTaiKhoan}, null, null, null);
        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        db.close();
        return exists;
    }

    /**
     * Hàm cập nhật thông tin tài khoản người dùng trong cơ sở dữ liệu
     *
     * CÔNG DỤNG:
     * - Cập nhật mật khẩu, họ tên và vai trò của tài khoản
     * - Chỉ cập nhật bản ghi có tên tài khoản trùng với tài khoản được truyền vào
     * - Trả về số lượng bản ghi bị ảnh hưởng bởi thao tác cập nhật
     *
     * CÁC BIẾN TRONG HÀM:
     * - db: đối tượng SQLiteDatabase để thực hiện thao tác ghi
     * - values: đối tượng ContentValues chứa các cặp khóa-giá trị cần cập nhật
     * - rowsAffected: số lượng bản ghi bị ảnh hưởng bởi câu lệnh update
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - TaiKhoan: đối tượng chứa thông tin tài khoản cần cập nhật (mật khẩu, họ tên, vai trò)
     *
     * GIÁ TRỊ TRẢ VỀ:
     * - Số lượng bản ghi bị ảnh hưởng (thường là 1 nếu cập nhật thành công, 0 nếu thất bại)
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Không thể cập nhật thông tin tài khoản người dùng
     * - Người dùng không thể thay đổi mật khẩu hoặc thông tin cá nhân
     * - Tính năng đổi mật khẩu trong ProfileActivity sẽ không hoạt động
     */
    public int updateTaiKhoan(TaiKhoan taiKhoan) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_MAT_KHAU, taiKhoan.getMatKhau());
        values.put(COLUMN_HO_TEN, taiKhoan.getHoTen());
        values.put(COLUMN_VAI_TRO, taiKhoan.getVaiTro());
        int rowsAffected = db.update(TABLE_TAI_KHOAN, values, COLUMN_TEN_TAI_KHOAN + "=?",
                new String[]{taiKhoan.getTenTaiKhoan()});
        db.close();
        return rowsAffected;
    }

    public List<TaiKhoan> getAllTaiKhoan() {
        List<TaiKhoan> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_TAI_KHOAN, null);
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int idIndex = cursor.getColumnIndex(COLUMN_ID);
                int usernameIndex = cursor.getColumnIndex(COLUMN_TEN_TAI_KHOAN);
                int passwordIndex = cursor.getColumnIndex(COLUMN_MAT_KHAU);
                int roleIndex = cursor.getColumnIndex(COLUMN_VAI_TRO);
                int fullNameIndex = cursor.getColumnIndex(COLUMN_HO_TEN);
                
                if (idIndex != -1 && usernameIndex != -1 && passwordIndex != -1 && 
                    roleIndex != -1 && fullNameIndex != -1) {
                    TaiKhoan tk = new TaiKhoan();
                    tk.setId(cursor.getInt(idIndex));
                    tk.setTenTaiKhoan(cursor.getString(usernameIndex));
                    tk.setMatKhau(cursor.getString(passwordIndex));
                    tk.setVaiTro(cursor.getString(roleIndex));
                    tk.setHoTen(cursor.getString(fullNameIndex));
                    list.add(tk);
                }
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }

    /**
     * Lấy danh sách tài khoản theo vai trò (để lọc)
     */
    public List<TaiKhoan> getTaiKhoanByRole(String vaiTro) {
        List<TaiKhoan> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_TAI_KHOAN;
        if (vaiTro != null && !vaiTro.equals("All")) {
            query += " WHERE " + COLUMN_VAI_TRO + "=?";
        }
        
        Cursor cursor;
        if (vaiTro != null && !vaiTro.equals("All")) {
            cursor = db.rawQuery(query, new String[]{vaiTro});
        } else {
            cursor = db.rawQuery(query, null);
        }
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int idIndex = cursor.getColumnIndex(COLUMN_ID);
                int usernameIndex = cursor.getColumnIndex(COLUMN_TEN_TAI_KHOAN);
                int passwordIndex = cursor.getColumnIndex(COLUMN_MAT_KHAU);
                int roleIndex = cursor.getColumnIndex(COLUMN_VAI_TRO);
                int fullNameIndex = cursor.getColumnIndex(COLUMN_HO_TEN);
                
                if (idIndex != -1 && usernameIndex != -1 && passwordIndex != -1 && 
                    roleIndex != -1 && fullNameIndex != -1) {
                    TaiKhoan tk = new TaiKhoan();
                    tk.setId(cursor.getInt(idIndex));
                    tk.setTenTaiKhoan(cursor.getString(usernameIndex));
                    tk.setMatKhau(cursor.getString(passwordIndex));
                    tk.setVaiTro(cursor.getString(roleIndex));
                    tk.setHoTen(cursor.getString(fullNameIndex));
                    list.add(tk);
                }
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }

    /**
     * Lấy danh sách giảng viên (để chọn GVCN)
     */
    public List<TaiKhoan> getAllLecturers() {
        return getTaiKhoanByRole("Lecturer");
    }

    public int deleteTaiKhoan(String tenTaiKhoan) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_TAI_KHOAN, COLUMN_TEN_TAI_KHOAN + "=?",
                new String[]{tenTaiKhoan});
        db.close();
        return rowsDeleted;
    }

    /**
     * Hàm thay đổi mật khẩu cho tài khoản người dùng
     *
     * CÔNG DỤNG:
     * - Cập nhật mật khẩu mới cho tài khoản có tên đăng nhập xác định
     * - Mã hóa mật khẩu mới trước khi lưu vào cơ sở dữ liệu
     * - Trả về số lượng bản ghi bị ảnh hưởng bởi thao tác cập nhật
     *
     * CÁC BIẾN TRONG HÀM:
     * - db: đối tượng SQLiteDatabase để thực hiện thao tác ghi
     * - values: đối tượng ContentValues chứa mật khẩu đã mã hóa
     * - rowsAffected: số lượng bản ghi bị ảnh hưởng bởi câu lệnh update
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - String tenTaiKhoan: tên đăng nhập của tài khoản cần đổi mật khẩu
     * - String matKhauMoi: mật khẩu mới chưa mã hóa (sẽ được mã hóa trước khi lưu)
     *
     * GIÁ TRỊ TRẢ VỀ:
     * - Số lượng bản ghi bị ảnh hưởng (1 nếu cập nhật thành công, 0 nếu thất bại)
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Người dùng không thể thay đổi mật khẩu của mình
     * - Tính năng đổi mật khẩu trong ProfileActivity sẽ không hoạt động
     * - Bảo mật tài khoản bị ảnh hưởng do không thể cập nhật mật khẩu định kỳ
     */
    public int changePassword(String tenTaiKhoan, String matKhauMoi) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_MAT_KHAU, PasswordUtils.hashPassword(matKhauMoi));
        int rowsAffected = db.update(TABLE_TAI_KHOAN, values, COLUMN_TEN_TAI_KHOAN + "=?",
                new String[]{tenTaiKhoan});
        db.close();
        return rowsAffected;
    }

    /**
     * Hàm lấy thông tin tài khoản người dùng dựa trên tên đăng nhập
     *
     * CÔNG DỤNG:
     * - Truy vấn cơ sở dữ liệu để lấy thông tin tài khoản có tên đăng nhập trùng
     * - Trả về đối tượng TaiKhoan chứa đầy đủ thông tin tài khoản (ID, tên đăng nhập, mật khẩu, vai trò, họ tên)
     *
     * CÁC BIẾN TRONG HÀM:
     * - db: đối tượng SQLiteDatabase để thực hiện thao tác đọc
     * - cursor: đối tượng dùng để duyệt qua kết quả truy vấn
     * - tk: đối tượng TaiKhoan để lưu thông tin tài khoản tìm được
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - String tenTaiKhoan: tên đăng nhập để tìm kiếm tài khoản trong cơ sở dữ liệu
     *
     * GIÁ TRỊ TRẢ VỀ:
     * - Đối tượng TaiKhoan nếu tìm thấy tài khoản
     * - null nếu không tìm thấy tài khoản với tên đăng nhập đã cho
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Không thể xác thực người dùng dựa trên tên đăng nhập
     * - Không thể lấy thông tin chi tiết tài khoản để hiển thị
     * - Tính năng đăng nhập và hiển thị thông tin cá nhân sẽ không hoạt động
     */
    public TaiKhoan getTaiKhoanByUsername(String tenTaiKhoan) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TAI_KHOAN, null, COLUMN_TEN_TAI_KHOAN + "=?",
                new String[]{tenTaiKhoan}, null, null, null);
        
        TaiKhoan tk = null;
        if (cursor != null && cursor.moveToFirst()) {
            tk = new TaiKhoan();
            tk.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
            tk.setTenTaiKhoan(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_TAI_KHOAN)));
            tk.setMatKhau(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MAT_KHAU)));
            tk.setVaiTro(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VAI_TRO)));
            tk.setHoTen(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HO_TEN)));
            cursor.close();
        }
        db.close();
        return tk;
    }
    
    /**
     * Hàm kiểm tra xem giảng viên có là chủ nhiệm của lớp cụ thể không
     *
     * CÔNG DỤNG:
     * - Kiểm tra xem giảng viên có quyền quản lý lớp học cụ thể không
     * - Dùng để phân quyền truy cập theo nguyên tắc giảng viên chủ nhiệm
     * - Trả về true nếu giảng viên là chủ nhiệm lớp, false nếu không
     *
     * CÁC BIẾN TRONG HÀM:
     * - db: đối tượng SQLiteDatabase để thực hiện thao tác đọc
     * - cursor: đối tượng dùng để duyệt qua kết quả truy vấn
     * - isHomeroomTeacher: biến boolean để xác định quyền chủ nhiệm
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - String giangVien: tên đăng nhập của giảng viên
     * - String maLop: mã lớp học cần kiểm tra quyền chủ nhiệm
     *
     * GIÁ TRỊ TRẢ VỀ:
     * - boolean: true nếu giảng viên là chủ nhiệm của lớp, false nếu không
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Không thể phân quyền theo nguyên tắc giảng viên chủ nhiệm lớp
     * - Giảng viên có thể truy cập các lớp không thuộc quyền quản lý của họ
     * - Vi phạm nguyên tắc phân quyền trong hệ thống
     */
    public boolean isLecturerHomeroomTeacher(String giangVien, String maLop) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_LOP + 
                      " WHERE " + COLUMN_MA_LOP + "=? AND " + COLUMN_GVCN + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{maLop, giangVien});
        
        boolean isHomeroomTeacher = false;
        if (cursor != null && cursor.moveToFirst()) {
            isHomeroomTeacher = cursor.getInt(0) > 0;
        }
        if (cursor != null) cursor.close();
        db.close();
        return isHomeroomTeacher;
    }
    
    /**
     * Hàm lấy danh sách lớp mà giảng viên là chủ nhiệm
     *
     * CÔNG DỤNG:
     * - Lấy danh sách các lớp mà giảng viên được gán làm chủ nhiệm
     * - Dùng để giới hạn quyền truy cập chỉ cho các lớp mà giảng viên quản lý
     *
     * CÁC BIẾN TRONG HÀM:
     * - lopList: danh sách các lớp mà giảng viên là chủ nhiệm
     * - cursor: đối tượng dùng để duyệt qua kết quả truy vấn
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - String giangVien: tên đăng nhập của giảng viên
     *
     * GIÁ TRỊ TRẢ VỀ:
     * - List<Lop>: danh sách các lớp mà giảng viên là chủ nhiệm
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Không thể xác định các lớp mà giảng viên có quyền quản lý
     * - Không thể giới hạn quyền truy cập theo nguyên tắc chủ nhiệm lớp
     */
    public List<Lop> getLopByHomeroomTeacher(String giangVien) {
        List<Lop> lopList = new ArrayList<>();
        String query = "SELECT * FROM " + TABLE_LOP + 
                      " WHERE " + COLUMN_GVCN + "=?";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{giangVien});
        
        if (cursor.moveToFirst()) {
            do {
                Lop lop = new Lop();
                lop.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                lop.setMaLop(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_LOP)));
                lop.setTenLop(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_LOP)));
                lop.setGiangVienChuNhiem(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GVCN)));
                lopList.add(lop);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lopList;
    }
    
    /**
     * Hàm lấy danh sách sinh viên theo giảng viên chủ nhiệm
     *
     * CÔNG DỤNG:
     * - Lấy danh sách sinh viên chỉ từ các lớp mà giảng viên là chủ nhiệm
     * - Dùng để giới hạn quyền truy cập chỉ cho sinh viên trong lớp của giảng viên
     *
     * CÁC BIẾN TRONG HÀM:
     * - sinhVienList: danh sách sinh viên trong lớp của giảng viên chủ nhiệm
     * - cursor: đối tượng dùng để duyệt qua kết quả truy vấn
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - String giangVien: tên đăng nhập của giảng viên chủ nhiệm
     *
     * GIÁ TRỊ TRẢ VỀ:
     * - List<SinhVien>: danh sách sinh viên trong lớp của giảng viên chủ nhiệm
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Giảng viên không thể truy cập danh sách sinh viên theo nguyên tắc chủ nhiệm
     * - Không thể giới hạn quyền truy cập sinh viên theo lớp chủ nhiệm
     */
    public List<SinhVien> getSinhVienByHomeroomTeacher(String giangVien) {
        List<SinhVien> sinhVienList = new ArrayList<>();
        String query = "SELECT sv.*, l.tenLop, cn.tenChuyenNganh FROM " + TABLE_SINH_VIEN + " sv "
                + "JOIN " + TABLE_LOP + " l ON sv.maLop = l.maLop "
                + "LEFT JOIN " + TABLE_CHUYEN_NGANH + " cn ON sv.maChuyenNganh = cn.maChuyenNganh "
                + "WHERE l." + COLUMN_GVCN + "=?";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{giangVien});
        
        if (cursor.moveToFirst()) {
            do {
                SinhVien sv = new SinhVien();
                sv.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                sv.setMaSv(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_SV)));
                sv.setTenSV(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_SV)));
                sv.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)));
                sv.setHinh(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HINH)));
                sv.setMaLop(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_LOP)));
                sv.setMaChuyenNganh(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_CHUYEN_NGANH)));
                sv.setTenLop(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_LOP)));
                sv.setTenChuyenNganh(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_CHUYEN_NGANH)));
                sinhVienList.add(sv);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return sinhVienList;
    }
    
    /**
     * Hàm lấy danh sách điểm theo giảng viên chủ nhiệm
     *
     * CÔNG DỤNG:
     * - Lấy danh sách điểm chỉ từ sinh viên trong lớp mà giảng viên là chủ nhiệm
     * - Dùng để giới hạn quyền truy cập điểm theo nguyên tắc chủ nhiệm lớp
     *
     * CÁC BIẾN TRONG HÀM:
     * - diemList: danh sách điểm của sinh viên trong lớp của giảng viên chủ nhiệm
     * - cursor: đối tượng dùng để duyệt qua kết quả truy vấn
     *
     * Ý NGHĨA CỦA CÁC ĐỐI SỐ:
     * - String giangVien: tên đăng nhập của giảng viên chủ nhiệm
     *
     * GIÁ TRỊ TRẢ VỀ:
     * - List<Diem>: danh sách điểm của sinh viên trong lớp của giảng viên chủ nhiệm
     *
     * NẾU KHÔNG CÓ HÀM NÀY:
     * - Giảng viên không thể truy cập danh sách điểm theo nguyên tắc chủ nhiệm
     * - Không thể giới hạn quyền truy cập điểm theo lớp chủ nhiệm
     */
    public List<Diem> getDiemByHomeroomTeacher(String giangVien) {
        List<Diem> diemList = new ArrayList<>();
        String query = "SELECT d.*, sv.tenSV, mh.tenmonhoc FROM " + TABLE_DIEM + " d "
                + "JOIN " + TABLE_SINH_VIEN + " sv ON d.maSv = sv.maSv "
                + "JOIN " + TABLE_LOP + " l ON sv.maLop = l.maLop "
                + "LEFT JOIN " + TABLE_MON_HOC + " mh ON d.maMH = mh.maMH "
                + "WHERE l." + COLUMN_GVCN + "=?";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{giangVien});
        
        if (cursor.moveToFirst()) {
            do {
                Diem diem = new Diem();
                diem.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                diem.setMaSv(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_SV)));
                diem.setMaMH(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_MH)));
                
                // Đọc các loại điểm mới
                int hkIndex = cursor.getColumnIndex(COLUMN_HOC_KY);
                int nhIndex = cursor.getColumnIndex(COLUMN_NAM_HOC);
                int ccIndex = cursor.getColumnIndex(COLUMN_DIEM_CHUYEN_CAN);
                int gkIndex = cursor.getColumnIndex(COLUMN_DIEM_GIUA_KY);
                int ckIndex = cursor.getColumnIndex(COLUMN_DIEM_CUOI_KY);
                
                if (hkIndex >= 0) diem.setHocKy(cursor.getInt(hkIndex));
                if (nhIndex >= 0) diem.setNamHoc(cursor.getInt(nhIndex));
                if (ccIndex >= 0) diem.setDiemChuyenCan(cursor.getFloat(ccIndex));
                if (gkIndex >= 0) diem.setDiemGiuaKy(cursor.getFloat(gkIndex));
                if (ckIndex >= 0) diem.setDiemCuoiKy(cursor.getFloat(ckIndex));
                
                diem.setTenSV(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_SV)));
                diem.setTenMonHoc(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_MON_HOC)));
                diemList.add(diem);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return diemList;
    }

    // ========== CRUD operations cho bảng DIEM ==========

    public long addDiem(Diem diem) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_MA_SV, diem.getMaSv());
        values.put(COLUMN_MA_MH, diem.getMaMH());
        values.put(COLUMN_HOC_KY, diem.getHocKy());
        values.put(COLUMN_NAM_HOC, diem.getNamHoc());
        values.put(COLUMN_DIEM_CHUYEN_CAN, diem.getDiemChuyenCan());
        values.put(COLUMN_DIEM_GIUA_KY, diem.getDiemGiuaKy());
        values.put(COLUMN_DIEM_CUOI_KY, diem.getDiemCuoiKy());
        values.put(COLUMN_DIEM, diem.getDiemTongKet()); // Lưu tổng kết để tương thích
        long id = db.insert(TABLE_DIEM, null, values);
        db.close();
        return id;
    }

    public List<Diem> getDiemBySinhVien(String maSv) {
        List<Diem> diemList = new ArrayList<>();
        String query = "SELECT d.*, sv.tenSV, mh.tenmonhoc FROM " + TABLE_DIEM + " d "
                + "LEFT JOIN " + TABLE_SINH_VIEN + " sv ON d.maSv = sv.maSv "
                + "LEFT JOIN " + TABLE_MON_HOC + " mh ON d.maMH = mh.maMH "
                + "WHERE d.maSv = ? ORDER BY d.namHoc DESC, d.hocKy DESC, mh.tenmonhoc";
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{maSv});

        if (cursor.moveToFirst()) {
            do {
                Diem diem = new Diem();
                diem.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                diem.setMaSv(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_SV)));
                diem.setMaMH(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_MH)));
                
                // Đọc các loại điểm mới
                int hkIndex = cursor.getColumnIndex(COLUMN_HOC_KY);
                int nhIndex = cursor.getColumnIndex(COLUMN_NAM_HOC);
                int ccIndex = cursor.getColumnIndex(COLUMN_DIEM_CHUYEN_CAN);
                int gkIndex = cursor.getColumnIndex(COLUMN_DIEM_GIUA_KY);
                int ckIndex = cursor.getColumnIndex(COLUMN_DIEM_CUOI_KY);
                
                if (hkIndex >= 0) diem.setHocKy(cursor.getInt(hkIndex));
                if (nhIndex >= 0) diem.setNamHoc(cursor.getInt(nhIndex));
                if (ccIndex >= 0) diem.setDiemChuyenCan(cursor.getFloat(ccIndex));
                if (gkIndex >= 0) diem.setDiemGiuaKy(cursor.getFloat(gkIndex));
                if (ckIndex >= 0) diem.setDiemCuoiKy(cursor.getFloat(ckIndex));
                
                diem.setTenSV(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_SV)));
                diem.setTenMonHoc(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_MON_HOC)));
                diemList.add(diem);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return diemList;
    }

    public List<Diem> getDiemByMonHoc(String maMH) {
        List<Diem> diemList = new ArrayList<>();
        String query = "SELECT d.*, sv.tenSV, mh.tenmonhoc FROM " + TABLE_DIEM + " d "
                + "LEFT JOIN " + TABLE_SINH_VIEN + " sv ON d.maSv = sv.maSv "
                + "LEFT JOIN " + TABLE_MON_HOC + " mh ON d.maMH = mh.maMH "
                + "WHERE d.maMH = ? ORDER BY d.namHoc DESC, d.hocKy DESC, sv.tenSV";
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{maMH});

        if (cursor.moveToFirst()) {
            do {
                Diem diem = new Diem();
                diem.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                diem.setMaSv(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_SV)));
                diem.setMaMH(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_MH)));
                
                // Đọc các loại điểm mới
                int hkIndex = cursor.getColumnIndex(COLUMN_HOC_KY);
                int nhIndex = cursor.getColumnIndex(COLUMN_NAM_HOC);
                int ccIndex = cursor.getColumnIndex(COLUMN_DIEM_CHUYEN_CAN);
                int gkIndex = cursor.getColumnIndex(COLUMN_DIEM_GIUA_KY);
                int ckIndex = cursor.getColumnIndex(COLUMN_DIEM_CUOI_KY);
                
                if (hkIndex >= 0) diem.setHocKy(cursor.getInt(hkIndex));
                if (nhIndex >= 0) diem.setNamHoc(cursor.getInt(nhIndex));
                if (ccIndex >= 0) diem.setDiemChuyenCan(cursor.getFloat(ccIndex));
                if (gkIndex >= 0) diem.setDiemGiuaKy(cursor.getFloat(gkIndex));
                if (ckIndex >= 0) diem.setDiemCuoiKy(cursor.getFloat(ckIndex));
                
                diem.setTenSV(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_SV)));
                diem.setTenMonHoc(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_MON_HOC)));
                diemList.add(diem);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return diemList;
    }

    public float getDiemTrungBinh(String maSv) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Tính điểm trung bình dựa trên điểm tổng kết (CC*0.1 + GK*0.3 + CK*0.6)
        String query = "SELECT AVG(" + COLUMN_DIEM_CHUYEN_CAN + "*0.1 + " +
                COLUMN_DIEM_GIUA_KY + "*0.3 + " + COLUMN_DIEM_CUOI_KY + "*0.6) as dtb " +
                "FROM " + TABLE_DIEM + " WHERE maSv = ?";
        Cursor cursor = db.rawQuery(query, new String[]{maSv});
        
        float dtb = 0;
        if (cursor.moveToFirst()) {
            dtb = cursor.getFloat(0);
        }
        cursor.close();
        db.close();
        return dtb;
    }

    public int updateDiem(Diem diem) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DIEM_CHUYEN_CAN, diem.getDiemChuyenCan());
        values.put(COLUMN_DIEM_GIUA_KY, diem.getDiemGiuaKy());
        values.put(COLUMN_DIEM_CUOI_KY, diem.getDiemCuoiKy());
        values.put(COLUMN_DIEM, diem.getDiemTongKet()); // Cập nhật điểm tổng kết
        int rowsAffected = db.update(TABLE_DIEM, values, 
                COLUMN_MA_SV + "=? AND " + COLUMN_MA_MH + "=? AND " + COLUMN_HOC_KY + "=? AND " + COLUMN_NAM_HOC + "=?",
                new String[]{diem.getMaSv(), diem.getMaMH(), String.valueOf(diem.getHocKy()), String.valueOf(diem.getNamHoc())});
        db.close();
        return rowsAffected;
    }

    public int deleteDiem(String maSv, String maMH) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_DIEM, 
                COLUMN_MA_SV + "=? AND " + COLUMN_MA_MH + "=?", 
                new String[]{maSv, maMH});
        db.close();
        return rowsDeleted;
    }

    // ========== CRUD operations cho bảng EventCalendar ==========

    public long addEvent(EventCalendar event) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DATE, event.getDate());
        values.put(COLUMN_EVENT, event.getEvent());
        long id = db.insert(TABLE_EVENT, null, values);
        db.close();
        return id;
    }

    public List<EventCalendar> getAllEvents() {
        List<EventCalendar> eventList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_EVENT + " ORDER BY " + COLUMN_DATE + " DESC";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                EventCalendar event = new EventCalendar();
                event.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                event.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)));
                event.setEvent(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EVENT)));
                eventList.add(event);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return eventList;
    }

    public List<EventCalendar> getEventsByDate(String date) {
        List<EventCalendar> eventList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_EVENT, null, COLUMN_DATE + "=?",
                new String[]{date}, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                EventCalendar event = new EventCalendar();
                event.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                event.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)));
                event.setEvent(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EVENT)));
                eventList.add(event);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return eventList;
    }

    public int updateEvent(EventCalendar event) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DATE, event.getDate());
        values.put(COLUMN_EVENT, event.getEvent());
        int rowsAffected = db.update(TABLE_EVENT, values, COLUMN_ID + "=?",
                new String[]{String.valueOf(event.getId())});
        db.close();
        return rowsAffected;
    }

    public int deleteEvent(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_EVENT, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rowsDeleted;
    }

    // ========== CRUD operations cho bảng DIEMDANH ==========

    public long addDiemDanh(DiemDanh diemDanh) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_MA_SV, diemDanh.getMaSv());
        values.put(COLUMN_MA_LOP, diemDanh.getMaLop());
        values.put(COLUMN_MA_MH, diemDanh.getMaMH());
        values.put(COLUMN_NGAY_DIEM_DANH, diemDanh.getNgayDiemDanh());
        values.put(COLUMN_TRANG_THAI, diemDanh.getTrangThai());
        values.put(COLUMN_GHI_CHU, diemDanh.getGhiChu());
        long id = db.insert(TABLE_DIEM_DANH, null, values);
        db.close();
        return id;
    }

    public List<DiemDanh> getDiemDanhByLopAndDate(String maLop, String ngayDiemDanh) {
        List<DiemDanh> list = new ArrayList<>();
        String query = "SELECT dd.*, sv.tenSV, l.tenLop, mh.tenmonhoc FROM " + TABLE_DIEM_DANH + " dd "
                + "JOIN " + TABLE_SINH_VIEN + " sv ON dd." + COLUMN_MA_SV + " = sv." + COLUMN_MA_SV + " "
                + "LEFT JOIN " + TABLE_LOP + " l ON dd." + COLUMN_MA_LOP + " = l." + COLUMN_MA_LOP + " "
                + "LEFT JOIN " + TABLE_MON_HOC + " mh ON dd." + COLUMN_MA_MH + " = mh." + COLUMN_MA_MH + " "
                + "WHERE dd." + COLUMN_MA_LOP + "=? AND dd." + COLUMN_NGAY_DIEM_DANH + "=? "
                + "ORDER BY dd." + COLUMN_MA_MH + ", sv.tenSV";
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{maLop, ngayDiemDanh});
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                DiemDanh dd = new DiemDanh();
                dd.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                dd.setMaSv(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_SV)));
                dd.setMaLop(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_LOP)));
                dd.setMaMH(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_MH)));
                dd.setNgayDiemDanh(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NGAY_DIEM_DANH)));
                dd.setTrangThai(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRANG_THAI)));
                
                int ghiChuIndex = cursor.getColumnIndex(COLUMN_GHI_CHU);
                if (ghiChuIndex != -1) {
                    dd.setGhiChu(cursor.getString(ghiChuIndex));
                }
                
                int tenSVIndex = cursor.getColumnIndex("tenSV");
                if (tenSVIndex != -1) {
                    dd.setTenSV(cursor.getString(tenSVIndex));
                }
                
                int tenLopIndex = cursor.getColumnIndex("tenLop");
                if (tenLopIndex != -1) {
                    dd.setTenLop(cursor.getString(tenLopIndex));
                }
                
                int tenMHIndex = cursor.getColumnIndex("tenmonhoc");
                if (tenMHIndex != -1) {
                    dd.setTenMonHoc(cursor.getString(tenMHIndex));
                }
                
                list.add(dd);
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }
    
    public List<DiemDanh> getDiemDanhByLopMonHocAndDate(String maLop, String maMH, String ngayDiemDanh) {
        List<DiemDanh> list = new ArrayList<>();
        String query = "SELECT dd.*, sv.tenSV, l.tenLop, mh.tenmonhoc FROM " + TABLE_DIEM_DANH + " dd "
                + "JOIN " + TABLE_SINH_VIEN + " sv ON dd." + COLUMN_MA_SV + " = sv." + COLUMN_MA_SV + " "
                + "LEFT JOIN " + TABLE_LOP + " l ON dd." + COLUMN_MA_LOP + " = l." + COLUMN_MA_LOP + " "
                + "LEFT JOIN " + TABLE_MON_HOC + " mh ON dd." + COLUMN_MA_MH + " = mh." + COLUMN_MA_MH + " "
                + "WHERE dd." + COLUMN_MA_LOP + "=? AND dd." + COLUMN_MA_MH + "=? AND dd." + COLUMN_NGAY_DIEM_DANH + "=? "
                + "ORDER BY sv.tenSV";
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{maLop, maMH, ngayDiemDanh});
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                DiemDanh dd = new DiemDanh();
                dd.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                dd.setMaSv(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_SV)));
                dd.setMaLop(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_LOP)));
                dd.setMaMH(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_MH)));
                dd.setNgayDiemDanh(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NGAY_DIEM_DANH)));
                dd.setTrangThai(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRANG_THAI)));
                dd.setGhiChu(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GHI_CHU)));
                dd.setTenSV(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_SV)));
                dd.setTenLop(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_LOP)));
                dd.setTenMonHoc(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_MON_HOC)));
                list.add(dd);
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }

    public List<DiemDanh> getDiemDanhByLop(String maLop) {
        List<DiemDanh> list = new ArrayList<>();
        String query = "SELECT dd.*, sv.tenSV, l.tenLop, mh.tenmonhoc FROM " + TABLE_DIEM_DANH + " dd "
                + "JOIN " + TABLE_SINH_VIEN + " sv ON dd." + COLUMN_MA_SV + " = sv." + COLUMN_MA_SV + " "
                + "LEFT JOIN " + TABLE_LOP + " l ON dd." + COLUMN_MA_LOP + " = l." + COLUMN_MA_LOP + " "
                + "LEFT JOIN " + TABLE_MON_HOC + " mh ON dd." + COLUMN_MA_MH + " = mh." + COLUMN_MA_MH + " "
                + "WHERE dd." + COLUMN_MA_LOP + "=? ORDER BY dd." + COLUMN_NGAY_DIEM_DANH + " DESC";
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{maLop});
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                DiemDanh dd = new DiemDanh();
                dd.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                dd.setMaSv(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_SV)));
                dd.setMaLop(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_LOP)));
                dd.setMaMH(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_MH)));
                dd.setNgayDiemDanh(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NGAY_DIEM_DANH)));
                dd.setTrangThai(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRANG_THAI)));
                dd.setGhiChu(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GHI_CHU)));
                dd.setTenSV(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_SV)));
                dd.setTenLop(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_LOP)));
                dd.setTenMonHoc(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_MON_HOC)));
                list.add(dd);
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }

    public int updateDiemDanh(DiemDanh diemDanh) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TRANG_THAI, diemDanh.getTrangThai());
        values.put(COLUMN_GHI_CHU, diemDanh.getGhiChu());
        int rowsAffected = db.update(TABLE_DIEM_DANH, values, COLUMN_ID + "=?",
                new String[]{String.valueOf(diemDanh.getId())});
        db.close();
        return rowsAffected;
    }

    public int deleteDiemDanh(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_DIEM_DANH, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rowsDeleted;
    }

    public boolean checkDiemDanhExists(String maSv, String maLop, String maMH, String ngayDiemDanh) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_DIEM_DANH + 
                      " WHERE " + COLUMN_MA_SV + "=? AND " + COLUMN_MA_LOP + "=? AND " +
                      COLUMN_MA_MH + "=? AND " + COLUMN_NGAY_DIEM_DANH + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{maSv, maLop, maMH, ngayDiemDanh});
        boolean exists = false;
        if (cursor != null && cursor.moveToFirst()) {
            exists = cursor.getInt(0) > 0;
            cursor.close();
        }
        db.close();
        return exists;
    }

    public int getThongKeDiemDanh(String maSv, String maLop, String maMH, String trangThai) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_DIEM_DANH + 
                      " WHERE " + COLUMN_MA_SV + "=? AND " + COLUMN_MA_LOP + "=? AND " +
                      COLUMN_MA_MH + "=? AND " + COLUMN_TRANG_THAI + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{maSv, maLop, maMH, trangThai});
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        db.close();
        return count;
    }

    public List<SinhVien> getSinhVienByClass(String maLop) {
        return getSinhVienByLop(maLop);
    }

    public int getStudentCountByClass(String maLop) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_SINH_VIEN + " WHERE " + COLUMN_MA_LOP + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{maLop});
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        db.close();
        return count;
    }

    // ========== CRUD operations cho bảng LOP_MONHOC ==========

    public long addMonHocToLop(String maLop, String maMH) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_MA_LOP, maLop);
        values.put(COLUMN_MA_MH, maMH);
        long id = db.insert(TABLE_LOP_MONHOC, null, values);
        db.close();
        return id;
    }

    public List<MonHoc> getMonHocByLop(String maLop) {
        List<MonHoc> monHocList = new ArrayList<>();
        String query = "SELECT m.* FROM " + TABLE_MON_HOC + " m " +
                "INNER JOIN " + TABLE_LOP_MONHOC + " lm ON m." + COLUMN_MA_MH + " = lm." + COLUMN_MA_MH +
                " WHERE lm." + COLUMN_MA_LOP + "=? " +
                "ORDER BY m." + COLUMN_TEN_MON_HOC;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{maLop});

        if (cursor.moveToFirst()) {
            do {
                MonHoc mh = new MonHoc();
                mh.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                mh.setMaMH(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_MH)));
                mh.setTenMonHoc(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_MON_HOC)));
                int tcIndex = cursor.getColumnIndex(COLUMN_TIN_CHI);
                if (tcIndex != -1) {
                    mh.setTc(cursor.getString(tcIndex));
                }
                monHocList.add(mh);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return monHocList;
    }

    public List<MonHoc> getMonHocNotInLop(String maLop) {
        List<MonHoc> monHocList = new ArrayList<>();
        String query = "SELECT * FROM " + TABLE_MON_HOC + " WHERE " + COLUMN_MA_MH + " NOT IN " +
                "(SELECT " + COLUMN_MA_MH + " FROM " + TABLE_LOP_MONHOC + " WHERE " + COLUMN_MA_LOP + "=?) " +
                "ORDER BY " + COLUMN_TEN_MON_HOC;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{maLop});

        if (cursor.moveToFirst()) {
            do {
                MonHoc mh = new MonHoc();
                mh.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                mh.setMaMH(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MA_MH)));
                mh.setTenMonHoc(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEN_MON_HOC)));
                int tcIndex = cursor.getColumnIndex(COLUMN_TIN_CHI);
                if (tcIndex != -1) {
                    mh.setTc(cursor.getString(tcIndex));
                }
                monHocList.add(mh);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return monHocList;
    }

    public int removeMonHocFromLop(String maLop, String maMH) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_LOP_MONHOC, 
                COLUMN_MA_LOP + "=? AND " + COLUMN_MA_MH + "=?", 
                new String[]{maLop, maMH});
        db.close();
        return rowsDeleted;
    }

    public boolean isMonHocInLop(String maLop, String maMH) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_LOP_MONHOC + 
                      " WHERE " + COLUMN_MA_LOP + "=? AND " + COLUMN_MA_MH + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{maLop, maMH});
        boolean exists = false;
        if (cursor != null && cursor.moveToFirst()) {
            exists = cursor.getInt(0) > 0;
            cursor.close();
        }
        db.close();
        return exists;
    }
    
    /**
     * Tính tổng số tín chỉ đã đạt được của sinh viên
     * Chỉ tính các môn có điểm >= 4.0
     */
    public int getTongTinChiDaDat(String maSv) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT SUM(CAST(mh." + COLUMN_TIN_CHI + " AS INTEGER)) as tongTC " +
                      "FROM " + TABLE_DIEM + " d " +
                      "JOIN " + TABLE_MON_HOC + " mh ON d." + COLUMN_MA_MH + " = mh." + COLUMN_MA_MH + " " +
                      "WHERE d." + COLUMN_MA_SV + "=? " +
                      "AND (d." + COLUMN_DIEM_CHUYEN_CAN + "*0.1 + d." + COLUMN_DIEM_GIUA_KY + "*0.3 + d." + COLUMN_DIEM_CUOI_KY + "*0.6) >= 4.0";
        
        Cursor cursor = db.rawQuery(query, new String[]{maSv});
        int tongTC = 0;
        if (cursor != null && cursor.moveToFirst()) {
            tongTC = cursor.getInt(0);
            cursor.close();
        }
        db.close();
        return tongTC;
    }
    
    /**
     * Lấy tổng số tín chỉ yêu cầu của chuyên ngành
     */
    public int getTongTinChiYeuCau(String maChuyenNganh) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COLUMN_TONG_SO_TIN_CHI + " FROM " + TABLE_CHUYEN_NGANH + 
                      " WHERE " + COLUMN_MA_CHUYEN_NGANH + "=?";
        
        Cursor cursor = db.rawQuery(query, new String[]{maChuyenNganh});
        int tongTC = 120; // Mặc định
        if (cursor != null && cursor.moveToFirst()) {
            tongTC = cursor.getInt(0);
            cursor.close();
        }
        db.close();
        return tongTC;
    }
    
    /**
     * Đếm tổng số tiết học (điểm danh) của sinh viên trong một môn học
     * Tính theo số tiết được ghi trong ghiChu
     */
    public int getTongSoBuoiHoc(String maSv, String maMH) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COLUMN_GHI_CHU + " FROM " + TABLE_DIEM_DANH + 
                      " WHERE " + COLUMN_MA_SV + "=? AND " + COLUMN_MA_MH + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{maSv, maMH});
        int totalTiet = 0;
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String ghiChu = cursor.getString(0);
                if (ghiChu != null && ghiChu.startsWith("Số tiết: ")) {
                    try {
                        String soTietStr = ghiChu.replace("Số tiết: ", "").trim();
                        int soTiet = Integer.parseInt(soTietStr);
                        totalTiet += soTiet;
                    } catch (NumberFormatException e) {
                        // Nếu không parse được, coi như 1 tiết
                        totalTiet += 1;
                    }
                } else {
                    // Nếu không có ghi chú số tiết, coi như 1 tiết
                    totalTiet += 1;
                }
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return totalTiet;
    }
    
    /**
     * Đếm số tiết vắng của sinh viên trong một môn học
     * Chỉ tính "Vắng không phép" và "Vắng có phép", nhân với số tiết
     */
    public int getSoBuoiVang(String maSv, String maMH) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COLUMN_GHI_CHU + " FROM " + TABLE_DIEM_DANH + 
                      " WHERE " + COLUMN_MA_SV + "=? AND " + COLUMN_MA_MH + "=? " +
                      "AND (" + COLUMN_TRANG_THAI + "='Vắng không phép' OR " + 
                      COLUMN_TRANG_THAI + "='Vắng có phép')";
        Cursor cursor = db.rawQuery(query, new String[]{maSv, maMH});
        int totalVang = 0;
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String ghiChu = cursor.getString(0);
                if (ghiChu != null && ghiChu.startsWith("Số tiết: ")) {
                    try {
                        String soTietStr = ghiChu.replace("Số tiết: ", "").trim();
                        int soTiet = Integer.parseInt(soTietStr);
                        totalVang += soTiet;
                    } catch (NumberFormatException e) {
                        totalVang += 1;
                    }
                } else {
                    totalVang += 1;
                }
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return totalVang;
    }
    
    /**
     * Tính tỷ lệ điểm danh (%) của sinh viên trong môn học
     */
    public float getTyLeDiemDanh(String maSv, String maMH) {
        int tongBuoi = getTongSoBuoiHoc(maSv, maMH);
        if (tongBuoi == 0) {
            return 100f; // Chưa có dữ liệu điểm danh, mặc định 100%
        }
        int soVang = getSoBuoiVang(maSv, maMH);
        int soDiHoc = tongBuoi - soVang;
        return (soDiHoc * 100f) / tongBuoi;
    }
    
    /**
     * Tính điểm chuyên cần dựa trên tỷ lệ điểm danh
     * Công thức:
     * - <70%: 0 điểm
     * - 70%: 5 điểm
     * - 71-79%: 6 điểm
     * - 80-90%: 7 điểm
     * - 91-95%: 8 điểm
     * - 96-99%: 9 điểm
     * - 100%: 10 điểm
     */
    public float tinhDiemChuyenCan(String maSv, String maMH) {
        float tyLe = getTyLeDiemDanh(maSv, maMH);
        
        if (tyLe < 70) {
            return 0f;
        } else if (tyLe == 70) {
            return 5f;
        } else if (tyLe >= 71 && tyLe <= 79) {
            return 6f;
        } else if (tyLe >= 80 && tyLe <= 90) {
            return 7f;
        } else if (tyLe >= 91 && tyLe <= 95) {
            return 8f;
        } else if (tyLe >= 96 && tyLe <= 99) {
            return 9f;
        } else { // 100%
            return 10f;
        }
    }
    
    /**
     * Lấy thông tin điểm danh chi tiết của sinh viên trong môn học
     * Trả về chuỗi: "Tổng: X tiết, Vắng: Y tiết (Z%)"
     */
    public String getThongTinDiemDanh(String maSv, String maMH) {
        int tongTiet = getTongSoBuoiHoc(maSv, maMH);
        int soTietVang = getSoBuoiVang(maSv, maMH);
        float tyLe = getTyLeDiemDanh(maSv, maMH);
        
        if (tongTiet == 0) {
            return "Chưa có dữ liệu điểm danh";
        }
        
        return String.format("Tổng: %d tiết, Vắng: %d tiết (%.1f%%)", tongTiet, soTietVang, tyLe);
    }
    public double[] calculateGPA(String maSv) {
        SQLiteDatabase db = this.getReadableDatabase();

        // Query to get all grades with credits for the student
        String query = "SELECT d." + COLUMN_DIEM_CHUYEN_CAN + ", " +
                "d." + COLUMN_DIEM_GIUA_KY + ", " +
                "d." + COLUMN_DIEM_CUOI_KY + ", " +
                "m." + COLUMN_TIN_CHI + " " +
                "FROM " + TABLE_DIEM + " d " +
                "JOIN " + TABLE_MON_HOC + " m ON d." + COLUMN_MA_MH + " = m." + COLUMN_MA_MH + " " +
                "WHERE d." + COLUMN_MA_SV + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{maSv});

        double totalCredits = 0;
        double totalGradePoints = 0; // For GPA calculation (grade * credits)
        double totalWeightedGrade10 = 0; // For average calculation in 10.0 scale

        if (cursor != null && cursor.moveToFirst()) {
            do {
                // Get component grades
                double diemCC = cursor.getDouble(0); // Chuyên cần
                double diemGK = cursor.getDouble(1); // Giữa kỳ
                double diemCK = cursor.getDouble(2); // Cuối kỳ

                // Get credits (tin chi)
                String tcStr = cursor.getString(3);
                double credits = 0;
                try {
                    credits = Double.parseDouble(tcStr);
                } catch (NumberFormatException e) {
                    credits = 0;
                }

                // Calculate final grade (10.0 scale): 10% CC + 30% GK + 60% CK
                double finalGrade10 = (diemCC * 0.1) + (diemGK * 0.3) + (diemCK * 0.6);

                // Convert to 4.0 scale
                double grade4 = convertTo4Scale(finalGrade10);

                // Accumulate for calculations
                totalCredits += credits;
                totalGradePoints += (grade4 * credits);
                totalWeightedGrade10 += (finalGrade10 * credits);

            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();

        double gpa = totalCredits > 0 ? totalGradePoints / totalCredits : 0;
        double avgGrade10 = totalCredits > 0 ? totalWeightedGrade10 / totalCredits : 0;

        return new double[]{totalCredits, gpa, avgGrade10};
    }

    private double convertTo4Scale(double grade10) {
        if (grade10 >= 8.5) return 4.0; // A
        else if (grade10 >= 8.0) return 3.5; // B+
        else if (grade10 >= 7.0) return 3.0; // B
        else if (grade10 >= 6.5) return 2.5; // C+
        else if (grade10 >= 5.5) return 2.0; // C
        else if (grade10 >= 5.0) return 1.5; // D+
        else if (grade10 >= 4.0) return 1.0; // D
        else return 0.0;                      // F
    }
}
