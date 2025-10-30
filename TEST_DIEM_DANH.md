# HƯỚNG DẪN TEST CHỨC NĂNG ĐIỂM DANH

## Vấn đề đã sửa:

### 1. **Ban đầu không hiển thị danh sách**
- ✅ Khi chọn lớp/môn → KHÔNG tự động load danh sách
- ✅ Hiển thị thông báo: "Chọn lớp và môn, sau đó nhấn 'Điểm danh' để bắt đầu"

### 2. **Trạng thái mặc định là "Vắng không phép"**
- ✅ Khi mở dialog điểm danh → TẤT CẢ checkbox KHÔNG được tích
- ✅ Trạng thái mặc định: "Vắng không phép"
- ✅ Chỉ khi TÍCH checkbox → Trạng thái chuyển thành "Có mặt"

### 3. **Lưu đúng trạng thái**
- ✅ Sinh viên KHÔNG tích → Lưu "Vắng không phép"
- ✅ Sinh viên CÓ tích → Lưu "Có mặt"
- ✅ Toast hiển thị thống kê: "Đã lưu X bản ghi\nCó mặt: Y | Vắng: Z"

### 4. **Sau khi lưu → Hiển thị danh sách đã điểm danh**
- ✅ Tự động load và hiển thị danh sách vừa điểm danh
- ✅ Thống kê ở dưới: "Tổng: X | Có mặt: Y | Vắng KP: Z | Vắng CP: W"

## CÁC BƯỚC TEST:

### Test Case 1: Kiểm tra ban đầu
```
1. Mở chức năng điểm danh
2. Chọn lớp: CNTT1
3. Chọn môn: JAVA
✅ Kỳ vọng: 
   - Danh sách trống
   - Hiển thị: "Chọn lớp và môn, sau đó nhấn 'Điểm danh' để bắt đầu"
```

### Test Case 2: Điểm danh với một số sinh viên có mặt
```
1. Chọn lớp: CNTT1
2. Chọn môn: JAVA
3. Click "Điểm danh"
4. Dialog mở ra với:
   - Số tiết: 2
   - Danh sách sinh viên (KHÔNG có checkbox nào được tích)
5. Tích checkbox cho SV001, SV003 (2 sinh viên)
6. Không tích SV002, SV004, SV005 (3 sinh viên)
7. Click "Lưu"

✅ Kỳ vọng:
   - Toast: "Đã lưu 5 bản ghi (2 tiết)\nCó mặt: 2 | Vắng: 3"
   - Danh sách hiển thị 5 bản ghi
   - SV001: Có mặt ✅
   - SV002: Vắng không phép ❌
   - SV003: Có mặt ✅
   - SV004: Vắng không phép ❌
   - SV005: Vắng không phép ❌
```

### Test Case 3: Điểm danh tất cả vắng
```
1. Chọn lớp: CNTT1
2. Chọn môn: MATH
3. Click "Điểm danh"
4. KHÔNG tích checkbox nào
5. Click "Lưu"

✅ Kỳ vọng:
   - Toast: "Đã lưu X bản ghi (2 tiết)\nCó mặt: 0 | Vắng: X"
   - Danh sách hiển thị tất cả sinh viên với trạng thái "Vắng không phép"
```

### Test Case 4: Điểm danh tất cả có mặt
```
1. Chọn lớp: CNTT1
2. Chọn môn: ENGLISH
3. Click "Điểm danh"
4. TÍCH TẤT CẢ checkbox
5. Click "Lưu"

✅ Kỳ vọng:
   - Toast: "Đã lưu X bản ghi (2 tiết)\nCó mặt: X | Vắng: 0"
   - Danh sách hiển thị tất cả sinh viên với trạng thái "Có mặt"
```

## DEBUG LOGS:

Khi test, mở Logcat và filter theo tag "DiemDanh" để xem:

```
DiemDanh: === BẮT ĐẦU LƯU ĐIỂM DANH ===
DiemDanhCheckAdapter: Bind: SV001 - Trạng thái: Vắng không phép, isChecked: false
DiemDanhCheckAdapter: Change: SV001 -> Có mặt
DiemDanh: SV001 - Nguyễn Văn A: Có mặt
DiemDanh: SV002 - Trần Thị B: Vắng không phép
DiemDanh: === KẾT QUẢ: Saved=2, CoMat=1, Vang=1 ===
```

## NẾU VẪN LỖI:

Nếu vẫn thấy sinh viên không tích nhưng lưu "Có mặt", kiểm tra:

1. ✅ DiemDanhCheckAdapter có đang set listener đúng không?
2. ✅ Trạng thái ban đầu trong DiemDanh có phải "Vắng không phép" không?
3. ✅ Checkbox có đang được unchecked mặc định không?
4. ✅ Database có đang lưu đúng trạng thái không?

## LUỒNG HOẠT ĐỘNG ĐÚNG:

```
1. Chọn lớp + môn
   ↓
2. Danh sách trống, hiển thị thông báo
   ↓
3. Click "Điểm danh"
   ↓
4. Dialog mở với:
   - Tất cả checkbox UNCHECKED
   - Trạng thái mặc định: "Vắng không phép"
   ↓
5. Giảng viên tích checkbox cho SV có mặt
   ↓
6. Mỗi lần tích → Trạng thái chuyển thành "Có mặt"
   ↓
7. Click "Lưu"
   ↓
8. Lưu database với trạng thái chính xác
   ↓
9. Toast hiển thị thống kê
   ↓
10. Load danh sách và hiển thị đúng trạng thái
```

## KẾT QUẢ MONG ĐỢI:

✅ Ban đầu: Danh sách trống  
✅ Sau điểm danh: Hiển thị đúng trạng thái  
✅ Không tích = Vắng không phép  
✅ Có tích = Có mặt  
✅ Thống kê chính xác  
