# 🔄 SƠ ĐỒ SEQUENCE - TIẾNG VIỆT (PHẦN 1)

> Các bước được mô tả rõ ràng bằng tiếng Việt, không dùng dạng request/API

---

## 📋 PHẦN 1 - CHỨC NĂNG CƠ BẢN

1. [Đăng ký tài khoản](#1-đăng-ký-tài-khoản)
2. [Sinh viên đăng ký thực tập](#2-sinh-viên-đăng-ký-thực-tập)
3. [Công ty duyệt đơn](#3-công-ty-duyệt-đơn)
4. [Admin phê duyệt cuối](#4-admin-phê-duyệt-cuối)
5. [Sinh viên cập nhật tiến độ](#5-sinh-viên-cập-nhật-tiến-độ)
6. [Giảng viên phản hồi tiến độ](#6-giảng-viên-phản-hồi-tiến-độ)

---

## 1. ĐĂNG KÝ TÀI KHOẢN

```mermaid
sequenceDiagram
    actor User as Người dùng
    participant Browser as Trình duyệt
    participant System as Hệ thống
    participant Google as Google OAuth2
    participant DB as Cơ sở dữ liệu
    
    User->>Browser: Truy cập trang chủ
    Browser->>System: Hiển thị trang đăng nhập
    System->>Browser: Hiển thị nút "Đăng nhập Google"
    
    User->>Browser: Nhấn "Đăng nhập Google"
    Browser->>Google: Chuyển đến trang Google
    
    User->>Google: Nhập email và mật khẩu
    Google->>Google: Xác thực thông tin
    
    alt Thành công
        Google->>Browser: Trả về thông tin người dùng
        Browser->>System: Gửi thông tin từ Google
        
        System->>DB: Kiểm tra email đã tồn tại
        
        alt Người dùng mới
            DB->>System: Email chưa có
            System->>DB: Tạo tài khoản User mới
            System->>Browser: Hiển thị trang chọn vai trò
            
            User->>Browser: Chọn vai trò
            Browser->>System: Gửi vai trò đã chọn
            System->>DB: Cập nhật vai trò
            
            System->>Browser: Hiển thị form điền thông tin
            User->>Browser: Điền thông tin cá nhân
            Browser->>System: Gửi thông tin
            
            System->>DB: Tạo bản ghi theo vai trò
            System->>Browser: Chuyển đến Dashboard
            
        else Đã có tài khoản
            DB->>System: Trả về thông tin User
            System->>Browser: Chuyển đến Dashboard
        end
        
        Browser->>User: Hiển thị Dashboard
        
    else Thất bại
        Google->>Browser: Thông báo lỗi
        Browser->>User: Hiển thị lỗi
    end
```

---

## 2. SINH VIÊN ĐĂNG KÝ THỰC TẬP

```mermaid
sequenceDiagram
    actor SV as Sinh viên
    participant Browser as Trình duyệt
    participant System as Hệ thống
    participant DB as Cơ sở dữ liệu
    
    SV->>Browser: Vào menu "Đợt thực tập"
    Browser->>System: Yêu cầu xem danh sách
    
    System->>DB: Lấy các kỳ đang mở
    DB->>System: Trả về danh sách kỳ
    
    System->>Browser: Hiển thị danh sách
    Browser->>SV: Hiển thị các kỳ (tên, thời gian)
    
    SV->>Browser: Chọn một kỳ
    Browser->>System: Xem danh sách công ty
    
    System->>DB: Lấy công ty đã duyệt
    DB->>System: Trả về công ty (tên, quota)
    
    System->>Browser: Hiển thị công ty
    Browser->>SV: Hiển thị thông tin công ty
    
    SV->>Browser: Chọn công ty
    SV->>Browser: Điền ghi chú
    SV->>Browser: Upload CV
    SV->>Browser: Nhấn "Gửi đăng ký"
    
    Browser->>System: Gửi thông tin đăng ký
    
    System->>DB: Kiểm tra hồ sơ đầy đủ
    
    alt Thiếu thông tin
        DB->>System: Thiếu MSSV/lớp/SĐT
        System->>Browser: Báo lỗi "Hoàn thiện hồ sơ"
        Browser->>SV: Hiển thị lỗi
        
    else Đầy đủ
        System->>DB: Kiểm tra đã đăng ký
        
        alt Đã đăng ký
            DB->>System: Đã có đơn
            System->>Browser: Báo "Đã đăng ký rồi"
            Browser->>SV: Hiển thị thông báo
            
        else Chưa đăng ký
            System->>DB: Kiểm tra quota
            
            alt Hết chỗ
                DB->>System: Quota = 0
                System->>Browser: Báo "Hết chỗ"
                Browser->>SV: Hiển thị thông báo
                
            else Còn chỗ
                System->>DB: Lưu file CV
                System->>DB: Tạo InternshipRegistration
                Note over DB: status = PENDING
                
                System->>Browser: Báo "Thành công"
                Browser->>SV: Hiển thị "Chờ công ty duyệt"
            end
        end
    end
```

---

## 3. CÔNG TY DUYỆT ĐƠN

```mermaid
sequenceDiagram
    actor CT as Công ty
    participant Browser as Trình duyệt
    participant System as Hệ thống
    participant DB as Cơ sở dữ liệu
    
    CT->>Browser: Vào menu "Đơn đăng ký"
    Browser->>System: Xem danh sách đơn
    
    System->>DB: Lấy đơn của công ty
    DB->>System: Trả về đơn PENDING
    
    System->>Browser: Hiển thị danh sách
    Browser->>CT: Hiển thị: SV, MSSV, Lớp, Ghi chú
    
    CT->>Browser: Xem chi tiết đơn
    Browser->>System: Yêu cầu chi tiết
    
    System->>DB: Lấy thông tin SV đầy đủ
    DB->>System: Trả về thông tin + CV
    
    System->>Browser: Hiển thị chi tiết
    Browser->>CT: Hiển thị hồ sơ SV
    
    CT->>CT: Xem xét hồ sơ
    
    alt Chấp nhận
        CT->>Browser: Nhấn "Duyệt đơn"
        Browser->>System: Xác nhận duyệt
        
        System->>DB: Kiểm tra còn chỗ
        
        alt Còn chỗ
            System->>DB: Cập nhật trạng thái
            Note over DB: status = APPROVED<br/>companyApproved = true
            
            System->>Browser: Báo "Đã duyệt"
            Browser->>CT: Hiển thị thành công
            
        else Hết chỗ
            System->>Browser: Báo "Hết chỗ"
            Browser->>CT: Hiển thị lỗi
        end
        
    else Từ chối
        CT->>Browser: Nhấn "Từ chối"
        CT->>Browser: Nhập lý do
        CT->>Browser: Xác nhận
        
        Browser->>System: Gửi từ chối
        
        System->>DB: Cập nhật trạng thái
        Note over DB: status = REJECTED
        
        System->>Browser: Báo "Đã từ chối"
        Browser->>CT: Hiển thị thông báo
    end
```

---

## 4. ADMIN PHÊ DUYỆT CUỐI

```mermaid
sequenceDiagram
    actor Admin as Quản trị viên
    participant Browser as Trình duyệt
    participant System as Hệ thống
    participant DB as Cơ sở dữ liệu
    
    Admin->>Browser: Vào "Duyệt đơn"
    Browser->>System: Xem đơn chờ duyệt
    
    System->>DB: Lấy đơn công ty đã duyệt
    DB->>System: Trả về đơn APPROVED
    Note over DB: companyApproved = true<br/>adminApproved = false
    
    System->>Browser: Hiển thị danh sách
    Browser->>Admin: Hiển thị: SV, Công ty, Kỳ
    
    Admin->>Browser: Xem chi tiết
    Browser->>System: Yêu cầu chi tiết
    
    System->>DB: Lấy thông tin đầy đủ
    DB->>System: Trả về thông tin
    
    System->>Browser: Hiển thị chi tiết
    Browser->>Admin: Hiển thị đầy đủ
    
    Admin->>Admin: Kiểm tra điều kiện
    
    alt Phê duyệt
        Admin->>Browser: Nhấn "Phê duyệt cuối"
        Browser->>System: Xác nhận
        
        System->>DB: Cập nhật trạng thái
        Note over DB: adminApproved = true
        
        System->>DB: Gán giảng viên
        
        System->>Browser: Báo "Thành công"
        Browser->>Admin: Hiển thị thông báo
        
    else Từ chối
        Admin->>Browser: Nhấn "Từ chối"
        Admin->>Browser: Nhập lý do
        
        Browser->>System: Gửi từ chối
        
        System->>DB: Cập nhật trạng thái
        Note over DB: status = REJECTED
        
        System->>Browser: Báo "Đã từ chối"
        Browser->>Admin: Hiển thị thông báo
    end
```

---

## 5. SINH VIÊN CẬP NHẬT TIẾN ĐỘ

```mermaid
sequenceDiagram
    actor SV as Sinh viên
    participant Browser as Trình duyệt
    participant System as Hệ thống
    participant DB as Cơ sở dữ liệu
    
    SV->>Browser: Vào "Tiến độ thực tập"
    Browser->>System: Xem tiến độ hiện tại
    
    System->>DB: Lấy kỳ đang tham gia
    DB->>System: Trả về thông tin kỳ
    
    System->>DB: Lấy tiến độ đã tạo
    DB->>System: Trả về danh sách tiến độ
    
    System->>Browser: Hiển thị timeline
    Browser->>SV: Hiển thị các tuần
    
    SV->>Browser: Nhấn "Thêm tiến độ"
    Browser->>System: Hiển thị form
    
    SV->>Browser: Chọn tuần
    SV->>Browser: Nhập nội dung công việc
    SV->>Browser: Mô tả kết quả
    SV->>Browser: Chọn file minh chứng
    
    Browser->>System: Upload file
    System->>DB: Lưu file
    
    SV->>Browser: Nhấn "Lưu tiến độ"
    Browser->>System: Gửi thông tin
    
    System->>DB: Kiểm tra tuần đã có
    
    alt Đã có
        DB->>System: Tồn tại bản ghi
        System->>Browser: Hỏi "Cập nhật?"
        
        SV->>Browser: Đồng ý
        System->>DB: Cập nhật nội dung
        
    else Chưa có
        System->>DB: Tạo bản ghi mới
    end
    
    System->>Browser: Báo "Thành công"
    Browser->>SV: Hiển thị thông báo
```

---

## 6. GIẢNG VIÊN PHẢN HỒI TIẾN ĐỘ

```mermaid
sequenceDiagram
    actor GV as Giảng viên
    participant Browser as Trình duyệt
    participant System as Hệ thống
    participant DB as Cơ sở dữ liệu
    
    GV->>Browser: Vào "Sinh viên của tôi"
    Browser->>System: Xem danh sách SV
    
    System->>DB: Lấy SV được phân công
    DB->>System: Trả về danh sách
    
    System->>Browser: Hiển thị danh sách
    Browser->>GV: Hiển thị: Tên, MSSV, Công ty
    
    GV->>Browser: Chọn một SV
    Browser->>System: Xem tiến độ SV
    
    System->>DB: Lấy tiến độ của SV
    DB->>System: Trả về danh sách tiến độ
    
    System->>Browser: Hiển thị timeline
    Browser->>GV: Hiển thị các tuần
    
    GV->>Browser: Xem chi tiết một tuần
    Browser->>System: Yêu cầu chi tiết
    
    System->>DB: Lấy thông tin đầy đủ
    DB->>System: Trả về nội dung + file
    
    System->>Browser: Hiển thị chi tiết
    Browser->>GV: Hiển thị công việc, file
    
    GV->>GV: Đọc và đánh giá
    
    GV->>Browser: Nhấn "Phản hồi"
    Browser->>System: Hiển thị form
    
    GV->>Browser: Nhập nhận xét
    GV->>Browser: Đưa góp ý
    GV->>Browser: Nhấn "Gửi"
    
    Browser->>System: Gửi phản hồi
    
    System->>DB: Lưu nhận xét
    Note over DB: lecturerComment
    
    System->>Browser: Báo "Thành công"
    Browser->>GV: Hiển thị thông báo
```

---

**Xem tiếp:** [SEQUENCE_DIAGRAMS_VIETNAMESE_PART2.md](./SEQUENCE_DIAGRAMS_VIETNAMESE_PART2.md)
