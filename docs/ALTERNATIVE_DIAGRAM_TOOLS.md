# 🔧 CÔNG CỤ THAY THẾ ĐỂ XEM SƠ ĐỒ MERMAID

## ⚠️ VẤN ĐỀ
Nếu Mermaid đang lỗi trên GitHub/GitLab, bạn có thể sử dụng các công cụ thay thế sau:

---

## 1️⃣ CÔNG CỤ ONLINE (KHUYẾN NGHỊ)

### 🌐 Mermaid Live Editor
- **URL:** https://mermaid.live/
- **Ưu điểm:**
  - ✅ Render real-time
  - ✅ Export PNG, SVG, PDF
  - ✅ Chia sẻ link
  - ✅ Không cần cài đặt
- **Cách dùng:**
  1. Mở https://mermaid.live/
  2. Copy code Mermaid từ file
  3. Paste vào editor bên trái
  4. Xem kết quả bên phải
  5. Click "Actions" → "Export" để tải về

### 🌐 Mermaid Chart
- **URL:** https://www.mermaidchart.com/
- **Ưu điểm:**
  - ✅ Giao diện đẹp hơn
  - ✅ Lưu trữ cloud
  - ✅ Collaboration
  - ✅ Export nhiều định dạng

### 🌐 Kroki
- **URL:** https://kroki.io/
- **Ưu điểm:**
  - ✅ Hỗ trợ nhiều loại diagram (Mermaid, PlantUML, GraphViz...)
  - ✅ API để tích hợp
  - ✅ Self-hosted được

---

## 2️⃣ VS CODE EXTENSIONS

### 📦 Mermaid Preview (Khuyến nghị)
- **Extension:** `bierner.markdown-mermaid`
- **Cài đặt:**
  1. Mở VS Code
  2. Ctrl+Shift+X → Tìm "Markdown Preview Mermaid Support"
  3. Install
  4. Mở file .md → Ctrl+Shift+V để preview

### 📦 Mermaid Editor
- **Extension:** `tomoyukim.vscode-mermaid-editor`
- **Tính năng:**
  - Live preview
  - Export image
  - Syntax highlighting

### 📦 Draw.io Integration
- **Extension:** `hediet.vscode-drawio`
- **Lưu ý:** Cần convert Mermaid sang Draw.io format

---

## 3️⃣ CHUYỂN ĐỔI SANG ĐỊNH DẠNG KHÁC

### 🔄 Chuyển sang PlantUML

**Ví dụ Activity Diagram:**

**Mermaid:**
```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Action 1]
    A --> B{Decision?}
    B -->|Yes| C[Action 2]
    B -->|No| D[Action 3]
```

**PlantUML tương đương:**
```plantuml
@startuml
start
:Action 1;
if (Decision?) then (Yes)
  :Action 2;
else (No)
  :Action 3;
endif
stop
@enduml
```

**Công cụ render PlantUML:**
- https://www.plantuml.com/plantuml/
- VS Code Extension: `jebbs.plantuml`

### 🔄 Chuyển sang Draw.io

**Cách làm:**
1. Mở https://app.diagrams.net/
2. Vẽ lại sơ đồ thủ công (hoặc import từ PlantUML)
3. Export PNG/SVG/PDF

---

## 4️⃣ CÔNG CỤ DESKTOP

### 🖥️ Typora (Markdown Editor)
- **URL:** https://typora.io/
- **Giá:** $14.99 (có trial)
- **Ưu điểm:**
  - ✅ Render Mermaid tự động
  - ✅ WYSIWYG editor
  - ✅ Export PDF với diagram

### 🖥️ Obsidian
- **URL:** https://obsidian.md/
- **Giá:** Free
- **Ưu điểm:**
  - ✅ Hỗ trợ Mermaid native
  - ✅ Knowledge base
  - ✅ Plugin ecosystem

### 🖥️ Mark Text
- **URL:** https://marktext.app/
- **Giá:** Free & Open Source
- **Ưu điểm:**
  - ✅ Render Mermaid
  - ✅ Nhẹ, nhanh
  - ✅ Cross-platform

---

## 5️⃣ CHUYỂN ĐỔI SANG HÌNH ẢNH

### 🖼️ Mermaid CLI (Command Line)

**Cài đặt:**
```bash
npm install -g @mermaid-js/mermaid-cli
```

**Sử dụng:**
```bash
# Convert file .md sang .png
mmdc -i STUDENT_DIAGRAMS.md -o output.png

# Convert từng diagram
mmdc -i diagram.mmd -o diagram.png

# Chỉ định theme
mmdc -i diagram.mmd -o diagram.png -t dark
```

### 🖼️ Script Python (Sử dụng Playwright)

Tạo file `convert_mermaid.py`:

```python
import os
from playwright.sync_api import sync_playwright

def convert_mermaid_to_png(mermaid_code, output_file):
    with sync_playwright() as p:
        browser = p.chromium.launch()
        page = browser.new_page()
        
        html = f"""
        <!DOCTYPE html>
        <html>
        <head>
            <script src="https://cdn.jsdelivr.net/npm/mermaid/dist/mermaid.min.js"></script>
        </head>
        <body>
            <div class="mermaid">
            {mermaid_code}
            </div>
            <script>mermaid.initialize({{startOnLoad:true}});</script>
        </body>
        </html>
        """
        
        page.set_content(html)
        page.wait_for_timeout(2000)
        page.screenshot(path=output_file)
        browser.close()

# Sử dụng
mermaid_code = """
flowchart TD
    Start([Bắt đầu]) --> End([Kết thúc])
"""
convert_mermaid_to_png(mermaid_code, "diagram.png")
```

---

## 6️⃣ TÍCH HỢP VÀO WEBSITE/DOCS

### 📄 HTML với Mermaid.js

Tạo file `diagram.html`:

```html
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Sơ đồ Hệ thống</title>
    <script src="https://cdn.jsdelivr.net/npm/mermaid/dist/mermaid.min.js"></script>
    <style>
        body {
            font-family: Arial, sans-serif;
            max-width: 1200px;
            margin: 0 auto;
            padding: 20px;
        }
        .diagram {
            margin: 20px 0;
            border: 1px solid #ddd;
            padding: 20px;
            border-radius: 5px;
        }
        h2 {
            color: #333;
        }
    </style>
</head>
<body>
    <h1>Sơ đồ Activity và Sequence - Sinh viên</h1>
    
    <div class="diagram">
        <h2>1. Đăng nhập và đăng ký</h2>
        <div class="mermaid">
flowchart TD
    Start([Bắt đầu]) --> A[Truy cập trang chủ]
    A --> B[Click 'Đăng nhập bằng Google']
    B --> End([Kết thúc])
        </div>
    </div>
    
    <script>
        mermaid.initialize({ 
            startOnLoad: true,
            theme: 'default',
            flowchart: {
                useMaxWidth: true,
                htmlLabels: true,
                curve: 'basis'
            }
        });
    </script>
</body>
</html>
```

### 📄 Docusaurus / VuePress / GitBook

Các framework này hỗ trợ Mermaid plugin:

**Docusaurus:**
```bash
npm install @docusaurus/theme-mermaid
```

**VuePress:**
```bash
npm install vuepress-plugin-mermaidjs
```

---

## 7️⃣ GIẢI PHÁP NHANH NHẤT

### ⚡ Sử dụng GitHub Gist + Mermaid Live

1. **Tạo GitHub Gist:**
   - Vào https://gist.github.com/
   - Tạo file mới với extension `.mmd`
   - Paste code Mermaid
   - Save

2. **Render với Mermaid Live:**
   - Mở https://mermaid.live/
   - Click "Import" → "From Gist"
   - Paste Gist URL
   - Export hình ảnh

### ⚡ Sử dụng Notion

1. Tạo page mới trong Notion
2. Type `/code` → chọn "Code block"
3. Chọn language "Mermaid"
4. Paste code
5. Notion sẽ tự động render

---

## 8️⃣ CÔNG CỤ AI ĐỂ CHUYỂN ĐỔI

### 🤖 ChatGPT / Claude

**Prompt:**
```
Chuyển đổi sơ đồ Mermaid sau sang PlantUML:

[paste mermaid code]
```

### 🤖 Mermaid to PlantUML Converter

- **URL:** https://mermaid-to-plantuml.com/ (nếu có)
- Hoặc viết script Python đơn giản

---

## 9️⃣ KHUYẾN NGHỊ CHO DỰ ÁN CỦA BẠN

### 🎯 Giải pháp ngắn hạn (Xem ngay):

1. **Mermaid Live Editor** (https://mermaid.live/)
   - Copy code từ file
   - Paste và xem
   - Export PNG nếu cần

2. **VS Code Extension**
   - Cài `Markdown Preview Mermaid Support`
   - Mở file .md
   - Ctrl+Shift+V để preview

### 🎯 Giải pháp dài hạn (Tài liệu chính thức):

1. **Chuyển sang HTML:**
   - Tạo file HTML như mẫu trên
   - Host trên GitHub Pages
   - Link: `https://yourusername.github.io/internship-management/diagrams.html`

2. **Export tất cả sang PNG:**
   - Dùng Mermaid CLI
   - Lưu vào folder `docs/images/`
   - Update README để link đến images

3. **Tạo PDF Documentation:**
   - Dùng Typora hoặc Obsidian
   - Export toàn bộ docs sang PDF
   - Diagram sẽ được render trong PDF

---

## 🔟 SCRIPT TỰ ĐỘNG EXPORT

### 📜 Bash Script (Linux/Mac)

Tạo file `export_diagrams.sh`:

```bash
#!/bin/bash

# Cài đặt mermaid-cli nếu chưa có
# npm install -g @mermaid-js/mermaid-cli

# Tạo thư mục output
mkdir -p docs/images

# Export từng file
echo "Exporting STUDENT_DIAGRAMS..."
mmdc -i docs/STUDENT_DIAGRAMS.md -o docs/images/student_diagrams.png

echo "Exporting LECTURER_DIAGRAMS..."
mmdc -i docs/LECTURER_DIAGRAMS.md -o docs/images/lecturer_diagrams.png

echo "Exporting COMPANY_DIAGRAMS..."
mmdc -i docs/COMPANY_DIAGRAMS.md -o docs/images/company_diagrams.png

echo "Exporting ADMIN_DIAGRAMS_PART1..."
mmdc -i docs/ADMIN_DIAGRAMS_PART1.md -o docs/images/admin_diagrams_part1.png

echo "Exporting ADMIN_DIAGRAMS_PART2..."
mmdc -i docs/ADMIN_DIAGRAMS_PART2.md -o docs/images/admin_diagrams_part2.png

echo "Done! Images saved to docs/images/"
```

### 📜 PowerShell Script (Windows)

Tạo file `export_diagrams.ps1`:

```powershell
# Tạo thư mục output
New-Item -ItemType Directory -Force -Path "docs\images"

# Export từng file
Write-Host "Exporting STUDENT_DIAGRAMS..."
mmdc -i docs\STUDENT_DIAGRAMS.md -o docs\images\student_diagrams.png

Write-Host "Exporting LECTURER_DIAGRAMS..."
mmdc -i docs\LECTURER_DIAGRAMS.md -o docs\images\lecturer_diagrams.png

Write-Host "Exporting COMPANY_DIAGRAMS..."
mmdc -i docs\COMPANY_DIAGRAMS.md -o docs\images\company_diagrams.png

Write-Host "Exporting ADMIN_DIAGRAMS_PART1..."
mmdc -i docs\ADMIN_DIAGRAMS_PART1.md -o docs\images\admin_diagrams_part1.png

Write-Host "Exporting ADMIN_DIAGRAMS_PART2..."
mmdc -i docs\ADMIN_DIAGRAMS_PART2.md -o docs\images\admin_diagrams_part2.png

Write-Host "Done! Images saved to docs\images\"
```

---

## 📊 SO SÁNH CÔNG CỤ

| Công cụ | Miễn phí | Dễ dùng | Export | Offline | Khuyến nghị |
|---------|----------|---------|--------|---------|-------------|
| **Mermaid Live** | ✅ | ⭐⭐⭐⭐⭐ | ✅ | ❌ | ⭐⭐⭐⭐⭐ |
| **VS Code Extension** | ✅ | ⭐⭐⭐⭐ | ✅ | ✅ | ⭐⭐⭐⭐⭐ |
| **Typora** | ❌ | ⭐⭐⭐⭐⭐ | ✅ | ✅ | ⭐⭐⭐⭐ |
| **Obsidian** | ✅ | ⭐⭐⭐⭐ | ✅ | ✅ | ⭐⭐⭐⭐ |
| **PlantUML** | ✅ | ⭐⭐⭐ | ✅ | ✅ | ⭐⭐⭐ |
| **Draw.io** | ✅ | ⭐⭐⭐⭐ | ✅ | ✅ | ⭐⭐⭐ |
| **Mermaid CLI** | ✅ | ⭐⭐ | ✅ | ✅ | ⭐⭐⭐⭐ |

---

## 🚀 HÀNH ĐỘNG NGAY

### Bước 1: Xem nhanh (5 phút)
1. Mở https://mermaid.live/
2. Copy code từ `STUDENT_DIAGRAMS.md`
3. Paste và xem kết quả

### Bước 2: Setup môi trường (10 phút)
1. Cài VS Code extension: `Markdown Preview Mermaid Support`
2. Mở file .md trong VS Code
3. Nhấn Ctrl+Shift+V

### Bước 3: Export hình ảnh (15 phút)
1. Cài Node.js nếu chưa có
2. Chạy: `npm install -g @mermaid-js/mermaid-cli`
3. Chạy script export ở trên

---

## 📞 HỖ TRỢ

Nếu gặp vấn đề với bất kỳ công cụ nào:
- **Email:** 1150080097@sv.hcmunre.edu.vn
- **GitHub Issues:** [Link repository]

---

**Cập nhật:** 2024  
**Tác giả:** Internship Management System Team
