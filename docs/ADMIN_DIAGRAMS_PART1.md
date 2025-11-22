# SƠ ĐỒ ACTIVITY VÀ SEQUENCE - ADMIN (PHẦN 1)

## 📋 MỤC LỤC PHẦN 1
1. [Duyệt công ty](#1-duyệt-công-ty)
2. [Quản lý kỳ thực tập](#2-quản-lý-kỳ-thực-tập)
3. [Phân công giảng viên](#3-phân-công-giảng-viên)

---

## 1. DUYỆT CÔNG TY

### Activity Diagram - Duyệt công ty mới

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào menu 'Duyệt công ty']
    A --> B[Load danh sách công ty chờ duyệt]
    B --> C{Có công ty chờ duyệt?}
    
    C -->|Không| D[Hiển thị: Không có công ty nào]
    D --> End1([Kết thúc])
    
    C -->|Có| E[Hiển thị danh sách công ty PENDING]
    E --> F[Chọn công ty cần xem]
    F --> G[Xem thông tin chi tiết công ty]
    G --> H[Xem tên, địa chỉ, liên hệ]
    H --> I[Xem mô tả, số lượng nhận SV]
    I --> J[Xem người đề xuất nếu có]
    J --> K{Quyết định}
    
    K -->|Phê duyệt| L[Click 'Phê duyệt']
    L --> M[Hiển thị xác nhận]
    M --> N{Xác nhận?}
    N -->|Không| End2([Kết thúc])
    
    N -->|Có| O[Update status = APPROVED]
    O --> P[Lưu vào database]
    P --> Q[Gửi thông báo cho công ty]
    Q --> R[Hiển thị thông báo thành công]
    R --> S[Reload danh sách]
    S --> End3([Kết thúc])
    
    K -->|Từ chối| T[Click 'Từ chối']
    T --> U[Hiển thị xác nhận]
    U --> V{Xác nhận?}
    V -->|Không| End4([Kết thúc])
    
    V -->|Có| W[Update status = REJECTED]
    W --> X[Lưu vào database]
    X --> Y[Gửi thông báo cho công ty]
    Y --> Z[Hiển thị thông báo]
    Z --> AA[Reload danh sách]
    AA --> End5([Kết thúc])
```

### Sequence Diagram - Duyệt công ty

```mermaid
sequenceDiagram
    actor Admin as Quản trị viên
    participant Browser
    participant Controller as AdminController
    participant Service as AdminService
    participant CompanyRepo as CompanyRepository
    participant UserRepo as UserRepository
    participant DB as Database
    
    Note over Admin,DB: Xem danh sách công ty chờ duyệt
    
    Admin->>Browser: Vào /admin/company-approval
    Browser->>Controller: GET /admin/company-approval
    
    Controller->>Service: getPendingCompanies()
    Service->>CompanyRepo: findByStatus(PENDING)
    CompanyRepo->>DB: SELECT * FROM companies WHERE status='PENDING'
    DB->>CompanyRepo: Return companies
    CompanyRepo->>Service: List<Company>
    
    Service->>Controller: Return pending companies
    Controller->>Browser: Render company-approval.html
    Browser->>Admin: Hiển thị danh sách công ty
    
    Note over Admin,DB: Phê duyệt công ty
    
    Admin->>Browser: Click "Phê duyệt" công ty
    Browser->>Controller: POST /admin/approve-company/{id}
    
    Controller->>Service: approveCompany(companyId)
    Service->>CompanyRepo: findById(companyId)
    CompanyRepo->>DB: SELECT * FROM companies WHERE id=?
    DB->>CompanyRepo: Return company
    
    Service->>Service: Validate: status == PENDING
    Service->>Service: Update company.status = APPROVED
    
    Service->>CompanyRepo: save(company)
    CompanyRepo->>DB: UPDATE companies SET status='APPROVED' WHERE id=?
    DB->>CompanyRepo: Updated
    
    Service->>Controller: Success
    Controller->>Browser: Redirect /admin/company-approval?success
    Browser->>Admin: Hiển thị thông báo thành công
    
    Note over Admin,DB: Từ chối công ty
    
    Admin->>Browser: Click "Từ chối" công ty
    Browser->>Controller: POST /admin/reject-company/{id}
    
    Controller->>Service: rejectCompany(companyId)
    Service->>CompanyRepo: findById(companyId)
    CompanyRepo->>DB: SELECT company
    DB->>CompanyRepo: Return company
    
    Service->>Service: Update company.status = REJECTED
    Service->>CompanyRepo: save(company)
    CompanyRepo->>DB: UPDATE companies SET status='REJECTED'
    DB->>CompanyRepo: Updated
    
    Service->>Controller: Success
    Controller->>Browser: Redirect với success
    Browser->>Admin: Thông báo từ chối thành công
```

---

## 2. QUẢN LÝ KỲ THỰC TẬP

### Activity Diagram - Tạo kỳ thực tập

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào menu 'Kỳ thực tập']
    A --> B[Hiển thị danh sách kỳ thực tập]
    B --> C[Click 'Tạo kỳ mới']
    C --> D[Hiển thị form tạo kỳ]
    D --> E[Nhập tên kỳ thực tập]
    E --> F[Nhập mô tả]
    F --> G[Chọn ngày bắt đầu]
    G --> H[Chọn ngày kết thúc]
    H --> I[Chọn giảng viên phụ trách tùy chọn]
    I --> J[Click 'Tạo']
    
    J --> K{Validation OK?}
    K -->|Không| L[Hiển thị lỗi validation]
    L --> D
    
    K -->|Có| M{End date > Start date?}
    M -->|Không| N[Hiển thị lỗi: Ngày không hợp lệ]
    N --> G
    
    M -->|Có| O[Tạo InternshipPeriod]
    O --> P[Set name, description]
    P --> Q[Set startDate, endDate]
    Q --> R[Set lecturer nếu có]
    R --> S[Lưu vào database]
    S --> T[Hiển thị thông báo thành công]
    T --> U[Reload danh sách kỳ]
    U --> End([Kết thúc])
```

### Activity Diagram - Cập nhật/Xóa kỳ thực tập

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Từ danh sách kỳ thực tập]
    A --> B{Chọn hành động}
    
    B -->|Cập nhật| C[Click 'Sửa' kỳ thực tập]
    C --> D[Load thông tin kỳ]
    D --> E[Hiển thị form với dữ liệu cũ]
    E --> F[Sửa thông tin cần thiết]
    F --> G[Click 'Cập nhật']
    G --> H{Validation OK?}
    H -->|Không| I[Hiển thị lỗi]
    I --> E
    H -->|Có| J[Update InternshipPeriod]
    J --> K[Lưu vào database]
    K --> L[Thông báo thành công]
    L --> End1([Kết thúc])
    
    B -->|Xóa| M[Click 'Xóa' kỳ thực tập]
    M --> N{Có đăng ký?}
    N -->|Có| O[Hiển thị lỗi: Không thể xóa]
    O --> End2([Kết thúc])
    N -->|Không| P[Hiển thị xác nhận xóa]
    P --> Q{Xác nhận?}
    Q -->|Không| End3([Kết thúc])
    Q -->|Có| R[Xóa InternshipPeriod]
    R --> S[Delete từ database]
    S --> T[Thông báo thành công]
    T --> End4([Kết thúc])
```

### Sequence Diagram - Quản lý kỳ thực tập

```mermaid
sequenceDiagram
    actor Admin as Quản trị viên
    participant Browser
    participant Controller as AdminController
    participant Service as AdminService
    participant PeriodRepo as InternshipPeriodRepository
    participant LecturerRepo as LecturerRepository
    participant RegRepo as RegistrationRepository
    participant DB as Database
    
    Note over Admin,DB: Xem danh sách kỳ thực tập
    
    Admin->>Browser: Vào /admin/internship-periods
    Browser->>Controller: GET /admin/internship-periods
    
    Controller->>Service: getAllPeriods()
    Service->>PeriodRepo: findAll()
    PeriodRepo->>DB: SELECT * FROM internship_periods ORDER BY start_date DESC
    DB->>PeriodRepo: Return periods
    PeriodRepo->>Service: List<InternshipPeriod>
    
    Service->>LecturerRepo: findAll()
    LecturerRepo->>DB: SELECT * FROM lecturers
    DB->>LecturerRepo: Return lecturers
    
    Service->>Controller: Return periods + lecturers
    Controller->>Browser: Render internship-periods.html
    Browser->>Admin: Hiển thị danh sách
    
    Note over Admin,DB: Tạo kỳ thực tập mới
    
    Admin->>Browser: Điền form và click "Tạo"
    Browser->>Controller: POST /admin/internship-periods
    Note over Browser,Controller: name, description<br/>startDate, endDate<br/>lecturerId (optional)
    
    Controller->>Service: createPeriod(data)
    
    alt Có chọn lecturer
        Service->>LecturerRepo: findById(lecturerId)
        LecturerRepo->>DB: SELECT lecturer
        DB->>LecturerRepo: Return lecturer
    end
    
    Service->>Service: Create InternshipPeriod
    Note over Service: name, description<br/>startDate, endDate<br/>lecturer (if selected)
    
    Service->>PeriodRepo: save(period)
    PeriodRepo->>DB: INSERT INTO internship_periods
    DB->>PeriodRepo: Created
    
    Service->>Controller: Success
    Controller->>Browser: Redirect /admin/internship-periods?success
    Browser->>Admin: Thông báo thành công
    
    Note over Admin,DB: Cập nhật kỳ thực tập
    
    Admin->>Browser: Click "Sửa" và điền form
    Browser->>Controller: POST /admin/update-period/{id}
    
    Controller->>Service: updatePeriod(periodId, data)
    Service->>PeriodRepo: findById(periodId)
    PeriodRepo->>DB: SELECT period
    DB->>PeriodRepo: Return period
    
    Service->>Service: Update period fields
    Service->>PeriodRepo: save(period)
    PeriodRepo->>DB: UPDATE internship_periods
    DB->>PeriodRepo: Updated
    
    Service->>Controller: Success
    Controller->>Browser: Redirect với success
    Browser->>Admin: Thông báo cập nhật thành công
    
    Note over Admin,DB: Xóa kỳ thực tập
    
    Admin->>Browser: Click "Xóa"
    Browser->>Controller: POST /admin/delete-period/{id}
    
    Controller->>Service: deletePeriod(periodId)
    Service->>RegRepo: countByPeriod(period)
    RegRepo->>DB: SELECT COUNT(*) FROM registrations WHERE period_id=?
    DB->>RegRepo: Return count
    
    alt Có đăng ký
        Service->>Controller: Throw Exception
        Controller->>Browser: Redirect với error
        Browser->>Admin: Lỗi: Không thể xóa
    else Không có đăng ký
        Service->>PeriodRepo: delete(period)
        PeriodRepo->>DB: DELETE FROM internship_periods WHERE id=?
        DB->>PeriodRepo: Deleted
        Service->>Controller: Success
        Controller->>Browser: Redirect với success
        Browser->>Admin: Thông báo xóa thành công
    end
```

---

## 3. PHÂN CÔNG GIẢNG VIÊN

### Activity Diagram - Phân công giảng viên

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Từ danh sách kỳ thực tập]
    A --> B[Chọn kỳ cần phân công]
    B --> C[Click 'Phân công GV']
    C --> D[Load danh sách giảng viên]
    D --> E[Hiển thị form phân công]
    E --> F{Kỳ đã có GV?}
    
    F -->|Có| G[Hiển thị GV hiện tại]
    G --> H[Chế độ: Thay đổi GV]
    
    F -->|Không| I[Hiển thị danh sách GV]
    I --> J[Chế độ: Phân công mới]
    
    H --> K[Chọn giảng viên mới]
    J --> K
    
    K --> L[Click 'Lưu']
    L --> M{Validation OK?}
    
    M -->|Không| N[Hiển thị lỗi]
    N --> E
    
    M -->|Có| O[Update period.lecturer]
    O --> P[Lưu vào database]
    P --> Q[Cập nhật sinh viên.lecturer]
    Q --> R[Hiển thị thông báo thành công]
    R --> End([Kết thúc])
```

### Sequence Diagram - Phân công giảng viên

```mermaid
sequenceDiagram
    actor Admin as Quản trị viên
    participant Browser
    participant Controller as AdminController
    participant Service as AdminService
    participant PeriodRepo as InternshipPeriodRepository
    participant LecturerRepo as LecturerRepository
    participant StudentRepo as StudentRepository
    participant RegRepo as RegistrationRepository
    participant DB as Database
    
    Note over Admin,DB: Mở form phân công
    
    Admin->>Browser: Click "Phân công GV" cho kỳ
    Browser->>Controller: GET /admin/assign-lecturer/{periodId}
    
    Controller->>Service: getPeriodForAssignment(periodId)
    Service->>PeriodRepo: findById(periodId)
    PeriodRepo->>DB: SELECT * FROM internship_periods WHERE id=?
    DB->>PeriodRepo: Return period
    
    Service->>LecturerRepo: findAll()
    LecturerRepo->>DB: SELECT * FROM lecturers
    DB->>LecturerRepo: Return lecturers
    
    Service->>Controller: Return period + lecturers
    Controller->>Browser: Render assign-lecturer.html
    Browser->>Admin: Hiển thị form với danh sách GV
    
    Note over Admin,DB: Phân công giảng viên
    
    Admin->>Browser: Chọn GV và click "Lưu"
    Browser->>Controller: POST /admin/assign-lecturer/{periodId}
    Note over Browser,Controller: lecturerId
    
    Controller->>Service: assignLecturer(periodId, lecturerId)
    
    Service->>PeriodRepo: findById(periodId)
    PeriodRepo->>DB: SELECT period
    DB->>PeriodRepo: Return period
    
    Service->>LecturerRepo: findById(lecturerId)
    LecturerRepo->>DB: SELECT lecturer
    DB->>LecturerRepo: Return lecturer
    
    Service->>Service: Update period.lecturer
    Service->>PeriodRepo: save(period)
    PeriodRepo->>DB: UPDATE internship_periods SET lecturer_id=?
    DB->>PeriodRepo: Updated
    
    Note over Service,DB: Cập nhật sinh viên trong kỳ
    
    Service->>RegRepo: findByPeriod(period)
    RegRepo->>DB: SELECT * FROM registrations WHERE period_id=?
    DB->>RegRepo: Return registrations
    
    loop For each registration
        Service->>StudentRepo: Update student.lecturer
        StudentRepo->>DB: UPDATE students SET lecturer_id=?
        DB->>StudentRepo: Updated
    end
    
    Service->>Controller: Success
    Controller->>Browser: Redirect /admin/internship-periods?success
    Browser->>Admin: Thông báo phân công thành công
```

---

## 📊 TỔNG KẾT PHẦN 1

### Các chức năng đã mô tả:
1. ✅ **Duyệt công ty** - Phê duyệt/từ chối công ty đăng ký
2. ✅ **Quản lý kỳ thực tập** - Tạo, sửa, xóa kỳ thực tập
3. ✅ **Phân công giảng viên** - Gán GV cho kỳ và sinh viên

### Tiếp theo ở PHẦN 2:
- Duyệt đơn đăng ký sinh viên
- Quản lý người dùng (sinh viên, giảng viên, công ty)
- Thống kê và báo cáo
- Xuất file Excel
