# HƯỚNG DẪN SỬ DỤNG HỆ THỐNG QUẢN LÝ THỰC TẬP

## 📋 MỤC LỤC

1. [Giới thiệu](#giới-thiệu)
2. [Yêu cầu hệ thống](#yêu-cầu-hệ-thống)
3. [Cài đặt và chạy ứng dụng](#cài-đặt-và-chạy-ứng-dụng)
4. [Hướng dẫn sử dụng theo vai trò](#hướng-dẫn-sử-dụng-theo-vai-trò)
   - [Sinh viên](#1-sinh-viên-student)
   - [Giảng viên](#2-giảng-viên-lecturer)
   - [Công ty](#3-công-ty-company)
   - [Quản trị viên](#4-quản-trị-viên-admin)
5. [Các tính năng nâng cao](#các-tính-năng-nâng-cao)
6. [Xử lý sự cố](#xử-lý-sự-cố)

---

## 🎯 GIỚI THIỆU

Hệ thống Quản lý Thực tập là ứng dụng web giúp quản lý toàn bộ quy trình thực tập tốt nghiệp của sinh viên, bao gồm:
- Đăng ký và phê duyệt đơn vị thực tập
- Theo dõi tiến độ thực hiện
- Nộp và chấm điểm báo cáo
- Đánh giá kết quả thực tập
- Thống kê và xuất báo cáo

### Các vai trò trong hệ thống:
- **Sinh viên (Student)**: Đăng ký thực tập, nộp báo cáo, xem điểm
- **Giảng viên (Lecturer)**: Hướng dẫn sinh viên, chấm điểm, quản lý đợt báo cáo
- **Công ty (Company)**: Tiếp nhận sinh viên, đánh giá thực tập sinh
- **Quản trị viên (Admin)**: Quản lý toàn bộ hệ thống

---

## 💻 YÊU CẦU HỆ THỐNG

### Phần mềm cần thiết:
- **Java**: JDK 21 trở lên
- **Maven**: 3.6+ (hoặc sử dụng Maven wrapper đi kèm)
- **PostgreSQL**: 12+ 
- **IDE**: IntelliJ IDEA, Eclipse, hoặc VS Code (khuyến nghị IntelliJ)
- **Trình duyệt**: Chrome, Firefox, Edge (phiên bản mới nhất)

### Cấu hình tối thiểu:
- RAM: 4GB (khuyến nghị 8GB)
- Dung lượng ổ cứng: 500MB
- Kết nối Internet (để đăng nhập Google OAuth2)

---

## 🚀 CÀI ĐẶT VÀ CHẠY ỨNG DỤNG

### Bước 1: Cài đặt PostgreSQL

1. Tải và cài đặt PostgreSQL từ: https://www.postgresql.org/download/
2. Tạo database mới:
```sql
CREATE DATABASE internship_management;
```

3. Tạo user (hoặc sử dụng user mặc định):
```sql
CREATE USER postgres WITH PASSWORD '123456';
GRANT ALL PRIVILEGES ON DATABASE internship_management TO postgres;
```

### Bước 2: Clone và cấu hình project

1. Clone repository:
```bash
git clone <repository-url>
cd internship-management
```

2. Cấu hình database trong `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/internship_management
spring.datasource.username=postgres
spring.datasource.password=123456
```

3. Cấu hình Google OAuth2 (tùy chọn - nếu muốn đổi):
```properties
spring.security.oauth2.client.registration.google.client-id=<your-client-id>
spring.security.oauth2.client.registration.google.client-secret=<your-client-secret>
```

4. Cấu hình Admin mặc định:
```properties
admin.email=1150080097@sv.hcmunre.edu.vn
admin.name=System Administrator
admin.department=IT Department
```

### Bước 3: Chạy ứng dụng

**Sử dụng Maven Wrapper (khuyến nghị):**

Windows:
```bash
mvnw.cmd spring-boot:run
```

Linux/Mac:
```bash
./mvnw spring-boot:run
```

**Hoặc sử dụng Maven:**
```bash
mvn spring-boot:run
```

**Hoặc chạy từ IDE:**
- Mở project trong IntelliJ IDEA
- Chạy class `InternshipManagementApplication.java`

### Bước 4: Truy cập ứng dụng

Mở trình duyệt và truy cập: **http://localhost:8080**

---

## 📚 HƯỚNG DẪN SỬ DỤNG THEO VAI TRÒ

### 1. SINH VIÊN (Student)

#### 1.1. Đăng nhập và tạo hồ sơ

1. Truy cập trang chủ: http://localhost:8080
2. Click **"Đăng nhập bằng Google"**
3. Chọn tài khoản Google của bạn
4. Lần đầu đăng nhập, chọn vai trò **"Sinh viên"**
5. Điền thông tin cá nhân:
   - Mã số sinh viên
   - Họ và tên
   - Lớp
   - Khoa
   - Số điện thoại
   - Địa chỉ
6. Click **"Lưu thông tin"**

#### 1.2. Đăng ký đợt thực tập

1. Vào menu **"Đợt thực tập"** hoặc **"Periods"**
2. Xem danh sách các đợt thực tập đang mở
3. Chọn đợt thực tập phù hợp
4. Chọn công ty từ danh sách công ty đã được duyệt
5. Nhập ghi chú (nếu có)
6. Click **"Đăng ký"**
7. Chờ công ty và admin phê duyệt

**Lưu ý:**
- Chỉ đăng ký được các công ty đã được admin phê duyệt
- Mỗi sinh viên chỉ đăng ký được 1 đợt thực tập tại 1 thời điểm
- Trạng thái đơn: PENDING → APPROVED/REJECTED

#### 1.3. Quản lý tiến độ thực tập

1. Vào menu **"Tiến độ"** hoặc **"Progress"**
2. Click **"Thêm tiến độ mới"**
3. Điền thông tin:
   - Tuần thực tập (Week)
   - Ngày báo cáo
   - Nội dung công việc đã thực hiện
   - File đính kèm (nếu có)
4. Click **"Lưu"**

**Mẹo:**
- Cập nhật tiến độ đều đặn hàng tuần
- Mô tả chi tiết công việc đã làm
- Đính kèm ảnh chụp màn hình hoặc tài liệu minh chứng

#### 1.4. Nộp báo cáo

1. Vào menu **"Nộp báo cáo"** hoặc **"Upload Report"**
2. Xem danh sách các đợt báo cáo đang mở
3. Chọn đợt báo cáo cần nộp
4. Điền thông tin:
   - Tiêu đề báo cáo
   - Mô tả (tùy chọn)
   - File báo cáo (PDF, DOCX, max 10MB)
5. Click **"Nộp báo cáo"**

**Lưu ý:**
- Nộp đúng hạn theo đợt báo cáo
- File báo cáo nên ở định dạng PDF
- Kiểm tra kỹ nội dung trước khi nộp

#### 1.5. Xem kết quả đánh giá

1. Vào menu **"Đánh giá"** hoặc **"Evaluation"**
2. Xem danh sách các đánh giá:
   - Đánh giá từ công ty
   - Đánh giá từ giảng viên hướng dẫn
3. Xem chi tiết điểm số:
   - Điểm kỹ năng (Skill Score)
   - Điểm thái độ (Attitude Score)
   - Điểm kết quả công việc (Work Result Score)
   - Điểm tổng kết (Total Score)
4. Đọc nhận xét từ người đánh giá

---

### 2. GIẢNG VIÊN (Lecturer)

#### 2.1. Đăng nhập và tạo hồ sơ

1. Đăng nhập bằng Google
2. Chọn vai trò **"Giảng viên"**
3. Điền thông tin:
   - Mã giảng viên
   - Họ và tên
   - Khoa
   - Chuyên môn
   - Số điện thoại
   - Email liên hệ

#### 2.2. Đề xuất công ty liên kết

1. Vào menu **"Thêm công ty"** hoặc **"Company Form"**
2. Điền thông tin công ty:
   - Tên công ty
   - Địa chỉ
   - Số điện thoại
   - Email
   - Website
   - Mô tả
   - Số lượng sinh viên có thể nhận
3. Click **"Gửi"**
4. Chờ admin phê duyệt

#### 2.3. Xem danh sách sinh viên phụ trách

1. Vào menu **"Danh sách sinh viên"** hoặc **"Student List"**
2. Xem danh sách sinh viên được phân công
3. Tìm kiếm sinh viên theo:
   - Tên
   - Mã số sinh viên
   - Công ty thực tập
4. Click vào sinh viên để xem chi tiết

#### 2.4. Theo dõi tiến độ sinh viên

1. Vào **"Dashboard"**
2. Xem tổng quan:
   - Số lượng sinh viên phụ trách
   - Công ty liên kết
   - Tiến độ thực tập của từng sinh viên
3. Click vào sinh viên để xem chi tiết tiến độ

#### 2.5. Quản lý đợt báo cáo

1. Vào menu **"Đợt báo cáo"** hoặc **"Report Periods"**
2. Tạo đợt báo cáo mới:
   - Chọn kỳ thực tập
   - Đặt tên đợt báo cáo (VD: "Báo cáo tuần 1")
   - Mô tả yêu cầu
   - Ngày bắt đầu
   - Ngày kết thúc
3. Click **"Tạo"**
4. Quản lý đợt báo cáo:
   - Xem danh sách báo cáo đã nộp
   - Chấm điểm báo cáo
   - Cập nhật hoặc xóa đợt báo cáo

#### 2.6. Chấm điểm sinh viên

1. Vào **"Danh sách sinh viên"**
2. Click **"Đánh giá"** bên cạnh tên sinh viên
3. Điền thông tin đánh giá:
   - Điểm kỹ năng (0-10)
   - Điểm thái độ (0-10)
   - Điểm kết quả công việc (0-10)
   - Điểm tổng kết (0-10)
   - Nhận xét
4. Click **"Lưu đánh giá"**

**Tiêu chí chấm điểm:**
- **Kỹ năng**: Kiến thức chuyên môn, kỹ năng thực hành
- **Thái độ**: Tác phong, tinh thần học hỏi, trách nhiệm
- **Kết quả**: Chất lượng công việc, tiến độ hoàn thành

#### 2.7. Xem và chấm báo cáo

1. Vào **"Đợt báo cáo"**
2. Click vào đợt báo cáo cần xem
3. Xem danh sách báo cáo đã nộp
4. Tải xuống file báo cáo
5. Nhập điểm cho báo cáo (0-10)
6. Click **"Chấm điểm"**

---

### 3. CÔNG TY (Company)

#### 3.1. Đăng nhập và cập nhật thông tin

1. Đăng nhập bằng Google
2. Chọn vai trò **"Công ty"**
3. Vào menu **"Thông tin công ty"** hoặc **"Profile"**
4. Cập nhật thông tin:
   - Tên công ty
   - Địa chỉ
   - Số điện thoại
   - Email
   - Website
   - Mô tả về công ty
   - Số lượng sinh viên có thể nhận
5. Click **"Cập nhật"**

#### 3.2. Xem và duyệt đơn đăng ký

1. Vào menu **"Đơn đăng ký"** hoặc **"Student Requests"**
2. Xem danh sách đơn đăng ký:
   - Đang chờ (PENDING)
   - Đã duyệt (APPROVED)
   - Đã từ chối (REJECTED)
3. Lọc theo:
   - Tên sinh viên
   - Trạng thái
   - Kỳ thực tập
4. Click **"Duyệt"** hoặc **"Từ chối"**

**Lưu ý:**
- Kiểm tra thông tin sinh viên kỹ trước khi duyệt
- Đảm bảo không vượt quá số lượng sinh viên có thể nhận
- Có thể liên hệ sinh viên qua email/số điện thoại

#### 3.3. Đánh giá sinh viên thực tập

1. Vào **"Đơn đăng ký"**
2. Tìm sinh viên cần đánh giá (trạng thái APPROVED)
3. Click **"Đánh giá"**
4. Điền thông tin:
   - Điểm kỹ năng (0-10)
   - Điểm thái độ (0-10)
   - Điểm kết quả công việc (0-10)
   - Điểm tổng kết (0-10)
   - Nhận xét chi tiết
5. Click **"Lưu đánh giá"**

**Tiêu chí đánh giá:**
- Khả năng thích nghi với môi trường làm việc
- Kỹ năng chuyên môn và thực hành
- Thái độ làm việc và tinh thần trách nhiệm
- Khả năng làm việc nhóm
- Kết quả công việc được giao

#### 3.4. Quản lý đợt báo cáo

1. Vào menu **"Đợt báo cáo"** hoặc **"Report Periods"**
2. Tạo đợt báo cáo cho sinh viên:
   - Chọn kỳ thực tập
   - Đặt tên đợt báo cáo
   - Mô tả yêu cầu
   - Thời gian nộp
3. Xem báo cáo đã nộp
4. Chấm điểm báo cáo

---

### 4. QUẢN TRỊ VIÊN (Admin)

#### 4.1. Đăng nhập

Admin được tự động tạo khi khởi động ứng dụng với email được cấu hình trong `application.properties`:
```properties
admin.email=1150080097@sv.hcmunre.edu.vn
```

Đăng nhập bằng email này qua Google OAuth2.

#### 4.2. Quản lý công ty

**Duyệt công ty mới:**
1. Vào menu **"Duyệt công ty"** hoặc **"Company Approval"**
2. Xem danh sách công ty chờ duyệt
3. Kiểm tra thông tin công ty
4. Click **"Phê duyệt"** hoặc **"Từ chối"**

**Quản lý tất cả công ty:**
1. Vào menu **"Quản lý công ty"** hoặc **"Companies"**
2. Xem danh sách tất cả công ty
3. Lọc theo trạng thái:
   - PENDING (Chờ duyệt)
   - APPROVED (Đã duyệt)
   - REJECTED (Đã từ chối)
4. Tìm kiếm theo tên công ty
5. Click vào công ty để xem chi tiết và chỉnh sửa

#### 4.3. Quản lý kỳ thực tập

**Tạo kỳ thực tập mới:**
1. Vào menu **"Kỳ thực tập"** hoặc **"Internship Periods"**
2. Click **"Tạo kỳ mới"**
3. Điền thông tin:
   - Tên kỳ (VD: "Thực tập HK1 2024-2025")
   - Ngày bắt đầu
   - Ngày kết thúc
   - Mô tả
   - Phân công giảng viên (tùy chọn)
4. Click **"Tạo"**

**Quản lý kỳ thực tập:**
- Cập nhật thông tin kỳ
- Phân công/thay đổi giảng viên hướng dẫn
- Đóng/mở kỳ thực tập
- Xóa kỳ thực tập (nếu chưa có sinh viên đăng ký)

#### 4.4. Quản lý sinh viên

1. Vào menu **"Sinh viên"** hoặc **"Students"**
2. Xem danh sách tất cả sinh viên
3. Tìm kiếm theo:
   - Tên
   - Mã số sinh viên
   - Lớp
4. Click vào sinh viên để:
   - Xem thông tin chi tiết
   - Chỉnh sửa thông tin
   - Xem lịch sử thực tập
   - Xóa sinh viên (nếu cần)

#### 4.5. Quản lý giảng viên

1. Vào menu **"Giảng viên"** hoặc **"Lecturers"**
2. Xem danh sách giảng viên
3. Click vào giảng viên để:
   - Xem thông tin chi tiết
   - Xem danh sách kỳ thực tập được phân công
   - Xem danh sách sinh viên phụ trách
   - Chỉnh sửa thông tin
   - Xóa giảng viên (nếu cần)

#### 4.6. Duyệt đơn đăng ký thực tập

1. Vào menu **"Đơn đăng ký"** hoặc **"Registrations"**
2. Chọn kỳ thực tập
3. Xem danh sách đơn đăng ký chờ duyệt
4. Kiểm tra:
   - Thông tin sinh viên
   - Công ty đăng ký
   - Trạng thái duyệt của công ty
5. Click **"Phê duyệt"** hoặc **"Từ chối"**

**Lưu ý:**
- Đơn cần được công ty duyệt trước
- Admin duyệt cuối cùng để xác nhận

#### 4.7. Thống kê và báo cáo

1. Vào menu **"Thống kê"** hoặc **"Statistics"**
2. Xem tổng quan:
   - Tổng số sinh viên
   - Số đơn đăng ký (theo trạng thái)
   - Số sinh viên đã được đánh giá
   - Điểm trung bình
   - Tỷ lệ phê duyệt

**Lọc dữ liệu:**
- Theo kỳ thực tập
- Theo công ty
- Theo trạng thái

**Xuất báo cáo:**
1. Chọn loại báo cáo:
   - Bảng điểm thực tập
   - Thống kê đăng ký
   - Thống kê đánh giá
2. Chọn bộ lọc (nếu cần)
3. Click **"Xuất Excel"**
4. File sẽ được tải xuống tự động

**Các loại báo cáo:**
- **Bảng điểm thực tập**: Điểm chi tiết của từng sinh viên
- **Thống kê đăng ký**: Danh sách đơn đăng ký theo kỳ/công ty
- **Thống kê đánh giá**: Danh sách đánh giá từ giảng viên và công ty

---

## 🎨 CÁC TÍNH NĂNG NÂNG CAO

### 1. Tìm kiếm và lọc dữ liệu

Hầu hết các trang danh sách đều hỗ trợ:
- **Tìm kiếm**: Nhập từ khóa vào ô tìm kiếm
- **Lọc**: Chọn điều kiện lọc (trạng thái, kỳ, công ty...)
- **Phân trang**: Điều hướng qua các trang kết quả

### 2. Upload file

**Định dạng hỗ trợ:**
- Báo cáo: PDF, DOCX, DOC
- Tiến độ: PDF, DOCX, DOC, JPG, PNG
- Kích thước tối đa: 10MB

**Lưu ý:**
- File được lưu trong thư mục `uploads/`
- Tên file được tự động đổi để tránh trùng lặp

### 3. Xuất báo cáo Excel

Admin có thể xuất các loại báo cáo:
1. **Bảng điểm thực tập**: Điểm chi tiết từng sinh viên
2. **Thống kê đăng ký**: Danh sách đơn đăng ký
3. **Thống kê đánh giá**: Danh sách đánh giá

File Excel bao gồm:
- Thông tin sinh viên
- Thông tin công ty
- Điểm số chi tiết
- Nhận xét

### 4. Thông báo

Hệ thống hiển thị thông báo khi:
- Thao tác thành công (màu xanh)
- Có lỗi xảy ra (màu đỏ)
- Cần xác nhận (màu vàng)

---

## 🔧 XỬ LÝ SỰ CỐ

### Lỗi kết nối database

**Triệu chứng:**
```
Connection refused: connect
```

**Giải pháp:**
1. Kiểm tra PostgreSQL đã chạy chưa
2. Kiểm tra cấu hình trong `application.properties`:
   - URL database
   - Username/password
3. Kiểm tra firewall không chặn port 5432

### Lỗi đăng nhập Google OAuth2

**Triệu chứng:**
```
Error 401: invalid_client
```

**Giải pháp:**
1. Kiểm tra Google Client ID và Secret
2. Kiểm tra Redirect URI trong Google Console:
   - Phải là: `http://localhost:8080/login/oauth2/code/google`
3. Xóa cookies và thử lại

### Lỗi upload file

**Triệu chứng:**
```
Maximum upload size exceeded
```

**Giải pháp:**
1. Kiểm tra kích thước file (max 10MB)
2. Thay đổi cấu hình trong `application.properties`:
```properties
spring.servlet.multipart.max-file-size=20MB
spring.servlet.multipart.max-request-size=20MB
```

### Lỗi không thấy dữ liệu

**Giải pháp:**
1. Kiểm tra đã đăng nhập đúng vai trò chưa
2. Kiểm tra quyền truy cập
3. Kiểm tra database có dữ liệu không
4. Xóa cache trình duyệt và reload

### Lỗi 404 Not Found

**Giải pháp:**
1. Kiểm tra URL có đúng không
2. Kiểm tra ứng dụng đã chạy chưa
3. Kiểm tra port 8080 có bị chiếm không

### Khởi động lại ứng dụng

Nếu gặp lỗi không giải quyết được:
1. Dừng ứng dụng (Ctrl+C)
2. Xóa thư mục `target/`
3. Chạy lại:
```bash
mvnw.cmd clean spring-boot:run
```

---

## 📞 HỖ TRỢ

Nếu gặp vấn đề không giải quyết được, vui lòng liên hệ:
- **Email**: 1150080097@sv.hcmunre.edu.vn
- **GitHub Issues**: [Link repository]

---

## 📝 GHI CHÚ

- Hệ thống sử dụng múi giờ: Asia/Ho_Chi_Minh
- Log được lưu trong thư mục `logs/`
- Dữ liệu upload được lưu trong thư mục `uploads/`
- Backup database định kỳ để tránh mất dữ liệu

---

**Phiên bản**: 1.0.0  
**Cập nhật lần cuối**: 2024
