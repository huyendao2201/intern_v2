# 📋 QUẢN LÝ ĐỢT BÁO CÁO THEO KỲ THỰC TẬP

## 🎯 Tổng quan

Hệ thống quản lý đợt báo cáo đã được thiết kế để **quản lý theo từng kỳ thực tập (InternshipPeriod)**, cho phép Giảng viên và Công ty tạo các đợt báo cáo riêng biệt cho từng đợt tốt nghiệp.

---

## 🏗️ Cấu trúc Database

### 1. InternshipPeriod (Kỳ thực tập)
```java
@Entity
public class InternshipPeriod {
    private Long id;
    private String name;                    // Tên kỳ: "Thực tập tốt nghiệp K2024"
    private LocalDate startDate;            // Ngày bắt đầu
    private LocalDate endDate;              // Ngày kết thúc
    private LocalDate registrationStart;    // Ngày mở đăng ký
    private LocalDate registrationEnd;      // Ngày đóng đăng ký
    private Boolean active;                 // Trạng thái kích hoạt
    
    @OneToMany(mappedBy = "period")
    private List<ReportPeriod> reportPeriods;  // Các đợt báo cáo thuộc kỳ này
}
```

### 2. ReportPeriod (Đợt báo cáo)
```java
@Entity
public class ReportPeriod {
    private Long id;
    
    @ManyToOne
    private InternshipPeriod period;        // ⭐ Thuộc kỳ thực tập nào
    
    private String name;                    // Tên đợt: "Báo cáo tuần 1"
    private Integer sequenceNumber;         // Số thứ tự: 1, 2, 3...
    private ReportType reportType;          // WEEKLY, FINAL, CONFIRMATION_LETTER
    private LocalDate submissionStart;      // Ngày bắt đầu nộp
    private LocalDate submissionEnd;        // Deadline nộp
    private String description;             // Mô tả
    private Boolean active;                 // Trạng thái
    
    @ManyToOne
    private Lecturer lecturer;              // Người tạo (nếu là GV)
    
    @ManyToOne
    private Company company;                // Người tạo (nếu là DN)
    
    @OneToMany(mappedBy = "reportPeriod")
    private List<Report> reports;           // Các báo cáo đã nộp
}
```

### 3. Report (Báo cáo sinh viên nộp)
```java
@Entity
public class Report {
    private Long id;
    
    @ManyToOne
    private Student student;
    
    @ManyToOne
    private ReportPeriod reportPeriod;      // ⭐ Thuộc đợt báo cáo nào
    
    private ReportType reportType;
    private String filePath;
    private String fileName;
    private ReportStatus status;
}
```

---

## 🔄 Luồng hoạt động

### Bước 1: Khoa tạo Kỳ thực tập
```
Admin → Quản lý kỳ thực tập → Tạo kỳ mới
- Tên: "Thực tập tốt nghiệp K2024"
- Thời gian: 01/01/2024 - 30/06/2024
- Chỉ định Giảng viên phụ trách
```

### Bước 2: Giảng viên tạo Đợt báo cáo cho kỳ
```
Giảng viên → Quản lý đợt báo cáo → Tạo đợt mới
- Chọn kỳ thực tập: "Thực tập tốt nghiệp K2024"
- Tên đợt: "Báo cáo tuần 1"
- Số thứ tự: 1
- Loại: Báo cáo tuần
- Thời gian nộp: 01/01/2024 - 07/01/2024
```

### Bước 3: Công ty tạo Đợt báo cáo cho kỳ
```
Công ty → Quản lý đợt báo cáo → Tạo đợt mới
- Chọn kỳ thực tập: "Thực tập tốt nghiệp K2024"
- Tên đợt: "Báo cáo đánh giá tháng 1"
- Số thứ tự: 1
- Loại: Báo cáo tuần
- Thời gian nộp: 25/01/2024 - 31/01/2024
```

### Bước 4: Sinh viên nộp báo cáo theo đợt
```
Sinh viên → Nộp báo cáo → Chọn đợt báo cáo
- Hệ thống hiển thị các đợt báo cáo đang mở
- Sinh viên chọn đợt và upload file
- File được lưu với thông tin đợt báo cáo
```

---

## 💡 Tính năng chính

### 🎓 Giảng viên

#### 1. Tạo đợt báo cáo theo kỳ
- **URL**: `/lecturer/report-periods`
- **Chức năng**:
  - Chọn kỳ thực tập (chỉ hiển thị các kỳ mà GV được chỉ định)
  - Nhập thông tin đợt báo cáo
  - Đặt thời gian nộp
  - Kích hoạt/tắt đợt

#### 2. Xem danh sách đợt báo cáo
- **Hiển thị**: Tất cả đợt báo cáo thuộc các kỳ mà GV phụ trách
- **Nhóm theo**: Kỳ thực tập
- **Sắp xếp**: Theo thời gian và số thứ tự

#### 3. Quản lý đợt báo cáo
- Sửa thông tin đợt
- Xóa đợt báo cáo
- Xem sinh viên đã nộp

### 🏢 Công ty

#### 1. Tạo đợt báo cáo theo kỳ
- **URL**: `/company/report-periods`
- **Chức năng**:
  - Chọn kỳ thực tập (hiển thị các kỳ có sinh viên của công ty)
  - Tạo đợt báo cáo riêng cho sinh viên của công ty
  - Đặt deadline nộp

#### 2. Lọc đợt báo cáo theo kỳ
- **Bộ lọc**: Dropdown chọn kỳ thực tập
- **Hiển thị**: Chỉ các đợt báo cáo của kỳ được chọn
- **Xóa bộ lọc**: Hiển thị tất cả

#### 3. Xem chi tiết đợt báo cáo
- **URL**: `/company/report-periods/{id}/reports`
- **Hiển thị**: Danh sách sinh viên và báo cáo đã nộp

### 🧑‍🎓 Sinh viên

#### 1. Nộp báo cáo theo đợt
- **URL**: `/student/upload-report`
- **Chức năng**:
  - Xem các đợt báo cáo đang mở (active = true)
  - Chọn đợt báo cáo phù hợp với kỳ thực tập của mình
  - Upload file báo cáo
  - Hệ thống tự động gắn với đợt báo cáo

#### 2. Xem lịch sử nộp báo cáo
- Xem các báo cáo đã nộp
- Nhóm theo đợt báo cáo
- Hiển thị trạng thái duyệt

---

## 🔍 Query quan trọng

### 1. Lấy đợt báo cáo theo kỳ thực tập
```java
// Repository
List<ReportPeriod> findByPeriod(InternshipPeriod period);
List<ReportPeriod> findByPeriodAndActive(InternshipPeriod period, Boolean active);
```

### 2. Lấy đợt báo cáo của Giảng viên
```java
// Service
public List<ReportPeriod> getMyReportPeriods() {
    Lecturer lecturer = getCurrentLecturer();
    // Lấy các kỳ thực tập mà GV được chỉ định
    List<InternshipPeriod> assignedPeriods = periodRepository.findByLecturerWithJoins(lecturer);
    // Lấy tất cả đợt báo cáo thuộc các kỳ đó
    return reportPeriodRepository.findByPeriodsWithJoins(assignedPeriods);
}
```

### 3. Lấy đợt báo cáo của Công ty
```java
// Service
public List<ReportPeriod> getMyReportPeriods() {
    Company company = getCurrentCompany();
    // Lấy các đợt báo cáo do công ty tạo
    return reportPeriodRepository.findByCompanyWithJoins(company);
}
```

### 4. Lấy sinh viên theo kỳ thực tập
```java
// Service
public List<Student> getStudentsByPeriod(Long periodId) {
    InternshipPeriod period = periodRepository.findById(periodId);
    // Lấy các đăng ký đã duyệt của kỳ này
    List<InternshipRegistration> registrations = 
        registrationRepository.findByPeriodAndStatus(period, APPROVED);
    // Trích xuất danh sách sinh viên
    return registrations.stream()
        .map(InternshipRegistration::getStudent)
        .distinct()
        .collect(Collectors.toList());
}
```

---

## 📊 Ví dụ thực tế

### Kỳ thực tập: "Thực tập tốt nghiệp K2024"
**Thời gian**: 01/01/2024 - 30/06/2024

#### Đợt báo cáo của Giảng viên:
1. **Đợt 1**: Báo cáo tuần 1 (01/01 - 07/01)
2. **Đợt 2**: Báo cáo tuần 2 (08/01 - 14/01)
3. **Đợt 3**: Báo cáo giữa kỳ (15/01 - 31/01)
4. **Đợt 4**: Báo cáo cuối kỳ (01/06 - 30/06)

#### Đợt báo cáo của Công ty ABC:
1. **Đợt 1**: Đánh giá tháng 1 (25/01 - 31/01)
2. **Đợt 2**: Đánh giá tháng 2 (25/02 - 28/02)
3. **Đợt 3**: Đánh giá cuối kỳ (20/06 - 30/06)

#### Sinh viên Nguyễn Văn A:
- Đăng ký kỳ: "Thực tập tốt nghiệp K2024"
- Công ty: ABC
- Giảng viên: TS. Nguyễn Văn B

**Các đợt báo cáo sinh viên phải nộp**:
- ✅ Báo cáo tuần 1 (GV) - Đã nộp
- ✅ Báo cáo tuần 2 (GV) - Đã nộp
- ⏳ Báo cáo giữa kỳ (GV) - Chưa nộp
- ✅ Đánh giá tháng 1 (Công ty) - Đã nộp
- ⏳ Đánh giá tháng 2 (Công ty) - Chưa nộp

---

## ✅ Ưu điểm của thiết kế này

### 1. Quản lý rõ ràng theo kỳ
- Mỗi đợt báo cáo gắn với một kỳ thực tập cụ thể
- Dễ dàng phân biệt các đợt của các kỳ khác nhau
- Tránh nhầm lẫn khi có nhiều kỳ thực tập đồng thời

### 2. Linh hoạt cho từng vai trò
- Giảng viên tạo đợt cho kỳ mình phụ trách
- Công ty tạo đợt cho sinh viên của mình
- Sinh viên chỉ thấy đợt của kỳ mình đăng ký

### 3. Theo dõi tiến độ chính xác
- Biết sinh viên nộp đúng đợt nào
- Thống kê theo kỳ và theo đợt
- Báo cáo chi tiết cho từng kỳ thực tập

### 4. Dễ mở rộng
- Có thể thêm nhiều loại đợt báo cáo
- Hỗ trợ nhiều kỳ thực tập đồng thời
- Tích hợp dễ dàng với các module khác

---

## 🎨 Giao diện

### Giảng viên - Tạo đợt báo cáo
```
┌─────────────────────────────────────────┐
│ Tạo đợt báo cáo mới                     │
├─────────────────────────────────────────┤
│ Chọn đợt thực tập: [Dropdown]           │
│   - Thực tập K2024 (01/01 - 30/06)     │
│   - Thực tập K2023 (01/07 - 31/12)     │
│                                         │
│ Tên đợt: [________________]            │
│ Số thứ tự: [___]                       │
│ Loại báo cáo: [Dropdown]               │
│ Ngày bắt đầu: [Date]                   │
│ Ngày kết thúc: [Date]                  │
│ Mô tả: [___________________]           │
│                                         │
│ [✓] Kích hoạt đợt báo cáo              │
│                                         │
│ [Tạo đợt báo cáo] [Làm mới]            │
└─────────────────────────────────────────┘
```

### Công ty - Danh sách đợt báo cáo
```
┌─────────────────────────────────────────┐
│ Lọc theo đợt thực tập: [Dropdown] [X]   │
└─────────────────────────────────────────┘

┌──────────────────────────────────────────────────────────┐
│ Đợt thực tập │ Tên đợt │ Số TT │ Loại │ Thời gian │ Thao tác │
├──────────────────────────────────────────────────────────┤
│ K2024        │ Tuần 1  │ Đợt 1 │ Tuần │ 01-07/01  │ [Chi tiết] │
│ K2024        │ Tuần 2  │ Đợt 2 │ Tuần │ 08-14/01  │ [Chi tiết] │
│ K2023        │ Cuối kỳ │ Đợt 5 │ Final│ 01-31/12  │ [Chi tiết] │
└──────────────────────────────────────────────────────────┘
```

---

## 🔧 API Endpoints

### Giảng viên
```
GET  /lecturer/report-periods              - Xem danh sách đợt
POST /lecturer/report-periods              - Tạo đợt mới
POST /lecturer/report-periods/{id}/update  - Cập nhật đợt
POST /lecturer/report-periods/{id}/delete  - Xóa đợt
```

### Công ty
```
GET  /company/report-periods                  - Xem danh sách đợt
GET  /company/report-periods?periodId={id}    - Lọc theo kỳ
POST /company/report-periods                  - Tạo đợt mới
GET  /company/report-periods/{id}/reports     - Xem chi tiết đợt
POST /company/report-periods/{id}/update      - Cập nhật đợt
POST /company/report-periods/{id}/delete      - Xóa đợt
```

### Sinh viên
```
GET  /student/upload-report                   - Xem đợt và nộp báo cáo
POST /student/upload-report                   - Nộp báo cáo
GET  /student/reports                         - Xem lịch sử nộp
```

---

## 📝 Kết luận

Hệ thống quản lý đợt báo cáo đã được thiết kế và triển khai hoàn chỉnh với các tính năng:

✅ **Quản lý theo kỳ thực tập**: Mỗi đợt báo cáo gắn với một kỳ cụ thể  
✅ **Phân quyền rõ ràng**: Giảng viên và Công ty quản lý riêng biệt  
✅ **Lọc và tìm kiếm**: Dễ dàng tìm đợt theo kỳ thực tập  
✅ **Theo dõi tiến độ**: Biết sinh viên nộp đúng đợt, đúng kỳ  
✅ **Giao diện thân thiện**: Dễ sử dụng, trực quan  

Sinh viên sẽ nộp file báo cáo theo đúng đợt được tạo bởi Giảng viên hoặc Công ty, và mỗi đợt đều thuộc về một kỳ thực tập cụ thể.
