# SƠ ĐỒ USE CASE - HỆ THỐNG QUẢN LÝ THỰC TẬP

## 📊 TỔNG QUAN HỆ THỐNG

Hệ thống Quản lý Thực tập bao gồm 4 actor chính:
- **Student (Sinh viên)**: Người tham gia thực tập
- **Lecturer (Giảng viên)**: Người hướng dẫn và đánh giá
- **Company (Công ty)**: Đơn vị tiếp nhận thực tập sinh
- **Admin (Quản trị viên)**: Người quản lý toàn bộ hệ thống

---

## 🎯 SƠ ĐỒ USE CASE TỔNG QUAN

```mermaid
graph TB
    subgraph "Hệ thống Quản lý Thực tập"
        UC1[Đăng nhập Google OAuth2]
        UC2[Quản lý hồ sơ cá nhân]
        
        subgraph "Chức năng Sinh viên"
            UC3[Đăng ký đợt thực tập]
            UC4[Tra cứu công ty thực tập]
            UC5[Quản lý tiến độ thực tập]
            UC6[Nộp báo cáo]
            UC7[Xem kết quả đánh giá]
        end
        
        subgraph "Chức năng Giảng viên"
            UC8[Đề xuất công ty liên kết]
            UC9[Theo dõi sinh viên]
            UC10[Chấm điểm sinh viên]
            UC11[Quản lý đợt báo cáo]
            UC12[Chấm điểm báo cáo]
        end
        
        subgraph "Chức năng Công ty"
            UC13[Cập nhật thông tin công ty]
            UC14[Duyệt đơn đăng ký]
            UC15[Đánh giá thực tập sinh]
            UC16[Quản lý đợt báo cáo công ty]
        end
        
        subgraph "Chức năng Admin"
            UC17[Duyệt công ty]
            UC18[Quản lý kỳ thực tập]
            UC19[Phân công giảng viên]
            UC20[Duyệt đơn đăng ký]
            UC21[Quản lý sinh viên]
            UC22[Quản lý giảng viên]
            UC23[Quản lý công ty]
            UC24[Thống kê và báo cáo]
            UC25[Xuất báo cáo Excel]
        end
    end
    
    Student((Sinh viên))
    Lecturer((Giảng viên))
    Company((Công ty))
    Admin((Admin))
    
    Student --> UC1
    Student --> UC2
    Student --> UC3
    Student --> UC4
    Student --> UC5
    Student --> UC6
    Student --> UC7
    
    Lecturer --> UC1
    Lecturer --> UC2
    Lecturer --> UC8
    Lecturer --> UC9
    Lecturer --> UC10
    Lecturer --> UC11
    Lecturer --> UC12
    
    Company --> UC1
    Company --> UC2
    Company --> UC13
    Company --> UC14
    Company --> UC15
    Company --> UC16
    
    Admin --> UC1
    Admin --> UC2
    Admin --> UC17
    Admin --> UC18
    Admin --> UC19
    Admin --> UC20
    Admin --> UC21
    Admin --> UC22
    Admin --> UC23
    Admin --> UC24
    Admin --> UC25
```

---

## 👨‍🎓 USE CASE CHI TIẾT - SINH VIÊN

```mermaid
graph LR
    Student((Sinh viên))
    
    subgraph "Quản lý Thực tập"
        UC1[Đăng ký đợt thực tập]
        UC2[Tra cứu công ty]
        UC3[Xem trạng thái đơn]
    end
    
    subgraph "Quản lý Tiến độ"
        UC4[Thêm tiến độ tuần]
        UC5[Upload file tiến độ]
        UC6[Xem lịch sử tiến độ]
    end
    
    subgraph "Quản lý Báo cáo"
        UC7[Xem đợt báo cáo]
        UC8[Nộp báo cáo]
        UC9[Xem điểm báo cáo]
    end
    
    subgraph "Xem Kết quả"
        UC10[Xem đánh giá từ công ty]
        UC11[Xem đánh giá từ giảng viên]
        UC12[Xem điểm tổng kết]
    end
    
    Student --> UC1
    Student --> UC2
    Student --> UC3
    Student --> UC4
    Student --> UC5
    Student --> UC6
    Student --> UC7
    Student --> UC8
    Student --> UC9
    Student --> UC10
    Student --> UC11
    Student --> UC12
```

---

## 👨‍🏫 USE CASE CHI TIẾT - GIẢNG VIÊN

```mermaid
graph LR
    Lecturer((Giảng viên))
    
    subgraph "Quản lý Công ty"
        UC1[Đề xuất công ty mới]
        UC2[Xem công ty đã đề xuất]
    end
    
    subgraph "Quản lý Sinh viên"
        UC3[Xem danh sách sinh viên]
        UC4[Xem chi tiết sinh viên]
        UC5[Xem tiến độ sinh viên]
        UC6[Tìm kiếm sinh viên]
    end
    
    subgraph "Đánh giá"
        UC7[Chấm điểm sinh viên]
        UC8[Viết nhận xét]
        UC9[Cập nhật đánh giá]
    end
    
    subgraph "Quản lý Đợt báo cáo"
        UC10[Tạo đợt báo cáo]
        UC11[Xem báo cáo đã nộp]
        UC12[Chấm điểm báo cáo]
        UC13[Cập nhật đợt báo cáo]
        UC14[Xóa đợt báo cáo]
    end
    
    Lecturer --> UC1
    Lecturer --> UC2
    Lecturer --> UC3
    Lecturer --> UC4
    Lecturer --> UC5
    Lecturer --> UC6
    Lecturer --> UC7
    Lecturer --> UC8
    Lecturer --> UC9
    Lecturer --> UC10
    Lecturer --> UC11
    Lecturer --> UC12
    Lecturer --> UC13
    Lecturer --> UC14
```

---

## 🏢 USE CASE CHI TIẾT - CÔNG TY

```mermaid
graph LR
    Company((Công ty))
    
    subgraph "Quản lý Thông tin"
        UC1[Cập nhật thông tin công ty]
        UC2[Cập nhật số lượng nhận]
    end
    
    subgraph "Quản lý Đơn đăng ký"
        UC3[Xem đơn đăng ký]
        UC4[Lọc đơn theo trạng thái]
        UC5[Duyệt đơn]
        UC6[Từ chối đơn]
        UC7[Xem thông tin sinh viên]
    end
    
    subgraph "Đánh giá"
        UC8[Đánh giá thực tập sinh]
        UC9[Viết nhận xét]
        UC10[Cập nhật đánh giá]
    end
    
    subgraph "Quản lý Đợt báo cáo"
        UC11[Tạo đợt báo cáo]
        UC12[Xem báo cáo đã nộp]
        UC13[Chấm điểm báo cáo]
    end
    
    Company --> UC1
    Company --> UC2
    Company --> UC3
    Company --> UC4
    Company --> UC5
    Company --> UC6
    Company --> UC7
    Company --> UC8
    Company --> UC9
    Company --> UC10
    Company --> UC11
    Company --> UC12
    Company --> UC13
```

---

## 👨‍💼 USE CASE CHI TIẾT - ADMIN

```mermaid
graph TB
    Admin((Admin))
    
    subgraph "Quản lý Công ty"
        UC1[Xem công ty chờ duyệt]
        UC2[Duyệt công ty]
        UC3[Từ chối công ty]
        UC4[Quản lý tất cả công ty]
    end
    
    subgraph "Quản lý Kỳ thực tập"
        UC6[Tạo kỳ thực tập]
        UC7[Cập nhật kỳ]
        UC8[Xóa kỳ]
        UC9[Đóng/Mở kỳ]
        UC10[Phân công giảng viên]
    end
    
    subgraph "Quản lý Đơn đăng ký"
        UC11[Xem đơn chờ duyệt]
        UC12[Duyệt đơn cuối cùng]
        UC13[Từ chối đơn]
    end
    
    subgraph "Quản lý Người dùng"
        UC14[Quản lý sinh viên]
        UC15[Quản lý giảng viên]
        UC16[Cập nhật thông tin]
        UC17[Xóa người dùng]
    end
    
    subgraph "Thống kê và Báo cáo"
        UC18[Xem thống kê tổng quan]
        UC19[Lọc theo kỳ/công ty]
        UC20[Xuất bảng điểm Excel]
        UC21[Xuất thống kê đăng ký]
        UC22[Xuất thống kê đánh giá]
    end
    
    Admin --> UC1
    Admin --> UC2
    Admin --> UC3
    Admin --> UC4
    Admin --> UC6
    Admin --> UC7
    Admin --> UC8
    Admin --> UC9
    Admin --> UC10
    Admin --> UC11
    Admin --> UC12
    Admin --> UC13
    Admin --> UC14
    Admin --> UC15
    Admin --> UC16
    Admin --> UC17
    Admin --> UC18
    Admin --> UC19
    Admin --> UC20
    Admin --> UC21
    Admin --> UC22
```

---

## 🔄 SƠ ĐỒ LUỒNG NGHIỆP VỤ CHÍNH

### Luồng đăng ký và phê duyệt thực tập

```mermaid
sequenceDiagram
    participant S as Sinh viên
    participant Sys as Hệ thống
    participant C as Công ty
    participant A as Admin
    
    S->>Sys: Đăng ký đợt thực tập
    Sys->>Sys: Tạo đơn (PENDING)
    Sys-->>S: Thông báo thành công
    
    C->>Sys: Xem đơn đăng ký
    Sys-->>C: Danh sách đơn PENDING
    C->>Sys: Duyệt đơn
    Sys->>Sys: Cập nhật trạng thái (APPROVED)
    Sys-->>C: Thông báo thành công
    
    A->>Sys: Xem đơn chờ duyệt
    Sys-->>A: Danh sách đơn APPROVED
    A->>Sys: Duyệt cuối cùng
    Sys->>Sys: Xác nhận đơn
    Sys-->>A: Thông báo thành công
    Sys-->>S: Thông báo đơn được duyệt
```

### Luồng nộp và chấm báo cáo

```mermaid
sequenceDiagram
    participant L as Giảng viên
    participant Sys as Hệ thống
    participant S as Sinh viên
    
    L->>Sys: Tạo đợt báo cáo
    Sys->>Sys: Lưu đợt báo cáo
    Sys-->>L: Thông báo thành công
    Sys-->>S: Hiển thị đợt báo cáo mới
    
    S->>Sys: Nộp báo cáo
    Sys->>Sys: Lưu file và thông tin
    Sys-->>S: Thông báo thành công
    
    L->>Sys: Xem báo cáo đã nộp
    Sys-->>L: Danh sách báo cáo
    L->>Sys: Tải file báo cáo
    Sys-->>L: File báo cáo
    L->>Sys: Chấm điểm
    Sys->>Sys: Lưu điểm
    Sys-->>L: Thông báo thành công
    Sys-->>S: Cập nhật điểm báo cáo
```

### Luồng đánh giá sinh viên

```mermaid
sequenceDiagram
    participant S as Sinh viên
    participant Sys as Hệ thống
    participant C as Công ty
    participant L as Giảng viên
    
    Note over S,L: Sinh viên hoàn thành thực tập
    
    C->>Sys: Đánh giá sinh viên
    Sys->>Sys: Lưu đánh giá (COMPANY)
    Sys-->>C: Thông báo thành công
    
    L->>Sys: Chấm điểm sinh viên
    Sys->>Sys: Lưu đánh giá (LECTURER)
    Sys-->>L: Thông báo thành công
    
    S->>Sys: Xem kết quả
    Sys-->>S: Hiển thị đánh giá từ Công ty và Giảng viên
```

---

## 📊 MA TRẬN CHỨC NĂNG THEO VAI TRÒ

| Chức năng | Sinh viên | Giảng viên | Công ty | Admin |
|-----------|:---------:|:----------:|:-------:|:-----:|
| Đăng nhập Google OAuth2 | ✅ | ✅ | ✅ | ✅ |
| Quản lý hồ sơ cá nhân | ✅ | ✅ | ✅ | ✅ |
| Đăng ký đợt thực tập | ✅ | ❌ | ❌ | ❌ |
| Tra cứu công ty | ✅ | ✅ | ❌ | ✅ |
| Quản lý tiến độ | ✅ | ❌ | ❌ | ❌ |
| Nộp báo cáo | ✅ | ❌ | ❌ | ❌ |
| Xem đánh giá | ✅ | ❌ | ❌ | ✅ |
| Đề xuất công ty | ❌ | ✅ | ❌ | ❌ |
| Theo dõi sinh viên | ❌ | ✅ | ✅ | ✅ |
| Chấm điểm sinh viên | ❌ | ✅ | ❌ | ❌ |
| Đánh giá thực tập sinh | ❌ | ❌ | ✅ | ❌ |
| Duyệt đơn đăng ký | ❌ | ❌ | ✅ | ✅ |
| Quản lý đợt báo cáo | ❌ | ✅ | ✅ | ❌ |
| Chấm điểm báo cáo | ❌ | ✅ | ✅ | ❌ |
| Duyệt công ty | ❌ | ❌ | ❌ | ✅ |
| Quản lý kỳ thực tập | ❌ | ❌ | ❌ | ✅ |
| Phân công giảng viên | ❌ | ❌ | ❌ | ✅ |
| Quản lý người dùng | ❌ | ❌ | ❌ | ✅ |
| Thống kê và báo cáo | ❌ | ❌ | ❌ | ✅ |
| Xuất Excel | ❌ | ❌ | ❌ | ✅ |

---

## 🔐 MA TRẬN QUYỀN TRUY CẬP

| Đối tượng | Sinh viên | Giảng viên | Công ty | Admin |
|-----------|:---------:|:----------:|:-------:|:-----:|
| **Thông tin cá nhân** |
| - Xem | Của mình | Của mình | Của mình | Tất cả |
| - Sửa | Của mình | Của mình | Của mình | Tất cả |
| - Xóa | ❌ | ❌ | ❌ | Tất cả |
| **Đơn đăng ký** |
| - Tạo | ✅ | ❌ | ❌ | ❌ |
| - Xem | Của mình | Sinh viên phụ trách | Đơn gửi đến | Tất cả |
| - Duyệt | ❌ | ❌ | ✅ | ✅ |
| **Báo cáo** |
| - Nộp | ✅ | ❌ | ❌ | ❌ |
| - Xem | Của mình | Sinh viên phụ trách | Sinh viên của công ty | Tất cả |
| - Chấm điểm | ❌ | ✅ | ✅ | ❌ |
| **Đánh giá** |
| - Tạo | ❌ | ✅ | ✅ | ❌ |
| - Xem | Của mình | Sinh viên phụ trách | Sinh viên của công ty | Tất cả |
| - Sửa | ❌ | ✅ | ✅ | ❌ |
| **Kỳ thực tập** |
| - Tạo | ❌ | ❌ | ❌ | ✅ |
| - Xem | Đang mở | Được phân công | Có sinh viên | Tất cả |
| - Sửa | ❌ | ❌ | ❌ | ✅ |
| - Xóa | ❌ | ❌ | ❌ | ✅ |

---

## 📝 CHI TIẾT USE CASE

### UC1: Đăng ký đợt thực tập

**Actor**: Sinh viên

**Mô tả**: Sinh viên đăng ký tham gia một đợt thực tập tại công ty

**Tiền điều kiện**:
- Sinh viên đã đăng nhập
- Có đợt thực tập đang mở
- Có công ty đã được duyệt

**Luồng chính**:
1. Sinh viên truy cập trang "Đợt thực tập"
2. Hệ thống hiển thị danh sách đợt thực tập đang mở
3. Sinh viên chọn đợt thực tập
4. Hệ thống hiển thị danh sách công ty đã được duyệt
5. Sinh viên chọn công ty
6. Sinh viên nhập ghi chú (tùy chọn)
7. Sinh viên xác nhận đăng ký
8. Hệ thống tạo đơn đăng ký với trạng thái PENDING
9. Hệ thống thông báo thành công

**Luồng thay thế**:
- 4a. Không có công ty nào được duyệt → Thông báo "Chưa có công ty khả dụng"
- 8a. Sinh viên đã đăng ký đợt này → Thông báo lỗi

**Hậu điều kiện**:
- Đơn đăng ký được tạo với trạng thái PENDING
- Công ty và Admin có thể xem đơn

---

### UC2: Chấm điểm sinh viên

**Actor**: Giảng viên

**Mô tả**: Giảng viên đánh giá và chấm điểm sinh viên thực tập

**Tiền điều kiện**:
- Giảng viên đã đăng nhập
- Sinh viên đã được phân công cho giảng viên
- Sinh viên đã hoàn thành thực tập

**Luồng chính**:
1. Giảng viên truy cập "Danh sách sinh viên"
2. Hệ thống hiển thị sinh viên được phân công
3. Giảng viên chọn sinh viên cần đánh giá
4. Giảng viên click "Đánh giá"
5. Hệ thống hiển thị form đánh giá
6. Giảng viên nhập điểm và nhận xét
7. Giảng viên xác nhận
8. Hệ thống lưu đánh giá
9. Hệ thống thông báo thành công

**Hậu điều kiện**:
- Đánh giá được lưu với loại LECTURER
- Sinh viên có thể xem đánh giá

---

### UC3: Duyệt đơn đăng ký

**Actor**: Công ty

**Mô tả**: Công ty xem xét và phê duyệt đơn đăng ký thực tập

**Tiền điều kiện**:
- Công ty đã đăng nhập và được duyệt
- Có đơn đăng ký với trạng thái PENDING

**Luồng chính**:
1. Công ty truy cập "Đơn đăng ký"
2. Hệ thống hiển thị danh sách đơn
3. Công ty lọc đơn PENDING
4. Công ty xem thông tin sinh viên
5. Công ty click "Duyệt" hoặc "Từ chối"
6. Hệ thống cập nhật trạng thái
7. Hệ thống thông báo thành công

**Hậu điều kiện**:
- Trạng thái đơn: APPROVED hoặc REJECTED
- Admin có thể duyệt cuối (nếu APPROVED)

---

### UC4: Xuất báo cáo Excel

**Actor**: Admin

**Mô tả**: Admin xuất báo cáo thống kê dưới dạng Excel

**Tiền điều kiện**:
- Admin đã đăng nhập
- Có dữ liệu để xuất

**Luồng chính**:
1. Admin truy cập "Thống kê"
2. Admin chọn loại báo cáo
3. Admin chọn bộ lọc (tùy chọn)
4. Admin click "Xuất Excel"
5. Hệ thống tạo file Excel
6. Hệ thống tải file về máy

**Hậu điều kiện**:
- File Excel được tải về với dữ liệu đã lọc

---

## 📌 GHI CHÚ

### Trạng thái đơn đăng ký:
- **PENDING**: Chờ công ty duyệt
- **APPROVED**: Công ty đã duyệt, chờ admin
- **REJECTED**: Bị từ chối

### Loại đánh giá:
- **COMPANY**: Đánh giá từ công ty
- **LECTURER**: Đánh giá từ giảng viên

### Trạng thái công ty:
- **PENDING**: Chờ admin duyệt
- **APPROVED**: Đã được duyệt
- **REJECTED**: Bị từ chối
