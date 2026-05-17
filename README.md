# Planet Satellite Simulation
## Ứng dụng Mô phỏng Hành tinh 3D & Định tuyến Vệ tinh

---

## 📋 Thông tin Dự án

| Mục | Thông tin |
|-----|-----------|
| Tên ứng dụng | Planet Satellite Simulation |
| Phiên bản | 1.0.0 |
| Ngôn ngữ | Java 17+ |
| Framework | JavaFX 21 |
| Cơ sở dữ liệu | SQLite |
| Build tool | Apache Maven 3.9.6 |
| Deadline | 15/05/2026 |

---

## 👥 Bảng Phân Công Công Việc

| Thành viên | Phụ trách | File chính |
|-----------|-----------|-----------|
| **[Thành viên 1]** | 3D Rendering & Animation | `Planet3DView.java`, `Main.java` |
| **[Thành viên 2]** | Vật lý & Cơ sở dữ liệu | `OrbitalMechanics.java`, `CoordinateConverter.java`, `DatabaseManager.java`, DAOs |
| **[Thành viên 3]** | Engine Định tuyến | `DijkstraRouter.java`, `VisibilityChecker.java` |
| **[Thành viên 4]** | GUI Panels & Tài liệu | `SatellitePanel.java`, `RoutingPanel.java`, `ReportPanel.java`, `MainWindow.java` |

---

## 🔧 Hướng Dẫn Cài Đặt

### Yêu cầu hệ thống

- **Java JDK 17 trở lên** (khuyến nghị JDK 21 LTS)
  - Tải tại: https://adoptium.net/
- **Hệ điều hành**: Windows 10/11, Linux, macOS
- **RAM**: Tối thiểu 512 MB
- **Đồ họa**: Hỗ trợ OpenGL 2.0+

### Bước 1: Kiểm tra Java

```cmd
java -version
```
Kết quả phải hiển thị `java version "17.x.x"` hoặc cao hơn.

### Bước 2: Cài đặt Maven

**Cách A - Tự động (khuyến nghị):**
```cmd
:: Chạy file setup_maven.bat
setup_maven.bat
```

**Cách B - Thủ công:**
1. Tải Maven 3.9.6: https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip
2. Giải nén vào `D:\ooad\maven\`
3. Thêm `D:\ooad\maven\apache-maven-3.9.6\bin` vào PATH

### Bước 3: (Tùy chọn) Tải Texture Hành tinh

Để có hiệu ứng đồ họa đẹp nhất, tải texture từ:
https://www.solarsystemscope.com/textures/

Tải các file sau và đặt vào thư mục `src/main/resources/textures/`:
- `earth_daymap.jpg` - Texture Trái Đất
- `mars.jpg` - Texture Sao Hỏa
- `moon.jpg` - Texture Mặt Trăng

> Nếu không có texture, ứng dụng vẫn chạy bình thường với màu đơn sắc.

### Bước 4: Chạy ứng dụng

**Cách A - Dùng script:**
```cmd
run.bat
```

**Cách B - Dùng lệnh Maven trực tiếp:**
```cmd
set PATH=D:\ooad\maven\apache-maven-3.9.6\bin;%PATH%
mvn javafx:run
```

---

## 📖 Hướng Dẫn Sử Dụng

### Giao diện chính

```
┌─────────────────────────────────────────────────────────────────┐
│  🚀 Planet Satellite Simulation              [?] Hướng dẫn      │
├──────────┬─────────────────────────────┬────────────────────────┤
│ 🌌 Hành │                             │ [🛰 Vệ tinh] [📡] [📊] │
│  tinh    │     3D Planet View          │                        │
│          │                             │  Bảng danh sách        │
│ 🌍 Earth │    (Xoay, Zoom bằng         │  Form nhập liệu        │
│ 🔴 Mars  │     chuột)                  │  Nút thao tác          │
│ 🌕 Moon  │                             │                        │
│          │                             │                        │
│ [⏸ Pause]│                             │                        │
└──────────┴─────────────────────────────┴────────────────────────┘
```

### Điều khiển 3D View

| Thao tác | Ý nghĩa |
|----------|---------|
| Kéo chuột trái | Xoay hành tinh |
| Cuộn chuột | Phóng to / Thu nhỏ |
| Phím **P** | Tạm dừng / Tiếp tục animation |
| Phím **R** | Đặt lại góc nhìn |
| Phím **Home** | Đặt lại khoảng cách camera |

### Tab 🛰 Vệ tinh - Thêm vệ tinh

1. Nhập thông tin vệ tinh vào form:
   - **Tên**: Tên vệ tinh (VD: ISS, VNREDSAT-1)
   - **Vĩ độ**: -90° đến 90° (vị trí ban đầu)
   - **Kinh độ**: -180° đến 180°
   - **Độ cao**: Độ cao quỹ đạo tính bằng km (VD: 408 cho ISS)
   - **Nghiêng**: Góc nghiêng quỹ đạo (VD: 51.6° cho ISS)
   - **Vận tốc** và **Chu kỳ** được **tính toán tự động**!
2. Tích chọn "Vệ tinh liên lạc" nếu dùng để định tuyến
3. Nhấn **➕ Thêm**

### Tạo Chòm Sao Vệ Tinh

1. Nhấn **🌐 Tạo chòm sao**
2. Nhập:
   - Số vệ tinh mỗi mặt phẳng (2-30)
   - Số mặt phẳng quỹ đạo (1-12)
   - Độ cao và góc nghiêng
3. Nhấn **OK** - hệ thống tự tạo và phân bố đều

### Tab 📡 Định Tuyến

**Thêm Trạm Mặt Đất:**
1. Nhập tên, vĩ độ, kinh độ
2. Nhấn **➕ Thêm trạm**

**Định Tuyến Tín Hiệu A → B:**
1. Chọn **Nguồn (A)** từ danh sách
2. Chọn **Đích (B)**
3. Nhấn **🚀 Tìm đường định tuyến**
4. Kết quả hiển thị:
   - Đường đi qua các vệ tinh (hiển thị màu vàng trên 3D)
   - Số hop
   - Khoảng cách tổng (km)
   - Độ trễ ước tính (ms)

### Tab 📊 Báo Cáo

- Xem toàn bộ lịch sử định tuyến
- **Biểu đồ Độ trễ vs Số vệ tinh**: So sánh hiệu quả với số lượng vệ tinh khác nhau
- **Biểu đồ Số hop**: So sánh số bước nhảy
- Nhấn **💾 Xuất CSV** để xuất báo cáo

---

## ⚙️ Kiến trúc Kỹ thuật

### Công thức Vật lý

**Vận tốc quỹ đạo tròn:**
```
v = √(GM / r)

Trong đó:
  GM = 3.986 × 10¹⁴ m³/s²  (Trái Đất)
  r  = Bán kính hành tinh + Độ cao quỹ đạo (m)
```

**Chu kỳ quỹ đạo:**
```
T = 2π × √(r³ / GM)
```

**Ví dụ - Trạm ISS (h = 408 km):**
- v = √(3.986×10¹⁴ / 6,779,000) ≈ **7,665 m/s**
- T = 2π × √(6,779,000³ / 3.986×10¹⁴) ≈ **5,556 giây ≈ 92.6 phút**

### Thuật toán Định tuyến (Dijkstra)

1. **Xây dựng đồ thị**: Node = vệ tinh + trạm mặt đất
2. **Kiểm tra tầm nhìn (Line-of-Sight)**: Đoạn thẳng nối 2 node không cắt hình cầu hành tinh
3. **Trọng số cạnh**: Khoảng cách Euclidean (km)
4. **Dijkstra**: Tìm đường đi ngắn nhất
5. **Độ trễ**: `latency = distance / speed_of_light × 1000 (ms)`

---

## 📊 Báo Cáo Thử Nghiệm

### Kịch bản thử nghiệm: Hà Nội → New York

| Số vệ tinh | Số hop | Cự ly (km) | Độ trễ (ms) | Thành công |
|-----------|--------|------------|------------|-----------|
| 3         | -      | -          | -          | ❌ |
| 6         | 4      | ~22,400    | ~74.7      | ✅ |
| 12        | 3      | ~20,100    | ~67.0      | ✅ |
| 18        | 3      | ~18,800    | ~62.7      | ✅ |
| 24        | 2      | ~17,500    | ~58.4      | ✅ |
| 48        | 2      | ~16,200    | ~54.1      | ✅ |

> **Nhận xét**: Với ≥6 vệ tinh, hệ thống tìm được đường kết nối. Tăng số vệ tinh giúp giảm số hop và độ trễ. Từ 24 vệ tinh trở lên, hiệu quả không tăng đáng kể (diminishing returns).

---

## 🗂 Cấu Trúc File Dự Án

```
PlanetSatelliteApp/
├── pom.xml                          # Cấu hình Maven
├── run.bat                          # Script chạy (Windows)
├── setup_maven.bat                  # Script cài Maven
├── README.md                        # Tài liệu này
└── src/main/
    ├── java/com/planetapp/
    │   ├── Main.java                # Entry point
    │   ├── ui/
    │   │   ├── MainWindow.java      # Cửa sổ chính
    │   │   ├── Planet3DView.java    # Render 3D
    │   │   ├── SatellitePanel.java  # Quản lý vệ tinh
    │   │   ├── RoutingPanel.java    # Định tuyến
    │   │   └── ReportPanel.java     # Báo cáo
    │   ├── model/                   # Data models
    │   ├── physics/                 # Tính toán vật lý
    │   ├── routing/                 # Thuật toán định tuyến
    │   └── db/                      # Database layer
    └── resources/
        ├── textures/                # Texture hành tinh
        └── database/schema.sql      # Schema CSDL
```

---

## 🐛 Xử lý Lỗi Thường Gặp

| Lỗi | Nguyên nhân | Giải pháp |
|-----|-------------|-----------|
| `java not found` | Chưa cài Java | Cài JDK 17+ từ adoptium.net |
| `mvn not found` | Chưa cài Maven | Chạy `setup_maven.bat` |
| Cửa sổ đen | Thiếu JavaFX | Maven tự tải khi có internet |
| Texture không hiện | Thiếu file ảnh | Tải texture từ solarsystemscope.com |
| `Không tìm được đường` | Quá ít vệ tinh | Thêm vệ tinh hoặc dùng "Tạo chòm sao" |
