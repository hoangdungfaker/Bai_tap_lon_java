package com.planetapp.ui;

import com.planetapp.db.RoutingDAO;
import com.planetapp.model.RoutingResult;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Panel báo cáo: Hiển thị và so sánh kết quả định tuyến
 */
public class ReportPanel extends VBox {

    private final RoutingDAO routingDAO = new RoutingDAO();
    private TableView<RoutingResult> table;
    private LineChart<Number, Number> latencyChart;
    private BarChart<String, Number> hopChart;
    private Label lblSummary;

    public ReportPanel() {
        setSpacing(0);
        setStyle("-fx-background-color: #2c3e5c;");
        build();
    }

    private void build() {
        Label header = new Label("📊  Báo Cáo Kết Quả Định Tuyến");
        header.setStyle("-fx-text-fill: #88CCFF; -fx-font-size: 16px; -fx-font-weight: bold; " +
                "-fx-background-color: #0d1526; -fx-padding: 12 16;");
        header.setMaxWidth(Double.MAX_VALUE);

        // Tool bar
        Button btnRefresh = btn("🔄 Làm mới", "#1a4a7f");
        Button btnClearAll = btn("🗑 Xóa tất cả", "#7f1a1a");
        Button btnExport = btn("💾 Xuất CSV", "#1a6f3a");
        btnRefresh.setOnAction(e -> reload());
        btnClearAll.setOnAction(e -> clearAll());
        btnExport.setOnAction(e -> exportCsv());

        HBox toolbar = new HBox(8, btnRefresh, btnClearAll, btnExport);
        toolbar.setPadding(new Insets(8, 12, 8, 12));
        toolbar.setStyle("-fx-background-color: #344a73;");

        // Summary label
        lblSummary = new Label("Chưa có dữ liệu định tuyến.");
        lblSummary.setStyle("-fx-text-fill: #AADDFF; -fx-padding: 6 12; -fx-font-size: 12px;");

        // Table
        table = buildTable();
        VBox.setVgrow(table, Priority.SOMETIMES);

        // Charts side by side
        HBox charts = buildCharts();
        VBox.setVgrow(charts, Priority.ALWAYS);

        getChildren().addAll(header, toolbar, lblSummary, table, charts);
        // Gọi reload sau khi UI đã xây dựng xong, tránh lỗi DB chưa sẵn sàng
        javafx.application.Platform.runLater(this::reload);
    }

    private TableView<RoutingResult> buildTable() {
        TableView<RoutingResult> tv = new TableView<>();
        tv.setStyle("-fx-background-color: #344a73;");
        tv.setPrefHeight(200);

        TableColumn<RoutingResult, String> cSrc = col("Nguồn",  "sourceName", 130);
        TableColumn<RoutingResult, String> cDst = col("Đích",   "destName",   130);
        TableColumn<RoutingResult, Integer> cSat = col("Số vệ tinh", "satelliteCount", 90);
        TableColumn<RoutingResult, Integer> cHop = col("Hop", "totalHops", 60);
        TableColumn<RoutingResult, Double> cDist = col("Cự ly (km)", "totalDistanceKm", 100);
        TableColumn<RoutingResult, Double> cLat  = col("Trễ (ms)", "estimatedLatencyMs", 90);
        TableColumn<RoutingResult, Boolean> cOk  = col("Thành công", "success", 90);
        TableColumn<RoutingResult, String> cTime = col("Thời gian", "timestamp", 140);

        cDist.setCellFactory(c -> new TableCell<>() {
            protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%.1f", v));
            }
        });
        cLat.setCellFactory(c -> new TableCell<>() {
            protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%.2f", v));
            }
        });
        cOk.setCellFactory(c -> new TableCell<>() {
            protected void updateItem(Boolean v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); return; }
                setText(v ? "✅" : "❌");
                setStyle(v ? "-fx-text-fill: #00FF88;" : "-fx-text-fill: #FF4444;");
            }
        });

        tv.getColumns().addAll(cSrc, cDst, cSat, cHop, cDist, cLat, cOk, cTime);
        return tv;
    }

    private HBox buildCharts() {
        // Latency vs Satellite count
        NumberAxis xAxisL = new NumberAxis();
        NumberAxis yAxisL = new NumberAxis();
        xAxisL.setLabel("Số vệ tinh");
        yAxisL.setLabel("Độ trễ (ms)");
        latencyChart = new LineChart<>(xAxisL, yAxisL);
        latencyChart.setTitle("Độ trễ vs Số vệ tinh");
        latencyChart.setStyle("-fx-background-color: #344a73; -fx-text-fill: #AADDFF;");
        latencyChart.setPrefWidth(400);

        // Hop count bar chart
        CategoryAxis xAxisH = new CategoryAxis();
        NumberAxis yAxisH = new NumberAxis();
        xAxisH.setLabel("Số vệ tinh");
        yAxisH.setLabel("Số hop");
        hopChart = new BarChart<>(xAxisH, yAxisH);
        hopChart.setTitle("Số hop vs Số vệ tinh");
        hopChart.setStyle("-fx-background-color: #344a73;");
        hopChart.setPrefWidth(400);

        HBox box = new HBox(8, latencyChart, hopChart);
        box.setPadding(new Insets(8));
        box.setStyle("-fx-background-color: #2c3e5c;");
        HBox.setHgrow(latencyChart, Priority.ALWAYS);
        HBox.setHgrow(hopChart, Priority.ALWAYS);
        return box;
    }

    public void reload() {
        try {
            List<RoutingResult> results = routingDAO.findAll();
            table.setItems(FXCollections.observableArrayList(results));
            updateCharts(results);
            updateSummary(results);
        } catch (Exception ex) {
            System.err.println("[ReportPanel] Lỗi tải dữ liệu: " + ex.getMessage());
            lblSummary.setText("⚠ Lỗi tải dữ liệu: " + ex.getMessage());
        }
    }

    private void updateCharts(List<RoutingResult> results) {
        latencyChart.getData().clear();
        hopChart.getData().clear();

        if (results.isEmpty()) return;

        // Group by source-dest pair
        var grouped = new java.util.TreeMap<String, List<RoutingResult>>();
        for (RoutingResult r : results) {
            String key = r.getSourceName() + " → " + r.getDestName();
            grouped.computeIfAbsent(key, k -> new java.util.ArrayList<>()).add(r);
        }

        for (var entry : grouped.entrySet()) {
            XYChart.Series<Number, Number> latSeries = new XYChart.Series<>();
            latSeries.setName(entry.getKey());
            XYChart.Series<String, Number> hopSeries = new XYChart.Series<>();
            hopSeries.setName(entry.getKey());

            // Sort by satellite count
            entry.getValue().stream()
                    .filter(RoutingResult::isSuccess)
                    .sorted(java.util.Comparator.comparingInt(RoutingResult::getSatelliteCount))
                    .forEach(r -> {
                        latSeries.getData().add(new XYChart.Data<>(r.getSatelliteCount(), r.getEstimatedLatencyMs()));
                        hopSeries.getData().add(new XYChart.Data<>(String.valueOf(r.getSatelliteCount()), r.getTotalHops()));
                    });

            if (!latSeries.getData().isEmpty()) latencyChart.getData().add(latSeries);
            if (!hopSeries.getData().isEmpty()) hopChart.getData().add(hopSeries);
        }
    }

    private void updateSummary(List<RoutingResult> results) {
        long success = results.stream().filter(RoutingResult::isSuccess).count();
        double avgLatency = results.stream().filter(RoutingResult::isSuccess)
                .mapToDouble(RoutingResult::getEstimatedLatencyMs).average().orElse(0);
        lblSummary.setText(String.format(
                "Tổng: %d lần định tuyến  |  Thành công: %d  |  Thất bại: %d  |  Trễ TB: %.2f ms",
                results.size(), success, results.size() - success, avgLatency));
    }

    private void clearAll() {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Xóa toàn bộ lịch sử định tuyến?",
                ButtonType.YES, ButtonType.NO);
        a.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                try {
                    routingDAO.deleteAll();
                    reload();
                    lblSummary.setText("✅ Đã xóa toàn bộ lịch sử.");
                } catch (Exception ex) {
                    lblSummary.setText("⚠ Lỗi xóa: " + ex.getMessage());
                }
            }
        });
    }

    private void exportCsv() {
        try {

            List<RoutingResult> data = routingDAO.findAll();
            if (data.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Không có dữ liệu",
                        "Chưa có kết quả định tuyến nào để xuất.");
                return;
            }

            // FileChooser để user chọn nơi lưu
            javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
            fc.setTitle("Lưu file báo cáo CSV");
            fc.setInitialFileName("routing_report_" +
                    java.time.LocalDate.now().toString() + ".csv");
            fc.getExtensionFilters().add(
                    new javafx.stage.FileChooser.ExtensionFilter("CSV Files", "*.csv"));
            java.io.File file = fc.showSaveDialog(getScene().getWindow());
            if (file == null) return; // user cancelled

            // Build CSV content with UTF-8 BOM (Excel compatible)
            StringBuilder sb = new StringBuilder("\uFEFF"); // UTF-8 BOM
            sb.append("Nguồn,Đích,Số vệ tinh,Số hop,Cự ly (km),Độ trễ (ms),Thành công,Thời gian\n");
            for (RoutingResult r : data) {
                sb.append(String.format("\"%s\",\"%s\",%d,%d,%.1f,%.2f,%s,\"%s\"\n",
                        r.getSourceName(), r.getDestName(),
                        r.getSatelliteCount(), r.getTotalHops(),
                        r.getTotalDistanceKm(), r.getEstimatedLatencyMs(),
                        r.isSuccess() ? "Thành công" : "Thất bại",
                        r.getTimestamp()));
            }

            try (java.io.BufferedWriter bw = new java.io.BufferedWriter(
                    new java.io.OutputStreamWriter(
                            new java.io.FileOutputStream(file), java.nio.charset.StandardCharsets.UTF_8))) {
                bw.write(sb.toString());
            }

            lblSummary.setText("✅ Đã xuất " + data.size() + " bản ghi → " + file.getName());
            showAlert(Alert.AlertType.INFORMATION, "Xuất CSV thành công",
                    "✅ Đã lưu " + data.size() + " bản ghi vào:\n" + file.getAbsolutePath());

        } catch (Exception ex) {
            lblSummary.setText("⚠ Lỗi xuất file: " + ex.getMessage());
            showAlert(Alert.AlertType.ERROR, "Lỗi xuất CSV", "Lỗi: " + ex.getMessage());
        }
    }

    /** Hiển thị Alert với dark theme CSS */
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(content);
        // Apply dark CSS
        if (getScene() != null && !getScene().getStylesheets().isEmpty()) {
            alert.getDialogPane().getStylesheets().addAll(getScene().getStylesheets());
            alert.getDialogPane().getStyleClass().add("dialog-pane");
        }
        alert.showAndWait();
    }

    private <T> TableColumn<RoutingResult, T> col(String title, String prop, double w) {
        TableColumn<RoutingResult, T> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setPrefWidth(w);
        return c;
    }

    private Button btn(String text, String bg) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: " + bg + "; -fx-text-fill: white; -fx-padding: 6 12; -fx-background-radius: 6;");
        return b;
    }
}
