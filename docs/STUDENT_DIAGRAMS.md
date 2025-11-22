# SƠ ĐỒ ACTIVITY VÀ SEQUENCE - SINH VIÊN

## 📋 MỤC LỤC
1. [Đăng nhập và đăng ký](#1-đăng-nhập-và-đăng-ký)
2. [Đăng ký đợt thực tập](#2-đăng-ký-đợt-thực-tập)
3. [Quản lý tiến độ thực tập](#3-quản-lý-tiến-độ-thực-tập)
4. [Nộp báo cáo](#4-nộp-báo-cáo)
5. [Xem kết quả đánh giá](#5-xem-kết-quả-đánh-giá)

---

## 1. ĐĂNG NHẬP VÀ ĐĂNG KÝ

### Activity Diagram - Đăng nhập Google OAuth2

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Truy cập trang chủ]
    A --> B[Click 'Đăng nhập bằng Google']
    B --> C[Redirect đến Google OAuth2]
    C --> D{Xác thực thành công?}
    
    D -->|Không| E[Hiển thị lỗi]
    E --> End1([Kết thúc])
    
    D -->|Có| F{Đã có tài khoản?}
    
    F -->|Có| G{Đã có profile?}
    G -->|Có| H[Redirect đến Dashboard]
    H --> End2([Kết thúc])
    
    G -->|Không| I[Redirect đến trang chọn vai trò]
    F -->|Không| I
    
    I --> J[Chọn vai trò 'Sinh viên']
    J --> K[Hiển thị form đăng ký]
    K --> L[Điền thông tin cá nhân]
    L --> M{Validation OK?}
    
    M -->|Không| N[Hiển thị lỗi validation]
    N --> L
    
    M -->|Có| O[Lưu thông tin sinh viên]
    O --> P[Tạo User với role STUDENT]
    P --> Q[Redirect đến Student Dashboard]
    Q --> End3([Kết thúc])
```

### Sequence Diagram - Đăng nhập và đăng ký

```mermaid
sequenceDiagram
    actor Student as Sinh viên
    participant Browser
    participant App as Spring App
    participant OAuth as Google OAuth2
    participant DB as Database
    
    Student->>Browser: Truy cập /login
    Browser->>App: GET /login
    App->>Browser: Hiển thị trang login
    
    Student->>Browser: Click "Đăng nhập Google"
    Browser->>OAuth: Redirect OAuth2 authorize
    OAuth->>Student: Yêu cầu xác thực
    Student->>OAuth: Nhập credentials
    OAuth->>Browser: Redirect với code
    
    Browser->>App: GET /login/oauth2/code/google?code=xxx
    App->>OAuth: Exchange code for token
    OAuth->>App: Return access token + user info
    
    App->>DB: Tìm User theo email
    
    alt User đã tồn tại
        DB->>App: Return User
        App->>DB: Kiểm tra profile (Student)
        
        alt Đã có profile
            DB->>App: Return Student
            App->>Browser: Redirect /student/dashboard
        else Chưa có profile
            App->>Browser: Redirect /register/role
        end
    else User mới
        App->>DB: Tạo User mới
        DB->>App: User created
        App->>Browser: Redirect /register/role
    end
    
    Note over Student,DB: Đăng ký profile sinh viên
    
    Student->>Browser: Chọn role "Student"
    Browser->>App: POST /register/role
    App->>Browser: Redirect /register/profile/student
    
    Student->>Browser: Điền form (studentCode, className, phone, address)
    Browser->>App: POST /register/profile/student
    App->>App: Validate dữ liệu
    App->>DB: Tạo Student entity
    DB->>App: Student created
    App->>DB: Update User.role = STUDENT
    DB->>App: Updated
    App->>Browser: Redirect /student/dashboard
    Browser->>Student: Hiển thị Dashboard
```

---

## 2. ĐĂNG KÝ ĐỢT THỰC TẬP

### Activity Diagram - Đăng ký đợt thực tập

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào menu 'Đợt thực tập']
    A --> B[Hệ thống load danh sách đợt thực tập]
    B --> C{Có đợt đang mở?}
    
    C -->|Không| D[Hiển thị thông báo: Chưa có đợt thực tập]
    D --> End1([Kết thúc])
    
    C -->|Có| E[Hiển thị danh sách đợt thực tập]
    E --> F[Sinh viên chọn đợt thực tập]
    F --> G[Hệ thống load danh sách công ty đã duyệt]
    
    G --> H{Có công ty khả dụng?}
    H -->|Không| I[Hiển thị: Chưa có công ty]
    I --> End2([Kết thúc])
    
    H -->|Có| J[Hiển thị danh sách công ty]
    J --> K[Sinh viên chọn công ty]
    K --> L[Nhập ghi chú tùy chọn]
    L --> M[Click 'Đăng ký']
    
    M --> N{Đã đăng ký đợt này?}
    N -->|Có| O[Hiển thị lỗi: Đã đăng ký]
    O --> End3([Kết thúc])
    
    N -->|Không| P[Tạo InternshipRegistration]
    P --> Q[Set status = PENDING]
    Q --> R[Set companyApproved = false]
    R --> S[Set adminApproved = false]
    S --> T[Lưu vào database]
    T --> U[Hiển thị thông báo thành công]
    U --> V[Redirect về trang đợt thực tập]
    V --> End4([Kết thúc])
```

### Sequence Diagram - Đăng ký đợt thực tập

```mermaid
sequenceDiagram
    actor Student as Sinh viên
    participant Browser
    participant Controller as StudentController
    participant Service as StudentService
    participant PeriodRepo as PeriodRepository
    participant CompanyRepo as CompanyRepository
    participant RegRepo as RegistrationRepository
    participant DB as Database
    
    Student->>Browser: Vào /student/periods
    Browser->>Controller: GET /student/periods
    Controller->>Service: getOpenPeriods()
    Service->>PeriodRepo: findAll()
    PeriodRepo->>DB: SELECT * FROM internship_periods
    DB->>PeriodRepo: Return periods
    PeriodRepo->>Service: List<InternshipPeriod>
    
    Service->>CompanyRepo: findByStatus(APPROVED)
    CompanyRepo->>DB: SELECT * FROM companies WHERE status='APPROVED'
    DB->>CompanyRepo: Return companies
    CompanyRepo->>Service: List<Company>
    
    Service->>Controller: Return data
    Controller->>Browser: Render periods.html
    Browser->>Student: Hiển thị form đăng ký
    
    Note over Student,DB: Sinh viên chọn và đăng ký
    
    Student->>Browser: Chọn period + company, nhập notes
    Student->>Browser: Click "Đăng ký"
    Browser->>Controller: POST /student/register-period
    
    Controller->>Service: registerPeriod(studentId, periodId, companyId, notes)
    Service->>RegRepo: findByStudentAndPeriod(student, period)
    RegRepo->>DB: SELECT * FROM registrations WHERE student_id=? AND period_id=?
    
    alt Đã đăng ký
        DB->>RegRepo: Return registration
        RegRepo->>Service: Registration exists
        Service->>Controller: Throw Exception
        Controller->>Browser: Redirect với error
        Browser->>Student: Hiển thị lỗi
    else Chưa đăng ký
        DB->>RegRepo: Empty result
        RegRepo->>Service: null
        
        Service->>Service: Create new Registration
        Note over Service: status=PENDING<br/>companyApproved=false<br/>adminApproved=false
        
        Service->>RegRepo: save(registration)
        RegRepo->>DB: INSERT INTO registrations
        DB->>RegRepo: Registration saved
        RegRepo->>Service: Return registration
        
        Service->>Controller: Success
        Controller->>Browser: Redirect /student/periods?success
        Browser->>Student: Hiển thị thông báo thành công
    end
```

---

## 3. QUẢN LÝ TIẾN ĐỘ THỰC TẬP

### Activity Diagram - Thêm tiến độ thực tập

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào menu 'Tiến độ']
    A --> B[Hệ thống load danh sách tiến độ đã thêm]
    B --> C[Hiển thị danh sách progress logs]
    C --> D[Click 'Thêm tiến độ mới']
    D --> E[Hiển thị form thêm tiến độ]
    
    E --> F[Nhập số tuần week]
    F --> G[Chọn ngày báo cáo reportDate]
    G --> H[Nhập nội dung công việc content]
    H --> I{Upload file?}
    
    I -->|Có| J[Chọn file đính kèm]
    J --> K[Validate file]
    K --> L{File hợp lệ?}
    L -->|Không| M[Hiển thị lỗi file]
    M --> I
    L -->|Có| N[Click 'Lưu']
    
    I -->|Không| N
    
    N --> O{Validation OK?}
    O -->|Không| P[Hiển thị lỗi validation]
    P --> E
    
    O -->|Có| Q{Có file upload?}
    Q -->|Có| R[Lưu file vào uploads/]
    R --> S[Lấy đường dẫn file]
    S --> T[Tạo InternshipProgress]
    
    Q -->|Không| T
    
    T --> U[Set student, registration, week, date, content]
    U --> V[Lưu vào database]
    V --> W[Hiển thị thông báo thành công]
    W --> X[Reload danh sách tiến độ]
    X --> End([Kết thúc])
```

### Sequence Diagram - Quản lý tiến độ

```mermaid
sequenceDiagram
    actor Student as Sinh viên
    participant Browser
    participant Controller as StudentController
    participant Service as StudentService
    participant ProgressRepo as ProgressRepository
    participant FileSystem as File System
    participant DB as Database
    
    Note over Student,DB: Xem danh sách tiến độ
    
    Student->>Browser: Vào /student/progress
    Browser->>Controller: GET /student/progress
    Controller->>Service: getMyProgress(studentId)
    Service->>ProgressRepo: findByStudent(student)
    ProgressRepo->>DB: SELECT * FROM internship_progress WHERE student_id=?
    DB->>ProgressRepo: Return progress list
    ProgressRepo->>Service: List<InternshipProgress>
    Service->>Controller: Return progress list
    Controller->>Browser: Render progress.html
    Browser->>Student: Hiển thị danh sách tiến độ
    
    Note over Student,DB: Thêm tiến độ mới
    
    Student->>Browser: Click "Thêm tiến độ"
    Browser->>Student: Hiển thị form
    
    Student->>Browser: Điền form (week, date, content, file)
    Browser->>Controller: POST /student/progress (multipart/form-data)
    
    Controller->>Controller: Validate input
    
    alt Có file upload
        Controller->>FileSystem: Lưu file
        FileSystem->>Controller: Return file path
    end
    
    Controller->>Service: addProgress(studentId, week, date, content, filePath)
    Service->>ProgressRepo: findActiveRegistration(student)
    ProgressRepo->>DB: SELECT registration WHERE student_id=? AND status='APPROVED'
    DB->>ProgressRepo: Return registration
    
    Service->>Service: Create InternshipProgress
    Note over Service: student, registration<br/>week, reportDate<br/>content, filePath
    
    Service->>ProgressRepo: save(progress)
    ProgressRepo->>DB: INSERT INTO internship_progress
    DB->>ProgressRepo: Progress saved
    ProgressRepo->>Service: Return progress
    
    Service->>Controller: Success
    Controller->>Browser: Redirect /student/progress?success
    Browser->>Student: Hiển thị thông báo thành công
```

---

## 4. NỘP BÁO CÁO

### Activity Diagram - Nộp báo cáo

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào menu 'Nộp báo cáo']
    A --> B[Load danh sách báo cáo đã nộp]
    B --> C[Load danh sách đợt báo cáo đang mở]
    C --> D{Có đợt báo cáo?}
    
    D -->|Không| E[Hiển thị: Chưa có đợt báo cáo]
    E --> End1([Kết thúc])
    
    D -->|Có| F[Hiển thị danh sách đợt báo cáo]
    F --> G[Hiển thị tiến độ nộp báo cáo %]
    G --> H[Sinh viên chọn đợt báo cáo]
    H --> I[Nhập tiêu đề báo cáo]
    I --> J[Nhập mô tả tùy chọn]
    J --> K[Chọn file báo cáo]
    
    K --> L{File hợp lệ?}
    L -->|Không| M[Hiển thị lỗi: File không hợp lệ]
    M --> K
    
    L -->|Có| N[Click 'Nộp báo cáo']
    N --> O{Đã nộp đợt này?}
    
    O -->|Có| P[Hiển thị lỗi: Đã nộp rồi]
    P --> End2([Kết thúc])
    
    O -->|Không| Q{Validation OK?}
    Q -->|Không| R[Hiển thị lỗi validation]
    R --> I
    
    Q -->|Có| S[Upload file lên server]
    S --> T[Lưu file vào uploads/reports/]
    T --> U[Tạo Report entity]
    U --> V[Set student, reportPeriod, title, description, filePath]
    V --> W[Lưu vào database]
    W --> X[Cập nhật tiến độ %]
    X --> Y[Hiển thị thông báo thành công]
    Y --> Z[Reload danh sách báo cáo]
    Z --> End3([Kết thúc])
```

### Sequence Diagram - Nộp báo cáo

```mermaid
sequenceDiagram
    actor Student as Sinh viên
    participant Browser
    participant Controller as StudentController
    participant Service as StudentService
    participant ReportPeriodRepo as ReportPeriodRepository
    participant ReportRepo as ReportRepository
    participant FileSystem as File System
    participant DB as Database
    
    Note over Student,DB: Xem trang nộp báo cáo
    
    Student->>Browser: Vào /student/upload-report
    Browser->>Controller: GET /student/upload-report
    
    Controller->>Service: getMyReports(studentId)
    Service->>ReportRepo: findByStudent(student)
    ReportRepo->>DB: SELECT * FROM reports WHERE student_id=?
    DB->>ReportRepo: Return reports
    ReportRepo->>Service: List<Report>
    
    Controller->>Service: getOpenReportPeriods()
    Service->>ReportPeriodRepo: findOpenPeriods()
    ReportPeriodRepo->>DB: SELECT * FROM report_periods WHERE end_date >= NOW()
    DB->>ReportPeriodRepo: Return report periods
    ReportPeriodRepo->>Service: List<ReportPeriod>
    
    Controller->>Service: calculateProgress(studentId)
    Service->>Service: Tính % = (số báo cáo đã nộp / tổng đợt) * 100
    
    Service->>Controller: Return all data
    Controller->>Browser: Render upload-report.html
    Browser->>Student: Hiển thị form + danh sách
    
    Note over Student,DB: Nộp báo cáo mới
    
    Student->>Browser: Chọn reportPeriod, nhập title, description, file
    Browser->>Controller: POST /student/upload-report (multipart)
    
    Controller->>Controller: Validate input
    Controller->>Service: submitReport(studentId, reportPeriodId, title, desc, file)
    
    Service->>ReportRepo: findByStudentAndReportPeriod(student, period)
    ReportRepo->>DB: SELECT * FROM reports WHERE student_id=? AND report_period_id=?
    
    alt Đã nộp rồi
        DB->>ReportRepo: Return report
        ReportRepo->>Service: Report exists
        Service->>Controller: Throw Exception
        Controller->>Browser: Redirect với error
        Browser->>Student: Hiển thị lỗi
    else Chưa nộp
        DB->>ReportRepo: Empty
        ReportRepo->>Service: null
        
        Service->>FileSystem: Lưu file
        FileSystem->>Service: Return file path
        
        Service->>Service: Create Report entity
        Note over Service: student, reportPeriod<br/>title, description<br/>filePath, score=null
        
        Service->>ReportRepo: save(report)
        ReportRepo->>DB: INSERT INTO reports
        DB->>ReportRepo: Report saved
        ReportRepo->>Service: Return report
        
        Service->>Controller: Success
        Controller->>Browser: Redirect /student/upload-report?success
        Browser->>Student: Hiển thị thông báo thành công
    end
```

---

## 5. XEM KẾT QUẢ ĐÁNH GIÁ

### Activity Diagram - Xem đánh giá

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào menu 'Đánh giá']
    A --> B[Hệ thống load đánh giá của sinh viên]
    B --> C[Tìm đánh giá từ Giảng viên]
    C --> D[Tìm đánh giá từ Công ty]
    D --> E{Có đánh giá?}
    
    E -->|Không| F[Hiển thị: Chưa có đánh giá]
    F --> End1([Kết thúc])
    
    E -->|Có| G[Hiển thị danh sách đánh giá]
    G --> H{Có đánh giá Giảng viên?}
    
    H -->|Có| I[Hiển thị thông tin đánh giá GV]
    I --> J[Hiển thị điểm kỹ năng]
    J --> K[Hiển thị điểm thái độ]
    K --> L[Hiển thị điểm kết quả công việc]
    L --> M[Hiển thị điểm tổng kết]
    M --> N[Hiển thị nhận xét]
    N --> O{Có đánh giá Công ty?}
    
    H -->|Không| O
    
    O -->|Có| P[Hiển thị thông tin đánh giá Công ty]
    P --> Q[Hiển thị các điểm số]
    Q --> R[Hiển thị nhận xét từ công ty]
    R --> S[Hiển thị thông tin đợt thực tập]
    S --> End2([Kết thúc])
    
    O -->|Không| S
```

### Sequence Diagram - Xem đánh giá

```mermaid
sequenceDiagram
    actor Student as Sinh viên
    participant Browser
    participant Controller as StudentController
    participant Service as StudentService
    participant EvalRepo as EvaluationRepository
    participant DB as Database
    
    Student->>Browser: Vào /student/evaluation
    Browser->>Controller: GET /student/evaluation
    
    Controller->>Service: getMyEvaluations(studentId)
    
    Note over Service,DB: Tìm đánh giá từ Giảng viên
    
    Service->>EvalRepo: findByStudentAndType(student, LECTURER)
    EvalRepo->>DB: SELECT * FROM evaluations WHERE student_id=? AND evaluator_type='LECTURER'
    DB->>EvalRepo: Return lecturer evaluations
    EvalRepo->>Service: List<Evaluation>
    
    Note over Service,DB: Tìm đánh giá từ Công ty
    
    Service->>EvalRepo: findByStudentAndType(student, COMPANY)
    EvalRepo->>DB: SELECT * FROM evaluations WHERE student_id=? AND evaluator_type='COMPANY'
    DB->>EvalRepo: Return company evaluations
    EvalRepo->>Service: List<Evaluation>
    
    Service->>Service: Tổng hợp dữ liệu
    Note over Service: Kết hợp đánh giá từ GV và Công ty<br/>Lấy thông tin registration, period
    
    Service->>Controller: Return evaluations data
    Controller->>Browser: Render evaluation.html
    Browser->>Student: Hiển thị đánh giá
    
    Note over Browser,Student: Hiển thị thông tin
    Browser->>Student: Đánh giá từ Giảng viên (nếu có)
    Browser->>Student: - Điểm kỹ năng, thái độ, kết quả
    Browser->>Student: - Điểm tổng kết, nhận xét
    Browser->>Student: Đánh giá từ Công ty (nếu có)
    Browser->>Student: - Điểm kỹ năng, thái độ, kết quả
    Browser->>Student: - Điểm tổng kết, nhận xét
    Browser->>Student: Thông tin kỳ thực tập
```

---

## 📊 TỔNG KẾT

### Các chức năng chính của Sinh viên:
1. ✅ **Đăng nhập OAuth2** - Xác thực qua Google
2. ✅ **Đăng ký profile** - Tạo hồ sơ sinh viên
3. ✅ **Đăng ký đợt thực tập** - Chọn công ty và đợt thực tập
4. ✅ **Quản lý tiến độ** - Cập nhật tiến độ theo tuần
5. ✅ **Nộp báo cáo** - Upload báo cáo theo đợt
6. ✅ **Xem đánh giá** - Xem kết quả từ GV và Công ty

### Luồng dữ liệu chính:
- **User** → **Student** → **InternshipRegistration** → **InternshipProgress** / **Report** → **Evaluation**

### Trạng thái quan trọng:
- Registration: `PENDING` → `APPROVED` / `REJECTED`
- Report: Chưa chấm → Đã chấm (có score)
- Evaluation: Từ LECTURER và/hoặc COMPANY
