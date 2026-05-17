package com.planetapp.ui;

import com.planetapp.db.*;
import com.planetapp.model.*;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.List;

/**
 * Cửa sổ chính — nâng cấp UI toàn diện với sidebar đẹp hơn,
 * header gradient, animation mượt và bottom status bar.
 */
public class MainWindow {

    private Stage primaryStage;
    private Planet3DView view3D;
    private SatellitePanel satellitePanel;
    private RoutingPanel routingPanel;
    private ReportPanel reportPanel;

    private final PlanetDAO planetDAO = new PlanetDAO();
    private Planet currentPlanet;

    // Status bar
    private Label statusBarLabel;
    private Label fpsLabel;

    public void show(Stage stage) throws Exception {
        this.primaryStage = stage;

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #23324d;");

        root.setTop(buildTopBar());
        root.setLeft(buildLeftSidebar());

        view3D = new Planet3DView(this::updateStatusBar);
        root.setCenter(view3D);

        root.setRight(buildRightPanel());
        root.setBottom(buildStatusBar());

        Scene scene = new Scene(root, 1440, 860);
        scene.setFill(Color.web("#23324d"));

        String css = getClass().getResource("/styles.css") != null
                ? getClass().getResource("/styles.css").toExternalForm() : null;
        if (css != null) scene.getStylesheets().add(css);

        stage.setTitle("🌍 Planet Satellite Simulation — OOAD 2025-2026");
        stage.setScene(scene);
        stage.setMinWidth(1100);
        stage.setMinHeight(720);
        stage.show();

        Platform.runLater(this::loadDefaultPlanet);
    }

    // ── Top Bar ───────────────────────────────────────────────────────────
    private HBox buildTopBar() {
        HBox bar = new HBox();
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(0, 16, 0, 0));
        bar.setStyle(
            "-fx-background-color: linear-gradient(to right, #2c3f61, #344a73, #2c3f61);" +
            "-fx-border-color: #1a2a50; -fx-border-width: 0 0 1 0;");
        bar.setPrefHeight(52);

        // Logo block
        HBox logoBlock = new HBox(10);
        logoBlock.setAlignment(Pos.CENTER);
        logoBlock.setPadding(new Insets(0, 20, 0, 16));
        logoBlock.setStyle("-fx-background-color: linear-gradient(to right, #0d1840, #070e28); " +
                           "-fx-border-color: #1a2a50; -fx-border-width: 0 1 0 0;");
        logoBlock.setPrefWidth(170);
        logoBlock.setPrefHeight(52);

        Label icon = new Label("🚀");
        icon.setStyle("-fx-font-size: 22px;");
        VBox titleBlock = new VBox(1);
        Label appName = new Label("Planet Satellite");
        appName.setStyle("-fx-text-fill: #88CCFF; -fx-font-size: 13px; -fx-font-weight: bold;");
        Label appSub = new Label("Simulation");
        appSub.setStyle("-fx-text-fill: #4466AA; -fx-font-size: 11px;");
        titleBlock.getChildren().addAll(appName, appSub);
        logoBlock.getChildren().addAll(icon, titleBlock);

        // Center subtitle
        Label subtitle = new Label("🌌  Mô phỏng Hành tinh 3D & Định tuyến Vệ tinh Liên lạc");
        subtitle.setStyle("-fx-text-fill: #445566; -fx-font-size: 12px;");
        HBox.setMargin(subtitle, new Insets(0, 0, 0, 16));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Info chips
        HBox chips = new HBox(8);
        chips.setAlignment(Pos.CENTER);
        chips.getChildren().addAll(
            chip("☕ Java 17+", "#1a3050"),
            chip("🎨 JavaFX 21", "#1a3050"),
            chip("🗄 SQLite", "#1a3050")
        );

        // Help button
        Button btnHelp = new Button("❓ Hướng dẫn");
        btnHelp.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #1a3a60, #112840);" +
            "-fx-text-fill: #88CCFF; -fx-padding: 6 14; -fx-background-radius: 6;" +
            "-fx-border-color: #2a4a70; -fx-border-radius: 6; -fx-border-width: 1;" +
            "-fx-cursor: hand;");
        btnHelp.setOnAction(e -> showHelpDialog());

        bar.getChildren().addAll(logoBlock, subtitle, spacer, chips, new Separator(javafx.geometry.Orientation.VERTICAL), btnHelp);
        bar.setSpacing(8);
        HBox.setMargin(btnHelp, new Insets(0, 0, 0, 8));
        return bar;
    }

    private Label chip(String text, String bg) {
        Label l = new Label(text);
        l.setStyle(String.format(
            "-fx-background-color: %s; -fx-text-fill: #6688AA; -fx-padding: 3 9;" +
            "-fx-background-radius: 12; -fx-font-size: 11px;", bg));
        return l;
    }

    // ── Left Sidebar ──────────────────────────────────────────────────────
    private VBox buildLeftSidebar() {
        VBox sidebar = new VBox(0);
        sidebar.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #2c3f61, #23324d);" +
            "-fx-border-color: #1a2a50; -fx-border-width: 0 1 0 0;");
        sidebar.setPrefWidth(170);

        // Section header
        Label header = new Label("  🌌  HÀNH TINH");
        header.setStyle(
            "-fx-text-fill: #445577; -fx-font-size: 10px; -fx-font-weight: bold;" +
            "-fx-padding: 14 12 8 12; -fx-letter-spacing: 1.2;");
        header.setMaxWidth(Double.MAX_VALUE);

        Separator sep1 = styledSep();
        sidebar.getChildren().addAll(header, sep1);

        try {
            List<Planet> planets = planetDAO.findAll();
            ToggleGroup tg = new ToggleGroup();
            for (Planet p : planets) {
                ToggleButton tb = buildPlanetButton(p, tg);
                sidebar.getChildren().add(tb);
            }
        } catch (Exception ex) {
            sidebar.getChildren().add(new Label("Lỗi tải planets"));
            ex.printStackTrace();
        }

        Separator sep2 = styledSep();

        // Speed control
        Label speedLabel = new Label("  ⚡ TỐC ĐỘ MÔ PHỎNG");
        speedLabel.setStyle("-fx-text-fill: #445577; -fx-font-size: 10px; -fx-padding: 10 12 4 12; -fx-font-weight: bold;");

        Slider speedSlider = new Slider(1, 500, 10);
        speedSlider.setMajorTickUnit(500);
        speedSlider.setShowTickLabels(false);
        speedSlider.setStyle("-fx-padding: 0 12;");
        speedSlider.valueProperty().addListener((obs, o, n) -> {
            if (view3D != null) view3D.setTimeScale(n.doubleValue());
        });

        Label speedVal = new Label("10x");
        speedVal.setStyle("-fx-text-fill: #6688AA; -fx-font-size: 11px; -fx-padding: 0 12 6 12;");
        speedSlider.valueProperty().addListener((obs, o, n) ->
            speedVal.setText(String.format("%.0fx", n.doubleValue())));

        Separator sep3 = styledSep();

        // Controls
        Button btnAnim = buildSideBtn("⏸  Tạm dừng", "#0d2540");
        btnAnim.setMaxWidth(Double.MAX_VALUE);
        btnAnim.setOnAction(e -> {
            view3D.toggleAnimation();
            btnAnim.setText(view3D.isAnimating() ? "⏸  Tạm dừng" : "▶  Tiếp tục");
        });

        Button btnReset = buildSideBtn("🔄  Reset góc nhìn", "#0d2030");
        btnReset.setMaxWidth(Double.MAX_VALUE);
        btnReset.setOnAction(e -> view3D.resetCamera());

        Button btnClearRoute = buildSideBtn("🧹  Xóa đường định tuyến", "#201020");
        btnClearRoute.setMaxWidth(Double.MAX_VALUE);
        btnClearRoute.setOnAction(e -> view3D.clearRoutingPath());

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Version info
        Label ver = new Label("v1.0.0  ·  OOAD 2025-2026");
        ver.setStyle("-fx-text-fill: #22304a; -fx-font-size: 10px; -fx-padding: 8 12;");

        sidebar.getChildren().addAll(
            sep2, speedLabel, speedSlider, speedVal, sep3,
            btnAnim, btnReset, btnClearRoute, spacer, ver
        );
        return sidebar;
    }

    private ToggleButton buildPlanetButton(Planet p, ToggleGroup tg) {
        String emoji = getPlanetEmoji(p.getName());
        ToggleButton tb = new ToggleButton(emoji + "  " + p.getName());
        tb.setToggleGroup(tg);
        tb.setMaxWidth(Double.MAX_VALUE);
        String normal = "-fx-background-color: transparent; -fx-text-fill: #8899BB;" +
                "-fx-padding: 10 14; -fx-alignment: CENTER_LEFT; -fx-font-size: 13px;" +
                "-fx-cursor: hand;";
        String selected = "-fx-background-color: linear-gradient(to right, #1a3060, #0f2040);" +
                "-fx-text-fill: #88CCFF; -fx-padding: 10 14; -fx-alignment: CENTER_LEFT;" +
                "-fx-font-size: 13px; -fx-border-color: #2255AA; -fx-border-width: 0 0 0 3;" +
                "-fx-cursor: hand;";
        tb.setStyle(normal);
        tb.selectedProperty().addListener((obs, o, n) -> tb.setStyle(n ? selected : normal));
        tb.setOnAction(e -> selectPlanet(p));
        if (p.getName().equals("Earth")) tb.setSelected(true);
        return tb;
    }

    private Button buildSideBtn(String text, String bg) {
        Button b = new Button(text);
        b.setStyle(String.format(
            "-fx-background-color: %s; -fx-text-fill: #7799BB;" +
            "-fx-padding: 9 14; -fx-font-size: 12px; -fx-background-radius: 0;" +
            "-fx-alignment: CENTER_LEFT; -fx-cursor: hand;", bg));
        b.setOnMouseEntered(e -> b.setStyle(b.getStyle().replace(bg, "#1a3050")));
        b.setOnMouseExited(e -> b.setStyle(b.getStyle().replace("#1a3050", bg)));
        return b;
    }

    private Separator styledSep() {
        Separator s = new Separator();
        s.setStyle("-fx-background-color: #111a2a; -fx-padding: 0;");
        return s;
    }

    // ── Right Panel ───────────────────────────────────────────────────────
    private TabPane buildRightPanel() {
        satellitePanel = new SatellitePanel();
        routingPanel   = new RoutingPanel();
        reportPanel    = new ReportPanel();

        satellitePanel.setOnDataChanged(sats -> {
            view3D.loadSatellites(sats, currentPlanet);
            routingPanel.setSatellites(sats);
        });
        routingPanel.setOnRoutingPathReady(edges ->
            Platform.runLater(() -> view3D.showRoutingPath(edges)));
        routingPanel.setOnRouteComputed(result ->
            Platform.runLater(() -> reportPanel.reload()));

        Tab t1 = buildTab("🛰  Vệ tinh", satellitePanel);
        Tab t2 = buildTab("📡  Định tuyến", routingPanel);
        Tab t3 = buildTab("📊  Báo cáo", reportPanel);

        TabPane tp = new TabPane(t1, t2, t3);
        tp.setPrefWidth(490);
        tp.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        return tp;
    }

    // ── Status Bar ────────────────────────────────────────────────────────
    private HBox buildStatusBar() {
        HBox bar = new HBox(16);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(4, 16, 4, 16));
        bar.setStyle(
            "-fx-background-color: linear-gradient(to right, #23324d, #2c3f61);" +
            "-fx-border-color: #111a2a; -fx-border-width: 1 0 0 0;");

        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: #00FF88; -fx-font-size: 10px;");

        // Pulse animation on the dot
        FadeTransition pulse = new FadeTransition(Duration.seconds(1.5), dot);
        pulse.setFromValue(1.0); pulse.setToValue(0.2);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setAutoReverse(true);
        pulse.play();

        statusBarLabel = new Label("Đang khởi tạo hệ thống...");
        statusBarLabel.setStyle("-fx-text-fill: #4a6a8a; -fx-font-size: 11px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        fpsLabel = new Label("FPS: --");
        fpsLabel.setStyle("-fx-text-fill: #2a4060; -fx-font-size: 10px;");

        Label timeLabel = new Label();
        timeLabel.setStyle("-fx-text-fill: #2a4060; -fx-font-size: 10px;");
        // Update clock every second
        Timeline clock = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            java.time.LocalTime t = java.time.LocalTime.now();
            timeLabel.setText(String.format("%02d:%02d:%02d", t.getHour(), t.getMinute(), t.getSecond()));
        }));
        clock.setCycleCount(Animation.INDEFINITE);
        clock.play();

        bar.getChildren().addAll(dot, statusBarLabel, spacer, fpsLabel,
            new Separator(javafx.geometry.Orientation.VERTICAL), timeLabel);
        return bar;
    }

    private void updateStatusBar(String msg) {
        Platform.runLater(() -> {
            if (statusBarLabel != null) statusBarLabel.setText(msg);
        });
    }

    // ── Planet select ────────────────────────────────────────────────────
    private void selectPlanet(Planet planet) {
        this.currentPlanet = planet;
        view3D.loadPlanet(planet);
        satellitePanel.setPlanet(planet);
        routingPanel.setPlanet(planet);
        view3D.loadSatellites(satellitePanel.getSatellites(), planet);
        view3D.loadGroundStations(routingPanel.getGroundStations(), planet);
        updateStatusBar("🌍  " + planet.getName() + " đã được tải — " + planet.getRadiusKm() + " km bán kính");
    }

    private void loadDefaultPlanet() {
        try {
            Planet earth = planetDAO.findByName("Earth");
            if (earth != null) selectPlanet(earth);
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    // ── Help Dialog ───────────────────────────────────────────────────────
    private void showHelpDialog() {
        HelpDialog.show(primaryStage);
    }

    // ── Helpers ───────────────────────────────────────────────────────────
    private String getPlanetEmoji(String name) {
        return switch (name) {
            case "Earth" -> "🌍";
            case "Mars"  -> "🔴";
            case "Moon"  -> "🌕";
            default      -> "🪐";
        };
    }

    private Tab buildTab(String title, javafx.scene.Node content) {
        Tab t = new Tab(title, content);
        t.setStyle("-fx-text-fill: #88CCFF;");
        return t;
    }
}
