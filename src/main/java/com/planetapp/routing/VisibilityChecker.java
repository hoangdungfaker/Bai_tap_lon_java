package com.planetapp.routing;

import com.planetapp.model.Satellite;
import com.planetapp.physics.CoordinateConverter;

/**
 * Kiểm tra tầm nhìn thẳng (Line-of-Sight) giữa hai vệ tinh
 * hoặc giữa vệ tinh và trạm mặt đất.
 *
 * Hai điểm có thể nhìn thấy nhau nếu đoạn thẳng nối chúng
 * không bị hành tinh che khuất (không cắt qua hình cầu hành tinh).
 *
 * Kiểm tra: Tìm điểm gần nhất trên đoạn thẳng với tâm hành tinh,
 * nếu khoảng cách đó >= bán kính hành tinh thì có tầm nhìn.
 */
public class VisibilityChecker {
    private final double planetRadiusKm;

    public VisibilityChecker(double planetRadiusKm) {
        this.planetRadiusKm = planetRadiusKm;
    }

    /**
     * Kiểm tra tầm nhìn giữa điểm P1 và P2 (tọa độ Cartesian km)
     * @param x1,y1,z1 Tọa độ điểm 1
     * @param x2,y2,z2 Tọa độ điểm 2
     * @return true nếu P1 và P2 có thể nhìn thấy nhau
     */
    public boolean hasLineOfSight(double x1, double y1, double z1,
                                   double x2, double y2, double z2) {
        // Vector từ P1 đến P2
        double dx = x2 - x1;
        double dy = y2 - y1;
        double dz = z2 - z1;

        // Chiều dài đoạn thẳng bình phương
        double lenSq = dx * dx + dy * dy + dz * dz;
        if (lenSq < 1e-10) return true; // Cùng điểm

        // Tham số t của điểm gần nhất trên đoạn P1P2 với gốc tọa độ
        double t = -(x1 * dx + y1 * dy + z1 * dz) / lenSq;

        // Clamp t vào [0, 1] (chỉ xét trong đoạn thẳng)
        t = Math.max(0.0, Math.min(1.0, t));

        // Điểm gần nhất
        double cx = x1 + t * dx;
        double cy = y1 + t * dy;
        double cz = z1 + t * dz;

        // Khoảng cách từ điểm gần nhất đến tâm
        double dist = Math.sqrt(cx * cx + cy * cy + cz * cz);

        // Có tầm nhìn nếu không bị hành tinh chặn
        return dist >= planetRadiusKm;
    }

    /**
     * Kiểm tra hai vệ tinh có tầm nhìn thẳng không
     */
    public boolean canCommunicate(Satellite s1, Satellite s2) {
        return hasLineOfSight(
                s1.getX(), s1.getY(), s1.getZ(),
                s2.getX(), s2.getY(), s2.getZ()
        );
    }

    /**
     * Kiểm tra vệ tinh có thể nhìn thấy trạm mặt đất không
     */
    public boolean canSeeGroundStation(Satellite sat,
                                        double stationX, double stationY, double stationZ) {
        return hasLineOfSight(
                sat.getX(), sat.getY(), sat.getZ(),
                stationX, stationY, stationZ
        );
    }

    /**
     * Tính khoảng cách giữa hai vệ tinh (km)
     */
    public static double distance(Satellite s1, Satellite s2) {
        return CoordinateConverter.distanceKm(
                s1.getX(), s1.getY(), s1.getZ(),
                s2.getX(), s2.getY(), s2.getZ()
        );
    }
}
