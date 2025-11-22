# 📊 MÃ XML DRAW.IO CHO CÁC SƠ ĐỒ HỆ THỐNG

## 🎯 HƯỚNG DẪN SỬ DỤNG

### Cách import XML vào Draw.io:

1. Mở https://app.diagrams.net/
2. Click **"File"** → **"Import from"** → **"Device"**
3. Chọn file `.drawio` hoặc `.xml`
4. Hoặc: **"Arrange"** → **"Insert"** → **"Advanced"** → **"From Text"** → Paste XML

---

## 📋 VÍ DỤ 1: ACTIVITY DIAGRAM - ĐĂNG NHẬP

### Mermaid gốc:
```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Truy cập trang chủ]
    A --> B[Click 'Đăng nhập bằng Google']
    B --> C[Redirect đến Google OAuth2]
    C --> D{Xác thực thành công?}
    D -->|Không| E[Hiển thị lỗi]
    D -->|Có| F[Redirect đến Dashboard]
    E --> End1([Kết thúc])
    F --> End2([Kết thúc])
```

### XML Draw.io:

```xml
<mxfile host="app.diagrams.net">
  <diagram name="Activity - Đăng nhập" id="activity-login">
    <mxGraphModel dx="1422" dy="794" grid="1" gridSize="10" guides="1" tooltips="1" connect="1" arrows="1" fold="1" page="1" pageScale="1" pageWidth="827" pageHeight="1169">
      <root>
        <mxCell id="0" />
        <mxCell id="1" parent="0" />
        
        <!-- Start Node -->
        <mxCell id="start" value="Bắt đầu" style="ellipse;whiteSpace=wrap;html=1;fillColor=#d5e8d4;strokeColor=#82b366;" vertex="1" parent="1">
          <mxGeometry x="340" y="40" width="120" height="60" as="geometry" />
        </mxCell>
        
        <!-- Action 1 -->
        <mxCell id="action1" value="Truy cập trang chủ" style="rounded=0;whiteSpace=wrap;html=1;fillColor=#dae8fc;strokeColor=#6c8ebf;" vertex="1" parent="1">
          <mxGeometry x="340" y="140" width="120" height="60" as="geometry" />
        </mxCell>
        
        <!-- Action 2 -->
        <mxCell id="action2" value="Click 'Đăng nhập bằng Google'" style="rounded=0;whiteSpace=wrap;html=1;fillColor=#dae8fc;strokeColor=#6c8ebf;" vertex="1" parent="1">
          <mxGeometry x="340" y="240" width="120" height="60" as="geometry" />
        </mxCell>
        
        <!-- Action 3 -->
        <mxCell id="action3" value="Redirect đến Google OAuth2" style="rounded=0;whiteSpace=wrap;html=1;fillColor=#dae8fc;strokeColor=#6c8ebf;" vertex="1" parent="1">
          <mxGeometry x="340" y="340" width="120" height="60" as="geometry" />
        </mxCell>
        
        <!-- Decision -->
        <mxCell id="decision1" value="Xác thực&lt;br&gt;thành công?" style="rhombus;whiteSpace=wrap;html=1;fillColor=#fff2cc;strokeColor=#d6b656;" vertex="1" parent="1">
          <mxGeometry x="320" y="440" width="160" height="100" as="geometry" />
        </mxCell>
        
        <!-- Action Error -->
        <mxCell id="actionError" value="Hiển thị lỗi" style="rounded=0;whiteSpace=wrap;html=1;fillColor=#f8cecc;strokeColor=#b85450;" vertex="1" parent="1">
          <mxGeometry x="160" y="580" width="120" height="60" as="geometry" />
        </mxCell>
        
        <!-- Action Success -->
        <mxCell id="actionSuccess" value="Redirect đến Dashboard" style="rounded=0;whiteSpace=wrap;html=1;fillColor=#dae8fc;strokeColor=#6c8ebf;" vertex="1" parent="1">
          <mxGeometry x="520" y="580" width="120" height="60" as="geometry" />
        </mxCell>
        
        <!-- End Node 1 -->
        <mxCell id="end1" value="Kết thúc" style="ellipse;whiteSpace=wrap;html=1;fillColor=#f8cecc;strokeColor=#b85450;" vertex="1" parent="1">
          <mxGeometry x="160" y="680" width="120" height="60" as="geometry" />
        </mxCell>
        
        <!-- End Node 2 -->
        <mxCell id="end2" value="Kết thúc" style="ellipse;whiteSpace=wrap;html=1;fillColor=#d5e8d4;strokeColor=#82b366;" vertex="1" parent="1">
          <mxGeometry x="520" y="680" width="120" height="60" as="geometry" />
        </mxCell>
        
        <!-- Arrows -->
        <mxCell id="arrow1" style="edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;" edge="1" parent="1" source="start" target="action1">
          <mxGeometry relative="1" as="geometry" />
        </mxCell>
        
        <mxCell id="arrow2" style="edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;" edge="1" parent="1" source="action1" target="action2">
          <mxGeometry relative="1" as="geometry" />
        </mxCell>
        
        <mxCell id="arrow3" style="edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;" edge="1" parent="1" source="action2" target="action3">
          <mxGeometry relative="1" as="geometry" />
        </mxCell>
        
        <mxCell id="arrow4" style="edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;" edge="1" parent="1" source="action3" target="decision1">
          <mxGeometry relative="1" as="geometry" />
        </mxCell>
        
        <mxCell id="arrow5" value="Không" style="edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;" edge="1" parent="1" source="decision1" target="actionError">
          <mxGeometry relative="1" as="geometry" />
        </mxCell>
        
        <mxCell id="arrow6" value="Có" style="edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;" edge="1" parent="1" source="decision1" target="actionSuccess">
          <mxGeometry relative="1" as="geometry" />
        </mxCell>
        
        <mxCell id="arrow7" style="edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;" edge="1" parent="1" source="actionError" target="end1">
          <mxGeometry relative="1" as="geometry" />
        </mxCell>
        
        <mxCell id="arrow8" style="edgeStyle=orthogonalEdgeStyle;rounded=0;orthogonalLoop=1;jettySize=auto;html=1;" edge="1" parent="1" source="actionSuccess" target="end2">
          <mxGeometry relative="1" as="geometry" />
        </mxCell>
      </root>
    </mxGraphModel>
  </diagram>
</mxfile>
```

---

## 📋 VÍ DỤ 2: SEQUENCE DIAGRAM - ĐĂNG KÝ ĐỢT THỰC TẬP

### Mermaid gốc:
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
    DB-->>Service: Return periods
    Service-->>Controller: Return data
    Controller-->>Browser: Render HTML
    Browser-->>Student: Hiển thị trang
```

### XML Draw.io:

```xml
<mxfile host="app.diagrams.net">
  <diagram name="Sequence - Đăng ký thực tập" id="sequence-register">
    <mxGraphModel dx="1422" dy="794" grid="1" gridSize="10" guides="1" tooltips="1" connect="1" arrows="1" fold="1" page="1" pageScale="1" pageWidth="827" pageHeight="1169">
      <root>
        <mxCell id="0" />
        <mxCell id="1" parent="0" />
        
        <!-- Actor: Sinh viên -->
        <mxCell id="actor-student" value="Sinh viên" style="shape=umlActor;verticalLabelPosition=bottom;verticalAlign=top;html=1;fillColor=#dae8fc;strokeColor=#6c8ebf;" vertex="1" parent="1">
          <mxGeometry x="60" y="40" width="30" height="60" as="geometry" />
        </mxCell>
        
        <!-- Participant: Browser -->
        <mxCell id="participant-browser" value="Browser" style="rounded=0;whiteSpace=wrap;html=1;fillColor=#dae8fc;strokeColor=#6c8ebf;" vertex="1" parent="1">
          <mxGeometry x="180" y="40" width="100" height="40" as="geometry" />
        </mxCell>
        
        <!-- Participant: Controller -->
        <mxCell id="participant-controller" value="StudentController" style="rounded=0;whiteSpace=wrap;html=1;fillColor=#dae8fc;strokeColor=#6c8ebf;" vertex="1" parent="1">
          <mxGeometry x="340" y="40" width="120" height="40" as="geometry" />
        </mxCell>
        
        <!-- Participant: Service -->
        <mxCell id="participant-service" value="StudentService" style="rounded=0;whiteSpace=wrap;html=1;fillColor=#dae8fc;strokeColor=#6c8ebf;" vertex="1" parent="1">
          <mxGeometry x="520" y="40" width="120" height="40" as="geometry" />
        </mxCell>
        
        <!-- Participant: Database -->
        <mxCell id="participant-db" value="Database" style="shape=cylinder3;whiteSpace=wrap;html=1;boundedLbl=1;backgroundOutline=1;size=15;fillColor=#d5e8d4;strokeColor=#82b366;" vertex="1" parent="1">
          <mxGeometry x="700" y="30" width="80" height="60" as="geometry" />
        </mxCell>
        
        <!-- Lifelines -->
        <mxCell id="lifeline-student" value="" style="html=1;points=[];perimeter=orthogonalPerimeter;fillColor=#dae8fc;strokeColor=#6c8ebf;" vertex="1" parent="1">
          <mxGeometry x="70" y="120" width="10" height="400" as="geometry" />
        </mxCell>
        
        <mxCell id="lifeline-browser" value="" style="html=1;points=[];perimeter=orthogonalPerimeter;fillColor=#dae8fc;strokeColor=#6c8ebf;" vertex="1" parent="1">
          <mxGeometry x="225" y="120" width="10" height="400" as="geometry" />
        </mxCell>
        
        <mxCell id="lifeline-controller" value="" style="html=1;points=[];perimeter=orthogonalPerimeter;fillColor=#dae8fc;strokeColor=#6c8ebf;" vertex="1" parent="1">
          <mxGeometry x="395" y="120" width="10" height="400" as="geometry" />
        </mxCell>
        
        <mxCell id="lifeline-service" value="" style="html=1;points=[];perimeter=orthogonalPerimeter;fillColor=#dae8fc;strokeColor=#6c8ebf;" vertex="1" parent="1">
          <mxGeometry x="575" y="120" width="10" height="400" as="geometry" />
        </mxCell>
        
        <mxCell id="lifeline-db" value="" style="html=1;points=[];perimeter=orthogonalPerimeter;fillColor=#d5e8d4;strokeColor=#82b366;" vertex="1" parent="1">
          <mxGeometry x="735" y="120" width="10" height="400" as="geometry" />
        </mxCell>
        
        <!-- Messages -->
        <mxCell id="msg1" value="Vào /student/periods" style="html=1;verticalAlign=bottom;endArrow=block;rounded=0;" edge="1" parent="1" source="lifeline-student" target="lifeline-browser">
          <mxGeometry width="80" relative="1" as="geometry">
            <mxPoint x="80" y="160" as="sourcePoint" />
            <mxPoint x="225" y="160" as="targetPoint" />
          </mxGeometry>
        </mxCell>
        
        <mxCell id="msg2" value="GET /student/periods" style="html=1;verticalAlign=bottom;endArrow=block;rounded=0;" edge="1" parent="1" source="lifeline-browser" target="lifeline-controller">
          <mxGeometry width="80" relative="1" as="geometry">
            <mxPoint x="235" y="200" as="sourcePoint" />
            <mxPoint x="395" y="200" as="targetPoint" />
          </mxGeometry>
        </mxCell>
        
        <mxCell id="msg3" value="getOpenPeriods()" style="html=1;verticalAlign=bottom;endArrow=block;rounded=0;" edge="1" parent="1" source="lifeline-controller" target="lifeline-service">
          <mxGeometry width="80" relative="1" as="geometry">
            <mxPoint x="405" y="240" as="sourcePoint" />
            <mxPoint x="575" y="240" as="targetPoint" />
          </mxGeometry>
        </mxCell>
        
        <mxCell id="msg4" value="SELECT * FROM periods" style="html=1;verticalAlign=bottom;endArrow=block;rounded=0;" edge="1" parent="1" source="lifeline-service" target="lifeline-db">
          <mxGeometry width="80" relative="1" as="geometry">
            <mxPoint x="585" y="280" as="sourcePoint" />
            <mxPoint x="735" y="280" as="targetPoint" />
          </mxGeometry>
        </mxCell>
        
        <mxCell id="msg5" value="Return periods" style="html=1;verticalAlign=bottom;endArrow=open;dashed=1;endSize=8;rounded=0;" edge="1" parent="1" source="lifeline-db" target="lifeline-service">
          <mxGeometry relative="1" as="geometry">
            <mxPoint x="735" y="320" as="sourcePoint" />
            <mxPoint x="585" y="320" as="targetPoint" />
          </mxGeometry>
        </mxCell>
        
        <mxCell id="msg6" value="Return data" style="html=1;verticalAlign=bottom;endArrow=open;dashed=1;endSize=8;rounded=0;" edge="1" parent="1" source="lifeline-service" target="lifeline-controller">
          <mxGeometry relative="1" as="geometry">
            <mxPoint x="575" y="360" as="sourcePoint" />
            <mxPoint x="405" y="360" as="targetPoint" />
          </mxGeometry>
        </mxCell>
        
        <mxCell id="msg7" value="Render HTML" style="html=1;verticalAlign=bottom;endArrow=open;dashed=1;endSize=8;rounded=0;" edge="1" parent="1" source="lifeline-controller" target="lifeline-browser">
          <mxGeometry relative="1" as="geometry">
            <mxPoint x="395" y="400" as="sourcePoint" />
            <mxPoint x="235" y="400" as="targetPoint" />
          </mxGeometry>
        </mxCell>
        
        <mxCell id="msg8" value="Hiển thị trang" style="html=1;verticalAlign=bottom;endArrow=open;dashed=1;endSize=8;rounded=0;" edge="1" parent="1" source="lifeline-browser" target="lifeline-student">
          <mxGeometry relative="1" as="geometry">
            <mxPoint x="225" y="440" as="sourcePoint" />
            <mxPoint x="80" y="440" as="targetPoint" />
          </mxGeometry>
        </mxCell>
      </root>
    </mxGraphModel>
  </diagram>
</mxfile>
```

---

## 🎨 VÍ DỤ 3: ACTIVITY DIAGRAM ĐƠN GIẢN HƠN

### XML rút gọn (dễ chỉnh sửa):

```xml
<mxfile host="app.diagrams.net">
  <diagram name="Simple Activity">
    <mxGraphModel>
      <root>
        <mxCell id="0"/>
        <mxCell id="1" parent="0"/>
        
        <!-- Start -->
        <mxCell id="2" value="Bắt đầu" style="ellipse;fillColor=#d5e8d4;" vertex="1" parent="1">
          <mxGeometry x="340" y="40" width="120" height="60" as="geometry"/>
        </mxCell>
        
        <!-- Action -->
        <mxCell id="3" value="Thực hiện hành động" style="rounded=0;fillColor=#dae8fc;" vertex="1" parent="1">
          <mxGeometry x="340" y="140" width="120" height="60" as="geometry"/>
        </mxCell>
        
        <!-- Decision -->
        <mxCell id="4" value="Thành công?" style="rhombus;fillColor=#fff2cc;" vertex="1" parent="1">
          <mxGeometry x="320" y="240" width="160" height="100" as="geometry"/>
        </mxCell>
        
        <!-- End -->
        <mxCell id="5" value="Kết thúc" style="ellipse;fillColor=#f8cecc;" vertex="1" parent="1">
          <mxGeometry x="340" y="380" width="120" height="60" as="geometry"/>
        </mxCell>
        
        <!-- Arrows -->
        <mxCell id="6" edge="1" parent="1" source="2" target="3"/>
        <mxCell id="7" edge="1" parent="1" source="3" target="4"/>
        <mxCell id="8" value="Có" edge="1" parent="1" source="4" target="5"/>
      </root>
    </mxGraphModel>
  </diagram>
</mxfile>
```

---

## 📝 HƯỚNG DẪN TẠO XML TỪ MERMAID

### Bảng ánh xạ Shapes:

| Mermaid | Draw.io XML | Thuộc tính |
|---------|-------------|------------|
| `([Start])` | `style="ellipse"` | `fillColor=#d5e8d4` (xanh lá) |
| `[Action]` | `style="rounded=0"` | `fillColor=#dae8fc` (xanh dương) |
| `{Decision?}` | `style="rhombus"` | `fillColor=#fff2cc` (vàng) |
| `[(Database)]` | `style="shape=cylinder3"` | `fillColor=#d5e8d4` |
| `actor Student` | `style="shape=umlActor"` | `fillColor=#dae8fc` |
| `participant X` | `style="rounded=0"` | `fillColor=#dae8fc` |

### Màu sắc chuẩn:

```xml
<!-- Xanh lá (Success) -->
fillColor=#d5e8d4;strokeColor=#82b366

<!-- Xanh dương (Normal) -->
fillColor=#dae8fc;strokeColor=#6c8ebf

<!-- Vàng (Warning/Decision) -->
fillColor=#fff2cc;strokeColor=#d6b656

<!-- Đỏ (Error) -->
fillColor=#f8cecc;strokeColor=#b85450

<!-- Xám (Neutral) -->
fillColor=#f5f5f5;strokeColor=#666666
```

---

## 🚀 CÁCH SỬ DỤNG NHANH

### Bước 1: Copy XML
Copy một trong các XML ở trên

### Bước 2: Import vào Draw.io
1. Vào https://app.diagrams.net/
2. **File → Import from → Device**
3. Paste XML vào file `.drawio` hoặc `.xml`
4. Upload file

### Bước 3: Chỉnh sửa
- Double-click vào shape để đổi text
- Kéo thả để di chuyển
- Click vào arrow để thêm label

### Bước 4: Export
- **File → Export as → PNG/PDF/SVG**
- Chọn chất lượng cao (300 DPI)
- Download

---

## 💡 TEMPLATE ĐỂ TỰ TẠO XML

### Template cơ bản:

```xml
<mxfile host="app.diagrams.net">
  <diagram name="Tên sơ đồ" id="unique-id">
    <mxGraphModel dx="1422" dy="794" grid="1" gridSize="10">
      <root>
        <mxCell id="0"/>
        <mxCell id="1" parent="0"/>
        
        <!-- Thêm shapes ở đây -->
        <mxCell id="shape1" value="Text" style="ellipse;fillColor=#d5e8d4;" vertex="1" parent="1">
          <mxGeometry x="X" y="Y" width="W" height="H" as="geometry"/>
        </mxCell>
        
        <!-- Thêm arrows ở đây -->
        <mxCell id="arrow1" edge="1" parent="1" source="shape1" target="shape2"/>
        
      </root>
    </mxGraphModel>
  </diagram>
</mxfile>
```

### Tọa độ (x, y):
- **x:** Vị trí ngang (tăng sang phải)
- **y:** Vị trí dọc (tăng xuống dưới)
- **width, height:** Kích thước shape

### Ví dụ layout dọc:
```
Shape 1: x=340, y=40
Shape 2: x=340, y=140  (cách 100px)
Shape 3: x=340, y=240  (cách 100px)
```

---

## 📦 FILE XML ĐẦY ĐỦ CHO TẤT CẢ SƠ ĐỒ

Tôi khuyến nghị tạo từng file riêng:

```
docs/drawio/
├── student_login.drawio
├── student_register_period.drawio
├── student_progress.drawio
├── lecturer_evaluate.drawio
├── company_approve.drawio
└── admin_statistics.drawio
```

Bạn muốn tôi tạo file XML đầy đủ cho sơ đồ nào cụ thể không? Ví dụ:
- Đăng ký đợt thực tập (đầy đủ)
- Nộp báo cáo
- Chấm điểm sinh viên
- ...

---

**Lưu ý:** XML Draw.io khá dài và phức tạp. Khuyến nghị:
1. Dùng XML template đơn giản ở trên
2. Import vào Draw.io
3. Chỉnh sửa trực tiếp trong Draw.io (dễ hơn nhiều)
4. Export lại XML nếu cần
