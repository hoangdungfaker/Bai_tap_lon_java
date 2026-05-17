package com.planetapp.model;

/**
 * Model trạm mặt đất (điểm nguồn/đích để định tuyến)
 */
public class GroundStation {
    private int id;
    private int planetId;
    private String name;
    private double latitude;    // Vĩ độ (-90 đến 90)
    private double longitude;   // Kinh độ (-180 đến 180)
    private String colorHex;
    private String createdAt;

    // Vị trí 3D trên bề mặt hành tinh (cập nhật sau khi biết bán kính)
    private double x, y, z;    // km

    public GroundStation() {}

    public GroundStation(String name, int planetId, double latitude, double longitude, String colorHex) {
        this.name = name;
        this.planetId = planetId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.colorHex = colorHex;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPlanetId() { return planetId; }
    public void setPlanetId(int planetId) { this.planetId = planetId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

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

    @Override
    public String toString() { return name; }
}
