# SƠ ĐỒ ACTIVITY VÀ SEQUENCE - ADMIN (PHẦN 2)

## 📋 MỤC LỤC PHẦN 2
1. [Duyệt đơn đăng ký sinh viên](#1-duyệt-đơn-đăng-ký-sinh-viên)
2. [Quản lý người dùng](#2-quản-lý-người-dùng)
3. [Thống kê và báo cáo](#3-thống-kê-và-báo-cáo)
4. [Xuất báo cáo Excel](#4-xuất-báo-cáo-excel)

---

## 1. DUYỆT ĐƠN ĐĂNG KÝ SINH VIÊN

### Activity Diagram - Duyệt đơn đăng ký cuối cùng

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào menu 'Đơn đăng ký']
    A --> B[Chọn kỳ thực tập]
    B --> C[Load đơn đã được công ty duyệt]
    C --> D{Có đơn chờ duyệt?}
    
    D -->|Không| E[Hiển thị: Không có đơn nào]
    E --> End1([Kết thúc])
    
    D -->|Có| F[Hiển thị danh sách đơn APPROVED]
    F --> G[Lọc theo công ty/sinh viên]
    G --> H[Chọn đơn cần xem]
    H --> I[Xem thông tin sinh viên]
    I --> J[Xem thông tin công ty]
    J --> K[Xem trạng thái duyệt của công ty]
    K --> L{Quyết định}
    
    L -->|Phê duyệt| M{companyApproved = true?}
    M -->|Không| N[Hiển thị lỗi: Công ty chưa duyệt]
    N --> End2([Kết thúc])
    
    M -->|Có| O[Click 'Phê duyệt cuối']
    O --> P[Hiển thị xác nhận]
    P --> Q{Xác nhận?}
    Q -->|Không| End3([Kết thúc])
    
    Q -->|Có| R[Set adminApproved = true]
    R --> S[Lưu vào database]
    S --> T[Gửi thông báo cho sinh viên]
    T --> U[Hiển thị thông báo thành công]
    U --> V[Reload danh sách]
    V --> End4([Kết thúc])
    
    L -->|Từ chối| W[Click 'Từ chối']
    W --> X[Hiển thị xác nhận]
    X --> Y{Xác nhận?}
    Y -->|Không| End5([Kết thúc])
    
    Y -->|Có| Z[Update status = REJECTED]
    Z --> AA[Set adminApproved = false]
    AA --> AB[Lưu vào database]
    AB --> AC[Gửi thông báo cho sinh viên]
    AC --> AD[Hiển thị thông báo]
    AD --> AE[Reload danh sách]
    AE --> End6([Kết thúc])
```

### Sequence Diagram - Duyệt đơn đăng ký

```mermaid
sequenceDiagram
    actor Admin as Quản trị viên
    participant Browser
    participant Controller as AdminController
    participant Service as AdminService
    participant RegRepo as RegistrationRepository
    participant PeriodRepo as InternshipPeriodRepository
    participant DB as Database
    
    Note over Admin,DB: Xem danh sách đơn chờ duyệt
    
    Admin->>Browser: Vào /admin/registrations
    Browser->>Controller: GET /admin/registrations
    
    Controller->>Service: getAllRegistrations(periodId, status)
    
    alt Lọc theo kỳ
        Service->>PeriodRepo: findById(periodId)
        PeriodRepo->>DB: SELECT period
        DB->>PeriodRepo: Return period
        Service->>RegRepo: findByPeriod(period)
    else Tất cả
        Service->>RegRepo: findAll()
    end
    
    RegRepo->>DB: SELECT * FROM registrations WHERE ...
    DB->>RegRepo: Return registrations
    RegRepo->>Service: List<Registration>
    
    Service->>Controller: Return registrations with details
    Controller->>Browser: Render registrations.html
    Browser->>Admin: Hiển thị danh sách đơn
    
    Note over Admin,DB: Phê duyệt cuối cùng
    
    Admin->>Browser: Click "Phê duyệt" đơn
    Browser->>Controller: POST /admin/approve-registration/{id}
    
    Controller->>Service: approveRegistration(registrationId)
    Service->>RegRepo: findById(registrationId)
    RegRepo->>DB: SELECT * FROM registrations WHERE id=?
    DB->>RegRepo: Return registration
    
    Service->>Service: Validate: companyApproved == true
    Service->>Service: Validate: status == APPROVED
    
    Service->>Service: Update registration
    Note over Service: adminApproved = true<br/>Keep status = APPROVED
    
    Service->>RegRepo: save(registration)
    RegRepo->>DB: UPDATE registrations SET admin_approved=true
    DB->>RegRepo: Updated
    
    Service->>Controller: Success
    Controller->>Browser: Redirect /admin/registrations?success
    Browser->>Admin: Hiển thị thông báo thành công
    
    Note over Admin,DB: Từ chối đơn
    
    Admin->>Browser: Click "Từ chối"
    Browser->>Controller: POST /admin/reject-registration/{id}
    
    Controller->>Service: rejectRegistration(registrationId)
    Service->>RegRepo: findById(registrationId)
    RegRepo->>DB: SELECT registration
    DB->>RegRepo: Return registration
    
    Service->>Service: Update registration
    Note over Service: status = REJECTED<br/>adminApproved = false
    
    Service->>RegRepo: save(registration)
    RegRepo->>DB: UPDATE registrations
    DB->>RegRepo: Updated
    
    Service->>Controller: Success
    Controller->>Browser: Redirect với success
    Browser->>Admin: Thông báo từ chối thành công
```

---

## 2. QUẢN LÝ NGƯỜI DÙNG

### Activity Diagram - Quản lý sinh viên

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào menu 'Quản lý sinh viên']
    A --> B[Load danh sách sinh viên]
    B --> C[Hiển thị tất cả sinh viên]
    C --> D{Tìm kiếm/Lọc?}
    
    D -->|Có| E[Nhập từ khóa tìm kiếm]
    E --> F[Tìm theo tên/MSSV/lớp]
    F --> G[Hiển thị kết quả]
    
    D -->|Không| G
    
    G --> H{Chọn hành động}
    
    H -->|Xem chi tiết| I[Click vào sinh viên]
    I --> J[Hiển thị thông tin đầy đủ]
    J --> K[Hiển thị lịch sử đăng ký]
    K --> L[Hiển thị tiến độ thực tập]
    L --> M[Hiển thị đánh giá]
    M --> End1([Kết thúc])
    
    H -->|Chỉnh sửa| N[Click 'Sửa']
    N --> O[Hiển thị form chỉnh sửa]
    O --> P[Sửa thông tin cần thiết]
    P --> Q[Click 'Cập nhật']
    Q --> R{Validation OK?}
    R -->|Không| S[Hiển thị lỗi]
    S --> O
    R -->|Có| T[Update Student]
    T --> U[Lưu vào database]
    U --> V[Thông báo thành công]
    V --> End2([Kết thúc])
    
    H -->|Xóa| W[Click 'Xóa']
    W --> X{Có dữ liệu liên quan?}
    X -->|Có| Y[Hiển thị lỗi: Không thể xóa]
    Y --> End3([Kết thúc])
    X -->|Không| Z[Hiển thị xác nhận]
    Z --> AA{Xác nhận?}
    AA -->|Không| End4([Kết thúc])
    AA -->|Có| AB[Xóa Student và User]
    AB --> AC[Delete từ database]
    AC --> AD[Thông báo thành công]
    AD --> End5([Kết thúc])
```

### Sequence Diagram - Quản lý người dùng

```mermaid
sequenceDiagram
    actor Admin as Quản trị viên
    participant Browser
    participant Controller as AdminController
    participant Service as AdminService
    participant StudentRepo as StudentRepository
    participant LecturerRepo as LecturerRepository
    participant CompanyRepo as CompanyRepository
    participant UserRepo as UserRepository
    participant DB as Database
    
    Note over Admin,DB: Xem danh sách sinh viên
    
    Admin->>Browser: Vào /admin/students
    Browser->>Controller: GET /admin/students
    
    Controller->>Service: getAllStudents(search)
    Service->>StudentRepo: findAll() or search(keyword)
    StudentRepo->>DB: SELECT * FROM students WHERE ...
    DB->>StudentRepo: Return students
    StudentRepo->>Service: List<Student>
    
    Service->>Controller: Return students with user info
    Controller->>Browser: Render students.html
    Browser->>Admin: Hiển thị danh sách
    
    Note over Admin,DB: Xem chi tiết sinh viên
    
    Admin->>Browser: Click vào sinh viên
    Browser->>Controller: GET /admin/students/{id}
    
    Controller->>Service: getStudentDetails(studentId)
    Service->>StudentRepo: findById(studentId)
    StudentRepo->>DB: SELECT student with user, lecturer
    DB->>StudentRepo: Return student
    
    Service->>Service: Load registrations, progress, evaluations
    Service->>Controller: Return full details
    Controller->>Browser: Render student-detail.html
    Browser->>Admin: Hiển thị thông tin đầy đủ
    
    Note over Admin,DB: Tương tự cho Giảng viên và Công ty
    
    Admin->>Browser: Vào /admin/lecturers
    Browser->>Controller: GET /admin/lecturers
    Controller->>Service: getAllLecturers()
    Service->>LecturerRepo: findAll()
    LecturerRepo->>DB: SELECT lecturers
    DB->>LecturerRepo: Return lecturers
    Service->>Controller: Return data
    Controller->>Browser: Render lecturers.html
    
    Admin->>Browser: Vào /admin/companies
    Browser->>Controller: GET /admin/companies
    Controller->>Service: getAllCompanies()
    Service->>CompanyRepo: findAll()
    CompanyRepo->>DB: SELECT companies
    DB->>CompanyRepo: Return companies
    Service->>Controller: Return data
    Controller->>Browser: Render companies.html
```

---

## 3. THỐNG KÊ VÀ BÁO CÁO

### Activity Diagram - Xem thống kê

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào menu 'Thống kê']
    A --> B[Load dữ liệu thống kê]
    B --> C[Tính tổng số sinh viên]
    C --> D[Tính tổng số đơn đăng ký]
    D --> E[Tính số đơn theo trạng thái]
    E --> F[Tính số sinh viên đã được đánh giá]
    F --> G[Tính điểm trung bình]
    G --> H[Tính tỷ lệ phê duyệt]
    H --> I[Hiển thị dashboard thống kê]
    
    I --> J{Lọc dữ liệu?}
    
    J -->|Theo kỳ| K[Chọn kỳ thực tập]
    K --> L[Lọc dữ liệu theo kỳ]
    L --> M[Cập nhật thống kê]
    M --> I
    
    J -->|Theo công ty| N[Chọn công ty]
    N --> O[Lọc dữ liệu theo công ty]
    O --> M
    
    J -->|Theo trạng thái| P[Chọn trạng thái]
    P --> Q[Lọc dữ liệu theo trạng thái]
    Q --> M
    
    J -->|Không| R{Xuất báo cáo?}
    
    R -->|Có| S[Chuyển sang chức năng xuất Excel]
    S --> End1([Kết thúc])
    
    R -->|Không| End2([Kết thúc])
```

### Sequence Diagram - Thống kê

```mermaid
sequenceDiagram
    actor Admin as Quản trị viên
    participant Browser
    participant Controller as AdminController
    participant Service as AdminService
    participant StudentRepo as StudentRepository
    participant RegRepo as RegistrationRepository
    participant EvalRepo as EvaluationRepository
    participant CompanyRepo as CompanyRepository
    participant DB as Database
    
    Admin->>Browser: Vào /admin/statistics
    Browser->>Controller: GET /admin/statistics
    
    Controller->>Service: getStatistics(periodId, companyId)
    
    Note over Service,DB: Tính tổng số sinh viên
    
    Service->>StudentRepo: count()
    StudentRepo->>DB: SELECT COUNT(*) FROM students
    DB->>StudentRepo: Return count
    
    Note over Service,DB: Tính thống kê đăng ký
    
    Service->>RegRepo: countAll()
    RegRepo->>DB: SELECT COUNT(*) FROM registrations
    DB->>RegRepo: Total registrations
    
    Service->>RegRepo: countByStatus(PENDING)
    RegRepo->>DB: SELECT COUNT(*) WHERE status='PENDING'
    DB->>RegRepo: Pending count
    
    Service->>RegRepo: countByStatus(APPROVED)
    RegRepo->>DB: SELECT COUNT(*) WHERE status='APPROVED'
    DB->>RegRepo: Approved count
    
    Service->>RegRepo: countByStatus(REJECTED)
    RegRepo->>DB: SELECT COUNT(*) WHERE status='REJECTED'
    DB->>RegRepo: Rejected count
    
    Note over Service,DB: Tính thống kê đánh giá
    
    Service->>EvalRepo: countAll()
    EvalRepo->>DB: SELECT COUNT(*) FROM evaluations
    DB->>EvalRepo: Total evaluations
    
    Service->>EvalRepo: calculateAverageScore()
    EvalRepo->>DB: SELECT AVG(total_score) FROM evaluations
    DB->>EvalRepo: Average score
    
    Note over Service,DB: Thống kê công ty
    
    Service->>CompanyRepo: countByStatus(APPROVED)
    CompanyRepo->>DB: SELECT COUNT(*) FROM companies WHERE status='APPROVED'
    DB->>CompanyRepo: Approved companies
    
    Service->>Service: Tính tỷ lệ phê duyệt
    Note over Service: approval_rate = approved / total * 100
    
    Service->>Controller: Return statistics data
    Controller->>Browser: Render statistics.html
    Browser->>Admin: Hiển thị dashboard thống kê
```

---

## 4. XUẤT BÁO CÁO EXCEL

### Activity Diagram - Xuất Excel

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Từ trang thống kê]
    A --> B[Click 'Xuất báo cáo']
    B --> C[Hiển thị dialog chọn loại báo cáo]
    C --> D{Chọn loại}
    
    D -->|Bảng điểm| E[Chọn 'Bảng điểm thực tập']
    E --> F[Chọn kỳ thực tập]
    F --> G[Chọn bộ lọc tùy chọn]
    G --> H[Click 'Xuất Excel']
    H --> I[Hệ thống tạo file Excel]
    I --> J[Tạo sheet 'Bảng điểm']
    J --> K[Thêm header columns]
    K --> L[Load dữ liệu sinh viên + điểm]
    L --> M[Ghi dữ liệu vào rows]
    M --> N[Format cells]
    N --> O[Tải file về máy]
    O --> End1([Kết thúc])
    
    D -->|Thống kê đăng ký| P[Chọn 'Thống kê đăng ký']
    P --> Q[Chọn bộ lọc]
    Q --> R[Click 'Xuất Excel']
    R --> S[Tạo file Excel]
    S --> T[Tạo sheet 'Đăng ký']
    T --> U[Load dữ liệu registrations]
    U --> V[Ghi dữ liệu]
    V --> W[Format và tải về]
    W --> End2([Kết thúc])
    
    D -->|Thống kê đánh giá| X[Chọn 'Thống kê đánh giá']
    X --> Y[Chọn bộ lọc]
    Y --> Z[Click 'Xuất Excel']
    Z --> AA[Tạo file Excel]
    AA --> AB[Tạo sheet 'Đánh giá']
    AB --> AC[Load dữ liệu evaluations]
    AC --> AD[Ghi dữ liệu]
    AD --> AE[Format và tải về]
    AE --> End3([Kết thúc])
```

### Sequence Diagram - Xuất Excel

```mermaid
sequenceDiagram
    actor Admin as Quản trị viên
    participant Browser
    participant Controller as AdminController
    participant Service as AdminService
    participant ExcelService as ExcelExportService
    participant StudentRepo as StudentRepository
    participant EvalRepo as EvaluationRepository
    participant RegRepo as RegistrationRepository
    participant DB as Database
    participant POI as Apache POI
    
    Note over Admin,POI: Xuất bảng điểm Excel
    
    Admin->>Browser: Click "Xuất bảng điểm"
    Browser->>Controller: GET /admin/export/scores?periodId={id}
    
    Controller->>Service: exportScores(periodId)
    Service->>StudentRepo: findByPeriod(period)
    StudentRepo->>DB: SELECT students with registrations
    DB->>StudentRepo: Return students
    
    Service->>EvalRepo: findByStudents(students)
    EvalRepo->>DB: SELECT evaluations
    DB->>EvalRepo: Return evaluations
    
    Service->>ExcelService: createScoreReport(students, evaluations)
    
    ExcelService->>POI: Create Workbook
    POI->>ExcelService: Workbook created
    
    ExcelService->>POI: Create Sheet "Bảng điểm"
    POI->>ExcelService: Sheet created
    
    Note over ExcelService,POI: Tạo header row
    
    ExcelService->>POI: Create header row
    Note over POI: STT, MSSV, Họ tên, Lớp<br/>Công ty, Điểm GV, Điểm CT<br/>Điểm TB, Xếp loại
    
    loop For each student
        ExcelService->>POI: Create data row
        Note over POI: Điền thông tin sinh viên<br/>Điền điểm từ evaluations<br/>Tính điểm trung bình
    end
    
    ExcelService->>POI: Auto-size columns
    ExcelService->>POI: Apply formatting
    POI->>ExcelService: Formatted workbook
    
    ExcelService->>Service: Return Excel file
    Service->>Controller: Return file as byte array
    
    Controller->>Browser: Response with Excel file
    Note over Controller,Browser: Content-Type: application/vnd.ms-excel<br/>Content-Disposition: attachment
    
    Browser->>Admin: Download file "BangDiem_KyXX.xlsx"
    
    Note over Admin,POI: Xuất thống kê đăng ký
    
    Admin->>Browser: Click "Xuất thống kê đăng ký"
    Browser->>Controller: GET /admin/export/registrations
    
    Controller->>Service: exportRegistrations(filters)
    Service->>RegRepo: findAll(filters)
    RegRepo->>DB: SELECT registrations with details
    DB->>RegRepo: Return registrations
    
    Service->>ExcelService: createRegistrationReport(registrations)
    ExcelService->>POI: Create workbook with data
    POI->>ExcelService: Excel file
    
    Service->>Controller: Return file
    Controller->>Browser: Download Excel
    Browser->>Admin: File "ThongKeDangKy.xlsx"
    
    Note over Admin,POI: Xuất thống kê đánh giá
    
    Admin->>Browser: Click "Xuất thống kê đánh giá"
    Browser->>Controller: GET /admin/export/evaluations
    
    Controller->>Service: exportEvaluations(filters)
    Service->>EvalRepo: findAll(filters)
    EvalRepo->>DB: SELECT evaluations with details
    DB->>EvalRepo: Return evaluations
    
    Service->>ExcelService: createEvaluationReport(evaluations)
    ExcelService->>POI: Create workbook
    POI->>ExcelService: Excel file
    
    Service->>Controller: Return file
    Controller->>Browser: Download Excel
    Browser->>Admin: File "ThongKeDanhGia.xlsx"
```

---

## 📊 TỔNG KẾT PHẦN 2

### Các chức năng đã mô tả:
1. ✅ **Duyệt đơn đăng ký** - Phê duyệt cuối cùng sau khi công ty duyệt
2. ✅ **Quản lý người dùng** - Quản lý sinh viên, giảng viên, công ty
3. ✅ **Thống kê** - Dashboard tổng quan với nhiều chỉ số
4. ✅ **Xuất Excel** - Xuất bảng điểm, thống kê đăng ký, đánh giá

### Luồng dữ liệu quan trọng:
- **Registration**: Student → Company (approve) → Admin (final approve)
- **Statistics**: Tổng hợp từ tất cả entities
- **Excel Export**: Sử dụng Apache POI để tạo file

### Vai trò của Admin:
- Quản lý toàn bộ hệ thống
- Duyệt công ty và đơn đăng ký cuối cùng
- Quản lý kỳ thực tập và phân công GV
- Theo dõi và thống kê tổng thể
- Xuất báo cáo cho lãnh đạo

## 🎯 TỔNG KẾT TOÀN BỘ HỆ THỐNG

### Đã tạo 5 file sơ đồ:
1. ✅ **STUDENT_DIAGRAMS.md** - 5 chức năng sinh viên
2. ✅ **LECTURER_DIAGRAMS.md** - 5 chức năng giảng viên
3. ✅ **COMPANY_DIAGRAMS.md** - 5 chức năng công ty
4. ✅ **ADMIN_DIAGRAMS_PART1.md** - 3 chức năng admin
5. ✅ **ADMIN_DIAGRAMS_PART2.md** - 4 chức năng admin

### Tổng cộng: 22 Activity Diagrams + 22 Sequence Diagrams = 44 sơ đồ
