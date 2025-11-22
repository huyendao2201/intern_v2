# Diagrams Overview

Các sơ đồ sau đây mô tả kiến trúc và luồng nghiệp vụ chính hiện có trong hệ thống quản lý thực tập. Tất cả đều sử dụng cú pháp Mermaid để dễ dàng nhúng vào tài liệu hoặc wiki.

## Class Diagram

```mermaid
classDiagram
    direction LR
    class User {
        Long id
        String email
        String password
        Role role
        boolean enabled
    }
    class Student {
        Long id
        String studentCode
        String className
        User user
    }
    class Lecturer {
        Long id
        String code
        String department
        User user
    }
    class Company {
        Long id
        String name
        CompanyStatus status
        User user
    }
    class InternshipPeriod {
        Long id
        String name
        LocalDate startDate
        LocalDate endDate
    }
    class InternshipRegistration {
        Long id
        RegistrationStatus status
        LocalDateTime createdAt
    }
    class Evaluation {
        Long id
        EvaluatorType evaluatorType
        Double score
        Double skillScore
        Double attitudeScore
        Double workResultScore
    }
    class Report {
        Long id
        ReportType type
        Double lecturerScore
        Double companyScore
        String attachmentPath
    }
    class ProgressLog {
        Long id
        String content
        LocalDate reportDate
    }

    User <|-- Student
    User <|-- Lecturer
    User <|-- Company
    InternshipRegistration --> Student : student
    InternshipRegistration --> Company : company
    InternshipRegistration --> InternshipPeriod : period
    Evaluation --> Student : student
    Evaluation --> InternshipRegistration : registration
    Evaluation --> Lecturer : lecturer (optional)
    Evaluation --> Company : company (optional)
    Report --> Student : student
    Report --> InternshipRegistration : registration
    Report --> Lecturer : reviewer
    ProgressLog --> Student : student
    ProgressLog --> InternshipRegistration : registration
```

## Activity Diagram – User Journey

```mermaid
flowchart TD
    A[Đăng nhập Google/Spring Security] --> B{Có hồ sơ?}
    B -- Không --> C[Chọn vai trò]
    C --> D[Điền hồ sơ tương ứng]
    D --> E[Hoàn tất đăng ký]
    B -- Có --> F[Chuyển tới Dashboard]
    E --> F
    F --> G{Vai trò}
    G -- Student --> H[Đăng ký kỳ thực tập]
    G -- Lecturer --> I[Theo dõi sinh viên & đánh giá]
    G -- Company --> J[Duyệt sinh viên & chấm điểm]
    G -- Admin --> K[Quản lý kỳ, công ty, thống kê]
    H --> L[Upload báo cáo & cập nhật tiến độ]
    L --> M[Xem đánh giá]
    I --> M
    J --> M
    K --> N[Export thống kê/điểm]
```

## Activity Diagram – Đăng ký thực tập

```mermaid
flowchart LR
    S0[Student Dashboard] --> S1[Chọn kỳ thực tập]
    S1 --> S2[Chọn công ty được duyệt]
    S2 --> S3[Điền lý do & gửi đăng ký]
    S3 --> S4[RegistrationService lưu yêu cầu]
    S4 --> S5[Company xem yêu cầu]
    S5 --> S6{Chấp nhận?}
    S6 -- Có --> S7[Company approve]
    S6 -- Không --> S8[Company reject]
    S7 --> S9[Admin duyệt cuối cùng]
    S9 --> S10[Trạng thái APPROVED]
    S8 --> S11[Thông báo sinh viên & cập nhật trạng thái]
```

## Activity Diagram – Đăng ký thực tập chi tiết (Swimlane)

```mermaid
flowchart LR
    subgraph Student
        ST0[Dashboard]
        ST1[Chọn kỳ còn mở]
        ST2[Chọn công ty còn quota]
        ST3[Điền ghi chú, upload CV]
        ST4[Gửi đăng ký]
        ST5[Nhận thông báo trạng thái]
    end

    subgraph System
        SYS0[Kiểm tra hồ sơ đầy đủ]
        SYS1[Xác minh chưa đăng ký kỳ này]
        SYS2[Tạo Registration status=PENDING_COMPANY]
        SYS3[Gửi email/notification cho công ty]
        SYS4[Log timeline & audit]
        SYS5[Đẩy thông báo tới sinh viên]
    end

    subgraph Company
        CP0[Nhận thông báo đăng ký]
        CP1[Kiểm tra quota / tiêu chí]
        CP2{Đạt yêu cầu?}
        CP3[Approve -> status=APPROVED_COMPANY]
        CP4[Reject -> status=REJECTED]
        CP5[Gửi ghi chú phản hồi]
    end

    subgraph Admin
        AD0[Nhận danh sách APPROVED_COMPANY]
        AD1[Xem chi tiết hồ sơ/đợt]
        AD2{Đủ điều kiện?}
        AD3[Approve cuối -> status=APPROVED]
        AD4[Reject cuối -> status=REJECTED_FINAL]
        AD5[Phân công giảng viên]
    end

    ST0 --> ST1 --> ST2 --> ST3 --> ST4
    ST4 --> SYS0 --> SYS1 --> SYS2 --> SYS3 --> CP0
    CP0 --> CP1 --> CP2
    CP2 -- Không --> CP4 --> CP5 --> SYS4 --> SYS5 --> ST5
    CP2 -- Có --> CP3 --> SYS4
    SYS4 --> AD0 --> AD1 --> AD2
    AD2 -- Có --> AD3 --> AD5 --> SYS5
    AD2 -- Không --> AD4 --> SYS5
```

## Activity Diagram – Đánh giá & Báo cáo

```mermaid
flowchart TD
    R1[Student nộp báo cáo + file] --> R2[ReportService lưu file qua FileStorageService]
    R2 --> R3[Giảng viên kiểm tra]
    R3 --> R4[Giảng viên chấm điểm]
    R4 --> R5[Công ty chấm điểm (EvaluatorType COMPANY)]
    R5 --> R6[EvaluationService tổng hợp điểm]
    R6 --> R7[ReportExportService xuất bảng điểm]
```

## Activity Diagram – Quản lý tiến độ & báo cáo sinh viên

```mermaid
flowchart LR
    P0[Student Dashboard] --> P1[Xem kỳ đang tham gia]
    P1 --> P2{Có bản ghi tiến độ tuần?}
    P2 -- Không --> P3[Thêm bản ghi mới]
    P3 --> P4[Đính kèm file/ảnh minh chứng]
    P4 --> P5[Submit ProgressLog]
    P5 --> P6[ProgressLogService lưu bản ghi]
    P2 -- Có --> P7[Chỉnh sửa bản ghi]
    P7 --> P6
    P6 --> P8[Lecturer xem tiến độ]
    P8 --> P9[Lecturer phản hồi]
    P9 --> P10[Student nhận thông báo]
    P8 --> P11[Lecturer đánh giá theo mốc]
    P11 --> P12[Điểm/nhận xét cập nhật vào Evaluation]
```

## Activity Diagram – Quản lý công ty & đề xuất (Giảng viên)

```mermaid
flowchart TD
    L0[Lecturer Dashboard] --> L1[Chọn menu Công ty]
    L1 --> L2{Công ty đã liên kết?}
    L2 -- Có --> L3[Xem danh sách & chi tiết]
    L2 -- Không --> L4[Nhập đề xuất công ty]
    L4 --> L5[Upload tài liệu minh chứng]
    L5 --> L6[Submit đề xuất]
    L6 --> L7[CompanyProposalService lưu + trạng thái PENDING]
    L7 --> L8[Admin xét duyệt]
    L3 --> L9[Áp dụng bộ lọc, tìm kiếm]
    L9 --> L10[Phân công công ty cho sinh viên]
```

## Activity Diagram – Duyệt công ty & kỳ thực tập (Admin)

```mermaid
flowchart TD
    A0[Admin Dashboard] --> A1[Menu Công ty]
    A1 --> A2[Xem danh sách PENDING]
    A2 --> A3{Đủ điều kiện?}
    A3 -- Có --> A4[Approve company]
    A3 -- Không --> A5[Reject + ghi chú]
    A4 --> A6[Cập nhật trạng thái APPROVED]
    A5 --> A6
    A6 --> A7[Thông báo tới company + lecturer đề xuất]
    A0 --> A8[Menu Kỳ thực tập]
    A8 --> A9[Tạo kỳ mới]
    A9 --> A10[Nhập tên, thời gian, mô tả]
    A10 --> A11[Phân công giảng viên phụ trách]
    A11 --> A12[Lưu kỳ + mapping LecturerPeriod]
    A12 --> A13[Mở kỳ cho sinh viên đăng ký]
```

## Sequence Diagram – Student Registration Flow

```mermaid
sequenceDiagram
    participant Student
    participant RegistrationController
    participant RegistrationService
    participant UserService

    Student->>RegistrationController: GET /register/role
    RegistrationController->>UserService: getCurrentUser()
    UserService-->>RegistrationController: Optional<User>
    alt needs registration
        Student->>RegistrationController: POST /register/role (role)
        RegistrationController->>UserService: saveUser(role)
        RegistrationController-->>Student: Redirect profile form
        Student->>RegistrationController: POST profile form
        RegistrationController->>RegistrationService: createProfile(...)
        RegistrationService-->>RegistrationController: success
        RegistrationController-->>Student: Redirect dashboard
    else already registered
        RegistrationController-->>Student: Redirect dashboard
    end
```

## Sequence Diagram – Internship Registration Approval

```mermaid
sequenceDiagram
    participant Student
    participant StudentController
    participant RegistrationService
    participant Company
    participant Admin

    Student->>StudentController: POST /student/register/{period}
    StudentController->>RegistrationService: submitRegistration()
    RegistrationService-->>StudentController: Registration CREATED
    StudentController-->>Student: Thông báo tạo đơn
    Company->>RegistrationService: reviewRegistration()
    alt approve
        RegistrationService->>Admin: notifyForFinalApproval()
        Admin->>RegistrationService: finalizeApproval()
        RegistrationService-->>Admin: status APPROVED
        Admin-->>Student: thông báo kết quả
    else reject
        RegistrationService-->>Student: trạng thái REJECTED
    end
```

## Sequence Diagram – Quy trình đăng ký thực tập chi tiết

```mermaid
sequenceDiagram
    participant Student
    participant StudentController
    participant RegistrationService
    participant NotificationService
    participant CompanyPortal
    participant AdminPortal

    Student->>StudentController: GET /student/periods
    StudentController->>RegistrationService: listOpenPeriods()
    RegistrationService-->>StudentController: periods + quota
    StudentController-->>Student: render form
    Student->>StudentController: POST /student/registrations (periodId, companyId, note, CV)
    StudentController->>RegistrationService: createRegistration(dto)
    RegistrationService->>RegistrationService: validateProfile()
    RegistrationService->>RegistrationService: ensureNoDuplicate()
    alt hợp lệ
        RegistrationService-->>StudentController: Registration status=PENDING_COMPANY
        StudentController-->>Student: hiển thị "Đang chờ công ty"
        RegistrationService->>NotificationService: notifyCompany(registration)
        CompanyPortal->>RegistrationService: review(registrationId, decision, remark)
        alt company approves
            RegistrationService->>NotificationService: notifyAdminFinalApproval()
            AdminPortal->>RegistrationService: finalize(registrationId, approve=true)
            RegistrationService-->>AdminPortal: status APPROVED
            RegistrationService->>NotificationService: notifyStudentSuccess()
        else company rejects
            RegistrationService-->>CompanyPortal: status REJECTED
            RegistrationService->>NotificationService: notifyStudentRejected(remark)
        end
    else lỗi/thiếu dữ liệu
        RegistrationService-->>StudentController: error message (profile/quota/file)
        StudentController-->>Student: hiển thị lỗi chi tiết
    end
```

## Sequence Diagram – Evaluation & Report Export

```mermaid
sequenceDiagram
    participant Lecturer
    participant CompanyRep
    participant EvaluationService
    participant ReportExportService
    participant Admin

    Lecturer->>EvaluationService: submitLecturerEvaluation(score set)
    EvaluationService-->>Lecturer: saved
    CompanyRep->>EvaluationService: submitCompanyEvaluation(scores)
    EvaluationService-->>CompanyRep: saved
    Admin->>ReportExportService: exportScoreSheet(period, company)
    ReportExportService->>EvaluationService: fetch evaluations
    ReportExportService->>ReportRepository: findAll reports
    ReportRepository-->>ReportExportService: report data
    ReportExportService-->>Admin: Excel byte[]
```

## Sequence Diagram – Progress Logging & Feedback

```mermaid
sequenceDiagram
    participant Student
    participant ProgressController
    participant ProgressService
    participant FileStorageService
    participant Lecturer

    Student->>ProgressController: POST /student/progress (content, files)
    ProgressController->>ProgressService: createLog(...)
    alt has attachment
        ProgressService->>FileStorageService: store(progress-file)
        FileStorageService-->>ProgressService: filePath
    end
    ProgressService-->>ProgressController: ProgressLog saved
    ProgressController-->>Student: Toast success
    Lecturer->>ProgressController: GET /lecturer/progress/{student}
    ProgressController->>ProgressService: findByStudent()
    ProgressService-->>ProgressController: logs
    ProgressController-->>Lecturer: timeline view
    Lecturer->>ProgressController: POST /lecturer/progress/{log}/comment
    ProgressController->>ProgressService: addComment(...)
    ProgressService-->>Lecturer: comment saved
```

## Sequence Diagram – Lecturer Company Proposal

```mermaid
sequenceDiagram
    participant Lecturer
    participant CompanyController
    participant CompanyService
    participant Admin

    Lecturer->>CompanyController: GET /lecturer/company/new
    CompanyController-->>Lecturer: Form
    Lecturer->>CompanyController: POST /lecturer/company (payload)
    CompanyController->>CompanyService: proposeCompany()
    CompanyService-->>CompanyController: status PENDING
    CompanyController-->>Lecturer: thông báo chờ duyệt
    Admin->>CompanyService: reviewProposal(id)
    alt approve
        CompanyService->>CompanyService: update status APPROVED
        CompanyService-->>Admin: success
        CompanyService-->>Lecturer: notify approved
    else reject
        CompanyService-->>Admin: rejected
        CompanyService-->>Lecturer: notify reason
    end
```

## Sequence Diagram – Company Evaluation Submission

```mermaid
sequenceDiagram
    participant CompanyRep
    participant CompanyController
    participant EvaluationService
    participant Student

    CompanyRep->>CompanyController: GET /company/requests
    CompanyController-->>CompanyRep: list registrations
    CompanyRep->>CompanyController: POST /company/evaluations
    CompanyController->>EvaluationService: submitCompanyEvaluation(dto)
    EvaluationService-->>CompanyController: saved
    CompanyController-->>CompanyRep: hiển thị trạng thái DONE
    EvaluationService-->>Student: notify new evaluation
```

## Sequence Diagram – Admin Internship Period Management

```mermaid
sequenceDiagram
    participant Admin
    participant PeriodController
    participant InternshipPeriodService
    participant LecturerService

    Admin->>PeriodController: GET /admin/periods
    PeriodController->>InternshipPeriodService: listAll()
    InternshipPeriodService-->>PeriodController: periods
    PeriodController-->>Admin: table view
    Admin->>PeriodController: POST /admin/periods (form data)
    PeriodController->>InternshipPeriodService: createPeriod(form)
    InternshipPeriodService-->>PeriodController: newPeriod
    Admin->>PeriodController: POST /admin/periods/{id}/assign-lecturer
    PeriodController->>LecturerService: assignToPeriod(lecturerId, periodId)
    LecturerService-->>PeriodController: mapping saved
    PeriodController-->>Admin: success + refresh
```

> Có thể nhúng trực tiếp tài liệu này vào hệ thống confluence/wiki bằng cách copy phần mã Mermaid tương ứng.


