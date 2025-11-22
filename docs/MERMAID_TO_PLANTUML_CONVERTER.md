# 🔄 HƯỚNG DẪN CONVERT MERMAID → PLANTUML → LUCIDCHART

## 🎯 MỤC ĐÍCH

Vì Lucidchart không hỗ trợ import Mermaid trực tiếp, ta cần convert sang PlantUML trước.

---

## 📋 BƯỚC 1: HIỂU SỰ KHÁC BIỆT

### Sequence Diagram

**Mermaid:**
```mermaid
sequenceDiagram
    actor Student as Sinh viên
    participant Browser
    participant Controller
    participant Service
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

**PlantUML tương đương:**
```plantuml
@startuml
actor "Sinh viên" as Student
participant Browser
participant Controller
participant Service
database "Database" as DB

Student -> Browser: Vào /student/periods
Browser -> Controller: GET /student/periods
Controller -> Service: getOpenPeriods()
Service -> DB: SELECT * FROM periods
DB --> Service: Return periods
Service --> Controller: Return data
Controller --> Browser: Render HTML
Browser --> Student: Hiển thị trang
@enduml
```

### Activity Diagram (Flowchart)

**Mermaid:**
```mermaid
flowchart TD
    Start([Bắt đầu]) --> A[Vào menu]
    A --> B{Có dữ liệu?}
    B -->|Có| C[Hiển thị]
    B -->|Không| D[Thông báo lỗi]
    C --> End([Kết thúc])
    D --> End
```

**PlantUML tương đương:**
```plantuml
@startuml
start
:Vào menu;
if (Có dữ liệu?) then (Có)
  :Hiển thị;
else (Không)
  :Thông báo lỗi;
endif
stop
@enduml
```

---

## 🔄 BƯỚC 2: BẢNG CHUYỂN ĐỔI CHI TIẾT

### 2.1. Sequence Diagram

| Mermaid | PlantUML | Ghi chú |
|---------|----------|---------|
| `sequenceDiagram` | `@startuml` ... `@enduml` | Bắt đầu/kết thúc |
| `actor Student` | `actor Student` | Actor |
| `participant Browser` | `participant Browser` | Participant |
| `participant DB as Database` | `database "Database" as DB` | Đổi tên |
| `Student->>Browser: Text` | `Student -> Browser: Text` | Synchronous call |
| `Browser-->>Student: Text` | `Browser --> Student: Text` | Return message |
| `Student-xBrowser: Text` | `Student ->> Browser: Text` | Async call |
| `Note over Student,Browser: Text` | `note over Student,Browser: Text` | Note |
| `alt Condition` | `alt Condition` | Alternative |
| `else` | `else` | Else |
| `end` | `end` | End block |
| `loop Text` | `loop Text` | Loop |

### 2.2. Activity Diagram

| Mermaid | PlantUML | Ghi chú |
|---------|----------|---------|
| `flowchart TD` | `@startuml` ... `@enduml` | Bắt đầu/kết thúc |
| `Start([Bắt đầu])` | `start` | Start node |
| `[Action]` | `:Action;` | Activity |
| `{Decision?}` | `if (Decision?) then (Yes)` ... `endif` | Decision |
| `End([Kết thúc])` | `stop` | End node |
| `A --> B` | Tự động | Arrow |
| `A -->|Label| B` | `(Label)` sau `then`/`else` | Labeled arrow |

---

## 🛠️ BƯỚC 3: CÔNG CỤ CONVERT TỰ ĐỘNG

### 3.1. Online Converter (Khuyến nghị)

**Sử dụng ChatGPT/Claude:**

1. Copy code Mermaid
2. Prompt: "Convert code Mermaid sau sang PlantUML: [paste code]"
3. Copy kết quả PlantUML

**Hoặc sử dụng công cụ online:**
- https://www.plantuml.com/plantuml/ (render PlantUML)
- Chưa có tool convert Mermaid → PlantUML tự động

### 3.2. Script Python (Tự viết)

Tạo file `mermaid_to_plantuml.py`:

```python
#!/usr/bin/env python3
"""
Convert Mermaid Sequence Diagram to PlantUML
"""

def convert_sequence_diagram(mermaid_code):
    """Convert Mermaid sequence to PlantUML"""
    lines = mermaid_code.strip().split('\n')
    plantuml_lines = ['@startuml']
    
    for line in lines:
        line = line.strip()
        
        # Skip sequenceDiagram keyword
        if line.startswith('sequenceDiagram'):
            continue
            
        # Actor
        if line.startswith('actor '):
            parts = line.replace('actor ', '').split(' as ')
            if len(parts) == 2:
                plantuml_lines.append(f'actor "{parts[1]}" as {parts[0]}')
            else:
                plantuml_lines.append(f'actor {parts[0]}')
                
        # Participant
        elif line.startswith('participant '):
            parts = line.replace('participant ', '').split(' as ')
            if len(parts) == 2:
                plantuml_lines.append(f'participant "{parts[1]}" as {parts[0]}')
            else:
                plantuml_lines.append(f'participant {parts[0]}')
                
        # Messages
        elif '->>' in line or '-->' in line:
            # Synchronous message
            if '->>' in line:
                parts = line.split('->>')
                from_to = parts[0].strip()
                message = parts[1].split(':')[1].strip() if ':' in parts[1] else ''
                to_actor = parts[1].split(':')[0].strip()
                plantuml_lines.append(f'{from_to} -> {to_actor}: {message}')
                
            # Return message
            elif '-->' in line:
                parts = line.split('-->')
                from_to = parts[0].strip()
                message = parts[1].split(':')[1].strip() if ':' in parts[1] else ''
                to_actor = parts[1].split(':')[0].strip()
                plantuml_lines.append(f'{from_to} --> {to_actor}: {message}')
                
        # Alt/Else/End
        elif line.startswith('alt '):
            condition = line.replace('alt ', '')
            plantuml_lines.append(f'alt {condition}')
        elif line == 'else':
            plantuml_lines.append('else')
        elif line == 'end':
            plantuml_lines.append('end')
            
        # Note
        elif line.startswith('Note over '):
            parts = line.replace('Note over ', '').split(':')
            actors = parts[0].strip()
            text = parts[1].strip() if len(parts) > 1 else ''
            plantuml_lines.append(f'note over {actors}: {text}')
    
    plantuml_lines.append('@enduml')
    return '\n'.join(plantuml_lines)


def convert_activity_diagram(mermaid_code):
    """Convert Mermaid flowchart to PlantUML activity"""
    # Simplified version - cần logic phức tạp hơn
    plantuml_lines = ['@startuml', 'start']
    
    # TODO: Parse flowchart syntax
    # This is complex, recommend manual conversion
    
    plantuml_lines.append('stop')
    plantuml_lines.append('@enduml')
    return '\n'.join(plantuml_lines)


# Example usage
if __name__ == '__main__':
    mermaid_seq = """
    sequenceDiagram
        actor Student as Sinh viên
        participant Browser
        participant Controller
        
        Student->>Browser: Vào /student/periods
        Browser->>Controller: GET /student/periods
        Controller-->>Browser: Render HTML
    """
    
    plantuml = convert_sequence_diagram(mermaid_seq)
    print(plantuml)
```

**Chạy:**
```bash
python mermaid_to_plantuml.py
```

---

## 📝 BƯỚC 4: CONVERT THỦ CÔNG (KHUYẾN NGHỊ)

Vì script tự động phức tạp, **khuyến nghị convert thủ công** theo template:

### Template Sequence Diagram

```plantuml
@startuml
' Khai báo actors và participants
actor "Tên hiển thị" as ActorID
participant ParticipantName
database "Database" as DB

' Messages
ActorID -> ParticipantName: Message text
ParticipantName -> DB: Query
DB --> ParticipantName: Response
ParticipantName --> ActorID: Result

' Alt block
alt Condition
    ActorID -> ParticipantName: Action 1
else
    ActorID -> ParticipantName: Action 2
end

' Note
note over ActorID,ParticipantName: Ghi chú
@enduml
```

### Template Activity Diagram

```plantuml
@startuml
start
:Activity 1;
if (Decision?) then (Yes)
  :Activity 2;
else (No)
  :Activity 3;
endif
:Activity 4;
stop
@enduml
```

---

## 🚀 BƯỚC 5: IMPORT VÀO LUCIDCHART

### Cách 1: Import PlantUML trực tiếp

1. Mở Lucidchart
2. Click **"File"** → **"Import"**
3. Chọn **"PlantUML"**
4. Paste code PlantUML
5. Click **"Import"**

⚠️ **Lưu ý:** Tính năng này có thể không khả dụng ở tất cả gói Lucidchart.

### Cách 2: Qua PlantUML Server

1. Vào https://www.plantuml.com/plantuml/
2. Paste code PlantUML
3. Click **"Submit"**
4. Download PNG/SVG
5. Import hình ảnh vào Lucidchart: **File → Import → Image**

### Cách 3: Qua Draw.io

1. Vào https://app.diagrams.net/
2. **Arrange → Insert → Advanced → PlantUML**
3. Paste code PlantUML
4. Export file `.drawio`
5. Import vào Lucidchart: **File → Import → Draw.io**

---

## 📋 CHECKLIST CONVERT

### ✅ Cho Sequence Diagram:

- [ ] Copy code Mermaid
- [ ] Thay `sequenceDiagram` → `@startuml`
- [ ] Convert `actor X as Y` → `actor "Y" as X`
- [ ] Convert `participant X as Y` → `participant "Y" as X`
- [ ] Thay `->>` → `->`
- [ ] Thay `-->>` → `-->`
- [ ] Giữ nguyên `alt`, `else`, `end`
- [ ] Thêm `@enduml` ở cuối
- [ ] Test trên PlantUML server
- [ ] Import vào Lucidchart

### ✅ Cho Activity Diagram:

- [ ] Copy code Mermaid
- [ ] Thay `flowchart TD` → `@startuml`
- [ ] Thay `Start([...])` → `start`
- [ ] Thay `[Action]` → `:Action;`
- [ ] Thay `{Decision?}` → `if (Decision?) then (Yes) ... endif`
- [ ] Thay `End([...])` → `stop`
- [ ] Thêm `@enduml` ở cuối
- [ ] Test trên PlantUML server
- [ ] Import vào Lucidchart

---

## 💡 KHUYẾN NGHỊ

### Nếu có ít sơ đồ (< 10):
→ **Convert thủ công** theo template (nhanh nhất)

### Nếu có nhiều sơ đồ (> 10):
→ **Vẽ lại trực tiếp trong Lucidchart** (đẹp hơn, tùy chỉnh tốt hơn)

### Nếu cần tự động hóa:
→ **Viết script Python** hoặc dùng ChatGPT/Claude convert từng file

---

## 🔗 TÀI NGUYÊN

- **PlantUML Online:** https://www.plantuml.com/plantuml/
- **PlantUML Documentation:** https://plantuml.com/
- **Draw.io:** https://app.diagrams.net/
- **Lucidchart Import Guide:** https://lucidchart.zendesk.com/hc/en-us/articles/207299756

---

## ❓ FAQ

**Q: Lucidchart có hỗ trợ import Mermaid không?**
A: Không trực tiếp. Cần convert sang PlantUML hoặc Draw.io trước.

**Q: Convert tự động có chính xác 100% không?**
A: Không. Cần review và chỉnh sửa sau khi convert.

**Q: Nên dùng PlantUML hay vẽ lại trong Lucidchart?**
A: Nếu < 10 sơ đồ → Vẽ lại (đẹp hơn). Nếu > 10 → Convert PlantUML (nhanh hơn).

**Q: PlantUML có miễn phí không?**
A: Có, hoàn toàn miễn phí và open source.

---

**Chúc bạn convert thành công! 🔄**
