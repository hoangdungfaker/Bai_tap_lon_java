package com.planetapp.physics;

import com.planetapp.model.Planet;
import com.planetapp.model.Satellite;

/**
 * Tính toán cơ học quỹ đạo (Orbital Mechanics)
 *
 * Công thức cơ bản:
 *   Vận tốc quỹ đạo tròn:  v = sqrt(GM / r)
 *   Chu kỳ quỹ đạo:         T = 2*PI*r / v  =  2*PI * sqrt(r^3 / GM)
 *
 * Trong đó:
 *   GM  = gravitational parameter (m^3/s^2)
 *   r   = bán kính quỹ đạo = bán kính hành tinh + độ cao (mét)
 */
public class OrbitalMechanics {

    // Hằng số vật lý
    public static final double G = 6.674e-11;           // N*m^2/kg^2
    public static final double SPEED_OF_LIGHT = 299792.458; // km/s

    /**
     * Tính vận tốc quỹ đạo tròn (m/s)
     * @param planet     Hành tinh
     * @param altitudeKm Độ cao quỹ đạo (km)
     * @return Vận tốc quỹ đạo (m/s)
     */
    public static double calculateOrbitalVelocity(Planet planet, double altitudeKm) {
        double r = (planet.getRadiusKm() + altitudeKm) * 1000.0; // km -> m
        double GM = planet.getGravitationalParam();               // m^3/s^2
        return Math.sqrt(GM / r);
    }

    /**
     * Tính chu kỳ quỹ đạo (giây)
     * @param planet     Hành tinh
     * @param altitudeKm Độ cao quỹ đạo (km)
     * @return Chu kỳ (giây)
     */
    public static double calculateOrbitalPeriod(Planet planet, double altitudeKm) {
        double r = (planet.getRadiusKm() + altitudeKm) * 1000.0; // m
        double GM = planet.getGravitationalParam();
        return 2.0 * Math.PI * Math.sqrt(Math.pow(r, 3) / GM);
    }

    /**
     * Tính tốc độ góc quỹ đạo (rad/s)
     * @param period Chu kỳ (giây)
     */
    public static double calculateAngularVelocity(double period) {
        return 2.0 * Math.PI / period;
    }

    /**
     * Cập nhật các thông số quỹ đạo cho vệ tinh dựa trên hành tinh và độ cao
     */
    public static void computeAndSetOrbitalParams(Satellite satellite, Planet planet) {
        double v = calculateOrbitalVelocity(planet, satellite.getAltitudeKm());
        double T = calculateOrbitalPeriod(planet, satellite.getAltitudeKm());
        satellite.setOrbitalVelocity(v);
        satellite.setOrbitalPeriod(T);
    }

    /**
     * Kiểm tra vệ tinh địa tĩnh (geostationary) - chu kỳ ~24h với Trái Đất
     * @param period Chu kỳ (giây)
     * @return true nếu là GEO (±1 giờ so với 24h)
     */
    public static boolean isGeostationary(double period) {
        double geo = 86400.0; // 24 * 3600
        return Math.abs(period - geo) < 3600.0;
    }

    /**
     * Tính độ cao quỹ đạo địa tĩnh (km) cho một hành tinh
     * Từ T = 2*PI*sqrt(r^3/GM) => r = (GM*(T/2PI)^2)^(1/3)
     * @param planet  Hành tinh
     * @param periodS Chu kỳ mong muốn (giây)
     * @return Độ cao quỹ đạo (km)
     */
    public static double calculateAltitudeForPeriod(Planet planet, double periodS) {
        double GM = planet.getGravitationalParam();
        double r = Math.pow(GM * Math.pow(periodS / (2.0 * Math.PI), 2), 1.0 / 3.0); // m
        return r / 1000.0 - planet.getRadiusKm(); // km
    }

    /**
     * Định dạng chu kỳ thành chuỗi dễ đọc (hh:mm:ss)
     */
    public static String formatPeriod(double periodSeconds) {
        int h = (int) (periodSeconds / 3600);
        int m = (int) ((periodSeconds % 3600) / 60);
        int s = (int) (periodSeconds % 60);
        return String.format("%02d:%02d:%02d", h, m, s);
    }

    /**
     * Tính độ trễ ánh sáng giữa hai điểm (ms)
     * @param distanceKm Khoảng cách (km)
     * @return Độ trễ (ms)
     */
    public static double calculateLightLatency(double distanceKm) {
        return (distanceKm / SPEED_OF_LIGHT) * 1000.0;
    }
}
