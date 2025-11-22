# 🔄 SƠ ĐỒ SEQUENCE - TIẾNG VIỆT (PHẦN 2)

> Các bước được mô tả rõ ràng bằng tiếng Việt

---

## 📋 PHẦN 2 - CHỨC NĂNG NÂNG CAO

7. [Sinh viên nộp báo cáo](#7-sinh-viên-nộp-báo-cáo)
8. [Giảng viên chấm báo cáo](#8-giảng-viên-chấm-báo-cáo)
9. [Công ty đánh giá sinh viên](#9-công-ty-đánh-giá-sinh-viên)
10. [Giảng viên đề xuất công ty](#10-giảng-viên-đề-xuất-công-ty)
11. [Admin duyệt công ty](#11-admin-duyệt-công-ty)
12. [Admin tạo kỳ thực tập](#12-admin-tạo-kỳ-thực-tập)
13. [Admin xuất báo cáo Excel](#13-admin-xuất-báo-cáo-excel)

---

## 7. SINH VIÊN NỘP BÁO CÁO

```mermaid
sequenceDiagram
    actor SV as Sinh viên
    participant Browser as Trình duyệt
    participant System as Hệ thống
    participant DB as Cơ sở dữ liệu
    
    SV->>Browser: Vào menu "Báo cáo"
    Browser->>System: Xem danh sách đợt báo cáo
    
    System->>DB: Lấy đợt báo cáo đang mở
    DB->>System: Trả về danh sách đợt
    
    System->>Browser: Hiển thị danh sách
    Browser->>SV: Hiển thị: Tên đợt, Deadline, Trạng thái
    
    SV->>Browser: Chọn một đợt
    Browser->>System: Xem chi tiết đợt
    
    System->>DB: Lấy thông tin đợt
    DB->>System: Trả về yêu cầu, deadline
    
    System->>DB: Kiểm tra đã nộp chưa
    DB->>System: Trả về trạng thái
    
    System->>Browser: Hiển thị form nộp
    Browser->>SV: Hiển thị yêu cầu + form
    
    SV->>Browser: Nhập tiêu đề
    SV->>Browser: Nhập tóm tắt
    SV->>Browser: Chọn file PDF/Word
    
    alt File quá lớn
        Browser->>SV: Báo "File không quá 10MB"
        
    else File hợp lệ
        SV->>Browser: Nhấn "Nộp báo cáo"
        Browser->>System: Gửi thông tin + file
        
        System->>System: Kiểm tra deadline
        
        alt Quá hạn
            System->>Browser: Báo "Quá hạn"
            Browser->>SV: Hiển thị lỗi
            
        else Còn hạn
            System->>DB: Lưu file báo cáo
            
            alt Nộp lại
                System->>DB: Xóa file cũ
                System->>DB: Cập nhật báo cáo mới
                
            else Lần đầu
                System->>DB: Tạo Report mới
            end
            
            System->>Browser: Báo "Thành công"
            Browser->>SV: Hiển thị "Đã nộp"
        end
    end
```

---

## 8. GIẢNG VIÊN CHẤM BÁO CÁO

```mermaid
sequenceDiagram
    actor GV as Giảng viên
    participant Browser as Trình duyệt
    participant System as Hệ thống
    participant DB as Cơ sở dữ liệu
    
    GV->>Browser: Vào "Chấm báo cáo"
    Browser->>System: Xem danh sách báo cáo
    
    System->>DB: Lấy báo cáo SV của GV
    DB->>System: Trả về danh sách báo cáo
    
    System->>Browser: Hiển thị danh sách
    Browser->>GV: Hiển thị: SV, Đợt, Ngày nộp
    
    GV->>Browser: Chọn một báo cáo
    Browser->>System: Xem chi tiết
    
    System->>DB: Lấy thông tin báo cáo
    DB->>System: Trả về tiêu đề, tóm tắt, file
    
    System->>Browser: Hiển thị chi tiết
    Browser->>GV: Hiển thị thông tin + nút tải
    
    GV->>Browser: Nhấn "Tải xuống"
    Browser->>System: Yêu cầu tải file
    System->>Browser: Trả về file
    Browser->>GV: Tải file về máy
    
    GV->>GV: Đọc và đánh giá báo cáo
    
    GV->>Browser: Nhấn "Chấm điểm"
    Browser->>System: Hiển thị form chấm
    
    GV->>Browser: Nhập điểm (0-10)
    GV->>Browser: Nhập nhận xét
    GV->>Browser: Nhấn "Lưu điểm"
    
    Browser->>System: Gửi điểm và nhận xét
    
    System->>System: Kiểm tra điểm hợp lệ
    
    alt Điểm không hợp lệ
        System->>Browser: Báo "Điểm từ 0-10"
        Browser->>GV: Hiển thị lỗi
        
    else Điểm hợp lệ
        System->>DB: Cập nhật điểm báo cáo
        Note over DB: lecturerScore = điểm<br/>lecturerComment = nhận xét
        
        System->>Browser: Báo "Đã chấm điểm"
        Browser->>GV: Hiển thị thành công
    end
```

---

## 9. CÔNG TY ĐÁNH GIÁ SINH VIÊN

```mermaid
sequenceDiagram
    actor CT as Công ty
    participant Browser as Trình duyệt
    participant System as Hệ thống
    participant DB as Cơ sở dữ liệu
    
    CT->>Browser: Vào "Đánh giá sinh viên"
    Browser->>System: Xem danh sách SV
    
    System->>DB: Lấy SV đã duyệt của CT
    DB->>System: Trả về danh sách SV
    
    System->>Browser: Hiển thị danh sách
    Browser->>CT: Hiển thị: Tên, MSSV, Kỳ
    
    CT->>Browser: Chọn SV cần đánh giá
    Browser->>System: Xem thông tin SV
    
    System->>DB: Lấy thông tin SV
    DB->>System: Trả về thông tin + đánh giá cũ
    
    alt Đã đánh giá
        System->>Browser: Hiển thị điểm cũ
        Browser->>CT: Hiển thị form với điểm cũ
        
    else Chưa đánh giá
        System->>Browser: Hiển thị form trống
        Browser->>CT: Hiển thị form mới
    end
    
    CT->>Browser: Nhập điểm kỹ năng (0-10)
    CT->>Browser: Nhập điểm thái độ (0-10)
    CT->>Browser: Nhập điểm kết quả (0-10)
    CT->>Browser: Nhập điểm tổng kết (0-10)
    CT->>Browser: Nhập nhận xét chi tiết
    CT->>Browser: Nhấn "Lưu đánh giá"
    
    Browser->>System: Gửi các điểm số
    
    System->>System: Kiểm tra điểm 0-10
    
    alt Điểm không hợp lệ
        System->>Browser: Báo "Điểm từ 0-10"
        Browser->>CT: Hiển thị lỗi
        
    else Điểm hợp lệ
        alt Cập nhật
            System->>DB: Cập nhật Evaluation
            
        else Tạo mới
            System->>DB: Tạo Evaluation mới
            Note over DB: evaluatorType = COMPANY<br/>skillScore, attitudeScore<br/>workResultScore, totalScore
        end
        
        System->>Browser: Báo "Thành công"
        Browser->>CT: Hiển thị thông báo
    end
```

---

## 10. GIẢNG VIÊN ĐỀ XUẤT CÔNG TY

```mermaid
sequenceDiagram
    actor GV as Giảng viên
    participant Browser as Trình duyệt
    participant System as Hệ thống
    participant DB as Cơ sở dữ liệu
    
    GV->>Browser: Vào "Đề xuất công ty"
    Browser->>System: Hiển thị form đề xuất
    
    GV->>Browser: Nhập tên công ty
    GV->>Browser: Nhập địa chỉ
    GV->>Browser: Nhập số điện thoại
    GV->>Browser: Nhập email liên hệ
    GV->>Browser: Nhập website
    GV->>Browser: Nhập mô tả về công ty
    GV->>Browser: Nhập số lượng SV có thể nhận
    GV->>Browser: Upload tài liệu minh chứng
    GV->>Browser: Nhấn "Gửi đề xuất"
    
    Browser->>System: Gửi thông tin công ty
    
    System->>System: Kiểm tra thông tin đầy đủ
    
    alt Thiếu thông tin
        System->>Browser: Báo "Vui lòng điền đầy đủ"
        Browser->>GV: Hiển thị lỗi
        
    else Đầy đủ
        System->>DB: Kiểm tra email đã tồn tại
        
        alt Email đã có
            DB->>System: Email đã dùng
            System->>Browser: Báo "Email đã tồn tại"
            Browser->>GV: Hiển thị lỗi
            
        else Email mới
            System->>DB: Lưu tài liệu minh chứng
            System->>DB: Tạo Company mới
            Note over DB: status = PENDING<br/>proposedBy = Lecturer<br/>Chờ Admin duyệt
            
            System->>Browser: Báo "Đã gửi đề xuất"
            Browser->>GV: Hiển thị "Chờ Admin duyệt"
        end
    end
```

---

## 11. ADMIN DUYỆT CÔNG TY

```mermaid
sequenceDiagram
    actor Admin as Quản trị viên
    participant Browser as Trình duyệt
    participant System as Hệ thống
    participant DB as Cơ sở dữ liệu
    
    Admin->>Browser: Vào "Duyệt công ty"
    Browser->>System: Xem danh sách công ty chờ
    
    System->>DB: Lấy công ty PENDING
    DB->>System: Trả về danh sách công ty
    
    System->>Browser: Hiển thị danh sách
    Browser->>Admin: Hiển thị: Tên, Địa chỉ, GV đề xuất
    
    Admin->>Browser: Chọn công ty xem chi tiết
    Browser->>System: Yêu cầu chi tiết
    
    System->>DB: Lấy thông tin đầy đủ
    DB->>System: Trả về thông tin + tài liệu
    
    System->>Browser: Hiển thị chi tiết
    Browser->>Admin: Hiển thị đầy đủ thông tin
    
    Admin->>Admin: Xem xét công ty
    Admin->>Admin: Kiểm tra tài liệu
    
    alt Phê duyệt
        Admin->>Browser: Nhấn "Phê duyệt"
        Browser->>System: Xác nhận duyệt
        
        System->>DB: Cập nhật trạng thái
        Note over DB: status = APPROVED<br/>Công ty được kích hoạt
        
        System->>Browser: Báo "Đã duyệt"
        Browser->>Admin: Hiển thị thành công
        
    else Từ chối
        Admin->>Browser: Nhấn "Từ chối"
        Admin->>Browser: Nhập lý do từ chối
        Admin->>Browser: Xác nhận
        
        Browser->>System: Gửi từ chối + lý do
        
        System->>DB: Cập nhật trạng thái
        Note over DB: status = REJECTED<br/>rejectionReason = "..."
        
        System->>Browser: Báo "Đã từ chối"
        Browser->>Admin: Hiển thị thông báo
    end
```

---

## 12. ADMIN TẠO KỲ THỰC TẬP

```mermaid
sequenceDiagram
    actor Admin as Quản trị viên
    participant Browser as Trình duyệt
    participant System as Hệ thống
    participant DB as Cơ sở dữ liệu
    
    Admin->>Browser: Vào "Quản lý kỳ thực tập"
    Browser->>System: Xem danh sách kỳ
    
    System->>DB: Lấy tất cả kỳ thực tập
    DB->>System: Trả về danh sách kỳ
    
    System->>Browser: Hiển thị danh sách
    Browser->>Admin: Hiển thị: Tên kỳ, Thời gian, Trạng thái
    
    Admin->>Browser: Nhấn "Tạo kỳ mới"
    Browser->>System: Hiển thị form tạo kỳ
    
    Admin->>Browser: Nhập tên kỳ
    Admin->>Browser: Nhập mô tả
    Admin->>Browser: Chọn ngày bắt đầu
    Admin->>Browser: Chọn ngày kết thúc
    Admin->>Browser: Chọn GV phụ trách (tùy chọn)
    Admin->>Browser: Nhấn "Tạo kỳ"
    
    Browser->>System: Gửi thông tin kỳ
    
    System->>System: Kiểm tra thông tin
    
    alt Thiếu thông tin
        System->>Browser: Báo "Điền đầy đủ"
        Browser->>Admin: Hiển thị lỗi
        
    else Ngày không hợp lệ
        System->>Browser: Báo "Ngày kết thúc > Ngày bắt đầu"
        Browser->>Admin: Hiển thị lỗi
        
    else Hợp lệ
        System->>DB: Tạo InternshipPeriod
        Note over DB: Lưu tên, mô tả<br/>startDate, endDate<br/>lecturer (nếu có)
        
        System->>Browser: Báo "Đã tạo kỳ"
        Browser->>Admin: Hiển thị thành công
        Browser->>Admin: Cập nhật danh sách kỳ
    end
    
    alt Phân công GV sau
        Admin->>Browser: Chọn kỳ cần phân công
        Admin->>Browser: Nhấn "Phân công GV"
        Browser->>System: Hiển thị danh sách GV
        
        System->>DB: Lấy danh sách GV
        DB->>System: Trả về GV
        
        System->>Browser: Hiển thị GV
        Browser->>Admin: Hiển thị danh sách
        
        Admin->>Browser: Chọn GV
        Admin->>Browser: Nhấn "Lưu"
        
        Browser->>System: Gửi phân công
        
        System->>DB: Cập nhật kỳ với GV
        System->>Browser: Báo "Đã phân công"
        Browser->>Admin: Hiển thị thành công
    end
```

---

## 13. ADMIN XUẤT BÁO CÁO EXCEL

```mermaid
sequenceDiagram
    actor Admin as Quản trị viên
    participant Browser as Trình duyệt
    participant System as Hệ thống
    participant DB as Cơ sở dữ liệu
    participant Excel as Apache POI
    
    Admin->>Browser: Vào "Thống kê"
    Browser->>System: Xem dashboard thống kê
    
    System->>DB: Lấy dữ liệu thống kê
    DB->>System: Trả về số liệu
    
    System->>Browser: Hiển thị dashboard
    Browser->>Admin: Hiển thị biểu đồ, số liệu
    
    Admin->>Browser: Nhấn "Xuất báo cáo"
    Browser->>System: Hiển thị tùy chọn
    
    Admin->>Browser: Chọn loại báo cáo
    Note over Admin,Browser: Bảng điểm / Thống kê đăng ký<br/>Thống kê đánh giá
    
    Admin->>Browser: Chọn kỳ thực tập
    Admin->>Browser: Chọn bộ lọc (tùy chọn)
    Admin->>Browser: Nhấn "Xuất Excel"
    
    Browser->>System: Yêu cầu xuất file
    
    alt Xuất bảng điểm
        System->>DB: Lấy danh sách SV + điểm
        DB->>System: Trả về SV, Evaluation, Report
        
        System->>Excel: Tạo Workbook mới
        Excel->>System: Workbook đã tạo
        
        System->>Excel: Tạo Sheet "Bảng điểm"
        System->>Excel: Thêm header row
        Note over Excel: STT, MSSV, Họ tên, Lớp<br/>Công ty, Điểm GV, Điểm CT<br/>Điểm TB, Xếp loại
        
        loop Cho mỗi sinh viên
            System->>Excel: Thêm row với dữ liệu SV
            System->>Excel: Tính điểm trung bình
            System->>Excel: Xếp loại (Giỏi/Khá/TB/Yếu)
        end
        
        System->>Excel: Format cells (màu, font, border)
        System->>Excel: Auto-size columns
        
    else Xuất thống kê đăng ký
        System->>DB: Lấy dữ liệu đăng ký
        DB->>System: Trả về Registration
        
        System->>Excel: Tạo Sheet "Đăng ký"
        System->>Excel: Thêm dữ liệu đăng ký
        
    else Xuất thống kê đánh giá
        System->>DB: Lấy dữ liệu đánh giá
        DB->>System: Trả về Evaluation
        
        System->>Excel: Tạo Sheet "Đánh giá"
        System->>Excel: Thêm dữ liệu đánh giá
    end
    
    Excel->>System: Trả về file Excel
    System->>Browser: Gửi file để tải
    Browser->>Admin: Tải file về máy
    Note over Admin: File: BangDiem_KyXX.xlsx
```

---

## 📊 TỔNG KẾT

### Đã tạo 13 sơ đồ Sequence với mô tả tiếng Việt:

**Phần 1 (6 sơ đồ):**
1. ✅ Đăng ký tài khoản
2. ✅ Sinh viên đăng ký thực tập
3. ✅ Công ty duyệt đơn
4. ✅ Admin phê duyệt cuối
5. ✅ Sinh viên cập nhật tiến độ
6. ✅ Giảng viên phản hồi tiến độ

**Phần 2 (7 sơ đồ):**
7. ✅ Sinh viên nộp báo cáo
8. ✅ Giảng viên chấm báo cáo
9. ✅ Công ty đánh giá sinh viên
10. ✅ Giảng viên đề xuất công ty
11. ✅ Admin duyệt công ty
12. ✅ Admin tạo kỳ thực tập
13. ✅ Admin xuất báo cáo Excel

### Đặc điểm:
- ✅ Tất cả bước đều bằng tiếng Việt
- ✅ Không dùng dạng request/API
- ✅ Mô tả rõ ràng hành động người dùng
- ✅ Có xử lý lỗi và các trường hợp đặc biệt
- ✅ Dễ hiểu cho người không chuyên IT
