package com.planetapp.ui;

import com.planetapp.db.SatelliteDAO;
import com.planetapp.model.Planet;
import com.planetapp.model.Satellite;
import com.planetapp.physics.OrbitalMechanics;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.util.List;
import java.util.function.Consumer;

/**
 * Panel quản lý vệ tinh: Thêm / Sửa / Xóa / Tạo chòm sao
 */
public class SatellitePanel extends VBox {

    private final SatelliteDAO satDAO = new SatelliteDAO();
    private Planet currentPlanet;

    private final TableView<Satellite> table = new TableView<>();
    private final ObservableList<Satellite> satList = FXCollections.observableArrayList();
    private Consumer<List<Satellite>> onDataChanged;

    private TextField tfName, tfLat, tfLon, tfAlt, tfIncl;
    private CheckBox cbCommSat;
    private ColorPicker cpColor;
    private Label lblVelocity, lblPeriod;

    public SatellitePanel() {
        setSpacing(0);
        setStyle("-fx-background-color: #2c3e5c;");
        build();
    }

    private void build() {
        Label header = new Label("🛰  Quản Lý Vệ Tinh");
        header.setStyle("-fx-text-fill: #88CCFF; -fx-font-size: 16px; -fx-font-weight: bold; " +
                "-fx-background-color: #0d1526; -fx-padding: 12 16;");
        header.setMaxWidth(Double.MAX_VALUE);

        buildTable();
        GridPane form = buildForm();
        HBox btnBar = buildButtons();

        getChildren().addAll(header, table, form, btnBar);
    }

    @SuppressWarnings("unchecked")
    private void buildTable() {
        table.setItems(satList);
        table.setStyle("-fx-background-color: #344a73;");
        table.setPrefHeight(220);

        TableColumn<Satellite, String>  cName = col("Tên",         "name",              130);
        TableColumn<Satellite, Double>  cAlt  = col("Độ cao (km)", "altitudeKm",        100);
        TableColumn<Satellite, Double>  cV    = col("V (m/s)",     "orbitalVelocity",    90);
        TableColumn<Satellite, Double>  cLat  = col("Vĩ độ",       "initLatitude",       70);
        TableColumn<Satellite, Double>  cLon  = col("Kinh độ",     "initLongitude",      70);
        TableColumn<Satellite, Boolean> cComm = col("Liên lạc",    "communicationSat",   70);

        cAlt.setCellFactory(tc -> new TableCell<>() {
            protected void updateItem(Double v, boolean e) { super.updateItem(v, e); setText(e||v==null?null:String.format("%.0f",v)); }
        });
        cV.setCellFactory(tc -> new TableCell<>() {
            protected void updateItem(Double v, boolean e) { super.updateItem(v, e); setText(e||v==null?null:String.format("%.1f",v)); }
        });

        table.getColumns().addAll(cName, cAlt, cV, cLat, cLon, cComm);
        table.getSelectionModel().selectedItemProperty()
             .addListener((obs, o, n) -> { if (n != null) fillForm(n); });
    }

    private GridPane buildForm() {
        GridPane g = new GridPane();
        g.setHgap(10); g.setVgap(8);
        g.setPadding(new Insets(12));
        g.setStyle("-fx-background-color: #344a73;");

        tfName = tf("ISS"); tfLat = tf("0"); tfLon = tf("0");
        tfAlt  = tf("408"); tfIncl = tf("51.6");
        cbCommSat = new CheckBox("Vệ tinh liên lạc");
        cbCommSat.setSelected(true);
        cbCommSat.setStyle("-fx-text-fill: #AACCFF;");
        cpColor = new ColorPicker(Color.LIMEGREEN);
        lblVelocity = lbl("---"); lblPeriod = lbl("---");

        g.add(lbl("Tên:"),         0, 0); g.add(tfName,  1, 0, 3, 1);
        g.add(lbl("Vĩ độ (°):"),   0, 1); g.add(tfLat,   1, 1);
        g.add(lbl("Kinh độ (°):"), 2, 1); g.add(tfLon,   3, 1);
        g.add(lbl("Độ cao (km):"), 0, 2); g.add(tfAlt,   1, 2);
        g.add(lbl("Nghiêng (°):"), 2, 2); g.add(tfIncl,  3, 2);
        g.add(cbCommSat,           0, 3, 2, 1);
        g.add(lbl("Màu:"),         2, 3); g.add(cpColor, 3, 3);
        g.add(lbl("Vận tốc:"),     0, 4); g.add(lblVelocity, 1, 4);
        g.add(lbl("Chu kỳ:"),      2, 4); g.add(lblPeriod,   3, 4);

        tfAlt.textProperty().addListener((obs, o, n) -> calcVelocity());
        return g;
    }

    private HBox buildButtons() {
        Button btnAdd   = btn("➕ Thêm",          "#1a6f3a");
        Button btnUpd   = btn("✏️ Cập nhật",      "#1a4a7f");
        Button btnDel   = btn("🗑 Xóa",            "#7f1a1a");
        Button btnConst = btn("🌐 Tạo chòm sao",  "#4a1a7f");

        btnAdd.setOnAction(e -> addSat());
        btnUpd.setOnAction(e -> updateSat());
        btnDel.setOnAction(e -> deleteSat());
        btnConst.setOnAction(e -> constellationDialog());

        HBox bar = new HBox(8, btnAdd, btnUpd, btnDel, btnConst);
        bar.setPadding(new Insets(8, 12, 12, 12));
        bar.setStyle("-fx-background-color: #344a73;");
        return bar;
    }

    // ---- Actions ----
    private void addSat() {
        if (currentPlanet == null) { alert("Chưa chọn hành tinh!"); return; }
        try {
            Satellite s = fromForm();
            OrbitalMechanics.computeAndSetOrbitalParams(s, currentPlanet);
            long id = satDAO.insert(s);
            s.setId((int) id);
            satList.add(s);
            fireChanged();
        } catch (Exception ex) { alert("Lỗi: " + ex.getMessage()); }
    }

    private void updateSat() {
        Satellite sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { alert("Chưa chọn vệ tinh!"); return; }
        try {
            applyForm(sel);
            OrbitalMechanics.computeAndSetOrbitalParams(sel, currentPlanet);
            satDAO.update(sel);
            table.refresh();
            fireChanged();
        } catch (Exception ex) { alert("Lỗi: " + ex.getMessage()); }
    }

    private void deleteSat() {
        Satellite sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { alert("Chưa chọn vệ tinh!"); return; }
        new Alert(Alert.AlertType.CONFIRMATION, "Xóa \"" + sel.getName() + "\"?",
                ButtonType.YES, ButtonType.NO).showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                try { satDAO.delete(sel.getId()); satList.remove(sel); fireChanged(); }
                catch (Exception ex) { alert("Lỗi: " + ex.getMessage()); }
            }
        });
    }

    private void constellationDialog() {
        if (currentPlanet == null) { alert("Chưa chọn hành tinh!"); return; }
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Tạo Chòm Sao Vệ Tinh");
        GridPane g = new GridPane(); g.setHgap(10); g.setVgap(8); g.setPadding(new Insets(12));
        java.util.Random rand = new java.util.Random();
        int defPerPlane = 4 + rand.nextInt(5); // 4 to 8
        int defPlanes = 2 + rand.nextInt(4); // 2 to 5
        int defAlt = 400 + rand.nextInt(400); // 400 to 799
        int defIncl = 30 + rand.nextInt(40); // 30 to 69
        
        Spinner<Integer> spnPerPlane = new Spinner<>(2, 30, defPerPlane);
        Spinner<Integer> spnPlanes   = new Spinner<>(1, 12, defPlanes);
        TextField tfAltC = new TextField(String.valueOf(defAlt));
        TextField tfInclC = new TextField(String.valueOf(defIncl));

        g.add(new Label("Vệ tinh/mặt phẳng:"), 0, 0); g.add(spnPerPlane, 1, 0);
        g.add(new Label("Số mặt phẳng:"),       0, 1); g.add(spnPlanes,   1, 1);
        g.add(new Label("Độ cao (km):"),         0, 2); g.add(tfAltC,     1, 2);
        g.add(new Label("Góc nghiêng (°):"),     0, 3); g.add(tfInclC,    1, 3);
        dlg.getDialogPane().setContent(g);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dlg.showAndWait().ifPresent(bt -> {
            if (bt != ButtonType.OK) return;
            try {
                int perPlane = spnPerPlane.getValue(), planes = spnPlanes.getValue();
                double alt = Double.parseDouble(tfAltC.getText());
                double incl = Double.parseDouble(tfInclC.getText());
                java.util.Random rnd = new java.util.Random();
                double offsetLon = rnd.nextDouble() * 360.0;
                double offsetLat = rnd.nextDouble() * 360.0;
                String[] colors = {"#00FF88","#FF4488","#44AAFF","#FFAA00","#FF44FF","#44FFFF"};
                for (int p = 0; p < planes; p++) {
                    double lon = (360.0 * p / planes + offsetLon) % 360.0;
                    if (lon > 180) lon -= 360;
                    
                    for (int s = 0; s < perPlane; s++) {
                        double lat = (360.0 * s / perPlane - 180.0 + offsetLat) % 360.0;
                        if (lat > 180) lat -= 360;
                        if (lat < -180) lat += 360;
                        
                        Satellite sat = new Satellite("SAT-P"+(p+1)+"S"+(s+1),
                                currentPlanet.getId(), lat, lon, alt, incl, true, colors[p % colors.length]);
                        OrbitalMechanics.computeAndSetOrbitalParams(sat, currentPlanet);
                        long id = satDAO.insert(sat); sat.setId((int) id);
                        satList.add(sat);
                    }
                }
                fireChanged();
            } catch (Exception ex) { alert("Lỗi: " + ex.getMessage()); }
        });
    }

    private void calcVelocity() {
        if (currentPlanet == null) return;
        try {
            double alt = Double.parseDouble(tfAlt.getText());
            lblVelocity.setText(String.format("%.1f m/s", OrbitalMechanics.calculateOrbitalVelocity(currentPlanet, alt)));
            lblPeriod.setText(OrbitalMechanics.formatPeriod(OrbitalMechanics.calculateOrbitalPeriod(currentPlanet, alt)));
        } catch (Exception ignored) { lblVelocity.setText("---"); }
    }

    // ---- Public API ----
    public void setPlanet(Planet p) {
        this.currentPlanet = p;
        try {
            satList.setAll(satDAO.findByPlanet(p.getId()));
            for (Satellite s : satList) OrbitalMechanics.computeAndSetOrbitalParams(s, p);
            calcVelocity();
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    public void setOnDataChanged(Consumer<List<Satellite>> cb) { this.onDataChanged = cb; }
    public ObservableList<Satellite> getSatellites() { return satList; }

    private void fireChanged() { if (onDataChanged != null) onDataChanged.accept(satList); }

    // ---- Form helpers ----
    private Satellite fromForm() {
        return new Satellite(tfName.getText().trim(), currentPlanet.getId(),
                dbl(tfLat), dbl(tfLon), dbl(tfAlt), dbl(tfIncl),
                cbCommSat.isSelected(), hex(cpColor.getValue()));
    }
    private void applyForm(Satellite s) {
        s.setName(tfName.getText().trim()); s.setInitLatitude(dbl(tfLat));
        s.setInitLongitude(dbl(tfLon));      s.setAltitudeKm(dbl(tfAlt));
        s.setOrbitalInclination(dbl(tfIncl)); s.setCommunicationSat(cbCommSat.isSelected());
        s.setColorHex(hex(cpColor.getValue()));
    }
    private void fillForm(Satellite s) {
        tfName.setText(s.getName()); tfLat.setText(String.valueOf(s.getInitLatitude()));
        tfLon.setText(String.valueOf(s.getInitLongitude())); tfAlt.setText(String.valueOf(s.getAltitudeKm()));
        tfIncl.setText(String.valueOf(s.getOrbitalInclination()));
        cbCommSat.setSelected(s.isCommunicationSat());
        try { cpColor.setValue(Color.web(s.getColorHex())); } catch (Exception ignored) {}
        calcVelocity();
    }

    private double dbl(TextField f) { return Double.parseDouble(f.getText()); }
    private String hex(Color c) {
        return String.format("#%02X%02X%02X",(int)(c.getRed()*255),(int)(c.getGreen()*255),(int)(c.getBlue()*255));
    }

    // ---- Style helpers ----
    private <T> TableColumn<Satellite, T> col(String title, String prop, double w) {
        TableColumn<Satellite, T> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setPrefWidth(w);
        return c;
    }
    private TextField tf(String def) {
        TextField f = new TextField(def); f.setPrefWidth(100);
        f.setStyle("-fx-background-color:#1a2240;-fx-text-fill:#CCDDFF;-fx-border-color:#2a3a60;");
        return f;
    }
    private Label lbl(String t) { Label l = new Label(t); l.setStyle("-fx-text-fill:#8899BB;"); return l; }
    private Button btn(String text, String bg) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color:"+bg+";-fx-text-fill:white;-fx-padding:6 12;-fx-background-radius:6;");
        return b;
    }
    private void alert(String msg) { new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait(); }
}
