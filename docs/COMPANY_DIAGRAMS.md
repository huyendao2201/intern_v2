# SƠ ĐỒ ACTIVITY VÀ SEQUENCE - CÔNG TY

## 📋 MỤC LỤC
1. [Cập nhật thông tin công ty](#1-cập-nhật-thông-tin-công-ty)
2. [Duyệt đơn đăng ký thực tập](#2-duyệt-đơn-đăng-ký-thực-tập)
3. [Đánh giá sinh viên thực tập](#3-đánh-giá-sinh-viên-thực-tập)
4. [Quản lý đợt báo cáo](#4-quản-lý-đợt-báo-cáo)
5. [Chấm điểm báo cáo](#5-chấm-điểm-báo-cáo)

---

## 1. CẬP NHẬT THÔNG TIN CÔNG TY

### Activity Diagram - Cập nhật profile công ty

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào menu 'Thông tin công ty']
    A --> B[Load thông tin công ty hiện tại]
    B --> C[Hiển thị form với dữ liệu hiện tại]
    C --> D[Sửa tên công ty nếu cần]
    D --> E[Sửa địa chỉ]
    E --> F[Sửa số điện thoại]
    F --> G[Sửa email]
    G --> H[Sửa website]
    H --> I[Sửa mô tả về công ty]
    I --> J[Sửa số lượng SV có thể nhận]
    J --> K[Click 'Cập nhật']
    
    K --> L{Validation OK?}
    L -->|Không| M[Hiển thị lỗi validation]
    M --> C
    
    L -->|Có| N{Email đã tồn tại?}
    N -->|Có và khác công ty này| O[Hiển thị lỗi: Email đã dùng]
    O --> C
    
    N -->|Không| P[Update Company entity]
    P --> Q[Lưu vào database]
    Q --> R[Hiển thị thông báo thành công]
    R --> S[Reload thông tin công ty]
    S --> End([Kết thúc])
```

### Sequence Diagram - Cập nhật thông tin công ty

```mermaid
sequenceDiagram
    actor Company as Công ty
    participant Browser
    participant Controller as CompanyController
    participant Service as CompanyService
    participant CompanyRepo as CompanyRepository
    participant UserRepo as UserRepository
    participant DB as Database
    
    Note over Company,DB: Xem thông tin hiện tại
    
    Company->>Browser: Vào /company/profile
    Browser->>Controller: GET /company/profile
    
    Controller->>Service: getCompanyProfile(userId)
    Service->>CompanyRepo: findByUser(user)
    CompanyRepo->>DB: SELECT * FROM companies WHERE user_id=?
    DB->>CompanyRepo: Return company
    CompanyRepo->>Service: Company entity
    
    Service->>Controller: Return company
    Controller->>Browser: Render profile.html
    Browser->>Company: Hiển thị form với dữ liệu hiện tại
    
    Note over Company,DB: Cập nhật thông tin
    
    Company->>Browser: Sửa thông tin và click "Cập nhật"
    Browser->>Controller: POST /company/profile
    Note over Browser,Controller: name, address, phone<br/>email, website, description<br/>maxStudents
    
    Controller->>Controller: Validate input
    
    Controller->>Service: updateCompanyProfile(userId, data)
    Service->>CompanyRepo: findByUser(user)
    CompanyRepo->>DB: SELECT company
    DB->>CompanyRepo: Return company
    
    Service->>Service: Update company fields
    Note over Service: name, address, phone<br/>email, website<br/>description, maxStudents
    
    Service->>CompanyRepo: save(company)
    CompanyRepo->>DB: UPDATE companies SET ...
    DB->>CompanyRepo: Updated
    
    Service->>UserRepo: Update user.name if changed
    UserRepo->>DB: UPDATE users SET name=?
    DB->>UserRepo: Updated
    
    Service->>Controller: Success
    Controller->>Browser: Redirect /company/profile?success
    Browser->>Company: Hiển thị thông báo thành công
```

---

## 2. DUYỆT ĐơN ĐĂNG KÝ THỰC TẬP

### Activity Diagram - Duyệt đơn đăng ký

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào menu 'Đơn đăng ký']
    A --> B[Load danh sách đơn đăng ký]
    B --> C[Hiển thị tất cả đơn gửi đến công ty]
    C --> D{Lọc theo trạng thái?}
    
    D -->|Có| E[Chọn trạng thái: PENDING/APPROVED/REJECTED]
    E --> F[Lọc danh sách]
    F --> G[Hiển thị kết quả lọc]
    
    D -->|Không| G
    
    G --> H[Chọn đơn cần xem]
    H --> I[Xem thông tin sinh viên]
    I --> J[Xem thông tin đăng ký]
    J --> K[Xem ghi chú từ sinh viên]
    K --> L{Quyết định}
    
    L -->|Duyệt| M{Còn quota?}
    M -->|Không| N[Hiển thị lỗi: Hết chỗ]
    N --> End1([Kết thúc])
    
    M -->|Có| O[Click 'Duyệt đơn']
    O --> P[Hiển thị xác nhận]
    P --> Q{Xác nhận?}
    Q -->|Không| End2([Kết thúc])
    
    Q -->|Có| R[Update status = APPROVED]
    R --> S[Set companyApproved = true]
    S --> T[Lưu vào database]
    T --> U[Giảm quota còn lại]
    U --> V[Thông báo cho sinh viên]
    V --> W[Hiển thị thông báo thành công]
    W --> End3([Kết thúc])
    
    L -->|Từ chối| X[Click 'Từ chối đơn']
    X --> Y[Hiển thị xác nhận]
    Y --> Z{Xác nhận?}
    Z -->|Không| End4([Kết thúc])
    
    Z -->|Có| AA[Update status = REJECTED]
    AA --> AB[Set companyApproved = false]
    AB --> AC[Lưu vào database]
    AC --> AD[Thông báo cho sinh viên]
    AD --> AE[Hiển thị thông báo]
    AE --> End5([Kết thúc])
    
    L -->|Xem tiếp| G
```

### Sequence Diagram - Duyệt đơn đăng ký

```mermaid
sequenceDiagram
    actor Company as Công ty
    participant Browser
    participant Controller as CompanyController
    participant Service as CompanyService
    participant RegRepo as RegistrationRepository
    participant CompanyRepo as CompanyRepository
    participant DB as Database
    
    Note over Company,DB: Xem danh sách đơn đăng ký
    
    Company->>Browser: Vào /company/student-requests
    Browser->>Controller: GET /company/student-requests
    
    Controller->>Service: getStudentRequests(companyId, status)
    Service->>RegRepo: findByCompany(company)
    RegRepo->>DB: SELECT * FROM registrations WHERE company_id=?
    DB->>RegRepo: Return registrations
    RegRepo->>Service: List<Registration>
    
    loop For each registration
        Service->>Service: Load student info
        Service->>Service: Load period info
        Service->>Service: Calculate status
    end
    
    Service->>Controller: Return registrations with details
    Controller->>Browser: Render student-requests.html
    Browser->>Company: Hiển thị danh sách đơn
    
    Note over Browser,Company: Hiển thị thông tin
    Browser->>Company: Tên sinh viên, MSSV, Lớp
    Browser->>Company: Kỳ thực tập
    Browser->>Company: Trạng thái đơn
    Browser->>Company: Ghi chú từ sinh viên
    Browser->>Company: Nút "Duyệt", "Từ chối"
    
    Note over Company,DB: Duyệt đơn
    
    Company->>Browser: Click "Duyệt đơn"
    Browser->>Controller: POST /company/approve-registration/{id}
    
    Controller->>Service: approveRegistration(companyId, registrationId)
    
    Service->>RegRepo: findById(registrationId)
    RegRepo->>DB: SELECT * FROM registrations WHERE id=?
    DB->>RegRepo: Return registration
    
    Service->>Service: Validate: registration.company == company
    Service->>Service: Validate: status == PENDING
    
    Service->>CompanyRepo: findById(companyId)
    CompanyRepo->>DB: SELECT * FROM companies WHERE id=?
    DB->>CompanyRepo: Return company
    
    Service->>RegRepo: countApprovedByCompany(company)
    RegRepo->>DB: SELECT COUNT(*) FROM registrations WHERE company_id=? AND status='APPROVED'
    DB->>RegRepo: Return count
    
    alt Đã hết quota
        Service->>Controller: Throw Exception
        Controller->>Browser: Redirect với error
        Browser->>Company: Hiển thị lỗi: Hết chỗ
    else Còn quota
        Service->>Service: Update registration
        Note over Service: status = APPROVED<br/>companyApproved = true
        
        Service->>RegRepo: save(registration)
        RegRepo->>DB: UPDATE registrations SET status='APPROVED', company_approved=true
        DB->>RegRepo: Updated
        
        Service->>Controller: Success
        Controller->>Browser: Redirect /company/student-requests?success
        Browser->>Company: Hiển thị thông báo thành công
    end
    
    Note over Company,DB: Từ chối đơn
    
    Company->>Browser: Click "Từ chối đơn"
    Browser->>Controller: POST /company/reject-registration/{id}
    
    Controller->>Service: rejectRegistration(companyId, registrationId)
    Service->>RegRepo: findById(registrationId)
    RegRepo->>DB: SELECT registration
    DB->>RegRepo: Return registration
    
    Service->>Service: Update registration
    Note over Service: status = REJECTED<br/>companyApproved = false
    
    Service->>RegRepo: save(registration)
    RegRepo->>DB: UPDATE registrations
    DB->>RegRepo: Updated
    
    Service->>Controller: Success
    Controller->>Browser: Redirect với success
    Browser->>Company: Thông báo từ chối thành công
```

---

## 3. ĐÁNH GIÁ SINH VIÊN THỰC TẬP

### Activity Diagram - Đánh giá sinh viên

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Từ danh sách đơn đã duyệt]
    A --> B[Chọn sinh viên cần đánh giá]
    B --> C[Click 'Đánh giá']
    C --> D[Hệ thống load thông tin sinh viên]
    D --> E[Kiểm tra đã đánh giá chưa]
    E --> F{Đã có đánh giá?}
    
    F -->|Có| G[Load đánh giá cũ]
    G --> H[Hiển thị form với dữ liệu cũ]
    H --> I[Chế độ: Cập nhật đánh giá]
    
    F -->|Không| J[Hiển thị form trống]
    J --> K[Chế độ: Tạo đánh giá mới]
    
    I --> L[Nhập/Sửa điểm kỹ năng 0-10]
    K --> L
    
    L --> M[Nhập/Sửa điểm thái độ 0-10]
    M --> N[Nhập/Sửa điểm kết quả công việc 0-10]
    N --> O[Nhập/Sửa điểm tổng kết 0-10]
    O --> P[Nhập/Sửa nhận xét chi tiết]
    P --> Q[Click 'Lưu đánh giá']
    
    Q --> R{Validation OK?}
    R -->|Không| S[Hiển thị lỗi validation]
    S --> L
    
    R -->|Có| T{Tất cả điểm 0-10?}
    T -->|Không| U[Hiển thị lỗi: Điểm không hợp lệ]
    U --> L
    
    T -->|Có| V{Đã có đánh giá?}
    
    V -->|Có| W[Cập nhật Evaluation]
    W --> X[Update trong database]
    
    V -->|Không| Y[Tạo Evaluation mới]
    Y --> Z[Set evaluatorType = COMPANY]
    Z --> AA[Set company, student, registration]
    AA --> AB[Insert vào database]
    
    X --> AC[Hiển thị thông báo thành công]
    AB --> AC
    AC --> AD[Redirect về danh sách]
    AD --> End([Kết thúc])
```

### Sequence Diagram - Đánh giá sinh viên

```mermaid
sequenceDiagram
    actor Company as Công ty
    participant Browser
    participant Controller as CompanyController
    participant Service as CompanyService
    participant RegRepo as RegistrationRepository
    participant EvalRepo as EvaluationRepository
    participant DB as Database
    
    Note over Company,DB: Mở form đánh giá
    
    Company->>Browser: Click "Đánh giá" sinh viên
    Browser->>Controller: GET /company/evaluate/{studentId}
    
    Controller->>Service: getStudentForEvaluation(companyId, studentId)
    Service->>RegRepo: findByStudentAndCompany(student, company)
    RegRepo->>DB: SELECT * FROM registrations WHERE student_id=? AND company_id=?
    DB->>RegRepo: Return registration
    
    Service->>Service: Validate: status == APPROVED
    
    Service->>EvalRepo: findByStudentAndCompany(student, company)
    EvalRepo->>DB: SELECT * FROM evaluations WHERE student_id=? AND evaluator_type='COMPANY'
    
    alt Đã có đánh giá
        DB->>EvalRepo: Return evaluation
        EvalRepo->>Service: Evaluation exists
    else Chưa có đánh giá
        DB->>EvalRepo: Empty
        EvalRepo->>Service: null
    end
    
    Service->>Controller: Return student + registration + evaluation
    Controller->>Browser: Render evaluate.html
    Browser->>Company: Hiển thị form đánh giá
    
    Note over Company,DB: Lưu đánh giá
    
    Company->>Browser: Nhập điểm và nhận xét
    Company->>Browser: Click "Lưu đánh giá"
    Browser->>Controller: POST /company/evaluate/{studentId}
    Note over Browser,Controller: skillScore, attitudeScore<br/>workResultScore, totalScore<br/>comment
    
    Controller->>Controller: Validate scores (0-10)
    
    Controller->>Service: evaluateStudent(companyId, studentId, scores, comment)
    Service->>RegRepo: findByStudentAndCompany(student, company)
    RegRepo->>DB: SELECT registration
    DB->>RegRepo: Return registration
    
    Service->>EvalRepo: findByStudentAndCompany(student, company)
    EvalRepo->>DB: SELECT evaluation
    
    alt Đã có đánh giá - Update
        DB->>EvalRepo: Return evaluation
        Service->>Service: Update evaluation fields
        Service->>EvalRepo: save(evaluation)
        EvalRepo->>DB: UPDATE evaluations SET ...
        DB->>EvalRepo: Updated
    else Chưa có - Create new
        DB->>EvalRepo: Empty
        Service->>Service: Create new Evaluation
        Note over Service: student, registration<br/>company, evaluatorType=COMPANY<br/>scores, comment
        Service->>EvalRepo: save(evaluation)
        EvalRepo->>DB: INSERT INTO evaluations
        DB->>EvalRepo: Created
    end
    
    EvalRepo->>Service: Return evaluation
    Service->>Controller: Success
    Controller->>Browser: Redirect /company/student-requests?success
    Browser->>Company: Hiển thị thông báo thành công
```

---

## 4. QUẢN LÝ ĐỢT BÁO CÁO

### Activity Diagram - Tạo đợt báo cáo

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào menu 'Đợt báo cáo']
    A --> B[Hiển thị danh sách đợt báo cáo đã tạo]
    B --> C[Click 'Tạo đợt báo cáo mới']
    C --> D[Hiển thị form tạo đợt]
    D --> E[Chọn kỳ thực tập]
    E --> F[Nhập tên đợt báo cáo]
    F --> G[Nhập mô tả yêu cầu]
    G --> H[Chọn ngày bắt đầu]
    H --> I[Chọn ngày kết thúc]
    I --> J[Click 'Tạo']
    
    J --> K{Validation OK?}
    K -->|Không| L[Hiển thị lỗi validation]
    L --> D
    
    K -->|Có| M{End date > Start date?}
    M -->|Không| N[Hiển thị lỗi: Ngày không hợp lệ]
    N --> H
    
    M -->|Có| O[Tạo ReportPeriod]
    O --> P[Set period, name, description]
    P --> Q[Set startDate, endDate]
    Q --> R[Set creatorType = COMPANY]
    R --> S[Set createdBy = Company]
    S --> T[Lưu vào database]
    T --> U[Hiển thị thông báo thành công]
    U --> V[Reload danh sách đợt báo cáo]
    V --> End([Kết thúc])
```

### Sequence Diagram - Quản lý đợt báo cáo

```mermaid
sequenceDiagram
    actor Company as Công ty
    participant Browser
    participant Controller as CompanyController
    participant Service as CompanyService
    participant PeriodRepo as InternshipPeriodRepository
    participant ReportPeriodRepo as ReportPeriodRepository
    participant ReportRepo as ReportRepository
    participant DB as Database
    
    Note over Company,DB: Xem danh sách đợt báo cáo
    
    Company->>Browser: Vào /company/report-periods
    Browser->>Controller: GET /company/report-periods
    
    Controller->>Service: getMyReportPeriods(companyId)
    Service->>ReportPeriodRepo: findByCreatedBy(company)
    ReportPeriodRepo->>DB: SELECT * FROM report_periods WHERE created_by=? AND creator_type='COMPANY'
    DB->>ReportPeriodRepo: Return report periods
    ReportPeriodRepo->>Service: List<ReportPeriod>
    
    Service->>PeriodRepo: findAll()
    PeriodRepo->>DB: SELECT * FROM internship_periods
    DB->>PeriodRepo: Return periods
    
    Service->>Controller: Return data
    Controller->>Browser: Render report-periods.html
    Browser->>Company: Hiển thị danh sách
    
    Note over Company,DB: Tạo đợt báo cáo mới
    
    Company->>Browser: Điền form và click "Tạo"
    Browser->>Controller: POST /company/report-periods
    Note over Browser,Controller: periodId, name<br/>description, startDate, endDate
    
    Controller->>Service: createReportPeriod(companyId, data)
    Service->>PeriodRepo: findById(periodId)
    PeriodRepo->>DB: SELECT period
    DB->>PeriodRepo: Return period
    
    Service->>Service: Create ReportPeriod
    Note over Service: period, name, description<br/>startDate, endDate<br/>creatorType=COMPANY<br/>createdBy=company
    
    Service->>ReportPeriodRepo: save(reportPeriod)
    ReportPeriodRepo->>DB: INSERT INTO report_periods
    DB->>ReportPeriodRepo: Created
    
    Service->>Controller: Success
    Controller->>Browser: Redirect /company/report-periods?success
    Browser->>Company: Thông báo thành công
    
    Note over Company,DB: Xem báo cáo đã nộp
    
    Company->>Browser: Click vào đợt báo cáo
    Browser->>Controller: GET /company/report-periods/{id}/reports
    
    Controller->>Service: getReportsByReportPeriod(reportPeriodId)
    Service->>ReportRepo: findByReportPeriod(reportPeriod)
    ReportRepo->>DB: SELECT * FROM reports WHERE report_period_id=?
    DB->>ReportRepo: Return reports
    ReportRepo->>Service: List<Report>
    
    Service->>Controller: Return reports with student info
    Controller->>Browser: Render report-period-detail.html
    Browser->>Company: Hiển thị danh sách báo cáo
```

---

## 5. CHẤM ĐIỂM BÁO CÁO

### Activity Diagram - Chấm điểm báo cáo

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào đợt báo cáo cụ thể]
    A --> B[Xem danh sách báo cáo đã nộp]
    B --> C{Có báo cáo?}
    
    C -->|Không| D[Hiển thị: Chưa có báo cáo nào]
    D --> End1([Kết thúc])
    
    C -->|Có| E[Hiển thị danh sách báo cáo]
    E --> F[Lọc theo sinh viên của công ty]
    F --> G[Chọn báo cáo cần chấm]
    G --> H[Xem thông tin sinh viên]
    H --> I[Click 'Tải xuống' file báo cáo]
    I --> J[Đọc và đánh giá báo cáo]
    J --> K{Đã có điểm?}
    
    K -->|Có| L[Hiển thị điểm cũ]
    L --> M[Chế độ: Cập nhật điểm]
    
    K -->|Không| N[Hiển thị form nhập điểm]
    N --> O[Chế độ: Chấm điểm mới]
    
    M --> P[Nhập/Sửa điểm 0-10]
    O --> P
    
    P --> Q[Click 'Lưu điểm']
    Q --> R{Điểm hợp lệ?}
    
    R -->|Không| S[Hiển thị lỗi: Điểm 0-10]
    S --> P
    
    R -->|Có| T[Cập nhật Report.score]
    T --> U[Lưu vào database]
    U --> V[Hiển thị thông báo thành công]
    V --> W[Cập nhật danh sách]
    W --> End2([Kết thúc])
```

### Sequence Diagram - Chấm điểm báo cáo

```mermaid
sequenceDiagram
    actor Company as Công ty
    participant Browser
    participant Controller as CompanyController
    participant Service as CompanyService
    participant ReportPeriodRepo as ReportPeriodRepository
    participant ReportRepo as ReportRepository
    participant RegRepo as RegistrationRepository
    participant FileSystem as File System
    participant DB as Database
    
    Note over Company,DB: Xem chi tiết đợt báo cáo
    
    Company->>Browser: Click vào đợt báo cáo
    Browser->>Controller: GET /company/report-periods/{id}/reports
    
    Controller->>Service: getReportsByReportPeriod(companyId, reportPeriodId)
    Service->>ReportPeriodRepo: findById(reportPeriodId)
    ReportPeriodRepo->>DB: SELECT * FROM report_periods WHERE id=?
    DB->>ReportPeriodRepo: Return report period
    
    Service->>ReportRepo: findByReportPeriod(reportPeriod)
    ReportRepo->>DB: SELECT * FROM reports WHERE report_period_id=?
    DB->>ReportRepo: Return all reports
    
    loop For each report
        Service->>RegRepo: Check if student belongs to company
        RegRepo->>DB: SELECT * FROM registrations WHERE student_id=? AND company_id=?
        
        alt Student belongs to company
            DB->>RegRepo: Return registration
            Service->>Service: Include report in list
        else Student not from company
            DB->>RegRepo: Empty
            Service->>Service: Skip report
        end
    end
    
    Service->>Controller: Return filtered reports
    Controller->>Browser: Render report-period-detail.html
    Browser->>Company: Hiển thị báo cáo của sinh viên công ty
    
    Note over Company,DB: Tải xuống báo cáo
    
    Company->>Browser: Click "Tải xuống"
    Browser->>Controller: GET /files/download?path={filePath}
    Controller->>FileSystem: Read file
    FileSystem->>Controller: File content
    Controller->>Browser: Return file
    Browser->>Company: Download file
    
    Note over Company,DB: Chấm điểm báo cáo
    
    Company->>Browser: Nhập điểm và click "Lưu"
    Browser->>Controller: POST /company/report-periods/{periodId}/grade/{reportId}
    Note over Browser,Controller: score (0-10)
    
    Controller->>Controller: Validate score
    
    Controller->>Service: gradeReport(companyId, reportId, score)
    Service->>ReportRepo: findById(reportId)
    ReportRepo->>DB: SELECT * FROM reports WHERE id=?
    DB->>ReportRepo: Return report
    
    Service->>RegRepo: Verify student belongs to company
    RegRepo->>DB: SELECT registration
    DB->>RegRepo: Return registration
    
    Service->>Service: Update report.score
    Service->>ReportRepo: save(report)
    ReportRepo->>DB: UPDATE reports SET score=? WHERE id=?
    DB->>ReportRepo: Updated
    
    Service->>Controller: Success
    Controller->>Browser: Redirect back with success
    Browser->>Company: Hiển thị thông báo thành công
```

---

## 📊 TỔNG KẾT

### Các chức năng chính của Công ty:
1. ✅ **Cập nhật thông tin** - Quản lý profile công ty
2. ✅ **Duyệt đơn đăng ký** - Xét duyệt sinh viên thực tập
3. ✅ **Đánh giá sinh viên** - Chấm điểm và nhận xét
4. ✅ **Quản lý đợt báo cáo** - Tạo đợt báo cáo cho sinh viên
5. ✅ **Chấm điểm báo cáo** - Đánh giá báo cáo sinh viên nộp

### Luồng dữ liệu chính:
- **Student** → **Registration** (PENDING) → **Company** (duyệt) → **APPROVED**
- **Company** → **ReportPeriod** (tạo) → **Student** (nộp Report)
- **Company** → **Evaluation** (đánh giá) → **Student** (xem)

### Vai trò quan trọng:
- Tiếp nhận và quản lý sinh viên thực tập
- Đánh giá năng lực thực tế của sinh viên
- Tạo đợt báo cáo và chấm điểm
- Cung cấp feedback cho sinh viên

### Quy trình duyệt đơn:
1. Sinh viên gửi đơn → Status: PENDING
2. Công ty duyệt → Status: APPROVED, companyApproved: true
3. Admin duyệt cuối → adminApproved: true
4. Sinh viên chính thức thực tập tại công ty
