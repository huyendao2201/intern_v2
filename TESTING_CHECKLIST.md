# 📋 DANH SÁCH CHỨC NĂNG ĐÃ HOÀN THÀNH - CHECKLIST TEST

## 🔐 I. XÁC THỰC & ĐĂNG KÝ

### ✅ Đăng nhập OAuth2 (Google)
- **URL**: `/login`
- **Chức năng**: Đăng nhập bằng tài khoản Google
- **Test**: 
  - [ ] Đăng nhập thành công với Google
  - [ ] Redirect đúng dashboard theo role
  - [ ] Xử lý lỗi khi đăng nhập thất bại

### ✅ Chọn vai trò & Đăng ký
- **URL**: `/register/role`
- **Chức năng**: Chọn vai trò (Student/Lecturer/Company)
- **Test**:
  - [ ] Hiển thị form chọn vai trò
  - [ ] Lưu vai trò đã chọn

### ✅ Đăng ký Sinh viên
- **URL**: `/register/profile/student` (GET, POST)
- **Chức năng**: Điền thông tin sinh viên
- **Test**:
  - [ ] Hiển thị form đăng ký
  - [ ] Submit thành công → redirect `/student/dashboard`
  - [ ] Validation các trường bắt buộc

### ✅ Đăng ký Giảng viên
- **URL**: `/register/profile/lecturer` (GET, POST)
- **Chức năng**: Điền thông tin giảng viên
- **Test**:
  - [ ] Hiển thị form đăng ký
  - [ ] Submit thành công → redirect `/lecturer/dashboard`
  - [ ] Validation các trường bắt buộc

### ✅ Đăng ký Công ty
- **URL**: `/register/profile/company` (GET, POST)
- **Chức năng**: Điền thông tin công ty
- **Test**:
  - [ ] Hiển thị form đăng ký
  - [ ] Submit thành công → redirect `/company/dashboard`
  - [ ] Status mặc định là PENDING
  - [ ] Validation các trường bắt buộc

---

## 🧑‍🎓 II. CHỨC NĂNG SINH VIÊN

### ✅ Dashboard Sinh viên
- **URL**: `/student/dashboard` (GET)
- **Chức năng**: Hiển thị tổng quan
- **Test**:
  - [ ] Hiển thị thông tin sinh viên
  - [ ] Hiển thị danh sách đăng ký thực tập
  - [ ] Hiển thị tiến độ thực tập (%)
  - [ ] Hiển thị danh sách nhật ký
  - [ ] Hiển thị danh sách báo cáo đã nộp
  - [ ] Hiển thị điểm đánh giá

### ✅ Đăng ký đợt thực tập
- **URL**: `/student/periods` (GET), `/student/register-period` (POST)
- **Chức năng**: Đăng ký công ty thực tập
- **Test**:
  - [ ] Hiển thị danh sách đợt thực tập đang mở
  - [ ] Hiển thị danh sách công ty đã được duyệt
  - [ ] Đăng ký thành công → status PENDING
  - [ ] Không cho đăng ký trùng đợt
  - [ ] Validation: periodId, companyId bắt buộc

### ✅ Quản lý tiến độ thực tập
- **URL**: `/student/progress` (GET, POST)
- **Chức năng**: Thêm nhật ký tiến độ
- **Test**:
  - [ ] Hiển thị danh sách nhật ký đã thêm
  - [ ] Thêm nhật ký mới (week, date, content, file)
  - [ ] Upload file đính kèm (nếu có)
  - [ ] Validation: week, date, content bắt buộc

### ✅ Nộp báo cáo & giấy xác nhận
- **URL**: `/student/upload-report` (GET, POST)
- **Chức năng**: Nộp báo cáo theo đợt
- **Test**:
  - [ ] Hiển thị danh sách báo cáo đã nộp
  - [ ] Hiển thị danh sách đợt báo cáo đang mở
  - [ ] Hiển thị tiến độ (%)
  - [ ] Nộp báo cáo mới (reportPeriodId, title, description, file)
  - [ ] Upload file báo cáo
  - [ ] Validation: reportPeriodId, title, file bắt buộc
  - [ ] Không cho nộp trùng đợt báo cáo

### ✅ Xem kết quả đánh giá
- **URL**: `/student/evaluation` (GET)
- **Chức năng**: Xem điểm đánh giá từ giảng viên và công ty
- **Test**:
  - [ ] Hiển thị điểm từ giảng viên (nếu có)
  - [ ] Hiển thị điểm từ công ty (nếu có)
  - [ ] Hiển thị comment, skillScore, attitudeScore, workResultScore
  - [ ] Hiển thị thông tin đợt thực tập

---

## 👨‍🏫 III. CHỨC NĂNG GIẢNG VIÊN

### ✅ Dashboard Giảng viên
- **URL**: `/lecturer/dashboard` (GET)
- **Chức năng**: Hiển thị tổng quan
- **Test**:
  - [ ] Hiển thị thông tin giảng viên
  - [ ] Hiển thị danh sách sinh viên phụ trách
  - [ ] Hiển thị công ty của từng sinh viên
  - [ ] Hiển thị đợt thực tập của từng sinh viên
  - [ ] Hiển thị danh sách công ty đã đăng ký

### ✅ Đăng ký công ty liên kết
- **URL**: `/lecturer/company-form` (GET, POST)
- **Chức năng**: Đăng ký công ty mới
- **Test**:
  - [ ] Hiển thị form đăng ký công ty
  - [ ] Submit thành công → status PENDING
  - [ ] Validation các trường bắt buộc

### ✅ Theo dõi sinh viên phụ trách
- **URL**: `/lecturer/student-list` (GET)
- **Chức năng**: Xem danh sách sinh viên
- **Test**:
  - [ ] Hiển thị danh sách sinh viên (pagination)
  - [ ] Tìm kiếm sinh viên theo keyword
  - [ ] Hiển thị thông tin: tên, MSSV, email, công ty, đợt thực tập

### ✅ Chấm điểm hướng dẫn
- **URL**: `/lecturer/evaluate/{studentId}` (GET, POST)
- **Chức năng**: Chấm điểm sinh viên
- **Test**:
  - [ ] Hiển thị form chấm điểm
  - [ ] Chấm điểm thành công (score, comment, skillScore, attitudeScore, workResultScore)
  - [ ] Cập nhật điểm nếu đã chấm trước đó
  - [ ] Validation: score bắt buộc, 0-10
  - [ ] EvaluatorType = LECTURER

### ✅ Quản lý đợt báo cáo
- **URL**: `/lecturer/report-periods` (GET, POST, UPDATE, DELETE)
- **Chức năng**: Tạo/cập nhật/xóa đợt báo cáo
- **Test**:
  - [ ] Hiển thị danh sách đợt báo cáo
  - [ ] Tạo đợt báo cáo mới (periodId, name, deadline, description)
  - [ ] Cập nhật đợt báo cáo
  - [ ] Xóa đợt báo cáo
  - [ ] Chỉ hiển thị đợt thực tập được phân công

### ✅ Quản lý đợt thực tập
- **URL**: `/lecturer/periods` (GET)
- **Chức năng**: Xem danh sách đợt thực tập được phân công
- **Test**:
  - [ ] Hiển thị danh sách đợt thực tập
  - [ ] Chỉ hiển thị đợt được phân công cho giảng viên này

### ✅ Chi tiết đợt thực tập
- **URL**: `/lecturer/periods/{periodId}` (GET)
- **Chức năng**: Xem chi tiết đợt thực tập
- **Test**:
  - [ ] Hiển thị thông tin đợt thực tập
  - [ ] Hiển thị danh sách sinh viên trong đợt
  - [ ] Hiển thị công ty của từng sinh viên
  - [ ] Hiển thị danh sách đợt báo cáo
  - [ ] Tạo đợt báo cáo từ trang này
  - [ ] Cập nhật/xóa đợt báo cáo từ trang này

---

## 🏢 IV. CHỨC NĂNG CÔNG TY

### ✅ Dashboard Công ty
- **URL**: `/company/dashboard` (GET)
- **Chức năng**: Hiển thị tổng quan
- **Test**:
  - [ ] Hiển thị thông tin công ty
  - [ ] Hiển thị danh sách đơn đăng ký (5 mới nhất)
  - [ ] Hiển thị status của công ty (APPROVED/PENDING/REJECTED)

### ✅ Cập nhật thông tin công ty
- **URL**: `/company/profile` (GET, POST)
- **Chức năng**: Chỉnh sửa thông tin công ty
- **Test**:
  - [ ] Hiển thị form với thông tin hiện tại
  - [ ] Cập nhật thành công
  - [ ] Validation các trường

### ✅ Duyệt đơn đăng ký thực tập
- **URL**: `/company/student-requests` (GET), `/company/approve-registration/{id}` (POST)
- **Chức năng**: Duyệt/từ chối đơn đăng ký
- **Test**:
  - [ ] Hiển thị danh sách đơn đăng ký (pagination)
  - [ ] Tìm kiếm theo keyword
  - [ ] Lọc theo status (PENDING/APPROVED/REJECTED)
  - [ ] Duyệt đơn → status APPROVED
  - [ ] Từ chối đơn → status REJECTED
  - [ ] Hiển thị thông tin sinh viên, đợt thực tập

### ✅ Chấm điểm thực tập sinh
- **URL**: `/company/evaluate/{studentId}` (GET, POST)
- **Chức năng**: Chấm điểm sinh viên
- **Test**:
  - [ ] Hiển thị form chấm điểm
  - [ ] Chấm điểm thành công (score, comment, skillScore, attitudeScore, workResultScore)
  - [ ] Cập nhật điểm nếu đã chấm trước đó
  - [ ] Validation: score bắt buộc, 0-10
  - [ ] EvaluatorType = COMPANY

### ✅ Quản lý đợt báo cáo
- **URL**: `/company/report-periods` (GET, POST, UPDATE, DELETE)
- **Chức năng**: Tạo/cập nhật/xóa đợt báo cáo
- **Test**:
  - [ ] Hiển thị danh sách đợt báo cáo
  - [ ] Tạo đợt báo cáo mới (periodId, name, deadline, description)
  - [ ] Cập nhật đợt báo cáo
  - [ ] Xóa đợt báo cáo

---

## 🏫 V. CHỨC NĂNG QUẢN TRỊ VIÊN

### ✅ Dashboard Admin
- **URL**: `/admin/dashboard` (GET)
- **Chức năng**: Hiển thị tổng quan
- **Test**:
  - [ ] Hiển thị danh sách công ty chờ duyệt (5 mới nhất)
  - [ ] Hiển thị danh sách đợt thực tập

### ✅ Xét duyệt công ty
- **URL**: `/admin/company-approval` (GET), `/admin/approve-company/{id}` (POST)
- **Chức năng**: Duyệt/từ chối công ty
- **Test**:
  - [ ] Hiển thị danh sách công ty chờ duyệt (pagination)
  - [ ] Duyệt công ty → status APPROVED
  - [ ] Từ chối công ty → status REJECTED
  - [ ] Hiển thị thông tin công ty đầy đủ

### ✅ Quản lý kỳ thực tập
- **URL**: `/admin/internship-periods` (GET, POST, UPDATE, DELETE)
- **Chức năng**: Tạo/cập nhật/xóa đợt thực tập
- **Test**:
  - [ ] Hiển thị danh sách đợt thực tập (pagination)
  - [ ] Tìm kiếm theo keyword
  - [ ] Lọc theo active status
  - [ ] Lọc theo giảng viên
  - [ ] Tạo đợt thực tập mới (name, startDate, endDate, active, lecturerId)
  - [ ] Cập nhật đợt thực tập
  - [ ] Xóa đợt thực tập
  - [ ] Phân công giảng viên cho đợt

### ✅ Thống kê & Báo cáo
- **URL**: `/admin/statistics` (GET)
- **Chức năng**: Xem thống kê tổng quan
- **Test**:
  - [ ] Hiển thị tổng số sinh viên
  - [ ] Hiển thị số đơn đăng ký đã duyệt
  - [ ] Hiển thị số sinh viên đã được đánh giá
  - [ ] Hiển thị điểm trung bình
  - [ ] Hiển thị tỷ lệ duyệt (%)
  - [ ] Danh sách đăng ký (pagination, filter)
  - [ ] Danh sách đánh giá (pagination, filter)
  - [ ] Filter theo keyword, periodId, companyId, status, evaluatorType

### ✅ Xuất báo cáo Excel
- **URL**: 
  - `/admin/statistics/export/score-sheet` (GET)
  - `/admin/statistics/export/registrations` (GET)
  - `/admin/statistics/export/evaluations` (GET)
- **Chức năng**: Xuất file Excel
- **Test**:
  - [ ] Xuất bảng điểm (có thể filter theo periodId, companyId)
  - [ ] Xuất thống kê đăng ký (có thể filter)
  - [ ] Xuất thống kê đánh giá (có thể filter)
  - [ ] File tải về có tên đúng format
  - [ ] File Excel có dữ liệu đúng

### ✅ Quản lý đăng ký
- **URL**: `/admin/registrations` (GET), `/admin/registrations/{periodId}` (GET)
- **Chức năng**: Xem và duyệt đăng ký
- **Test**:
  - [ ] Hiển thị danh sách đợt thực tập
  - [ ] Hiển thị số đơn chờ duyệt cho mỗi đợt
  - [ ] Xem chi tiết đăng ký theo đợt (pagination, search)
  - [ ] Duyệt/từ chối đăng ký

### ✅ Quản lý Sinh viên
- **URL**: `/admin/students` (GET), `/admin/students/{studentId}` (GET)
- **Chức năng**: Xem, cập nhật, xóa sinh viên
- **Test**:
  - [ ] Hiển thị danh sách sinh viên (pagination, search)
  - [ ] Hiển thị đợt thực tập hiện tại của sinh viên
  - [ ] Xem chi tiết sinh viên
  - [ ] Cập nhật thông tin sinh viên
  - [ ] Xóa sinh viên
  - [ ] Phân công giảng viên cho sinh viên

### ✅ Quản lý Giảng viên
- **URL**: `/admin/lecturers` (GET), `/admin/lecturers/{lecturerId}` (GET)
- **Chức năng**: Xem, cập nhật, xóa giảng viên
- **Test**:
  - [ ] Hiển thị danh sách giảng viên (pagination, search)
  - [ ] Xem chi tiết giảng viên
  - [ ] Hiển thị danh sách đợt thực tập được phân công
  - [ ] Cập nhật thông tin giảng viên
  - [ ] Xóa giảng viên

### ✅ Quản lý Công ty
- **URL**: `/admin/companies` (GET), `/admin/companies/{companyId}` (GET)
- **Chức năng**: Xem, cập nhật, xóa công ty
- **Test**:
  - [ ] Hiển thị danh sách công ty (pagination, search, filter status)
  - [ ] Xem chi tiết công ty
  - [ ] Cập nhật thông tin công ty
  - [ ] Xóa công ty
  - [ ] Phân công giảng viên cho công ty

### ✅ Cập nhật thông tin Admin
- **URL**: `/admin/profile` (GET, POST)
- **Chức năng**: Cập nhật thông tin quản trị viên
- **Test**:
  - [ ] Hiển thị form với thông tin hiện tại
  - [ ] Cập nhật thành công

---

## 🎨 VI. GIAO DIỆN & UI/UX

### ✅ Responsive Design
- **Test**:
  - [ ] Hiển thị đúng trên desktop
  - [ ] Hiển thị đúng trên tablet
  - [ ] Hiển thị đúng trên mobile

### ✅ Navigation & Sidebar
- **Test**:
  - [ ] Sidebar hiển thị đúng menu theo role
  - [ ] Navigation links hoạt động đúng
  - [ ] Logout hoạt động đúng

### ✅ Form Validation
- **Test**:
  - [ ] Hiển thị lỗi khi submit form thiếu thông tin
  - [ ] Hiển thị lỗi khi nhập sai format
  - [ ] Hiển thị thông báo thành công/lỗi

### ✅ Pagination
- **Test**:
  - [ ] Pagination hoạt động đúng
  - [ ] Hiển thị đúng số trang
  - [ ] Chuyển trang thành công

### ✅ Search & Filter
- **Test**:
  - [ ] Tìm kiếm hoạt động đúng
  - [ ] Filter hoạt động đúng
  - [ ] Kết hợp search + filter

---

## 🔒 VII. BẢO MẬT & PHÂN QUYỀN

### ✅ Phân quyền theo Role
- **Test**:
  - [ ] Sinh viên chỉ truy cập được `/student/*`
  - [ ] Giảng viên chỉ truy cập được `/lecturer/*`
  - [ ] Công ty chỉ truy cập được `/company/*`
  - [ ] Admin chỉ truy cập được `/admin/*`
  - [ ] Redirect về login nếu chưa đăng nhập

### ✅ Xác thực OAuth2
- **Test**:
  - [ ] Chỉ user đã đăng nhập mới truy cập được
  - [ ] Session được quản lý đúng

---

## 📝 VIII. XỬ LÝ LỖI

### ✅ Error Handling
- **Test**:
  - [ ] Hiển thị trang 404 khi URL không tồn tại
  - [ ] Hiển thị thông báo lỗi khi có exception
  - [ ] Log lỗi vào file log

---

## 🎯 IX. TEST TÍNH NĂNG TỔNG HỢP

### ✅ Workflow hoàn chỉnh: Sinh viên đăng ký → Công ty duyệt → Thực tập → Đánh giá
1. [ ] Sinh viên đăng ký đợt thực tập
2. [ ] Công ty xem đơn đăng ký
3. [ ] Công ty duyệt đơn
4. [ ] Sinh viên thêm nhật ký tiến độ
5. [ ] Giảng viên/Công ty tạo đợt báo cáo
6. [ ] Sinh viên nộp báo cáo
7. [ ] Giảng viên chấm điểm
8. [ ] Công ty chấm điểm
9. [ ] Sinh viên xem kết quả đánh giá

### ✅ Workflow: Giảng viên đăng ký công ty → Admin duyệt
1. [ ] Giảng viên đăng ký công ty mới
2. [ ] Admin xem danh sách công ty chờ duyệt
3. [ ] Admin duyệt công ty
4. [ ] Công ty xuất hiện trong danh sách cho sinh viên đăng ký

### ✅ Workflow: Admin quản lý đợt thực tập
1. [ ] Admin tạo đợt thực tập mới
2. [ ] Admin phân công giảng viên
3. [ ] Giảng viên xem đợt được phân công
4. [ ] Sinh viên đăng ký đợt thực tập

---

## 📊 X. KIỂM TRA DỮ LIỆU

### ✅ Database
- **Test**:
  - [ ] Dữ liệu được lưu đúng vào database
  - [ ] Foreign key constraints hoạt động đúng
  - [ ] Transaction rollback khi có lỗi
  - [ ] Không có dữ liệu rác

### ✅ File Upload
- **Test**:
  - [ ] File được upload thành công
  - [ ] File được lưu đúng thư mục
  - [ ] File có thể download lại
  - [ ] Validate file type và size

---

## ✅ TỔNG KẾT

**Tổng số chức năng**: ~50+ chức năng
**Trạng thái**: ✅ Hoàn thành 100% backend và frontend
**Còn thiếu**: Chức năng xuất PDF (tùy chọn)

**Lưu ý khi test**:
1. Đảm bảo đã cấu hình OAuth2 Google trong `application.properties`
2. Đảm bảo database đã được khởi tạo
3. Test theo từng role một cách có hệ thống
4. Kiểm tra log file nếu có lỗi


