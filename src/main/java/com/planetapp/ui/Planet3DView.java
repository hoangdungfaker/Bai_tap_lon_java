package com.planetapp.ui;

import com.planetapp.db.*;
import com.planetapp.model.*;
import com.planetapp.physics.CoordinateConverter;
import com.planetapp.physics.OrbitalMechanics;
import com.planetapp.routing.DijkstraRouter;
import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Point3D;
import javafx.geometry.Pos;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.*;

/**
 * Panel 3D chính: Render hành tinh + vệ tinh + trạm mặt đất
 * Có camera controls (chuột kéo = xoay, scroll = zoom)
 */
public class Planet3DView extends StackPane {

    // ---- Constants ----
    private static final double PLANET_RENDER_RADIUS = 200.0;
    private static final double STAR_COUNT = 400;
    private double timeScale = 10.0; // mutable via slider

    // ---- Data ----
    private Planet currentPlanet;
    private List<Satellite> satellites = new ArrayList<>();
    private List<GroundStation> groundStations = new ArrayList<>();
    private List<double[]> routingPath = new ArrayList<>(); // đường định tuyến để vẽ

    // ---- 3D Scene ----
    private SubScene subScene3D;
    private Group world3D;
    private Sphere planetSphere;
    private Group satelliteGroup;
    private Group groundStationGroup;
    private Group routingGroup;
    private Group starGroup;

    // ---- Camera ----
    private PerspectiveCamera camera;
    private double cameraDistance = 600;
    private double rotateX = -20;
    private double rotateY = 30;
    private double lastMouseX, lastMouseY;

    // ---- Animation ----
    private AnimationTimer animationTimer;
    private long lastTime = 0;
    private boolean animating = true;

    // ---- Overlays ----
    private Label statusLabel;
    private VBox infoPanel;
    private Label orbitInfoLabel;

    // ---- Callback ----
    private java.util.function.Consumer<String> onStatusUpdate;

    // ---- DAOs ----
    private final PlanetDAO planetDAO = new PlanetDAO();

    public Planet3DView() {
        this(null);
    }

    public Planet3DView(java.util.function.Consumer<String> onStatusUpdate) {
        this.onStatusUpdate = onStatusUpdate;
        setStyle("-fx-background-color: #23324d;");
        buildScene();
        buildOverlay();
        setupCameraControls();
        startAnimation();
    }

    public void setTimeScale(double scale) { this.timeScale = scale; }

    public void resetCamera() {
        rotateX = -20; rotateY = 30;
        cameraDistance = 600;
        camera.setTranslateZ(-cameraDistance);
        applyRotation();
    }

    // =============================================
    // Build 3D Scene
    // =============================================
    private void buildScene() {
        world3D = new Group();

        // Stars background
        starGroup = new Group();
        buildStars();
        world3D.getChildren().add(starGroup);

        // Planet sphere
        planetSphere = new Sphere(PLANET_RENDER_RADIUS);
        PhongMaterial mat = new PhongMaterial();
        mat.setDiffuseColor(Color.web("#2255AA"));
        mat.setSpecularColor(Color.web("#88AAFF"));
        mat.setSpecularPower(30);
        planetSphere.setMaterial(mat);
        world3D.getChildren().add(planetSphere);

        // Atmosphere glow (semi-transparent sphere slightly larger)
        Sphere atmosphere = new Sphere(PLANET_RENDER_RADIUS + 6);
        PhongMaterial atmMat = new PhongMaterial();
        atmMat.setDiffuseColor(Color.color(0.2, 0.5, 1.0, 0.08));
        atmosphere.setMaterial(atmMat);
        atmosphere.setOpacity(0.15);
        world3D.getChildren().add(atmosphere);

        // Satellite group
        satelliteGroup = new Group();
        world3D.getChildren().add(satelliteGroup);

        // Ground station group
        groundStationGroup = new Group();
        world3D.getChildren().add(groundStationGroup);

        // Routing path group
        routingGroup = new Group();
        world3D.getChildren().add(routingGroup);

        // Sun light
        PointLight sunLight = new PointLight(Color.web("#FFFBE6"));
        sunLight.setTranslateX(800);
        sunLight.setTranslateY(-400);
        sunLight.setTranslateZ(-600);
        world3D.getChildren().add(sunLight);

        // Ambient light (dim)
        AmbientLight ambient = new AmbientLight(Color.color(0.08, 0.08, 0.12));
        world3D.getChildren().add(ambient);

        // Camera
        camera = new PerspectiveCamera(true);
        camera.setFieldOfView(45);
        camera.setNearClip(1);
        camera.setFarClip(10000);
        camera.setTranslateZ(-cameraDistance);

        // SubScene
        subScene3D = new SubScene(world3D, 900, 700, true, SceneAntialiasing.BALANCED);
        subScene3D.setFill(Color.TRANSPARENT);
        subScene3D.setCamera(camera);
        subScene3D.widthProperty().bind(widthProperty());
        subScene3D.heightProperty().bind(heightProperty());

        getChildren().add(subScene3D);
    }

    private void buildStars() {
        Random rand = new Random(42);
        for (int i = 0; i < STAR_COUNT; i++) {
            double theta = rand.nextDouble() * 2 * Math.PI;
            double phi = rand.nextDouble() * Math.PI;
            double r = 2500 + rand.nextDouble() * 1000;
            double x = r * Math.sin(phi) * Math.cos(theta);
            double y = r * Math.cos(phi);
            double z = r * Math.sin(phi) * Math.sin(theta);

            double size = rand.nextDouble() * 2.5 + 0.5;
            Sphere star = new Sphere(size);
            star.setTranslateX(x);
            star.setTranslateY(y);
            star.setTranslateZ(z);
            double brightness = 0.5 + rand.nextDouble() * 0.45; // max 0.95 so +0.05 stays <=1.0
            PhongMaterial sm = new PhongMaterial(Color.color(brightness, brightness, Math.min(1.0, brightness + 0.05)));
            sm.setSelfIlluminationMap(null);
            star.setMaterial(sm);
            starGroup.getChildren().add(star);
        }
    }

    private void buildOverlay() {
        // Status label top
        statusLabel = new Label("🌍 Planet Satellite Simulation");
        statusLabel.setStyle(
                "-fx-text-fill: #88CCFF; -fx-font-size: 14px; -fx-font-weight: bold; " +
                "-fx-background-color: rgba(0,0,0,0.6); -fx-padding: 6 14; -fx-background-radius: 8;");
        StackPane.setAlignment(statusLabel, Pos.TOP_CENTER);
        StackPane.setMargin(statusLabel, new Insets(12, 0, 0, 0));

        // Info panel (bottom-left)
        infoPanel = new VBox(4);
        infoPanel.setStyle("-fx-background-color: rgba(35,50,77,0.75); -fx-padding: 10; " +
                           "-fx-background-radius: 8; -fx-min-width: 200;");
        orbitInfoLabel = new Label("Chọn hành tinh để bắt đầu");
        orbitInfoLabel.setStyle("-fx-text-fill: #AADDFF; -fx-font-size: 11px;");
        orbitInfoLabel.setWrapText(true);
        infoPanel.getChildren().add(orbitInfoLabel);
        StackPane.setAlignment(infoPanel, Pos.BOTTOM_LEFT);
        StackPane.setMargin(infoPanel, new Insets(0, 0, 12, 12));

        // Controls hint
        Label hint = new Label("🖱 Kéo: Xoay  |  Cuộn: Zoom  |  P: Tạm dừng");
        hint.setStyle("-fx-text-fill: #556677; -fx-font-size: 10px; " +
                      "-fx-background-color: rgba(0,0,0,0.5); -fx-padding: 4 10; -fx-background-radius: 6;");
        StackPane.setAlignment(hint, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(hint, new Insets(0, 12, 12, 0));

        getChildren().addAll(statusLabel, infoPanel, hint);
    }

    // =============================================
    // Camera Controls
    // =============================================
    private void setupCameraControls() {
        // Mouse drag to rotate — đăng ký trên StackPane (this) để toàn bộ vùng 3D đều phản hồi
        this.setOnMousePressed(e -> {
            lastMouseX = e.getX();
            lastMouseY = e.getY();
            requestFocus();
        });
        this.setOnMouseDragged(e -> {
            double dx = e.getX() - lastMouseX;
            double dy = e.getY() - lastMouseY;
            rotateY += dx * 0.1;
            rotateX -= dy * 0.1;
            rotateX = Math.max(-89, Math.min(89, rotateX));
            lastMouseX = e.getX();
            lastMouseY = e.getY();
            applyRotation();
        });

        // Scroll to zoom — register on BOTH nodes so scroll always works
        javafx.event.EventHandler<javafx.scene.input.ScrollEvent> zoomHandler = e -> {
            cameraDistance -= e.getDeltaY() * 2.0;
            cameraDistance = Math.max(250, Math.min(2500, cameraDistance));
            camera.setTranslateZ(-cameraDistance);
            e.consume();
        };
        subScene3D.setOnScroll(zoomHandler);
        // Also listen on the StackPane itself
        this.setOnScroll(zoomHandler);

        // Keyboard: P to pause, R to reset
        setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case P -> toggleAnimation();
                case R -> resetCamera();
                case HOME -> { cameraDistance = 600; camera.setTranslateZ(-cameraDistance); }
                case PLUS, EQUALS -> { cameraDistance = Math.max(250, cameraDistance - 50); camera.setTranslateZ(-cameraDistance); }
                case MINUS -> { cameraDistance = Math.min(2500, cameraDistance + 50); camera.setTranslateZ(-cameraDistance); }
            }
        });
        setFocusTraversable(true);

        applyRotation();
    }


    private void applyRotation() {
        Rotate rotX = new Rotate(rotateX, Rotate.X_AXIS);
        Rotate rotY = new Rotate(rotateY, Rotate.Y_AXIS);
        world3D.getTransforms().setAll(rotY, rotX);
    }

    // =============================================
    // Load & Display Planet
    // =============================================
    public void loadPlanet(Planet planet) {
        this.currentPlanet = planet;

        PhongMaterial mat = new PhongMaterial();
        String textureFile = planet.getTextureFile();
        boolean textureLoaded = false;

        if (textureFile != null && !textureFile.isEmpty()) {
            // Try the exact name first, then try common prefix variants
            String[] candidates = {
                textureFile,
                "8k_" + textureFile,
                textureFile.replace("8k_", ""),
                textureFile.replace(".jpg", "") + ".jpg"
            };
            for (String candidate : candidates) {
                try {
                    java.io.InputStream is = getClass().getResourceAsStream("/textures/" + candidate);
                    if (is != null) {
                        Image texture = new Image(is);
                        mat.setDiffuseMap(texture);
                        mat.setSpecularColor(Color.web("#334455"));
                        mat.setSpecularPower(20);
                        System.out.println("[3D] Texture loaded: " + candidate);
                        textureLoaded = true;
                        break;
                    }
                } catch (Exception ex) {
                    // try next candidate
                }
            }
        }
        if (!textureLoaded) {
            mat.setDiffuseColor(Color.web(planet.getColorHex()));
            mat.setSpecularColor(Color.web("#88AAFF"));
            mat.setSpecularPower(30);
            System.out.println("[3D] No texture found for: " + textureFile + ", using color.");
        }
        planetSphere.setMaterial(mat);

        statusLabel.setText("🌍 " + planet.getName() + " — Đang mô phỏng quỹ đạo vệ tinh");
        updateInfoPanel();
    }

    // =============================================
    // Load Satellites
    // =============================================
    public void loadSatellites(List<Satellite> sats, Planet planet) {
        this.satellites = sats;
        this.currentPlanet = planet;

        // Tính toán thông số quỹ đạo cho mỗi vệ tinh
        for (Satellite sat : sats) {
            OrbitalMechanics.computeAndSetOrbitalParams(sat, planet);
            // Khởi tạo vị trí ban đầu
            updateSatellitePosition(sat, 0);
        }

        rebuildSatelliteGroup();
        updateInfoPanel();
    }

    private void rebuildSatelliteGroup() {
        satelliteGroup.getChildren().clear();

        for (Satellite sat : satellites) {
            // Vệ tinh: hình cầu nhỏ
            double satRadius = sat.isCommunicationSat() ? 5.0 : 4.0;
            Sphere satSphere = new Sphere(satRadius);
            PhongMaterial satMat = new PhongMaterial();
            Color satColor = parseColor(sat.getColorHex(), Color.LIMEGREEN);
            satMat.setDiffuseColor(satColor);
            satMat.setSpecularColor(satColor.brighter());
            satMat.setSpecularPower(80);
            satSphere.setMaterial(satMat);
            satSphere.setId("sat_sphere_" + sat.getId());

            // Orbit ring (đường quỹ đạo)
            if (sat.isCommunicationSat()) {
                Group orbitRing = buildOrbitRing(sat);
                satelliteGroup.getChildren().add(orbitRing);
            }

            // Tooltip khi hover
            Tooltip tip = new Tooltip(
                    sat.getName() + "\nĐộ cao: " + String.format("%.0f km", sat.getAltitudeKm()) +
                    "\nVận tốc: " + String.format("%.0f m/s", sat.getOrbitalVelocity()) +
                    "\nChu kỳ: " + OrbitalMechanics.formatPeriod(sat.getOrbitalPeriod()));
            Tooltip.install(satSphere, tip);

            satelliteGroup.getChildren().add(satSphere);
        }
    }

    private Group buildOrbitRing(Satellite sat) {
        double orbitR = toRenderScale(currentPlanet.getRadiusKm() + sat.getAltitudeKm());
        int segments = 128;
        double inclRad = Math.toRadians(sat.getOrbitalInclination());
        double initLonRad = Math.toRadians(sat.getInitLongitude());

        Group ring = new Group();
        for (int i = 0; i < segments; i++) {
            double angle1 = 2 * Math.PI * i / segments;
            double angle2 = 2 * Math.PI * (i + 1) / segments;

            double[] p1 = CoordinateConverter.orbitPositionInclination(
                    angle1, inclRad, initLonRad, orbitR);
            double[] p2 = CoordinateConverter.orbitPositionInclination(
                    angle2, inclRad, initLonRad, orbitR);

            Cylinder seg = createLine(p1[0], p1[1], p1[2], p2[0], p2[1], p2[2], 0.5);
            PhongMaterial m = new PhongMaterial(Color.color(0.2, 0.8, 0.4, 0.3));
            seg.setMaterial(m);
            seg.setOpacity(0.3);
            ring.getChildren().add(seg);
        }
        return ring;
    }

    // =============================================
    // Load Ground Stations
    // =============================================
    public void loadGroundStations(List<GroundStation> stations, Planet planet) {
        this.groundStations = stations;
        groundStationGroup.getChildren().clear();

        for (GroundStation gs : stations) {
            double[] xyz = CoordinateConverter.geographicToCartesian(
                    gs.getLatitude(), gs.getLongitude(), 0, planet.getRadiusKm());
            gs.setX(xyz[0]); gs.setY(xyz[1]); gs.setZ(xyz[2]);

            // Scale to render coordinates
            double sx = toRenderScale(xyz[0]);
            double sy = toRenderScale(xyz[1]);
            double sz = toRenderScale(xyz[2]);

            // Marker: small cylinder (pin)
            Sphere marker = new Sphere(4.5);
            Color gsColor = parseColor(gs.getColorHex(), Color.RED);
            PhongMaterial gsMat = new PhongMaterial(gsColor);
            gsMat.setSpecularColor(gsColor.brighter());
            gsMat.setSpecularPower(100);
            marker.setMaterial(gsMat);
            marker.setTranslateX(sx);
            marker.setTranslateY(-sy);
            marker.setTranslateZ(sz);
            marker.setId("gs_" + gs.getId());

            Tooltip tip = new Tooltip(gs.getName() +
                    "\nLat: " + String.format("%.4f°", gs.getLatitude()) +
                    "  Lon: " + String.format("%.4f°", gs.getLongitude()));
            Tooltip.install(marker, tip);

            groundStationGroup.getChildren().add(marker);
        }
    }

    // =============================================
    // Display Routing Path
    // =============================================
    public void showRoutingPath(List<double[]> pathSegments) {
        this.routingPath = pathSegments;
        routingGroup.getChildren().clear();

        for (double[] seg : pathSegments) {
            double x1 = toRenderScale(seg[0]), y1 = toRenderScale(seg[1]), z1 = toRenderScale(seg[2]);
            double x2 = toRenderScale(seg[3]), y2 = toRenderScale(seg[4]), z2 = toRenderScale(seg[5]);

            Cylinder line = createLine(x1, -y1, z1, x2, -y2, z2, 1.5);
            PhongMaterial m = new PhongMaterial(Color.YELLOW);
            m.setSpecularColor(Color.WHITE);
            line.setMaterial(m);
            routingGroup.getChildren().add(line);
        }
    }

    public void clearRoutingPath() {
        routingGroup.getChildren().clear();
        routingPath.clear();
    }

    // =============================================
    // Animation
    // =============================================
    private void startAnimation() {
        animationTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastTime == 0) { lastTime = now; return; }
                double deltaSeconds = (now - lastTime) / 1e9 * timeScale;

                lastTime = now;

                // Cập nhật vị trí vệ tinh
                for (Satellite sat : satellites) {
                    updateSatellitePosition(sat, deltaSeconds);
                }
                updateSatelliteNodes();

                // Tự quay hành tinh nhẹ
                planetSphere.setRotationAxis(Rotate.Y_AXIS);
                planetSphere.setRotate(planetSphere.getRotate() + deltaSeconds * 5);
            }
        };
        animationTimer.start();
    }

    private void updateSatellitePosition(Satellite sat, double deltaSeconds) {
        if (sat.getOrbitalPeriod() <= 0 || currentPlanet == null) return;

        double angularVel = OrbitalMechanics.calculateAngularVelocity(sat.getOrbitalPeriod());
        double newPhase = sat.getCurrentPhase() + angularVel * deltaSeconds;
        sat.setCurrentPhase(newPhase);

        double orbitR = currentPlanet.getRadiusKm() + sat.getAltitudeKm();
        double inclRad = Math.toRadians(sat.getOrbitalInclination());
        double initLonRad = Math.toRadians(sat.getInitLongitude());

        double[] pos = CoordinateConverter.orbitPositionInclination(
                newPhase, inclRad, initLonRad, orbitR);
        sat.setX(pos[0]);
        sat.setY(pos[1]);
        sat.setZ(pos[2]);
    }

    private void updateSatelliteNodes() {
        List<javafx.scene.Node> satNodes = satelliteGroup.getChildren();
        int satIdx = 0;

        for (javafx.scene.Node node : satNodes) {
            if (node instanceof Sphere satSphere && node.getId() != null
                    && node.getId().startsWith("sat_sphere_")) {
                String idStr = node.getId().replace("sat_sphere_", "");
                int satId = Integer.parseInt(idStr);
                Satellite sat = satellites.stream()
                        .filter(s -> s.getId() == satId).findFirst().orElse(null);
                if (sat != null) {
                    satSphere.setTranslateX(toRenderScale(sat.getX()));
                    satSphere.setTranslateY(-toRenderScale(sat.getY()));
                    satSphere.setTranslateZ(toRenderScale(sat.getZ()));
                }
            }
        }
    }

    public void toggleAnimation() {
        if (animating) {
            animationTimer.stop();
            animating = false;
            statusLabel.setText("⏸ Đã tạm dừng - Nhấn P để tiếp tục");
        } else {
            lastTime = 0;
            animationTimer.start();
            animating = true;
            statusLabel.setText("▶ Đang mô phỏng - " +
                    (currentPlanet != null ? currentPlanet.getName() : ""));
        }
    }

    // =============================================
    // Helper Methods
    // =============================================

    /**
     * Chuyển đổi km thực tế sang tọa độ render (scale về PLANET_RENDER_RADIUS)
     */
    private double toRenderScale(double km) {
        if (currentPlanet == null) return km / 100.0;
        return km * (PLANET_RENDER_RADIUS / currentPlanet.getRadiusKm());
    }

    /**
     * Tạo Cylinder để vẽ đoạn thẳng giữa hai điểm
     */
    private Cylinder createLine(double x1, double y1, double z1,
                                 double x2, double y2, double z2, double radius) {
        javafx.geometry.Point3D p1 = new javafx.geometry.Point3D(x1, y1, z1);
        javafx.geometry.Point3D p2 = new javafx.geometry.Point3D(x2, y2, z2);
        javafx.geometry.Point3D diff = p2.subtract(p1);
        double length = diff.magnitude();

        Cylinder cyl = new Cylinder(radius, length);

        // Định vị và xoay cylinder từ midpoint theo hướng diff
        javafx.geometry.Point3D mid = p1.midpoint(p2);
        cyl.setTranslateX(mid.getX());
        cyl.setTranslateY(mid.getY());
        cyl.setTranslateZ(mid.getZ());

        // Xoay cylinder (mặc định dọc theo Y) theo hướng diff
        javafx.geometry.Point3D yAxis = new javafx.geometry.Point3D(0, 1, 0);
        javafx.geometry.Point3D axis = yAxis.crossProduct(diff);
        double angle = Math.toDegrees(Math.acos(yAxis.dotProduct(diff) / length));
        if (axis.magnitude() > 1e-6) {
            cyl.setRotationAxis(axis);
            cyl.setRotate(angle);
        }
        return cyl;
    }

    private Color parseColor(String hex, Color fallback) {
        try {
            if (hex == null || hex.isEmpty()) return fallback;
            Color c = Color.web(hex);
            // Clamp values to [0,1] to prevent IllegalArgumentException
            double r = Math.max(0, Math.min(1, c.getRed()));
            double g = Math.max(0, Math.min(1, c.getGreen()));
            double b = Math.max(0, Math.min(1, c.getBlue()));
            return new Color(r, g, b, c.getOpacity());
        } catch (Exception e) {
            return fallback;
        }
    }

    private void updateInfoPanel() {
        if (currentPlanet == null) return;
        StringBuilder sb = new StringBuilder();
        sb.append("🌍 ").append(currentPlanet.getName()).append("\n");
        sb.append("📏 Bán kính: ").append(String.format("%.0f km", currentPlanet.getRadiusKm())).append("\n");
        sb.append("🛰 Vệ tinh: ").append(satellites.size()).append(" vệ tinh\n");
        sb.append("📡 Trạm mặt đất: ").append(groundStations.size()).append("\n");

        // GEO altitude for current planet
        double geoAlt = OrbitalMechanics.calculateAltitudeForPeriod(currentPlanet, 86400.0);
        sb.append("⭕ Độ cao GEO: ").append(String.format("%.0f km", geoAlt));

        orbitInfoLabel.setText(sb.toString());
    }

    // Getters for external use
    public Planet getCurrentPlanet() { return currentPlanet; }
    public List<Satellite> getSatellites() { return satellites; }
    public List<GroundStation> getGroundStations() { return groundStations; }
    public boolean isAnimating() { return animating; }
}
