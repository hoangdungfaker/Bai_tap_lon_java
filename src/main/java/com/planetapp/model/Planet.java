package com.planetapp.model;

/**
 * Model hành tinh
 */
public class Planet {
    private int id;
    private String name;
    private double radiusKm;           // Bán kính (km)
    private double massKg;             // Khối lượng (kg)
    private double gravitationalParam; // GM (m^3/s^2)
    private String textureFile;
    private String colorHex;

    public Planet() {}

    public Planet(int id, String name, double radiusKm, double massKg,
                  double gravitationalParam, String textureFile, String colorHex) {
        this.id = id;
        this.name = name;
        this.radiusKm = radiusKm;
        this.massKg = massKg;
        this.gravitationalParam = gravitationalParam;
        this.textureFile = textureFile;
        this.colorHex = colorHex;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getRadiusKm() { return radiusKm; }
    public void setRadiusKm(double radiusKm) { this.radiusKm = radiusKm; }

    public double getMassKg() { return massKg; }
    public void setMassKg(double massKg) { this.massKg = massKg; }

    public double getGravitationalParam() { return gravitationalParam; }
    public void setGravitationalParam(double gravitationalParam) {
        this.gravitationalParam = gravitationalParam;
    }

    public String getTextureFile() { return textureFile; }
    public void setTextureFile(String textureFile) { this.textureFile = textureFile; }

    public String getColorHex() { return colorHex; }
    public void setColorHex(String colorHex) { this.colorHex = colorHex; }

    @Override
    public String toString() { return name; }
}
