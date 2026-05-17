package com.planetapp.ui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.*;

/**
 * Cửa sổ hướng dẫn chi tiết từ A-Z
 */
public class HelpDialog {

    public static void show(Stage owner) {
        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("📖 Hướng Dẫn Sử Dụng — Planet Satellite Simulation");
        stage.setResizable(true);

        // Header
        VBox header = new VBox(4);
        header.setPadding(new Insets(16, 20, 16, 20));
        header.setStyle("-fx-background-color: linear-gradient(to right, #0d1840, #091220);");
        Label titleLbl = new Label("📖  Hướng Dẫn Sử Dụng Chi Tiết");
        titleLbl.setStyle("-fx-text-fill: #88CCFF; -fx-font-size: 20px; -fx-font-weight: bold;");
        Label subLbl = new Label("Planet Satellite Simulation — Đọc kỹ trước khi sử dụng để đạt hiệu quả tốt nhất");
        subLbl.setStyle("-fx-text-fill: #4466AA; -fx-font-size: 12px;");
        header.getChildren().addAll(titleLbl, subLbl);

        // Tab pane
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setStyle("-fx-background-color: #07101f;");
        tabs.getTabs().addAll(
            makeTab("🌍  Bắt đầu", buildStartSection()),
            makeTab("🛰  Vệ tinh", buildSatSection()),
            makeTab("📡  Định tuyến", buildRoutingSection()),
            makeTab("📊  Báo cáo", buildReportSection()),
            makeTab("⌨  Phím tắt", buildShortcutSection())
        );

        // Close button
        Button btnClose = new Button("✅  Đã hiểu, bắt đầu sử dụng!");
        btnClose.setStyle("-fx-background-color: linear-gradient(to right,#1a5a30,#1a3a60);" +
                "-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;" +
                "-fx-padding: 10 30; -fx-background-radius: 8; -fx-cursor: hand;");
        btnClose.setOnAction(e -> stage.close());
        HBox footer = new HBox(btnClose);
        footer.setAlignment(javafx.geometry.Pos.CENTER);
        footer.setPadding(new Insets(14));
        footer.setStyle("-fx-background-color: #04071a; -fx-border-color: #1a2a50; -fx-border-width: 1 0 0 0;");

        VBox root = new VBox(header, tabs, footer);
        VBox.setVgrow(tabs, Priority.ALWAYS);
        root.setStyle("-fx-background-color: #07101f;");

        Scene scene = new Scene(root, 720, 640);
        scene.setFill(Color.web("#07101f"));
        // Apply same CSS as main app
        try {
            String css = HelpDialog.class.getResource("/styles.css").toExternalForm();
            scene.getStylesheets().add(css);
        } catch (Exception ignored) {}

        stage.setScene(scene);
        stage.show();
    }

    // ── Tab builder ───────────────────────────────────────────────────────
    private static Tab makeTab(String title, ScrollPane content) {
        Tab t = new Tab(title, content);
        t.setStyle("-fx-text-fill: #88CCFF;");
        return t;
    }

    private static ScrollPane makeScroll(VBox box) {
        box.setPadding(new Insets(20, 24, 20, 24));
        box.setSpacing(14);
        box.setStyle("-fx-background-color: #07101f;");
        ScrollPane sp = new ScrollPane(box);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: #07101f; -fx-background: #07101f;");
        return sp;
    }

    // ── Section: Bắt đầu ─────────────────────────────────────────────────
    private static ScrollPane buildStartSection() {
        VBox box = new VBox(14);

        box.getChildren().addAll(
            section("🚀 BƯỚC 1 — Khởi động ứng dụng"),
            step("1", "Mở terminal (Command Prompt hoặc PowerShell) trong thư mục dự án."),
            step("2", "Gõ lệnh:  .\\mvnw javafx:run  rồi nhấn Enter."),
            step("3", "Chờ khoảng 10-30 giây để Maven tải thư viện lần đầu."),
            step("4", "Cửa sổ ứng dụng sẽ tự động mở ra."),

            section("🌍 BƯỚC 2 — Chọn hành tinh"),
            step("1", "Nhìn vào thanh sidebar bên TRÁI màn hình — đây là danh sách hành tinh."),
            step("2", "Click vào '🌍 Earth' để chọn Trái Đất (mặc định khi khởi động)."),
            step("3", "Hoặc click '🔴 Mars' để chọn Sao Hỏa, '🌕 Moon' để chọn Mặt Trăng."),
            step("4", "Hành tinh 3D sẽ hiện ra ở khu vực giữa màn hình với texture thật từ NASA."),

            section("🖱 BƯỚC 3 — Điều khiển góc nhìn 3D"),
            step("1", "Kéo chuột trái trong vùng 3D để XOAY hành tinh nhìn từ các góc khác nhau."),
            step("2", "Cuộn con lăn chuột (scroll wheel) để PHÓNG TO hoặc THU NHỎ."),
            step("3", "Nhấn phím R trên bàn phím để RESET về góc nhìn mặc định."),
            step("4", "Nhấn phím P để TẠM DỪNG / TIẾP TỤC animation vệ tinh."),

            section("⚡ BƯỚC 4 — Điều chỉnh tốc độ mô phỏng"),
            step("1", "Nhìn vào sidebar trái, phần 'TỐC ĐỘ MÔ PHỎNG'."),
            step("2", "Kéo slider sang phải để tăng tốc độ (vệ tinh bay nhanh hơn)."),
            step("3", "Kéo sang trái để chậm lại — giá trị 10x là mặc định (khuyến nghị khi demo)."),
            step("4", "Giá trị 500x giúp thấy rõ quỹ đạo vệ tinh chuyển động nhanh.")
        );

        return makeScroll(box);
    }

    // ── Section: Vệ tinh ─────────────────────────────────────────────────
    private static ScrollPane buildSatSection() {
        VBox box = new VBox(14);

        box.getChildren().addAll(
            section("🛰 QUẢN LÝ VỆ TINH — Tab '🛰 Vệ tinh' (góc phải màn hình)"),

            section("➕ Thêm vệ tinh mới"),
            step("1", "Click vào tab '🛰 Vệ tinh' ở panel bên phải."),
            step("2", "Nhập TÊN vệ tinh vào ô 'Tên' (ví dụ: ISS, Vietsat-1)."),
            step("3", "Nhập VĨ ĐỘ ban đầu (latitude, từ -90 đến 90). Ví dụ: 0 = xích đạo."),
            step("4", "Nhập KINH ĐỘ ban đầu (longitude, từ -180 đến 180)."),
            step("5", "Nhập ĐỘ CAO quỹ đạo (km). Ví dụ: 408 km (ISS), 550 km (Starlink), 35786 km (GEO)."),
            step("6", "Nhập GÓC NGHIÊNG quỹ đạo (độ). Ví dụ: 0 = xích đạo, 90 = qua hai cực."),
            step("7", "Tích vào ô 'Vệ tinh liên lạc' nếu muốn dùng vệ tinh này để định tuyến tín hiệu."),
            step("8", "Chọn MÀU vệ tinh bằng Color Picker để dễ phân biệt trên màn hình 3D."),
            step("9", "Nhấn nút '➕ Thêm' — vệ tinh sẽ xuất hiện ngay trên quả cầu 3D!"),

            note("💡 Vận tốc quỹ đạo và chu kỳ được tính TỰ ĐỘNG theo công thức vật lý: v = √(GM/r)"),

            section("🌐 Tạo chòm sao vệ tinh tự động"),
            step("1", "Nhấn nút '🌐 Tạo chòm sao' để mở hộp thoại."),
            step("2", "Chọn số vệ tinh/mặt phẳng (2-30) và số mặt phẳng quỹ đạo (1-12)."),
            step("3", "Nhập độ cao (km) và góc nghiêng chung cho toàn bộ chòm sao."),
            step("4", "Nhấn OK — hệ thống sẽ tự tạo toàn bộ vệ tinh với các vị trí phân bố đều."),
            note("💡 Ví dụ: 6 vệ tinh × 3 mặt phẳng = 18 vệ tinh — tương tự mạng lưới Iridium!"),

            section("✏️ Sửa / Xóa vệ tinh"),
            step("1", "Click vào vệ tinh trong bảng danh sách để chọn."),
            step("2", "Thông tin sẽ tự điền vào form phía dưới."),
            step("3", "Chỉnh sửa các thông số rồi nhấn '✏️ Cập nhật'."),
            step("4", "Hoặc nhấn '🗑 Xóa' để xóa vệ tinh đã chọn.")
        );

        return makeScroll(box);
    }

    // ── Section: Định tuyến ───────────────────────────────────────────────
    private static ScrollPane buildRoutingSection() {
        VBox box = new VBox(14);

        box.getChildren().addAll(
            section("📡 ĐỊNH TUYẾN TÍN HIỆU — Tab '📡 Định tuyến'"),
            note("⚠ Yêu cầu: Phải có ít nhất 1 vệ tinh liên lạc trước khi định tuyến!"),

            section("🗼 Bước 1 — Thêm trạm mặt đất"),
            step("1", "Trong tab 'Định tuyến', mở phần '🗼 Trạm Mặt Đất'."),
            step("2", "Nhập TÊN trạm (ví dụ: 'Hà Nội', 'TP.HCM')."),
            step("3", "Nhập VĨ ĐỘ và KINH ĐỘ của trạm (Google Maps có thể tra cứu)."),
            step("4", "Chọn màu rồi nhấn '➕ Thêm trạm'."),
            step("5", "Trạm sẽ hiện lên quả cầu 3D dưới dạng chấm tròn màu sắc."),
            step("6", "Thêm ít nhất 2 trạm (nguồn A và đích B)."),
            note("💡 Ứng dụng đã cài sẵn 8 trạm mẫu: Hà Nội, TP.HCM, Tokyo, New York, London, Sydney..."),

            section("🚀 Bước 2 — Tìm đường định tuyến"),
            step("1", "Mở phần '🔀 Định Tuyến Tín Hiệu'."),
            step("2", "Dropdown 'Nguồn (A)': Chọn trạm phát tín hiệu."),
            step("3", "Dropdown 'Đích (B)': Chọn trạm nhận tín hiệu."),
            step("4", "Nhấn '🚀 Tìm đường định tuyến'."),
            step("5", "Hệ thống dùng thuật toán DIJKSTRA để tìm đường ngắn nhất qua các vệ tinh."),
            step("6", "Đường định tuyến màu VÀNG sẽ hiện lên màn hình 3D."),
            step("7", "Kết quả (số hop, cự ly, độ trễ) hiện trong ô văn bản."),

            section("📖 Đọc kết quả định tuyến"),
            step("•", "SỐ HOP: Số lần tín hiệu chuyển qua vệ tinh (ít hơn = tốt hơn)."),
            step("•", "CỰ LY: Tổng khoảng cách tín hiệu di chuyển (km)."),
            step("•", "ĐỘ TRỄ: Thời gian tín hiệu truyền từ A đến B (ms) — tính theo tốc độ ánh sáng."),
            note("⚠ Nếu báo 'Không tìm được đường': Thêm nhiều vệ tinh hơn hoặc giảm độ cao vệ tinh!")
        );

        return makeScroll(box);
    }

    // ── Section: Báo cáo ─────────────────────────────────────────────────
    private static ScrollPane buildReportSection() {
        VBox box = new VBox(14);

        box.getChildren().addAll(
            section("📊 BÁO CÁO KẾT QUẢ — Tab '📊 Báo cáo'"),

            section("📋 Bảng lịch sử định tuyến"),
            step("•", "Hiển thị tất cả lần định tuyến đã thực hiện, mới nhất ở trên cùng."),
            step("•", "Cột 'Nguồn / Đích': Tên trạm A và B."),
            step("•", "Cột 'Số vệ tinh': Số vệ tinh liên lạc có mặt lúc định tuyến."),
            step("•", "Cột 'Hop': Số bước nhảy qua vệ tinh."),
            step("•", "Cột 'Cự ly': Tổng khoảng cách đường đi (km)."),
            step("•", "Cột 'Trễ (ms)': Độ trễ ánh sáng."),
            step("•", "Cột 'Thành công': ✅ = tìm được đường, ❌ = không có đường."),

            section("📈 Biểu đồ so sánh"),
            step("•", "Biểu đồ TRÁI: Độ trễ (ms) theo số lượng vệ tinh — thấy rõ ảnh hưởng khi thêm vệ tinh."),
            step("•", "Biểu đồ PHẢI: Số hop theo số lượng vệ tinh — ít hop hơn khi có nhiều vệ tinh."),
            note("💡 Để có biểu đồ đẹp: Thử định tuyến nhiều lần với số vệ tinh khác nhau (5, 10, 20...)"),

            section("💾 Xuất báo cáo CSV"),
            step("1", "Nhấn '💾 Xuất CSV' — hộp thoại chọn nơi lưu sẽ xuất hiện."),
            step("2", "Chọn thư mục lưu, đặt tên file (mặc định đã có ngày hôm nay)."),
            step("3", "Nhấn Save — file CSV sẽ được lưu với encoding UTF-8."),
            step("4", "Mở bằng Excel / Google Sheets để xem và tạo đồ thị chuyên nghiệp."),
            note("💡 File CSV có BOM UTF-8 nên Excel sẽ hiển thị tiếng Việt đúng!"),

            section("🔄 Làm mới / Xóa dữ liệu"),
            step("•", "'🔄 Làm mới': Tải lại dữ liệu từ database mới nhất."),
            step("•", "'🗑 Xóa tất cả': Xóa toàn bộ lịch sử định tuyến (không thể hoàn tác!)")
        );

        return makeScroll(box);
    }

    // ── Section: Phím tắt ────────────────────────────────────────────────
    private static ScrollPane buildShortcutSection() {
        VBox box = new VBox(14);

        box.getChildren().addAll(
            section("⌨ PHÍM TẮT BÀN PHÍM"),
            note("💡 Click vào vùng 3D trước để bàn phím hoạt động!"),

            shortcut("P", "Tạm dừng / Tiếp tục animation vệ tinh"),
            shortcut("R", "Reset góc nhìn về mặc định (nhìn từ phía trước)"),
            shortcut("HOME", "Reset khoảng cách camera về mặc định"),
            shortcut("+  /  =", "Phóng to (zoom in)"),
            shortcut("-", "Thu nhỏ (zoom out)"),

            section("🖱 ĐIỀU KHIỂN CHUỘT"),
            shortcut("Kéo trái", "Xoay hành tinh theo mọi hướng"),
            shortcut("Scroll lên", "Phóng to (zoom in)"),
            shortcut("Scroll xuống", "Thu nhỏ (zoom out)"),
            shortcut("Hover vệ tinh", "Hiện tooltip: tên, độ cao, vận tốc, chu kỳ"),
            shortcut("Hover trạm đất", "Hiện tooltip: tên, vĩ độ, kinh độ"),

            section("📐 THÔNG SỐ GỢI Ý"),
            shortcut("LEO (Low Earth)", "Độ cao 200-2000 km — Di chuyển nhanh, độ trễ thấp"),
            shortcut("MEO (Medium Earth)", "Độ cao 2000-35786 km — GPS, Galileo dùng tầng này"),
            shortcut("GEO (Geostationary)", "Độ cao ~35786 km — Đứng yên trên một điểm Trái Đất"),
            shortcut("Góc nghiêng 0°", "Quỹ đạo xích đạo — chỉ phủ sóng vùng nhiệt đới"),
            shortcut("Góc nghiêng 90°", "Quỹ đạo cực — phủ sóng toàn cầu"),
            shortcut("Góc nghiêng 51.6°", "Quỹ đạo của ISS — Trạm Vũ trụ Quốc tế"),

            section("❓ XỬ LÝ SỰ CỐ"),
            shortcut("Không thấy texture", "Kiểm tra thư mục resources/textures/ có file 8k_*.jpg chưa"),
            shortcut("Không định tuyến được", "Thêm vệ tinh liên lạc (tích checkbox 'Vệ tinh liên lạc')"),
            shortcut("Vệ tinh quay quá nhanh", "Kéo slider 'Tốc độ mô phỏng' sang trái"),
            shortcut("App không khởi động", "Kiểm tra Java 17+ đã cài, chạy từ file Launcher.java")
        );

        return makeScroll(box);
    }

    // ── UI Helpers ────────────────────────────────────────────────────────
    private static Label section(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: #88CCFF; -fx-font-size: 14px; -fx-font-weight: bold;" +
                   "-fx-border-color: #1a2a50; -fx-border-width: 0 0 1 0; -fx-padding: 8 0 6 0;");
        l.setMaxWidth(Double.MAX_VALUE);
        return l;
    }

    private static HBox step(String num, String text) {
        Label numLbl = new Label(num.equals("•") ? "  •" : "  " + num + ".");
        numLbl.setStyle("-fx-text-fill: #4488CC; -fx-font-size: 13px; -fx-font-weight: bold; -fx-min-width: 32;");
        Label textLbl = new Label(text);
        textLbl.setStyle("-fx-text-fill: #C0D4F0; -fx-font-size: 13px;");
        textLbl.setWrapText(true);
        HBox row = new HBox(8, numLbl, textLbl);
        row.setAlignment(javafx.geometry.Pos.TOP_LEFT);
        HBox.setHgrow(textLbl, Priority.ALWAYS);
        return row;
    }

    private static HBox shortcut(String key, String desc) {
        Label keyLbl = new Label(key);
        keyLbl.setStyle("-fx-text-fill: #FFCC44; -fx-font-size: 12px; -fx-font-weight: bold;" +
                        "-fx-background-color: #1a2a40; -fx-padding: 3 8; -fx-background-radius: 4;" +
                        "-fx-min-width: 120; -fx-alignment: CENTER;");
        Label descLbl = new Label(desc);
        descLbl.setStyle("-fx-text-fill: #AABBCC; -fx-font-size: 13px;");
        descLbl.setWrapText(true);
        HBox row = new HBox(12, keyLbl, descLbl);
        row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        HBox.setHgrow(descLbl, Priority.ALWAYS);
        return row;
    }

    private static Label note(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: #88BBAA; -fx-font-size: 12px; -fx-font-style: italic;" +
                   "-fx-background-color: rgba(0,80,60,0.15); -fx-padding: 6 10;" +
                   "-fx-background-radius: 5; -fx-border-color: #1a4a3a; -fx-border-width: 1;" +
                   "-fx-border-radius: 5;");
        l.setWrapText(true);
        l.setMaxWidth(Double.MAX_VALUE);
        return l;
    }
}
