# SƠ ĐỒ ACTIVITY VÀ SEQUENCE - GIẢNG VIÊN

## 📋 MỤC LỤC
1. [Đề xuất công ty liên kết](#1-đề-xuất-công-ty-liên-kết)
2. [Xem danh sách sinh viên](#2-xem-danh-sách-sinh-viên)
3. [Chấm điểm sinh viên](#3-chấm-điểm-sinh-viên)
4. [Quản lý đợt báo cáo](#4-quản-lý-đợt-báo-cáo)
5. [Chấm điểm báo cáo](#5-chấm-điểm-báo-cáo)

---

## 1. ĐỀ XUẤT CÔNG TY LIÊN KẾT

### Activity Diagram - Đề xuất công ty

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào menu 'Thêm công ty']
    A --> B[Hiển thị form đề xuất công ty]
    B --> C[Nhập tên công ty]
    C --> D[Nhập địa chỉ]
    D --> E[Nhập số điện thoại]
    E --> F[Nhập email]
    F --> G[Nhập website tùy chọn]
    G --> H[Nhập mô tả về công ty]
    H --> I[Nhập số lượng SV có thể nhận]
    I --> J[Click 'Gửi đề xuất']
    
    J --> K{Validation OK?}
    K -->|Không| L[Hiển thị lỗi validation]
    L --> B
    
    K -->|Có| M[Tạo Company entity]
    M --> N[Set status = PENDING]
    N --> O[Set proposedBy = Lecturer]
    O --> P[Lưu vào database]
    P --> Q[Hiển thị thông báo thành công]
    Q --> R[Thông báo: Chờ Admin duyệt]
    R --> End([Kết thúc])
```

### Sequence Diagram - Đề xuất công ty

```mermaid
sequenceDiagram
    actor Lecturer as Giảng viên
    participant Browser
    participant Controller as LecturerController
    participant Service as LecturerService
    participant UserRepo as UserRepository
    participant CompanyRepo as CompanyRepository
    participant DB as Database
    
    Note over Lecturer,DB: Xem form đề xuất
    
    Lecturer->>Browser: Vào /lecturer/company-form
    Browser->>Controller: GET /lecturer/company-form
    Controller->>Browser: Render company-form.html
    Browser->>Lecturer: Hiển thị form
    
    Note over Lecturer,DB: Gửi đề xuất công ty
    
    Lecturer->>Browser: Điền form và click "Gửi"
    Browser->>Controller: POST /lecturer/company-form
    Note over Browser,Controller: name, address, phone<br/>email, website, description<br/>maxStudents
    
    Controller->>Controller: Validate input
    
    Controller->>Service: createCompany(lecturerId, companyData)
    
    Service->>UserRepo: Tạo User cho công ty
    Note over Service: email, name<br/>role=COMPANY
    Service->>UserRepo: save(user)
    UserRepo->>DB: INSERT INTO users
    DB->>UserRepo: User created
    
    Service->>Service: Tạo Company entity
    Note over Service: user, name, address<br/>phone, email, website<br/>description, maxStudents<br/>status=PENDING
    
    Service->>CompanyRepo: save(company)
    CompanyRepo->>DB: INSERT INTO companies
    DB->>CompanyRepo: Company created
    CompanyRepo->>Service: Return company
    
    Service->>Controller: Success
    Controller->>Browser: Redirect /lecturer/company-form?success
    Browser->>Lecturer: Hiển thị thông báo thành công
```

---

## 2. XEM DANH SÁCH SINH VIÊN

### Activity Diagram - Xem sinh viên phụ trách

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào menu 'Danh sách sinh viên']
    A --> B[Hệ thống tìm sinh viên được phân công]
    B --> C{Có sinh viên?}
    
    C -->|Không| D[Hiển thị: Chưa có sinh viên]
    D --> End1([Kết thúc])
    
    C -->|Có| E[Load danh sách sinh viên]
    E --> F[Load thông tin registration]
    F --> G[Load thông tin công ty]
    G --> H[Load tiến độ thực tập]
    H --> I[Hiển thị danh sách sinh viên]
    
    I --> J{Tìm kiếm?}
    J -->|Có| K[Nhập từ khóa tìm kiếm]
    K --> L[Lọc theo tên/MSSV/công ty]
    L --> M[Hiển thị kết quả lọc]
    M --> N{Xem chi tiết?}
    
    J -->|Không| N
    
    N -->|Có| O[Click vào sinh viên]
    O --> P[Hiển thị thông tin chi tiết]
    P --> Q[Hiển thị thông tin cá nhân]
    Q --> R[Hiển thị thông tin đăng ký]
    R --> S[Hiển thị tiến độ thực tập]
    S --> T[Hiển thị danh sách báo cáo]
    T --> U{Đánh giá?}
    
    N -->|Không| End2([Kết thúc])
    
    U -->|Có| V[Chuyển sang chức năng đánh giá]
    V --> End3([Kết thúc])
    
    U -->|Không| End2
```

### Sequence Diagram - Xem danh sách sinh viên

```mermaid
sequenceDiagram
    actor Lecturer as Giảng viên
    participant Browser
    participant Controller as LecturerController
    participant Service as LecturerService
    participant StudentRepo as StudentRepository
    participant RegRepo as RegistrationRepository
    participant ProgressRepo as ProgressRepository
    participant DB as Database
    
    Lecturer->>Browser: Vào /lecturer/student-list
    Browser->>Controller: GET /lecturer/student-list
    
    Controller->>Service: getMyStudents(lecturerId)
    
    Note over Service,DB: Tìm sinh viên được phân công
    
    Service->>StudentRepo: findByLecturer(lecturer)
    StudentRepo->>DB: SELECT * FROM students WHERE lecturer_id=?
    DB->>StudentRepo: Return students
    StudentRepo->>Service: List<Student>
    
    loop For each student
        Service->>RegRepo: findActiveRegistration(student)
        RegRepo->>DB: SELECT * FROM registrations WHERE student_id=? AND status='APPROVED'
        DB->>RegRepo: Return registration
        
        Service->>ProgressRepo: countProgress(student)
        ProgressRepo->>DB: SELECT COUNT(*) FROM internship_progress WHERE student_id=?
        DB->>ProgressRepo: Return count
    end
    
    Service->>Service: Tổng hợp dữ liệu
    Note over Service: Student + Registration<br/>+ Company + Progress count
    
    Service->>Controller: Return student list with details
    Controller->>Browser: Render student-list.html
    Browser->>Lecturer: Hiển thị danh sách sinh viên
    
    Note over Lecturer,Browser: Hiển thị thông tin
    Browser->>Lecturer: Tên, MSSV, Lớp
    Browser->>Lecturer: Công ty thực tập
    Browser->>Lecturer: Tiến độ (số tuần đã báo cáo)
    Browser->>Lecturer: Nút "Xem chi tiết", "Đánh giá"
```

---

## 3. CHẤM ĐIỂM SINH VIÊN

### Activity Diagram - Đánh giá sinh viên

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Từ danh sách sinh viên]
    A --> B[Click 'Đánh giá' sinh viên]
    B --> C[Hệ thống load thông tin sinh viên]
    C --> D[Kiểm tra đã đánh giá chưa]
    D --> E{Đã có đánh giá?}
    
    E -->|Có| F[Load đánh giá cũ]
    F --> G[Hiển thị form với dữ liệu cũ]
    G --> H[Chế độ: Cập nhật đánh giá]
    
    E -->|Không| I[Hiển thị form trống]
    I --> J[Chế độ: Tạo đánh giá mới]
    
    H --> K[Nhập/Sửa điểm kỹ năng 0-10]
    J --> K
    
    K --> L[Nhập/Sửa điểm thái độ 0-10]
    L --> M[Nhập/Sửa điểm kết quả công việc 0-10]
    M --> N[Nhập/Sửa điểm tổng kết 0-10]
    N --> O[Nhập/Sửa nhận xét]
    O --> P[Click 'Lưu đánh giá']
    
    P --> Q{Validation OK?}
    Q -->|Không| R[Hiển thị lỗi validation]
    R --> K
    
    Q -->|Có| S{Đã có đánh giá?}
    
    S -->|Có| T[Cập nhật Evaluation]
    T --> U[Update trong database]
    
    S -->|Không| V[Tạo Evaluation mới]
    V --> W[Set evaluatorType = LECTURER]
    W --> X[Set lecturer, student, registration]
    X --> Y[Insert vào database]
    
    U --> Z[Hiển thị thông báo thành công]
    Y --> Z
    Z --> AA[Redirect về danh sách sinh viên]
    AA --> End([Kết thúc])
```

### Sequence Diagram - Chấm điểm sinh viên

```mermaid
sequenceDiagram
    actor Lecturer as Giảng viên
    participant Browser
    participant Controller as LecturerController
    participant Service as LecturerService
    participant StudentRepo as StudentRepository
    participant RegRepo as RegistrationRepository
    participant EvalRepo as EvaluationRepository
    participant DB as Database
    
    Note over Lecturer,DB: Mở form đánh giá
    
    Lecturer->>Browser: Click "Đánh giá" sinh viên
    Browser->>Controller: GET /lecturer/evaluate/{studentId}
    
    Controller->>Service: getStudentForEvaluation(lecturerId, studentId)
    Service->>StudentRepo: findById(studentId)
    StudentRepo->>DB: SELECT * FROM students WHERE id=?
    DB->>StudentRepo: Return student
    
    Service->>RegRepo: findActiveRegistration(student)
    RegRepo->>DB: SELECT * FROM registrations WHERE student_id=? AND status='APPROVED'
    DB->>RegRepo: Return registration
    
    Service->>EvalRepo: findByStudentAndLecturer(student, lecturer)
    EvalRepo->>DB: SELECT * FROM evaluations WHERE student_id=? AND evaluator_type='LECTURER'
    
    alt Đã có đánh giá
        DB->>EvalRepo: Return evaluation
        EvalRepo->>Service: Evaluation exists
    else Chưa có đánh giá
        DB->>EvalRepo: Empty
        EvalRepo->>Service: null
    end
    
    Service->>Controller: Return student + registration + evaluation (if exists)
    Controller->>Browser: Render evaluate.html
    Browser->>Lecturer: Hiển thị form đánh giá
    
    Note over Lecturer,DB: Lưu đánh giá
    
    Lecturer->>Browser: Nhập điểm và nhận xét
    Lecturer->>Browser: Click "Lưu đánh giá"
    Browser->>Controller: POST /lecturer/evaluate/{studentId}
    Note over Browser,Controller: skillScore, attitudeScore<br/>workResultScore, totalScore<br/>comment
    
    Controller->>Controller: Validate scores (0-10)
    
    Controller->>Service: evaluateStudent(lecturerId, studentId, scores, comment)
    Service->>RegRepo: findActiveRegistration(student)
    RegRepo->>DB: SELECT registration
    DB->>RegRepo: Return registration
    
    Service->>EvalRepo: findByStudentAndLecturer(student, lecturer)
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
        Note over Service: student, registration<br/>lecturer, evaluatorType=LECTURER<br/>scores, comment
        Service->>EvalRepo: save(evaluation)
        EvalRepo->>DB: INSERT INTO evaluations
        DB->>EvalRepo: Created
    end
    
    EvalRepo->>Service: Return evaluation
    Service->>Controller: Success
    Controller->>Browser: Redirect /lecturer/student-list?success
    Browser->>Lecturer: Hiển thị thông báo thành công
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
    Q --> R[Set creatorType = LECTURER]
    R --> S[Set createdBy = Lecturer]
    S --> T[Lưu vào database]
    T --> U[Hiển thị thông báo thành công]
    U --> V[Reload danh sách đợt báo cáo]
    V --> End([Kết thúc])
```

### Activity Diagram - Cập nhật/Xóa đợt báo cáo

```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Từ danh sách đợt báo cáo]
    A --> B{Chọn hành động}
    
    B -->|Cập nhật| C[Click 'Sửa' đợt báo cáo]
    C --> D[Load thông tin đợt]
    D --> E[Hiển thị form với dữ liệu cũ]
    E --> F[Sửa thông tin cần thiết]
    F --> G[Click 'Cập nhật']
    G --> H{Validation OK?}
    H -->|Không| I[Hiển thị lỗi]
    I --> E
    H -->|Có| J[Update ReportPeriod]
    J --> K[Lưu vào database]
    K --> L[Thông báo thành công]
    L --> End1([Kết thúc])
    
    B -->|Xóa| M[Click 'Xóa' đợt báo cáo]
    M --> N{Có báo cáo đã nộp?}
    N -->|Có| O[Hiển thị lỗi: Không thể xóa]
    O --> End2([Kết thúc])
    N -->|Không| P[Hiển thị xác nhận xóa]
    P --> Q{Xác nhận?}
    Q -->|Không| End3([Kết thúc])
    Q -->|Có| R[Xóa ReportPeriod]
    R --> S[Delete từ database]
    S --> T[Thông báo thành công]
    T --> End4([Kết thúc])
    
    B -->|Xem chi tiết| U[Click vào đợt báo cáo]
    U --> V[Load danh sách báo cáo đã nộp]
    V --> W[Hiển thị thông tin sinh viên]
    W --> X[Hiển thị file báo cáo]
    X --> Y[Hiển thị điểm nếu có]
    Y --> End5([Kết thúc])
```

### Sequence Diagram - Quản lý đợt báo cáo

```mermaid
sequenceDiagram
    actor Lecturer as Giảng viên
    participant Browser
    participant Controller as LecturerController
    participant Service as LecturerService
    participant PeriodRepo as InternshipPeriodRepository
    participant ReportPeriodRepo as ReportPeriodRepository
    participant ReportRepo as ReportRepository
    participant DB as Database
    
    Note over Lecturer,DB: Xem danh sách đợt báo cáo
    
    Lecturer->>Browser: Vào /lecturer/report-periods
    Browser->>Controller: GET /lecturer/report-periods
    
    Controller->>Service: getMyReportPeriods(lecturerId)
    Service->>ReportPeriodRepo: findByCreatedBy(lecturer)
    ReportPeriodRepo->>DB: SELECT * FROM report_periods WHERE created_by=? AND creator_type='LECTURER'
    DB->>ReportPeriodRepo: Return report periods
    ReportPeriodRepo->>Service: List<ReportPeriod>
    
    Service->>PeriodRepo: findAll()
    PeriodRepo->>DB: SELECT * FROM internship_periods
    DB->>PeriodRepo: Return periods
    
    Service->>Controller: Return data
    Controller->>Browser: Render report-periods.html
    Browser->>Lecturer: Hiển thị danh sách
    
    Note over Lecturer,DB: Tạo đợt báo cáo mới
    
    Lecturer->>Browser: Điền form và click "Tạo"
    Browser->>Controller: POST /lecturer/report-periods
    Note over Browser,Controller: periodId, name<br/>description, startDate, endDate
    
    Controller->>Service: createReportPeriod(lecturerId, data)
    Service->>PeriodRepo: findById(periodId)
    PeriodRepo->>DB: SELECT period
    DB->>PeriodRepo: Return period
    
    Service->>Service: Create ReportPeriod
    Note over Service: period, name, description<br/>startDate, endDate<br/>creatorType=LECTURER<br/>createdBy=lecturer
    
    Service->>ReportPeriodRepo: save(reportPeriod)
    ReportPeriodRepo->>DB: INSERT INTO report_periods
    DB->>ReportPeriodRepo: Created
    
    Service->>Controller: Success
    Controller->>Browser: Redirect /lecturer/report-periods?success
    Browser->>Lecturer: Thông báo thành công
    
    Note over Lecturer,DB: Xem báo cáo đã nộp
    
    Lecturer->>Browser: Click vào đợt báo cáo
    Browser->>Controller: GET /lecturer/report-periods/{id}/reports
    
    Controller->>Service: getReportsByReportPeriod(reportPeriodId)
    Service->>ReportRepo: findByReportPeriod(reportPeriod)
    ReportRepo->>DB: SELECT * FROM reports WHERE report_period_id=?
    DB->>ReportRepo: Return reports
    ReportRepo->>Service: List<Report>
    
    Service->>Controller: Return reports with student info
    Controller->>Browser: Render report-period-detail.html
    Browser->>Lecturer: Hiển thị danh sách báo cáo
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
    E --> F[Chọn báo cáo cần chấm]
    F --> G[Xem thông tin sinh viên]
    G --> H[Click 'Tải xuống' file báo cáo]
    H --> I[Đọc và đánh giá báo cáo]
    I --> J{Đã có điểm?}
    
    J -->|Có| K[Hiển thị điểm cũ]
    K --> L[Chế độ: Cập nhật điểm]
    
    J -->|Không| M[Hiển thị form nhập điểm]
    M --> N[Chế độ: Chấm điểm mới]
    
    L --> O[Nhập/Sửa điểm 0-10]
    N --> O
    
    O --> P[Click 'Lưu điểm']
    P --> Q{Điểm hợp lệ?}
    
    Q -->|Không| R[Hiển thị lỗi: Điểm 0-10]
    R --> O
    
    Q -->|Có| S[Cập nhật Report.score]
    S --> T[Lưu vào database]
    T --> U[Hiển thị thông báo thành công]
    U --> V[Cập nhật danh sách]
    V --> End2([Kết thúc])
```

### Sequence Diagram - Chấm điểm báo cáo

```mermaid
sequenceDiagram
    actor Lecturer as Giảng viên
    participant Browser
    participant Controller as LecturerController
    participant Service as LecturerService
    participant ReportPeriodRepo as ReportPeriodRepository
    participant ReportRepo as ReportRepository
    participant FileSystem as File System
    participant DB as Database
    
    Note over Lecturer,DB: Xem chi tiết đợt báo cáo
    
    Lecturer->>Browser: Click vào đợt báo cáo
    Browser->>Controller: GET /lecturer/report-periods/{id}/reports
    
    Controller->>Service: getReportsByReportPeriod(reportPeriodId)
    Service->>ReportPeriodRepo: findById(reportPeriodId)
    ReportPeriodRepo->>DB: SELECT * FROM report_periods WHERE id=?
    DB->>ReportPeriodRepo: Return report period
    
    Service->>ReportRepo: findByReportPeriod(reportPeriod)
    ReportRepo->>DB: SELECT * FROM reports WHERE report_period_id=?
    DB->>ReportRepo: Return reports
    ReportRepo->>Service: List<Report>
    
    Service->>Controller: Return reports with details
    Controller->>Browser: Render report-period-detail.html
    Browser->>Lecturer: Hiển thị danh sách báo cáo
    
    Note over Browser,Lecturer: Hiển thị thông tin
    Browser->>Lecturer: Tên sinh viên, MSSV
    Browser->>Lecturer: Tiêu đề báo cáo
    Browser->>Lecturer: Ngày nộp
    Browser->>Lecturer: Điểm (nếu đã chấm)
    Browser->>Lecturer: Nút "Tải xuống", "Chấm điểm"
    
    Note over Lecturer,DB: Tải xuống báo cáo
    
    Lecturer->>Browser: Click "Tải xuống"
    Browser->>Controller: GET /files/download?path={filePath}
    Controller->>FileSystem: Read file
    FileSystem->>Controller: File content
    Controller->>Browser: Return file
    Browser->>Lecturer: Download file
    
    Note over Lecturer,DB: Chấm điểm báo cáo
    
    Lecturer->>Browser: Nhập điểm và click "Lưu"
    Browser->>Controller: POST /lecturer/report-periods/{periodId}/grade/{reportId}
    Note over Browser,Controller: score (0-10)
    
    Controller->>Controller: Validate score
    
    Controller->>Service: gradeReport(reportId, score)
    Service->>ReportRepo: findById(reportId)
    ReportRepo->>DB: SELECT * FROM reports WHERE id=?
    DB->>ReportRepo: Return report
    
    Service->>Service: Update report.score
    Service->>ReportRepo: save(report)
    ReportRepo->>DB: UPDATE reports SET score=? WHERE id=?
    DB->>ReportRepo: Updated
    
    Service->>Controller: Success
    Controller->>Browser: Redirect back with success
    Browser->>Lecturer: Hiển thị thông báo thành công
```

---

## 📊 TỔNG KẾT

### Các chức năng chính của Giảng viên:
1. ✅ **Đề xuất công ty** - Tạo công ty mới chờ Admin duyệt
2. ✅ **Xem sinh viên** - Danh sách sinh viên được phân công
3. ✅ **Chấm điểm sinh viên** - Đánh giá kỹ năng, thái độ, kết quả
4. ✅ **Quản lý đợt báo cáo** - Tạo, sửa, xóa đợt báo cáo
5. ✅ **Chấm điểm báo cáo** - Xem và chấm điểm báo cáo sinh viên nộp

### Luồng dữ liệu chính:
- **Lecturer** → **Company** (đề xuất) → **Admin** (duyệt)
- **Lecturer** ← **Student** (được phân công)
- **Lecturer** → **ReportPeriod** (tạo) → **Student** (nộp Report)
- **Lecturer** → **Evaluation** (chấm điểm) → **Student** (xem)

### Vai trò quan trọng:
- Hướng dẫn và theo dõi sinh viên
- Tạo đợt báo cáo và chấm điểm
- Đánh giá kết quả thực tập
- Đề xuất công ty liên kết mới
