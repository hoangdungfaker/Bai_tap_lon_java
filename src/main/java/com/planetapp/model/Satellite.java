package com.planetapp.model;

/**
 * Model vệ tinh / vật thể quỹ đạo
 */
public class Satellite {
    private int id;
    private int planetId;
    private String name;
    private double initLatitude;       // Vĩ độ ban đầu (độ)
    private double initLongitude;      // Kinh độ ban đầu (độ)
    private double altitudeKm;         // Độ cao quỹ đạo (km)
    private double orbitalVelocity;    // Vận tốc quỹ đạo (m/s)
    private double orbitalPeriod;      // Chu kỳ quỹ đạo (giây)
    private double orbitalInclination; // Góc nghiêng (độ)
    private boolean communicationSat;  // Có phải vệ tinh liên lạc không
    private String colorHex;
    private String createdAt;

    // Vị trí Cartesian hiện tại (cập nhật theo animation)
    private double x, y, z;           // km
    // Góc pha hiện tại trong quỹ đạo (radian)
    private double currentPhase;

    public Satellite() {}

    public Satellite(String name, int planetId, double initLatitude, double initLongitude,
                     double altitudeKm, double orbitalInclination, boolean communicationSat, String colorHex) {
        this.name = name;
        this.planetId = planetId;
        this.initLatitude = initLatitude;
        this.initLongitude = initLongitude;
        this.altitudeKm = altitudeKm;
        this.orbitalInclination = orbitalInclination;
        this.communicationSat = communicationSat;
        this.colorHex = colorHex;
        this.currentPhase = Math.toRadians(initLatitude);
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPlanetId() { return planetId; }
    public void setPlanetId(int planetId) { this.planetId = planetId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getInitLatitude() { return initLatitude; }
    public void setInitLatitude(double initLatitude) { this.initLatitude = initLatitude; }

    public double getInitLongitude() { return initLongitude; }
    public void setInitLongitude(double initLongitude) { this.initLongitude = initLongitude; }

    public double getAltitudeKm() { return altitudeKm; }
    public void setAltitudeKm(double altitudeKm) { this.altitudeKm = altitudeKm; }

    public double getOrbitalVelocity() { return orbitalVelocity; }
    public void setOrbitalVelocity(double orbitalVelocity) { this.orbitalVelocity = orbitalVelocity; }

    public double getOrbitalPeriod() { return orbitalPeriod; }
    public void setOrbitalPeriod(double orbitalPeriod) { this.orbitalPeriod = orbitalPeriod; }

    public double getOrbitalInclination() { return orbitalInclination; }
    public void setOrbitalInclination(double orbitalInclination) { this.orbitalInclination = orbitalInclination; }

    public boolean isCommunicationSat() { return communicationSat; }
    public void setCommunicationSat(boolean communicationSat) { this.communicationSat = communicationSat; }

    public String getColorHex() { return colorHex; }
    public void setColorHex(String colorHex) { this.colorHex = colorHex; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public double getX() { return x; }
    public void setX(double x) { this.x = x; }

    public double getY() { return y; }
    public void setY(double y) { this.y = y; }

    public double getZ() { return z; }
    public void setZ(double z) { this.z = z; }

    public double getCurrentPhase() { return currentPhase; }
    public void setCurrentPhase(double currentPhase) { this.currentPhase = currentPhase; }

    @Override
    public String toString() { return name; }
}
