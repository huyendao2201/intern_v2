# 📊 SƠ ĐỒ ACTIVITY ĐƠN GIẢN

> Các sơ đồ hoạt động ngắn gọn, dễ hiểu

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
flowchart TD
    Start([Bắt đầu]) --> A[Truy cập trang chủ]
    A --> B[Nhấn 'Đăng nhập Google']
    B --> C[Nhập email và mật khẩu]
    C --> D{Xác thực thành công?}
    
    D -->|Không| E[Hiển thị lỗi]
    E --> End1([Kết thúc])
    
    D -->|Có| F{Đã có tài khoản?}
    
    F -->|Không| G[Chọn vai trò]
    G --> H[Điền thông tin cá nhân]
    H --> I[Lưu thông tin]
    I --> J[Hiển thị Dashboard]
    
    F -->|Có| J
    
    J --> End2([Kết thúc])
```

---

## 2. SINH VIÊN ĐĂNG KÝ THỰC TẬP

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào menu 'Đợt thực tập']
    A --> B[Xem danh sách kỳ]
    B --> C[Chọn kỳ thực tập]
    C --> D[Xem danh sách công ty]
    D --> E[Chọn công ty]
    E --> F[Điền ghi chú]
    F --> G[Upload CV]
    G --> H[Nhấn 'Gửi đăng ký']
    
    H --> I{Hồ sơ đầy đủ?}
    I -->|Không| J[Hiển thị lỗi]
    J --> End1([Kết thúc])
    
    I -->|Có| K{Công ty còn chỗ?}
    K -->|Không| L[Thông báo hết chỗ]
    L --> End2([Kết thúc])
    
    K -->|Có| M[Lưu đơn đăng ký]
    M --> N[Thông báo thành công]
    N --> End3([Kết thúc])
```

---

## 3. CÔNG TY DUYỆT ĐƠN

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào menu 'Đơn đăng ký']
    A --> B[Xem danh sách đơn]
    B --> C[Chọn đơn cần xem]
    C --> D[Xem thông tin sinh viên]
    D --> E[Xem CV và ghi chú]
    
    E --> F{Quyết định}
    
    F -->|Duyệt| G[Nhấn 'Duyệt đơn']
    G --> H[Cập nhật trạng thái APPROVED]
    H --> I[Gửi thông báo cho Admin]
    I --> End1([Kết thúc])
    
    F -->|Từ chối| J[Nhấn 'Từ chối']
    J --> K[Nhập lý do từ chối]
    K --> L[Cập nhật trạng thái REJECTED]
    L --> M[Gửi thông báo cho sinh viên]
    M --> End2([Kết thúc])
```

---

## 4. ADMIN PHÊ DUYỆT

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào 'Duyệt đơn đăng ký']
    A --> B[Xem đơn công ty đã duyệt]
    B --> C[Chọn đơn cần xem]
    C --> D[Xem chi tiết đơn]
    D --> E[Kiểm tra điều kiện]
    
    E --> F{Quyết định}
    
    F -->|Phê duyệt| G[Nhấn 'Phê duyệt cuối']
    G --> H[Cập nhật trạng thái]
    H --> I[Phân công giảng viên]
    I --> J[Gửi thông báo]
    J --> End1([Kết thúc])
    
    F -->|Từ chối| K[Nhấn 'Từ chối']
    K --> L[Nhập lý do]
    L --> M[Cập nhật trạng thái REJECTED]
    M --> N[Gửi thông báo]
    N --> End2([Kết thúc])
```

---

## 5. SINH VIÊN NỘP TIẾN ĐỘ

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào 'Tiến độ thực tập']
    A --> B[Xem timeline hiện tại]
    B --> C[Nhấn 'Thêm tiến độ']
    C --> D[Chọn tuần thực tập]
    D --> E[Nhập nội dung công việc]
    E --> F[Mô tả kết quả]
    F --> G{Có file đính kèm?}
    
    G -->|Có| H[Upload file minh chứng]
    H --> I[Nhấn 'Lưu tiến độ']
    
    G -->|Không| I
    
    I --> J{Tuần này đã có?}
    
    J -->|Có| K[Cập nhật tiến độ cũ]
    K --> L[Lưu vào database]
    
    J -->|Không| M[Tạo tiến độ mới]
    M --> L
    
    L --> N[Thông báo thành công]
    N --> End([Kết thúc])
```

---

## 6. GIẢNG VIÊN PHẢN HỒI

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào 'Sinh viên của tôi']
    A --> B[Xem danh sách sinh viên]
    B --> C[Chọn sinh viên]
    C --> D[Xem timeline tiến độ]
    D --> E[Chọn tuần cần phản hồi]
    E --> F[Xem chi tiết công việc]
    F --> G{Có file?}
    
    G -->|Có| H[Tải xuống file]
    H --> I[Đọc và đánh giá]
    
    G -->|Không| I
    
    I --> J[Nhấn 'Phản hồi']
    J --> K[Nhập nhận xét]
    K --> L[Đưa ra góp ý]
    L --> M[Nhấn 'Gửi phản hồi']
    M --> N[Lưu nhận xét]
    N --> O[Gửi thông báo cho sinh viên]
    O --> End([Kết thúc])
```

---

## 7. SINH VIÊN NỘP BÁO CÁO

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào menu 'Báo cáo']
    A --> B[Xem đợt báo cáo]
    B --> C[Chọn đợt cần nộp]
    C --> D[Nhập tiêu đề báo cáo]
    D --> E[Nhập tóm tắt]
    E --> F[Chọn file PDF/Word]
    
    F --> G{File hợp lệ?}
    G -->|Không| H[Thông báo lỗi]
    H --> End1([Kết thúc])
    
    G -->|Có| I[Nhấn 'Nộp báo cáo']
    I --> J{Còn hạn?}
    
    J -->|Không| K[Thông báo quá hạn]
    K --> End2([Kết thúc])
    
    J -->|Có| L[Lưu file báo cáo]
    L --> M[Lưu thông tin báo cáo]
    M --> N[Thông báo đã nộp]
    N --> End3([Kết thúc])
```

---

## 8. GIẢNG VIÊN CHẤM ĐIỂM

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào 'Chấm báo cáo']
    A --> B[Xem danh sách báo cáo]
    B --> C[Chọn báo cáo cần chấm]
    C --> D[Xem thông tin báo cáo]
    D --> E[Tải xuống file]
    E --> F[Đọc và đánh giá]
    F --> G[Nhấn 'Chấm điểm']
    G --> H[Nhập điểm 0-10]
    H --> I[Nhập nhận xét]
    I --> J[Nhấn 'Lưu điểm']
    
    J --> K{Điểm hợp lệ?}
    K -->|Không| L[Thông báo lỗi]
    L --> H
    
    K -->|Có| M[Lưu điểm và nhận xét]
    M --> N[Thông báo thành công]
    N --> End([Kết thúc])
```

---

## 9. CÔNG TY ĐÁNH GIÁ

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào 'Đánh giá sinh viên']
    A --> B[Xem danh sách sinh viên]
    B --> C[Chọn sinh viên]
    C --> D[Xem thông tin sinh viên]
    
    D --> E{Đã đánh giá?}
    E -->|Có| F[Hiển thị điểm cũ]
    E -->|Không| G[Hiển thị form trống]
    
    F --> H[Nhập điểm kỹ năng]
    G --> H
    
    H --> I[Nhập điểm thái độ]
    I --> J[Nhập điểm kết quả]
    J --> K[Nhập điểm tổng kết]
    K --> L[Nhập nhận xét]
    L --> M[Nhấn 'Lưu đánh giá']
    
    M --> N{Điểm hợp lệ?}
    N -->|Không| O[Thông báo lỗi]
    O --> H
    
    N -->|Có| P[Lưu đánh giá]
    P --> Q[Thông báo thành công]
    Q --> End([Kết thúc])
```

---

## 10. ADMIN TẠO KỲ THỰC TẬP

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào 'Quản lý kỳ thực tập']
    A --> B[Xem danh sách kỳ]
    B --> C[Nhấn 'Tạo kỳ mới']
    C --> D[Nhập tên kỳ]
    D --> E[Nhập mô tả]
    E --> F[Chọn ngày bắt đầu]
    F --> G[Chọn ngày kết thúc]
    G --> H[Chọn giảng viên phụ trách]
    H --> I[Nhấn 'Tạo kỳ']
    
    I --> J{Thông tin hợp lệ?}
    J -->|Không| K[Thông báo lỗi]
    K --> D
    
    J -->|Có| L[Lưu kỳ thực tập]
    L --> M[Thông báo đã tạo]
    M --> N[Cập nhật danh sách]
    N --> End([Kết thúc])
```

---

## 📊 ĐẶC ĐIỂM SƠ ĐỒ

### ✅ Ưu điểm:
- **Ngắn gọn** - Mỗi sơ đồ 10-20 bước
- **Rõ ràng** - Luồng chính dễ theo dõi
- **Đơn giản** - Không quá nhiều nhánh
- **Trực quan** - Dễ hiểu với người không chuyên

### 📐 Cấu trúc:
- **Start/End** - Hình oval (bắt đầu/kết thúc)
- **Action** - Hình chữ nhật (hành động)
- **Decision** - Hình thoi (quyết định)
- **Arrow** - Mũi tên (luồng thực hiện)

### 🎨 Màu sắc:
- **Xanh lá** - Start (bắt đầu)
- **Xanh dương** - Action (hành động)
- **Vàng** - Decision (quyết định)
- **Đỏ** - End/Error (kết thúc/lỗi)

---

## 💡 CÁCH ĐỌC SƠ ĐỒ

1. **Bắt đầu** từ node Start (oval xanh lá)
2. **Theo mũi tên** đi xuống
3. **Gặp Decision** (hình thoi) → Chọn nhánh Có/Không
4. **Kết thúc** tại node End (oval đỏ)

---

## 🔗 LIÊN KẾT

**Xem thêm:**
- [Sequence Diagrams Simple](./SEQUENCE_DIAGRAMS_SIMPLE.md) - Sơ đồ Sequence tương ứng
- [Student Diagrams](./STUDENT_DIAGRAMS.md) - Sơ đồ chi tiết sinh viên
- [Lecturer Diagrams](./LECTURER_DIAGRAMS.md) - Sơ đồ chi tiết giảng viên
- [Company Diagrams](./COMPANY_DIAGRAMS.md) - Sơ đồ chi tiết công ty

---

**Tất cả 10 sơ đồ Activity đơn giản, dễ hiểu!** 🎉
