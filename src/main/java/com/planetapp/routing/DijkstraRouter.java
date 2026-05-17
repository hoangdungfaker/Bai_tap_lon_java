package com.planetapp.routing;

import com.planetapp.model.GroundStation;
import com.planetapp.model.Planet;
import com.planetapp.model.RoutingResult;
import com.planetapp.model.Satellite;
import com.planetapp.physics.CoordinateConverter;
import com.planetapp.physics.OrbitalMechanics;

import java.util.*;

/**
 * Thuật toán Dijkstra để định tuyến tín hiệu từ trạm A đến trạm B
 * qua mạng lưới vệ tinh liên lạc.
 *
 * Mô hình đồ thị:
 *   - Node: ground stations (nguồn/đích) + communication satellites
 *   - Edge: line-of-sight giữa hai node
 *   - Trọng số: khoảng cách Euclidean (km)
 */
public class DijkstraRouter {
    private final Planet planet;
    private final VisibilityChecker visibility;

    // Loại node trong đồ thị
    public enum NodeType { GROUND_STATION, SATELLITE }

    public static class GraphNode {
        public final String id;
        public final String name;
        public final NodeType type;
        public final double x, y, z;
        public Object data; // Satellite hoặc GroundStation object

        public GraphNode(String id, String name, NodeType type,
                         double x, double y, double z, Object data) {
            this.id = id;
            this.name = name;
            this.type = type;
            this.x = x; this.y = y; this.z = z;
            this.data = data;
        }
    }

    public DijkstraRouter(Planet planet) {
        this.planet = planet;
        this.visibility = new VisibilityChecker(planet.getRadiusKm());
    }

    /**
     * Thực hiện định tuyến Dijkstra từ trạm nguồn đến trạm đích
     *
     * @param source     Trạm mặt đất nguồn (A)
     * @param dest       Trạm mặt đất đích (B)
     * @param satellites Danh sách vệ tinh liên lạc (đã có tọa độ 3D cập nhật)
     * @param allStations Tất cả trạm mặt đất (để tính 3D position)
     * @return RoutingResult chứa đường đi và các thông số
     */
    public RoutingResult route(GroundStation source, GroundStation dest,
                                List<Satellite> satellites, List<GroundStation> allStations) {
        // Cập nhật tọa độ 3D cho trạm mặt đất
        updateStationPositions(allStations);
        updateStationPositions(List.of(source, dest));

        // Xây dựng danh sách node
        Map<String, GraphNode> nodes = new LinkedHashMap<>();

        // Thêm các trạm mặt đất
        for (GroundStation gs : allStations) {
            String id = "GS_" + gs.getId();
            nodes.put(id, new GraphNode(id, gs.getName(), NodeType.GROUND_STATION,
                    gs.getX(), gs.getY(), gs.getZ(), gs));
        }
        // Thêm trạm nguồn/đích nếu chưa có
        String srcId = "GS_" + source.getId();
        String dstId = "GS_" + dest.getId();
        if (!nodes.containsKey(srcId)) {
            nodes.put(srcId, new GraphNode(srcId, source.getName(), NodeType.GROUND_STATION,
                    source.getX(), source.getY(), source.getZ(), source));
        }
        if (!nodes.containsKey(dstId)) {
            nodes.put(dstId, new GraphNode(dstId, dest.getName(), NodeType.GROUND_STATION,
                    dest.getX(), dest.getY(), dest.getZ(), dest));
        }

        // Thêm vệ tinh liên lạc
        List<Satellite> commSats = satellites.stream()
                .filter(Satellite::isCommunicationSat).toList();
        for (Satellite sat : commSats) {
            String id = "SAT_" + sat.getId();
            nodes.put(id, new GraphNode(id, sat.getName(), NodeType.SATELLITE,
                    sat.getX(), sat.getY(), sat.getZ(), sat));
        }

        // ---- Dijkstra ----
        Map<String, Double> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();
        PriorityQueue<String> pq = new PriorityQueue<>(
                Comparator.comparingDouble(id -> dist.getOrDefault(id, Double.MAX_VALUE)));

        for (String id : nodes.keySet()) {
            dist.put(id, Double.MAX_VALUE);
        }
        dist.put(srcId, 0.0);
        pq.add(srcId);

        while (!pq.isEmpty()) {
            String currentId = pq.poll();
            GraphNode current = nodes.get(currentId);
            double currentDist = dist.get(currentId);

            if (currentId.equals(dstId)) break;

            for (Map.Entry<String, GraphNode> entry : nodes.entrySet()) {
                String neighborId = entry.getKey();
                if (neighborId.equals(currentId)) continue;
                GraphNode neighbor = entry.getValue();

                // Kiểm tra tầm nhìn thẳng
                boolean canSee = visibility.hasLineOfSight(
                        current.x, current.y, current.z,
                        neighbor.x, neighbor.y, neighbor.z);

                if (canSee) {
                    double edgeDist = CoordinateConverter.distanceKm(
                            current.x, current.y, current.z,
                            neighbor.x, neighbor.y, neighbor.z);
                    double newDist = currentDist + edgeDist;

                    if (newDist < dist.getOrDefault(neighborId, Double.MAX_VALUE)) {
                        dist.put(neighborId, newDist);
                        prev.put(neighborId, currentId);
                        pq.remove(neighborId);
                        pq.add(neighborId);
                    }
                }
            }
        }

        // ---- Xây dựng kết quả ----
        RoutingResult result = new RoutingResult();
        result.setSourceStationId(source.getId());
        result.setDestStationId(dest.getId());
        result.setSourceName(source.getName());
        result.setDestName(dest.getName());
        result.setSatelliteCount(commSats.size());

        if (dist.get(dstId) == Double.MAX_VALUE) {
            // Không tìm được đường
            result.setSuccess(false);
            result.setTotalHops(0);
            result.setTotalDistanceKm(0);
            result.setEstimatedLatencyMs(0);
            result.setPathNodes(List.of("Không có đường kết nối!"));
            return result;
        }

        // Truy vết đường đi
        List<String> path = new ArrayList<>();
        String cur = dstId;
        while (cur != null) {
            path.add(0, nodes.get(cur).name);
            cur = prev.get(cur);
        }

        double totalDist = dist.get(dstId);
        int hops = path.size() - 2; // Không tính source và dest

        result.setSuccess(true);
        result.setPathNodes(path);
        result.setTotalHops(Math.max(0, hops));
        result.setTotalDistanceKm(totalDist);
        result.setEstimatedLatencyMs(OrbitalMechanics.calculateLightLatency(totalDist));

        return result;
    }

    /**
     * Cập nhật tọa độ 3D cho danh sách trạm mặt đất
     */
    private void updateStationPositions(List<GroundStation> stations) {
        for (GroundStation gs : stations) {
            double[] xyz = CoordinateConverter.geographicToCartesian(
                    gs.getLatitude(), gs.getLongitude(), 0, planet.getRadiusKm());
            gs.setX(xyz[0]);
            gs.setY(xyz[1]);
            gs.setZ(xyz[2]);
        }
    }

    /**
     * Lấy danh sách tất cả các edge có thể nhìn thấy (để vẽ lên 3D)
     * @return List<double[]> mỗi phần tử là [x1,y1,z1,x2,y2,z2]
     */
    public List<double[]> getVisibleEdges(List<Satellite> satellites,
                                           List<GroundStation> stations) {
        updateStationPositions(stations);
        List<double[]> edges = new ArrayList<>();
        List<Satellite> commSats = satellites.stream()
                .filter(Satellite::isCommunicationSat).toList();

        // Satellite - Satellite edges
        for (int i = 0; i < commSats.size(); i++) {
            for (int j = i + 1; j < commSats.size(); j++) {
                Satellite s1 = commSats.get(i), s2 = commSats.get(j);
                if (visibility.canCommunicate(s1, s2)) {
                    edges.add(new double[]{s1.getX(), s1.getY(), s1.getZ(),
                                           s2.getX(), s2.getY(), s2.getZ()});
                }
            }
        }
        // Satellite - Ground station edges
        for (Satellite sat : commSats) {
            for (GroundStation gs : stations) {
                if (visibility.canSeeGroundStation(sat, gs.getX(), gs.getY(), gs.getZ())) {
                    edges.add(new double[]{sat.getX(), sat.getY(), sat.getZ(),
                                           gs.getX(), gs.getY(), gs.getZ()});
                }
            }
        }
        return edges;
    }
}
