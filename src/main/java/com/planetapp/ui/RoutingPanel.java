package com.planetapp.ui;

import com.planetapp.db.*;
import com.planetapp.model.*;
import com.planetapp.routing.DijkstraRouter;
import com.planetapp.physics.CoordinateConverter;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Panel định tuyến tín hiệu từ trạm A đến trạm B
 */
public class RoutingPanel extends VBox {

    private final GroundStationDAO gsDAO = new GroundStationDAO();
    private final RoutingDAO routingDAO = new RoutingDAO();

    private Planet currentPlanet;
    private List<Satellite> satellites = new ArrayList<>();
    private List<GroundStation> groundStations = new ArrayList<>();

    private ComboBox<GroundStation> cbSource, cbDest;
    private TextArea taResult;
    private Label lblStatus;
    private Consumer<List<double[]>> onRoutingPathReady;
    private Consumer<RoutingResult> onRouteComputed;

    // Ground station form
    private TextField tfGsName, tfGsLat, tfGsLon;
    private ColorPicker cpGsColor;
    private TableView<GroundStation> gsTable;

    public RoutingPanel() {
        setSpacing(0);
        setStyle("-fx-background-color: #2c3e5c;");
        build();
    }

    private void build() {
        Label header = new Label("📡  Định Tuyến Vệ Tinh");
        header.setStyle("-fx-text-fill: #88CCFF; -fx-font-size: 16px; -fx-font-weight: bold; " +
                "-fx-background-color: #0d1526; -fx-padding: 12 16;");
        header.setMaxWidth(Double.MAX_VALUE);

        // Ground station management
        TitledPane gsPane = buildGsPane();

        // Routing section
        TitledPane routePane = buildRoutePane();

        getChildren().addAll(header, gsPane, routePane);
        VBox.setVgrow(routePane, Priority.ALWAYS);
    }

    private TitledPane buildGsPane() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-background-color: #344a73;");

        // Form
        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(6);
        tfGsName = tf("Hà Nội"); tfGsLat = tf("21.0278"); tfGsLon = tf("105.8342");
        cpGsColor = new ColorPicker(javafx.scene.paint.Color.RED);
        cpGsColor.setPrefWidth(100);

        form.add(lbl("Tên:"), 0, 0); form.add(tfGsName, 1, 0, 3, 1);
        form.add(lbl("Vĩ độ:"), 0, 1); form.add(tfGsLat, 1, 1);
        form.add(lbl("Kinh độ:"), 2, 1); form.add(tfGsLon, 3, 1);
        form.add(lbl("Màu:"), 0, 2); form.add(cpGsColor, 1, 2);

        Button btnAddGs = btn("➕ Thêm trạm", "#1a6f3a");
        Button btnDelGs = btn("🗑 Xóa", "#7f1a1a");
        btnAddGs.setOnAction(e -> addGroundStation());
        btnDelGs.setOnAction(e -> deleteGroundStation());
        HBox btnBar = new HBox(8, btnAddGs, btnDelGs);

        // Table
        gsTable = new TableView<>();
        gsTable.setPrefHeight(140);
        gsTable.setStyle("-fx-background-color: #344a73;");
        TableColumn<GroundStation, String> cName = col("Tên", "name", 150);
        TableColumn<GroundStation, Double> cLat = col("Vĩ độ", "latitude", 80);
        TableColumn<GroundStation, Double> cLon = col("Kinh độ", "longitude", 80);
        gsTable.getColumns().addAll(cName, cLat, cLon);

        box.getChildren().addAll(form, btnBar, gsTable);

        TitledPane pane = new TitledPane("🗼 Trạm Mặt Đất", box);
        pane.setStyle("-fx-text-fill: #88CCFF; -fx-background-color: #344a73;");
        return pane;
    }

    private TitledPane buildRoutePane() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-background-color: #344a73;");

        cbSource = new ComboBox<>(); cbSource.setMaxWidth(Double.MAX_VALUE);
        cbDest   = new ComboBox<>(); cbDest.setMaxWidth(Double.MAX_VALUE);
        styleCombo(cbSource); styleCombo(cbDest);

        GridPane g = new GridPane();
        g.setHgap(10); g.setVgap(8);
        g.add(lbl("Nguồn (A):"), 0, 0); g.add(cbSource, 1, 0);
        g.add(lbl("Đích (B):"),  0, 1); g.add(cbDest, 1, 1);
        ColumnConstraints cc1 = new ColumnConstraints(80);
        ColumnConstraints cc2 = new ColumnConstraints(); cc2.setHgrow(Priority.ALWAYS);
        g.getColumnConstraints().addAll(cc1, cc2);

        Button btnRoute = btn("🚀 Tìm đường định tuyến", "#1a4a7f");
        Button btnClear = btn("🧹 Xóa đường", "#444");
        btnRoute.setMaxWidth(Double.MAX_VALUE);
        btnClear.setMaxWidth(Double.MAX_VALUE);
        btnRoute.setOnAction(e -> doRouting());
        btnClear.setOnAction(e -> { taResult.clear(); if (onRoutingPathReady != null) onRoutingPathReady.accept(List.of()); });

        lblStatus = new Label("Chọn nguồn và đích để bắt đầu định tuyến");
        lblStatus.setStyle("-fx-text-fill: #8899BB; -fx-font-size: 11px;");

        taResult = new TextArea();
        taResult.setEditable(false);
        taResult.setPrefRowCount(10);
        taResult.setStyle("-fx-background-color: #1d2c47; -fx-text-fill: #00FF88; " +
                "-fx-font-family: 'Courier New'; -fx-font-size: 12px;");
        VBox.setVgrow(taResult, Priority.ALWAYS);

        box.getChildren().addAll(g, btnRoute, btnClear, lblStatus, taResult);

        TitledPane pane = new TitledPane("🔀 Định Tuyến Tín Hiệu", box);
        pane.setExpanded(true);
        pane.setStyle("-fx-text-fill: #88CCFF; -fx-background-color: #344a73;");
        return pane;
    }

    private void doRouting() {
        GroundStation src = cbSource.getValue();
        GroundStation dst = cbDest.getValue();
        if (src == null || dst == null) { lblStatus.setText("⚠ Chưa chọn nguồn hoặc đích!"); return; }
        if (src.getId() == dst.getId()) { lblStatus.setText("⚠ Nguồn và đích phải khác nhau!"); return; }

        List<Satellite> commSats = satellites.stream().filter(Satellite::isCommunicationSat).toList();
        if (commSats.isEmpty()) { lblStatus.setText("⚠ Chưa có vệ tinh liên lạc!"); return; }

        DijkstraRouter router = new DijkstraRouter(currentPlanet);
        RoutingResult result = router.route(src, dst, satellites, groundStations);

        // Build path segments for 3D visualization
        if (result.isSuccess() && result.getPathNodes() != null) {
            // Get visible edges on routing path
            List<double[]> edges = buildPathEdges(result, src, dst);
            if (onRoutingPathReady != null) onRoutingPathReady.accept(edges);
        } else {
            if (onRoutingPathReady != null) onRoutingPathReady.accept(List.of());
        }

        // Save to DB
        try { routingDAO.insert(result); } catch (Exception ex) { ex.printStackTrace(); }

        // Display result
        displayResult(result);
        if (onRouteComputed != null) onRouteComputed.accept(result);
        lblStatus.setText("✅ Định tuyến hoàn thành - " + commSats.size() + " vệ tinh");
    }

    private List<double[]> buildPathEdges(RoutingResult result, GroundStation src, GroundStation dst) {
        List<double[]> edges = new ArrayList<>();
        List<String> path = result.getPathNodes();
        if (path == null || path.size() < 2) return edges;

        // Map name -> 3D position
        java.util.Map<String, double[]> posMap = new java.util.HashMap<>();
        double[] srcXYZ = CoordinateConverter.geographicToCartesian(
                src.getLatitude(), src.getLongitude(), 0, currentPlanet.getRadiusKm());
        double[] dstXYZ = CoordinateConverter.geographicToCartesian(
                dst.getLatitude(), dst.getLongitude(), 0, currentPlanet.getRadiusKm());
        posMap.put(src.getName(), srcXYZ);
        posMap.put(dst.getName(), dstXYZ);
        for (GroundStation gs : groundStations) {
            double[] xyz = CoordinateConverter.geographicToCartesian(
                    gs.getLatitude(), gs.getLongitude(), 0, currentPlanet.getRadiusKm());
            posMap.put(gs.getName(), xyz);
        }
        for (Satellite s : satellites) {
            posMap.put(s.getName(), new double[]{s.getX(), s.getY(), s.getZ()});
        }

        for (int i = 0; i < path.size() - 1; i++) {
            double[] p1 = posMap.get(path.get(i));
            double[] p2 = posMap.get(path.get(i + 1));
            if (p1 != null && p2 != null) {
                edges.add(new double[]{p1[0], p1[1], p1[2], p2[0], p2[1], p2[2]});
            }
        }
        return edges;
    }

    private void displayResult(RoutingResult r) {
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════\n");
        sb.append("  KẾT QUẢ ĐỊNH TUYẾN VỆ TINH\n");
        sb.append("═══════════════════════════════════════\n");
        sb.append("Nguồn : ").append(r.getSourceName()).append("\n");
        sb.append("Đích   : ").append(r.getDestName()).append("\n");
        sb.append("Vệ tinh: ").append(r.getSatelliteCount()).append(" vệ tinh liên lạc\n");
        sb.append("───────────────────────────────────────\n");
        if (r.isSuccess()) {
            sb.append("✅ Tìm được đường!\n\n");
            sb.append("📍 Đường đi:\n");
            if (r.getPathNodes() != null) {
                for (int i = 0; i < r.getPathNodes().size(); i++) {
                    sb.append("  ").append(i + 1).append(". ").append(r.getPathNodes().get(i)).append("\n");
                }
            }
            sb.append("\n");
            sb.append("🔢 Số hop     : ").append(r.getTotalHops()).append("\n");
            sb.append("📏 Khoảng cách: ").append(String.format("%.1f km", r.getTotalDistanceKm())).append("\n");
            sb.append("⏱ Độ trễ     : ").append(String.format("%.2f ms", r.getEstimatedLatencyMs())).append("\n");
        } else {
            sb.append("❌ Không tìm được đường!\n");
            sb.append("Hãy thêm nhiều vệ tinh hơn hoặc giảm độ cao.\n");
        }
        sb.append("═══════════════════════════════════════\n");
        taResult.setText(sb.toString());
    }

    private void addGroundStation() {
        if (currentPlanet == null) { alert("Chưa chọn hành tinh!"); return; }
        try {
            javafx.scene.paint.Color c = cpGsColor.getValue();
            String hex = String.format("#%02X%02X%02X",
                    (int)(c.getRed()*255),(int)(c.getGreen()*255),(int)(c.getBlue()*255));
            GroundStation gs = new GroundStation(tfGsName.getText().trim(), currentPlanet.getId(),
                    Double.parseDouble(tfGsLat.getText()),
                    Double.parseDouble(tfGsLon.getText()), hex);
            long id = gsDAO.insert(gs);
            gs.setId((int) id);
            groundStations.add(gs);
            refreshGsTable();
            refreshCombos();
        } catch (Exception ex) { alert("Lỗi: " + ex.getMessage()); }
    }

    private void deleteGroundStation() {
        GroundStation sel = gsTable.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        try {
            gsDAO.delete(sel.getId());
            groundStations.remove(sel);
            refreshGsTable();
            refreshCombos();
        } catch (Exception ex) { alert("Lỗi: " + ex.getMessage()); }
    }

    private void refreshGsTable() {
        gsTable.setItems(FXCollections.observableArrayList(groundStations));
    }

    private void refreshCombos() {
        cbSource.setItems(FXCollections.observableArrayList(groundStations));
        cbDest.setItems(FXCollections.observableArrayList(groundStations));
    }

    public void setPlanet(Planet p) {
        this.currentPlanet = p;
        try {
            groundStations = new java.util.ArrayList<>(gsDAO.findByPlanet(p.getId()));
            refreshGsTable(); refreshCombos();
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    public void setSatellites(List<Satellite> sats) { this.satellites = sats; }
    public List<GroundStation> getGroundStations() { return groundStations; }
    public void setOnRoutingPathReady(Consumer<List<double[]>> cb) { this.onRoutingPathReady = cb; }
    public void setOnRouteComputed(Consumer<RoutingResult> cb) { this.onRouteComputed = cb; }

    private <T> TableColumn<GroundStation, T> col(String title, String prop, double w) {
        TableColumn<GroundStation, T> c = new TableColumn<>(title);
        c.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>(prop));
        c.setPrefWidth(w);
        return c;
    }
    private TextField tf(String def) {
        TextField f = new TextField(def); f.setPrefWidth(120);
        f.setStyle("-fx-background-color: #1a2240; -fx-text-fill: #CCDDFF; -fx-border-color: #2a3a60;");
        return f;
    }
    private Label lbl(String t) { Label l = new Label(t); l.setStyle("-fx-text-fill: #8899BB;"); return l; }
    private Button btn(String text, String bg) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: " + bg + "; -fx-text-fill: white; -fx-padding: 6 12; -fx-background-radius: 6;");
        return b;
    }
    private void styleCombo(ComboBox<?> cb) {
        cb.setStyle("-fx-background-color: #1a2240; -fx-text-fill: #CCDDFF;");
    }
    private void alert(String msg) { new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait(); }
}
