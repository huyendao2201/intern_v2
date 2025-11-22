# 📊 TÀI LIỆU SƠ ĐỒ HỆ THỐNG QUẢN LÝ THỰC TẬP

## 📁 DANH SÁCH FILE SƠ ĐỒ

Hệ thống bao gồm **5 file** chứa **44 sơ đồ** (22 Activity + 22 Sequence) cho tất cả chức năng:

### 1. **STUDENT_DIAGRAMS.md** - Sơ đồ Sinh viên
📄 File: `STUDENT_DIAGRAMS.md`

**Chức năng:**
- ✅ Đăng nhập và đăng ký (Activity + Sequence)
- ✅ Đăng ký đợt thực tập (Activity + Sequence)
- ✅ Quản lý tiến độ thực tập (Activity + Sequence)
- ✅ Nộp báo cáo (Activity + Sequence)
- ✅ Xem kết quả đánh giá (Activity + Sequence)

**Tổng:** 5 Activity + 5 Sequence = **10 sơ đồ**

---

### 2. **LECTURER_DIAGRAMS.md** - Sơ đồ Giảng viên
📄 File: `LECTURER_DIAGRAMS.md`

**Chức năng:**
- ✅ Đề xuất công ty liên kết (Activity + Sequence)
- ✅ Xem danh sách sinh viên (Activity + Sequence)
- ✅ Chấm điểm sinh viên (Activity + Sequence)
- ✅ Quản lý đợt báo cáo (Activity + Sequence)
- ✅ Chấm điểm báo cáo (Activity + Sequence)

**Tổng:** 5 Activity + 5 Sequence = **10 sơ đồ**

---

### 3. **COMPANY_DIAGRAMS.md** - Sơ đồ Công ty
📄 File: `COMPANY_DIAGRAMS.md`

**Chức năng:**
- ✅ Cập nhật thông tin công ty (Activity + Sequence)
- ✅ Duyệt đơn đăng ký thực tập (Activity + Sequence)
- ✅ Đánh giá sinh viên thực tập (Activity + Sequence)
- ✅ Quản lý đợt báo cáo (Activity + Sequence)
- ✅ Chấm điểm báo cáo (Activity + Sequence)

**Tổng:** 5 Activity + 5 Sequence = **10 sơ đồ**

---

### 4. **ADMIN_DIAGRAMS_PART1.md** - Sơ đồ Admin (Phần 1)
📄 File: `ADMIN_DIAGRAMS_PART1.md`

**Chức năng:**
- ✅ Duyệt công ty (Activity + Sequence)
- ✅ Quản lý kỳ thực tập (2 Activity + Sequence)
- ✅ Phân công giảng viên (Activity + Sequence)

**Tổng:** 4 Activity + 3 Sequence = **7 sơ đồ**

---

### 5. **ADMIN_DIAGRAMS_PART2.md** - Sơ đồ Admin (Phần 2)
📄 File: `ADMIN_DIAGRAMS_PART2.md`

**Chức năng:**
- ✅ Duyệt đơn đăng ký sinh viên (Activity + Sequence)
- ✅ Quản lý người dùng (Activity + Sequence)
- ✅ Thống kê và báo cáo (Activity + Sequence)
- ✅ Xuất báo cáo Excel (Activity + Sequence)

**Tổng:** 4 Activity + 4 Sequence = **8 sơ đồ**

---

## 📊 TỔNG KẾT

### Thống kê sơ đồ theo vai trò:

| Vai trò | Activity Diagrams | Sequence Diagrams | Tổng |
|---------|-------------------|-------------------|------|
| **Sinh viên** | 5 | 5 | 10 |
| **Giảng viên** | 5 | 5 | 10 |
| **Công ty** | 5 | 5 | 10 |
| **Admin** | 7 | 7 | 14 |
| **TỔNG CỘNG** | **22** | **22** | **44** |

---

## 🎯 MỤC ĐÍCH CỦA TỪNG LOẠI SƠ ĐỒ

### Activity Diagram (Sơ đồ hoạt động)
- **Mục đích:** Mô tả luồng nghiệp vụ, các bước thực hiện chức năng
- **Thành phần:** Start, End, Decision (if/else), Actions
- **Sử dụng:** Hiểu logic nghiệp vụ, validation, error handling

### Sequence Diagram (Sơ đồ tuần tự)
- **Mục đích:** Mô tả tương tác giữa các thành phần hệ thống
- **Thành phần:** Actor, Controller, Service, Repository, Database
- **Sử dụng:** Hiểu kiến trúc, luồng dữ liệu, API calls

---

## 🔍 CÁCH SỬ DỤNG

### 1. Xem sơ đồ trên GitHub/GitLab
Các sơ đồ sử dụng cú pháp **Mermaid**, được hỗ trợ tự động render trên:
- ✅ GitHub
- ✅ GitLab
- ✅ VS Code (với extension Mermaid)
- ✅ Notion
- ✅ Markdown editors khác

### 2. Render sơ đồ online
Nếu editor không hỗ trợ, copy code Mermaid vào:
- 🔗 https://mermaid.live/
- 🔗 https://mermaid-js.github.io/mermaid-live-editor/

### 3. Export sang hình ảnh
Từ Mermaid Live Editor, có thể export sang:
- PNG
- SVG
- PDF

---

## 📚 CẤU TRÚC CHUNG CỦA MỖI FILE

Mỗi file sơ đồ có cấu trúc:

```markdown
# SƠ ĐỒ ACTIVITY VÀ SEQUENCE - [VAI TRÒ]

## 📋 MỤC LỤC
1. [Chức năng 1](#1-chức-năng-1)
2. [Chức năng 2](#2-chức-năng-2)
...

---

## 1. CHỨC NĂNG 1

### Activity Diagram - Mô tả chức năng
```mermaid
flowchart TD
    ...
```

### Sequence Diagram - Mô tả chức năng
```mermaid
sequenceDiagram
    ...
```

---

## 📊 TỔNG KẾT
- Danh sách chức năng
- Luồng dữ liệu chính
- Vai trò quan trọng
```

---

## 🔗 LIÊN KẾT VỚI TÀI LIỆU KHÁC

### Tài liệu liên quan:
1. **USE_CASE_DIAGRAM.md** - Sơ đồ use case tổng quan
2. **diagrams.md** - Class diagram và luồng nghiệp vụ
3. **IMPLEMENTATION_STATUS.md** - Tình trạng triển khai
4. **HUONG_DAN_SU_DUNG.md** - Hướng dẫn sử dụng chi tiết
5. **TESTING_CHECKLIST.md** - Danh sách test cases

### Mối quan hệ:
```
USE_CASE_DIAGRAM.md (Tổng quan)
    ↓
Activity Diagrams (Luồng nghiệp vụ chi tiết)
    ↓
Sequence Diagrams (Tương tác hệ thống)
    ↓
IMPLEMENTATION_STATUS.md (Code thực tế)
```

---

## 💡 LƯU Ý KHI ĐỌC SƠ ĐỒ

### Activity Diagram:
- ⬜ **Hình chữ nhật bo góc:** Bước thực hiện
- ⬜ **Hình thoi:** Điều kiện (if/else)
- ⬜ **Hình tròn:** Start/End
- ➡️ **Mũi tên:** Luồng thực hiện

### Sequence Diagram:
- 👤 **Actor:** Người dùng (Student, Lecturer, Company, Admin)
- 📦 **Participant:** Thành phần hệ thống (Controller, Service, Repository)
- ➡️ **Mũi tên liền:** Request/Call
- ⬅️ **Mũi tên đứt:** Response/Return
- 📝 **Note:** Ghi chú giải thích

---

## 🎓 HỌC TẬP VÀ THAM KHẢO

### Để hiểu rõ hơn về Mermaid:
- 📖 [Mermaid Documentation](https://mermaid-js.github.io/mermaid/)
- 📖 [Flowchart Syntax](https://mermaid-js.github.io/mermaid/#/flowchart)
- 📖 [Sequence Diagram Syntax](https://mermaid-js.github.io/mermaid/#/sequenceDiagram)

### Để hiểu về UML:
- 📖 [UML Activity Diagram](https://www.uml-diagrams.org/activity-diagrams.html)
- 📖 [UML Sequence Diagram](https://www.uml-diagrams.org/sequence-diagrams.html)

---

## ✅ CHECKLIST SỬ DỤNG

Khi làm việc với hệ thống, sử dụng sơ đồ để:

- [ ] Hiểu luồng nghiệp vụ trước khi code
- [ ] Kiểm tra logic validation
- [ ] Xác định các API endpoints cần thiết
- [ ] Hiểu cách các layer tương tác (Controller → Service → Repository)
- [ ] Xác định các trường hợp lỗi cần xử lý
- [ ] Viết test cases dựa trên luồng
- [ ] Tài liệu hóa cho team mới

---

## 📞 HỖ TRỢ

Nếu có thắc mắc về sơ đồ hoặc cần bổ sung:
- **Email:** 1150080097@sv.hcmunre.edu.vn
- **GitHub Issues:** [Link repository]

---

**Phiên bản:** 1.0.0  
**Ngày tạo:** 2024  
**Tác giả:** Internship Management System Team
