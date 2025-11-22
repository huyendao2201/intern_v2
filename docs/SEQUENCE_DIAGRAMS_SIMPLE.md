# 🔄 SƠ ĐỒ SEQUENCE ĐỠN GIẢN

> Các sơ đồ được rút gọn, tập trung vào luồng chính

---

## 📋 MỤC LỤC

1. [Đăng nhập hệ thống](#1-đăng-nhập-hệ-thống)
2. [Sinh viên đăng ký thực tập](#2-sinh-viên-đăng-ký-thực-tập)
3. [Công ty duyệt đơn](#3-công-ty-duyệt-đơn)
4. [Admin phê duyệt](#4-admin-phê-duyệt)
5. [Sinh viên nộp tiến độ](#5-sinh-viên-nộp-tiến-độ)
6. [Giảng viên phản hồi](#6-giảng-viên-phản-hồi)
7. [Sinh viên nộp báo cáo](#7-sinh-viên-nộp-báo-cáo)
8. [Giảng viên chấm điểm](#8-giảng-viên-chấm-điểm)
9. [Công ty đánh giá](#9-công-ty-đánh-giá)
10. [Admin tạo kỳ thực tập](#10-admin-tạo-kỳ-thực-tập)

---

## 1. ĐĂNG NHẬP HỆ THỐNG

```mermaid
sequenceDiagram
    actor User as Người dùng
    participant System as Hệ thống
    participant Google as Google
    participant DB as Database
    
    User->>System: Nhấn "Đăng nhập Google"
    System->>Google: Chuyển đến Google
    User->>Google: Nhập email/password
    Google->>System: Trả về thông tin
    
    System->>DB: Kiểm tra tài khoản
    
    alt Người dùng mới
        System->>User: Chọn vai trò
        User->>System: Chọn vai trò
        System->>User: Điền thông tin
        User->>System: Gửi thông tin
        System->>DB: Lưu thông tin
    end
    
    System->>User: Hiển thị Dashboard
```

---

## 2. SINH VIÊN ĐĂNG KÝ THỰC TẬP

```mermaid
sequenceDiagram
    actor SV as Sinh viên
    participant System as Hệ thống
    participant DB as Database
    
    SV->>System: Xem danh sách kỳ thực tập
    System->>DB: Lấy danh sách kỳ
    DB->>System: Trả về danh sách
    System->>SV: Hiển thị các kỳ
    
    SV->>System: Chọn kỳ thực tập
    System->>DB: Lấy danh sách công ty
    DB->>System: Trả về công ty
    System->>SV: Hiển thị công ty
    
    SV->>System: Chọn công ty + Điền thông tin
    System->>DB: Kiểm tra điều kiện
    System->>DB: Lưu đơn đăng ký
    System->>SV: Thông báo "Đã gửi đơn"
```

---

## 3. CÔNG TY DUYỆT ĐƠN

```mermaid
sequenceDiagram
    actor CT as Công ty
    participant System as Hệ thống
    participant DB as Database
    
    CT->>System: Xem danh sách đơn đăng ký
    System->>DB: Lấy đơn của công ty
    DB->>System: Trả về danh sách đơn
    System->>CT: Hiển thị đơn
    
    CT->>System: Xem chi tiết sinh viên
    System->>DB: Lấy thông tin sinh viên
    DB->>System: Trả về thông tin
    System->>CT: Hiển thị chi tiết
    
    CT->>System: Quyết định (Duyệt/Từ chối)
    System->>DB: Cập nhật trạng thái đơn
    System->>CT: Thông báo kết quả
```

---

## 4. ADMIN PHÊ DUYỆT

```mermaid
sequenceDiagram
    actor Admin as Admin
    participant System as Hệ thống
    participant DB as Database
    
    Admin->>System: Xem đơn chờ duyệt
    System->>DB: Lấy đơn đã được công ty duyệt
    DB->>System: Trả về danh sách
    System->>Admin: Hiển thị đơn
    
    Admin->>System: Xem chi tiết đơn
    System->>DB: Lấy thông tin đầy đủ
    DB->>System: Trả về thông tin
    System->>Admin: Hiển thị chi tiết
    
    Admin->>System: Phê duyệt cuối cùng
    System->>DB: Cập nhật trạng thái
    System->>DB: Phân công giảng viên
    System->>Admin: Thông báo thành công
```

---

## 5. SINH VIÊN NỘP TIẾN ĐỘ

```mermaid
sequenceDiagram
    actor SV as Sinh viên
    participant System as Hệ thống
    participant DB as Database
    
    SV->>System: Vào trang tiến độ
    System->>DB: Lấy tiến độ hiện tại
    DB->>System: Trả về danh sách
    System->>SV: Hiển thị timeline
    
    SV->>System: Thêm tiến độ mới
    SV->>System: Nhập nội dung + Upload file
    System->>DB: Lưu tiến độ
    System->>SV: Thông báo thành công
```

---

## 6. GIẢNG VIÊN PHẢN HỒI

```mermaid
sequenceDiagram
    actor GV as Giảng viên
    participant System as Hệ thống
    participant DB as Database
    
    GV->>System: Xem danh sách sinh viên
    System->>DB: Lấy sinh viên được phân công
    DB->>System: Trả về danh sách
    System->>GV: Hiển thị sinh viên
    
    GV->>System: Chọn sinh viên
    System->>DB: Lấy tiến độ sinh viên
    DB->>System: Trả về tiến độ
    System->>GV: Hiển thị tiến độ
    
    GV->>System: Nhập phản hồi
    System->>DB: Lưu nhận xét
    System->>GV: Thông báo đã gửi
```

---

## 7. SINH VIÊN NỘP BÁO CÁO

```mermaid
sequenceDiagram
    actor SV as Sinh viên
    participant System as Hệ thống
    participant DB as Database
    
    SV->>System: Xem đợt báo cáo
    System->>DB: Lấy đợt đang mở
    DB->>System: Trả về danh sách
    System->>SV: Hiển thị đợt báo cáo
    
    SV->>System: Chọn đợt + Upload file
    System->>DB: Kiểm tra deadline
    System->>DB: Lưu báo cáo
    System->>SV: Thông báo đã nộp
```

---

## 8. GIẢNG VIÊN CHẤM ĐIỂM

```mermaid
sequenceDiagram
    actor GV as Giảng viên
    participant System as Hệ thống
    participant DB as Database
    
    GV->>System: Xem danh sách báo cáo
    System->>DB: Lấy báo cáo sinh viên
    DB->>System: Trả về danh sách
    System->>GV: Hiển thị báo cáo
    
    GV->>System: Tải xuống báo cáo
    System->>GV: Trả về file
    
    GV->>System: Nhập điểm + Nhận xét
    System->>DB: Lưu điểm
    System->>GV: Thông báo đã chấm
```

---

## 9. CÔNG TY ĐÁNH GIÁ

```mermaid
sequenceDiagram
    actor CT as Công ty
    participant System as Hệ thống
    participant DB as Database
    
    CT->>System: Xem sinh viên thực tập
    System->>DB: Lấy sinh viên của công ty
    DB->>System: Trả về danh sách
    System->>CT: Hiển thị sinh viên
    
    CT->>System: Chọn sinh viên đánh giá
    System->>DB: Lấy đánh giá cũ (nếu có)
    DB->>System: Trả về thông tin
    System->>CT: Hiển thị form
    
    CT->>System: Nhập các điểm số
    System->>DB: Lưu đánh giá
    System->>CT: Thông báo thành công
```

---

## 10. ADMIN TẠO KỲ THỰC TẬP

```mermaid
sequenceDiagram
    actor Admin as Admin
    participant System as Hệ thống
    participant DB as Database
    
    Admin->>System: Vào quản lý kỳ
    System->>DB: Lấy danh sách kỳ
    DB->>System: Trả về danh sách
    System->>Admin: Hiển thị các kỳ
    
    Admin->>System: Tạo kỳ mới
    Admin->>System: Nhập thông tin kỳ
    System->>DB: Lưu kỳ thực tập
    System->>Admin: Thông báo đã tạo
    
    Admin->>System: Phân công giảng viên
    System->>DB: Cập nhật giảng viên
    System->>Admin: Thông báo hoàn tất
```

---

## 📊 SO SÁNH

### Trước (Chi tiết):
- Nhiều bước kiểm tra
- Xử lý nhiều trường hợp lỗi
- Có FileStorage, Notification
- Dài 50-80 dòng/sơ đồ

### Sau (Đơn giản):
- Chỉ luồng chính
- Bỏ xử lý lỗi chi tiết
- Chỉ 3-4 participants
- Ngắn 15-25 dòng/sơ đồ

---

## 💡 ƯU ĐIỂM SƠ ĐỒ ĐƠN GIẢN

✅ **Dễ đọc** - Nhìn nhanh hiểu ngay luồng  
✅ **Ngắn gọn** - Không bị rối mắt  
✅ **Tập trung** - Chỉ hiển thị điều quan trọng  
✅ **Phù hợp** - Dùng cho presentation, báo cáo tổng quan  

---

## 🎯 KHI NÀO DÙNG?

**Sơ đồ đơn giản:** Presentation, báo cáo, giới thiệu tổng quan  
**Sơ đồ chi tiết:** Tài liệu kỹ thuật, hướng dẫn developer  

---

**Tất cả 10 sơ đồ đều ngắn gọn, dễ hiểu!** 🎉
