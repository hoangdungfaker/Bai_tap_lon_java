package com.planetapp.physics;

/**
 * Chuyển đổi tọa độ giữa hệ địa lý (lat/lon/alt) và Cartesian (x,y,z)
 *
 * Hệ tọa độ:
 *   - Trục Z: xuyên qua cực Bắc (latitude = 90°)
 *   - Trục X: qua giao điểm xích đạo và kinh tuyến gốc (lat=0, lon=0)
 *   - Trục Y: vuông góc X và Z (lat=0, lon=90°)
 *
 * Công thức:
 *   r = planetRadius + altitude
 *   x = r * cos(lat) * cos(lon)
 *   y = r * cos(lat) * sin(lon)
 *   z = r * sin(lat)
 */
public class CoordinateConverter {

    /**
     * Chuyển đổi lat/lon/alt sang tọa độ Cartesian 3D
     * @param latDeg    Vĩ độ (độ, -90 đến 90)
     * @param lonDeg    Kinh độ (độ, -180 đến 180)
     * @param altKm     Độ cao trên bề mặt hành tinh (km)
     * @param radiusKm  Bán kính hành tinh (km)
     * @return double[] {x, y, z} tính bằng km
     */
    public static double[] geographicToCartesian(double latDeg, double lonDeg,
                                                  double altKm, double radiusKm) {
        double latRad = Math.toRadians(latDeg);
        double lonRad = Math.toRadians(lonDeg);
        double r = radiusKm + altKm;

        double x = r * Math.cos(latRad) * Math.cos(lonRad);
        double y = r * Math.cos(latRad) * Math.sin(lonRad);
        double z = r * Math.sin(latRad);

        return new double[]{x, y, z};
    }

    /**
     * Chuyển đổi Cartesian sang lat/lon (alt = r - radius)
     * @param x, y, z  Tọa độ Cartesian (km)
     * @param radiusKm Bán kính hành tinh (km)
     * @return double[] {latDeg, lonDeg, altKm}
     */
    public static double[] cartesianToGeographic(double x, double y, double z, double radiusKm) {
        double r = Math.sqrt(x * x + y * y + z * z);
        double latRad = Math.asin(z / r);
        double lonRad = Math.atan2(y, x);
        double altKm = r - radiusKm;

        return new double[]{Math.toDegrees(latRad), Math.toDegrees(lonRad), altKm};
    }

    /**
     * Tính khoảng cách Euclidean giữa hai điểm 3D (km)
     */
    public static double distanceKm(double x1, double y1, double z1,
                                     double x2, double y2, double z2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double dz = z2 - z1;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /**
     * Tính khoảng cách vòng cung mặt đất (Great Circle) giữa hai điểm địa lý
     * Dùng Haversine formula
     * @param lat1, lon1 Vĩ/kinh độ điểm 1 (độ)
     * @param lat2, lon2 Vĩ/kinh độ điểm 2 (độ)
     * @param radiusKm   Bán kính hành tinh (km)
     * @return Khoảng cách vòng cung (km)
     */
    public static double greatCircleDistance(double lat1, double lon1,
                                              double lat2, double lon2,
                                              double radiusKm) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return radiusKm * c;
    }

    /**
     * Tính vị trí vệ tinh trong quỹ đạo phẳng nghiêng (inclination)
     * theo góc pha hiện tại
     * @param phase       Góc pha (radian)
     * @param inclination Góc nghiêng (radian)
     * @param orbitRadius Bán kính quỹ đạo (km)
     * @return double[] {x, y, z} km
     */
    public static double[] orbitPositionInclination(double phase, double inclination,
                                                      double initLonRad, double orbitRadius) {
        // Quỹ đạo trong mặt phẳng nghiêng
        // Xoay quanh trục Z theo initLon, nghiêng theo inclination
        double xOrb = orbitRadius * Math.cos(phase);
        double yOrb = orbitRadius * Math.sin(phase);
        double zOrb = 0;

        // Áp dụng nghiêng quỹ đạo (rotation around x-axis)
        double yInc = yOrb * Math.cos(inclination) - zOrb * Math.sin(inclination);
        double zInc = yOrb * Math.sin(inclination) + zOrb * Math.cos(inclination);
        double xInc = xOrb;

        // Xoay theo kinh độ ban đầu (RAAN - Right Ascension of Ascending Node)
        double x = xInc * Math.cos(initLonRad) - yInc * Math.sin(initLonRad);
        double y = xInc * Math.sin(initLonRad) + yInc * Math.cos(initLonRad);
        double z = zInc;

        return new double[]{x, y, z};
    }
}
