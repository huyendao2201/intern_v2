# 📊 HƯỚNG DẪN SỬ DỤNG LUCIDCHART CHO SƠ ĐỒ HỆ THỐNG

## 🎯 GIỚI THIỆU LUCIDCHART

**Lucidchart** là công cụ vẽ sơ đồ online chuyên nghiệp, hỗ trợ:
- ✅ Activity Diagram
- ✅ Sequence Diagram  
- ✅ Flowchart
- ✅ UML Diagrams
- ✅ Collaboration real-time
- ✅ Export nhiều định dạng (PNG, PDF, SVG, JPEG)
- ✅ Tích hợp Google Drive, Microsoft Office

**URL:** https://www.lucidchart.com/

---

## 💰 GÓI DỊCH VỤ

| Gói | Giá | Tính năng | Khuyến nghị |
|-----|-----|-----------|-------------|
| **Free** | $0 | 3 documents, 60 shapes/doc | ⭐⭐⭐ Đủ dùng |
| **Individual** | $7.95/tháng | Unlimited docs | ⭐⭐⭐⭐ |
| **Team** | $9/user/tháng | Collaboration | ⭐⭐⭐⭐⭐ |
| **Education** | **FREE** | Unlimited (cho SV) | ⭐⭐⭐⭐⭐ |

**💡 Mẹo:** Đăng ký bằng email sinh viên (@sv.hcmunre.edu.vn) để được gói **Education miễn phí**!

---

## 🚀 BƯỚC 1: ĐĂNG KÝ VÀ THIẾT LẬP

### 1.1. Tạo tài khoản

1. Truy cập: https://www.lucidchart.com/
2. Click **"Sign up free"**
3. **Quan trọng:** Dùng email sinh viên `@sv.hcmunre.edu.vn`
4. Chọn **"I'm a student"** để được gói Education
5. Xác thực email

### 1.2. Cài đặt ban đầu

1. Sau khi đăng nhập, click **"New Document"**
2. Chọn template: **"Blank Document"** hoặc **"UML Sequence"** / **"Flowchart"**
3. Làm quen với giao diện:
   - **Bên trái:** Shape library
   - **Giữa:** Canvas vẽ
   - **Bên phải:** Properties panel

---

## 🎨 BƯỚC 2: VẼ ACTIVITY DIAGRAM

### 2.1. Chọn Shape Library

1. Click **"Shapes"** ở panel bên trái
2. Tìm và enable:
   - ✅ **"Flowchart"** - Cho Activity Diagram
   - ✅ **"UML Activity"** - Cho Activity Diagram chuẩn UML
   - ✅ **"Standard"** - Shapes cơ bản

### 2.2. Ví dụ: Chuyển đổi Activity Diagram "Đăng ký đợt thực tập"

**Code Mermaid gốc:**
```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào menu 'Đợt thực tập']
    A --> B[Hệ thống load danh sách]
    B --> C{Có đợt đang mở?}
    C -->|Không| D[Hiển thị thông báo]
    C -->|Có| E[Hiển thị danh sách]
```

**Cách vẽ trong Lucidchart:**

1. **Start node:**
   - Kéo shape **"Terminator"** (hình oval) từ Flowchart
   - Double-click để đổi text: "Bắt đầu"

2. **Action boxes:**
   - Kéo shape **"Process"** (hình chữ nhật)
   - Đổi text: "Vào menu 'Đợt thực tập'"
   - Tiếp tục cho các action khác

3. **Decision (Diamond):**
   - Kéo shape **"Decision"** (hình thoi)
   - Đổi text: "Có đợt đang mở?"

4. **Kết nối:**
   - Click vào shape → Kéo từ điểm kết nối (dot) → Thả vào shape khác
   - Double-click vào arrow để thêm label ("Có", "Không")

5. **End node:**
   - Kéo shape **"Terminator"**
   - Đổi text: "Kết thúc"

### 2.3. Bảng ánh xạ Mermaid → Lucidchart

| Mermaid | Lucidchart Shape | Thư viện |
|---------|------------------|----------|
| `([Start])` | Terminator (Oval) | Flowchart |
| `[Action]` | Process (Rectangle) | Flowchart |
| `{Decision?}` | Decision (Diamond) | Flowchart |
| `((Circle))` | Circle | Standard |
| `[(Database)]` | Database | Flowchart |

---

## 🔄 BƯỚC 3: VẼ SEQUENCE DIAGRAM

### 3.1. Tạo Sequence Diagram mới

1. Click **"New Document"**
2. Chọn template: **"UML Sequence Diagram"**
3. Hoặc từ blank document, enable shape library: **"UML Sequence"**

### 3.2. Ví dụ: Chuyển đổi Sequence Diagram "Đăng ký đợt thực tập"

**Code Mermaid gốc:**
```mermaid
sequenceDiagram
    actor Student as Sinh viên
    participant Browser
    participant Controller as StudentController
    participant Service as StudentService
    participant DB as Database
    
    Student->>Browser: Vào /student/periods
    Browser->>Controller: GET /student/periods
    Controller->>Service: getOpenPeriods()
    Service->>DB: SELECT * FROM periods
    DB->>Service: Return periods
```

**Cách vẽ trong Lucidchart:**

1. **Tạo Actors/Participants:**
   - Kéo shape **"Actor"** cho Sinh viên
   - Kéo shape **"Object"** (hình chữ nhật) cho Browser, Controller, Service, DB
   - Sắp xếp theo thứ tự từ trái sang phải

2. **Tạo Lifelines:**
   - Kéo shape **"Activation Box"** (hình chữ nhật dọc mỏng) xuống dưới mỗi object
   - Hoặc dùng tool tự động: Click object → Click **"Add Lifeline"**

3. **Tạo Messages:**
   - Kéo shape **"Synchronous Message"** (mũi tên liền) từ Actor này sang Actor khác
   - Double-click để thêm text: "Vào /student/periods"
   - Dùng **"Return Message"** (mũi tên đứt) cho response

4. **Thứ tự thời gian:**
   - Messages được vẽ từ trên xuống dưới theo thời gian

### 3.3. Bảng ánh xạ Message types

| Mermaid | Lucidchart | Mô tả |
|---------|------------|-------|
| `A->>B` | Synchronous Message (→) | Request/Call |
| `A-->>B` | Return Message (⇢) | Response |
| `A-xB` | Asynchronous Message | Async call |
| `Note over A,B` | Note | Ghi chú |

---

## 🎨 BƯỚC 4: STYLING VÀ FORMAT

### 4.1. Thay đổi màu sắc

1. Click vào shape
2. Panel bên phải → **"Style"**
3. Chọn:
   - **Fill color:** Màu nền
   - **Line color:** Màu viền
   - **Line style:** Nét liền/đứt

**Gợi ý màu theo vai trò:**
- 🟦 **Sinh viên:** Blue (#4A90E2)
- 🟩 **Giảng viên:** Green (#7ED321)
- 🟧 **Công ty:** Orange (#F5A623)
- 🟥 **Admin:** Red (#D0021B)

### 4.2. Thay đổi font chữ

1. Click vào shape
2. Panel bên phải → **"Text"**
3. Chọn:
   - Font: Arial, Helvetica (dễ đọc)
   - Size: 12-14pt
   - Style: Bold cho tiêu đề

### 4.3. Căn chỉnh và sắp xếp

1. Chọn nhiều shapes: Ctrl + Click
2. Menu trên cùng → **"Arrange"**
3. Chọn:
   - **Align:** Left, Center, Right, Top, Bottom
   - **Distribute:** Evenly
   - **Group:** Nhóm các shapes lại

---

## 📤 BƯỚC 5: EXPORT VÀ CHIA SẺ

### 5.1. Export hình ảnh

1. Click **"File"** → **"Download"**
2. Chọn định dạng:
   - **PNG:** Cho presentation, báo cáo
   - **PDF:** Cho tài liệu chính thức
   - **SVG:** Cho web, có thể scale
   - **JPEG:** Dung lượng nhỏ

3. Chọn chất lượng:
   - **Standard:** 72 DPI
   - **High:** 300 DPI (khuyến nghị cho in ấn)

### 5.2. Chia sẻ với team

1. Click **"Share"** ở góc trên phải
2. Chọn:
   - **"Anyone with the link"** → Copy link
   - **"Specific people"** → Nhập email
3. Chọn quyền:
   - **View:** Chỉ xem
   - **Edit:** Có thể sửa
   - **Comment:** Có thể comment

### 5.3. Embed vào tài liệu

1. Click **"File"** → **"Publish"**
2. Copy embed code
3. Paste vào:
   - Google Docs
   - Confluence
   - Website/Blog

---

## 🔄 BƯỚC 6: CHUYỂN ĐỔI TỰ ĐỘNG (NÂNG CAO)

### 6.1. Import từ code (Experimental)

Lucidchart có hỗ trợ import từ một số định dạng:

1. Click **"File"** → **"Import"**
2. Chọn:
   - **PlantUML:** Nếu bạn convert Mermaid → PlantUML trước
   - **Draw.io:** Nếu có file .drawio

### 6.2. Sử dụng Lucidchart API (Cho developer)

Nếu bạn biết code, có thể dùng API để tự động tạo diagram:

```javascript
// Ví dụ tạo shape qua API
const lucid = require('lucidchart-api');

lucid.createDocument({
  name: 'Activity Diagram - Đăng ký thực tập',
  shapes: [
    { type: 'terminator', text: 'Bắt đầu', x: 100, y: 50 },
    { type: 'process', text: 'Vào menu', x: 100, y: 150 },
    // ...
  ],
  connectors: [
    { from: 'shape1', to: 'shape2' }
  ]
});
```

---

## 📋 BƯỚC 7: TEMPLATE CHO DỰ ÁN CỦA BẠN

### 7.1. Tạo template chuẩn

**Để đảm bảo nhất quán, tạo template:**

1. Vẽ một sơ đồ mẫu với:
   - Màu sắc chuẩn
   - Font chữ chuẩn
   - Layout chuẩn

2. Click **"File"** → **"Save as Template"**

3. Đặt tên: "Internship Management - Activity Diagram"

4. Mỗi lần vẽ mới: **"New from Template"**

### 7.2. Folder structure trong Lucidchart

Tổ chức documents:

```
📁 Internship Management System
  📁 Activity Diagrams
    📄 Student - Đăng ký thực tập
    📄 Student - Nộp báo cáo
    📄 Lecturer - Chấm điểm
    ...
  📁 Sequence Diagrams
    📄 Student - Đăng ký thực tập
    📄 Lecturer - Đánh giá
    ...
  📁 Other Diagrams
    📄 Use Case Diagram
    📄 Class Diagram
```

---

## 🎯 CHECKLIST CHUYỂN ĐỔI

### ✅ Cho mỗi Activity Diagram:

- [ ] Tạo document mới từ template
- [ ] Vẽ Start node (Terminator)
- [ ] Vẽ các Action boxes (Process)
- [ ] Vẽ các Decision nodes (Diamond)
- [ ] Kết nối các nodes bằng arrows
- [ ] Thêm labels cho arrows (Có/Không, Yes/No)
- [ ] Vẽ End node (Terminator)
- [ ] Kiểm tra logic flow
- [ ] Apply màu sắc chuẩn
- [ ] Export PNG/PDF
- [ ] Lưu vào folder tương ứng

### ✅ Cho mỗi Sequence Diagram:

- [ ] Tạo document mới (UML Sequence template)
- [ ] Tạo Actors (Actor shape)
- [ ] Tạo Participants (Object shapes)
- [ ] Sắp xếp từ trái sang phải
- [ ] Thêm Lifelines
- [ ] Vẽ Messages (Synchronous/Return)
- [ ] Thêm text cho messages
- [ ] Thêm Notes nếu cần
- [ ] Kiểm tra thứ tự thời gian
- [ ] Apply styling
- [ ] Export PNG/PDF
- [ ] Lưu vào folder

---

## 💡 TIPS & TRICKS

### 1. Keyboard Shortcuts

| Phím tắt | Chức năng |
|----------|-----------|
| `Ctrl + D` | Duplicate shape |
| `Ctrl + G` | Group shapes |
| `Ctrl + Shift + G` | Ungroup |
| `Ctrl + Z` | Undo |
| `Ctrl + Y` | Redo |
| `Delete` | Xóa shape |
| `Ctrl + C/V` | Copy/Paste |
| `Shift + Click` | Chọn nhiều shapes |

### 2. Smart Connectors

- Click vào shape → Kéo từ dot màu đỏ → Thả vào shape khác
- Arrow sẽ tự động điều chỉnh khi di chuyển shapes

### 3. Alignment Guides

- Khi kéo shape, sẽ có đường kẻ màu xanh hiện ra
- Giúp căn chỉnh chính xác với shapes khác

### 4. Layers

- Dùng layers để tổ chức diagram phức tạp
- Click **"Layers"** ở panel bên phải
- Tạo layer mới cho từng phần

### 5. Comments

- Click vào shape → Click icon comment
- Thêm ghi chú, feedback
- Tag người khác: @email

---

## 📊 SO SÁNH: MERMAID vs LUCIDCHART

| Tiêu chí | Mermaid | Lucidchart |
|----------|---------|------------|
| **Giá** | Miễn phí | Free (giới hạn) / Paid |
| **Dễ dùng** | ⭐⭐⭐ (cần biết code) | ⭐⭐⭐⭐⭐ (GUI) |
| **Đẹp** | ⭐⭐⭐ | ⭐⭐⭐⭐⭐ |
| **Tùy chỉnh** | ⭐⭐ | ⭐⭐⭐⭐⭐ |
| **Collaboration** | ❌ | ✅ |
| **Export** | PNG, SVG | PNG, PDF, SVG, JPEG |
| **Version control** | ✅ (Git) | ✅ (Built-in) |
| **Tốc độ** | ⭐⭐⭐⭐⭐ (nhanh) | ⭐⭐⭐⭐ |

**Kết luận:** 
- **Mermaid:** Tốt cho dev, version control, tài liệu kỹ thuật
- **Lucidchart:** Tốt cho presentation, báo cáo, collaboration

---

## 🚀 HÀNH ĐỘNG NGAY

### Bước 1: Đăng ký (5 phút)
1. Vào https://www.lucidchart.com/
2. Sign up với email @sv.hcmunre.edu.vn
3. Chọn "I'm a student"

### Bước 2: Vẽ diagram đầu tiên (15 phút)
1. Tạo document mới
2. Chọn template "Flowchart"
3. Vẽ Activity Diagram "Đăng nhập" (đơn giản nhất)

### Bước 3: Chuyển đổi tất cả (2-3 giờ)
1. Mở file `STUDENT_DIAGRAMS.md`
2. Vẽ lại từng diagram trong Lucidchart
3. Export PNG và lưu vào `docs/images/lucidchart/`

---

## 📁 CẤU TRÚC THỦ MỤC ĐỀ XUẤT

```
internship-management/
├── docs/
│   ├── images/
│   │   ├── lucidchart/
│   │   │   ├── student/
│   │   │   │   ├── activity_login.png
│   │   │   │   ├── activity_register_period.png
│   │   │   │   ├── sequence_login.png
│   │   │   │   └── ...
│   │   │   ├── lecturer/
│   │   │   ├── company/
│   │   │   └── admin/
│   │   └── mermaid/ (backup)
│   ├── STUDENT_DIAGRAMS.md (giữ nguyên)
│   ├── LUCIDCHART_GUIDE.md (file này)
│   └── README_DIAGRAMS.md (update)
```

---

## 🔗 TÀI NGUYÊN HỌC TẬP

### Video tutorials:
- 📺 [Lucidchart Basics](https://www.youtube.com/watch?v=YmF4yJU2SCk)
- 📺 [Activity Diagram Tutorial](https://www.youtube.com/watch?v=zid-MVo7M-E)
- 📺 [Sequence Diagram Tutorial](https://www.youtube.com/watch?v=pCK6prSq8aw)

### Documentation:
- 📖 [Lucidchart Help Center](https://lucidchart.zendesk.com/)
- 📖 [UML Diagram Guide](https://www.lucidchart.com/pages/uml-diagram)

---

## ❓ FAQ

**Q: Lucidchart có miễn phí không?**
A: Có gói Free (3 docs, 60 shapes/doc). Sinh viên được gói Education miễn phí (unlimited).

**Q: Có thể import Mermaid trực tiếp không?**
A: Không trực tiếp. Cần vẽ lại hoặc convert qua PlantUML trước.

**Q: Export ra được file gì?**
A: PNG, PDF, SVG, JPEG, Visio (VDX).

**Q: Có thể làm việc offline không?**
A: Không. Lucidchart là web-based. Cần internet.

**Q: Có giới hạn số lượng diagram không?**
A: Gói Free: 3 docs. Gói Education: Unlimited.

---

## 📞 HỖ TRỢ

Nếu cần hỗ trợ chuyển đổi:
- **Email:** 1150080097@sv.hcmunre.edu.vn
- **Lucidchart Support:** https://lucidchart.zendesk.com/

---

**Chúc bạn vẽ diagram thành công! 🎨**

**Cập nhật:** 2024  
**Tác giả:** Internship Management System Team
