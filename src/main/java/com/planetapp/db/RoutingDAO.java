package com.planetapp.db;

import com.planetapp.model.RoutingResult;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object cho bảng routing_results
 */
public class RoutingDAO {
    private final DatabaseManager db = DatabaseManager.getInstance();
    private final Gson gson = new Gson();

    public long insert(RoutingResult r) throws SQLException {
        String pathJson = r.getPathNodes() != null ? gson.toJson(r.getPathNodes()) : "[]";
        return db.insert(
                "INSERT INTO routing_results (source_station_id, dest_station_id, source_name, dest_name, " +
                "satellite_count, path_json, total_hops, total_distance_km, estimated_latency_ms, success) " +
                "VALUES (?,?,?,?,?,?,?,?,?,?)",
                r.getSourceStationId(), r.getDestStationId(),
                r.getSourceName(), r.getDestName(),
                r.getSatelliteCount(), pathJson,
                r.getTotalHops(), r.getTotalDistanceKm(),
                r.getEstimatedLatencyMs(), r.isSuccess() ? 1 : 0
        );
    }

    public List<RoutingResult> findAll() throws SQLException {
        List<RoutingResult> list = new ArrayList<>();
        try (ResultSet rs = db.query(
                "SELECT * FROM routing_results ORDER BY timestamp DESC")) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public List<RoutingResult> findBySourceDest(String srcName, String dstName) throws SQLException {
        List<RoutingResult> list = new ArrayList<>();
        try (ResultSet rs = db.query(
                "SELECT * FROM routing_results WHERE source_name=? AND dest_name=? ORDER BY satellite_count",
                srcName, dstName)) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public int deleteAll() throws SQLException {
        return db.update("DELETE FROM routing_results");
    }

    private RoutingResult map(ResultSet rs) throws SQLException {
        RoutingResult r = new RoutingResult();
        r.setId(rs.getInt("id"));
        r.setSourceStationId(rs.getInt("source_station_id"));
        r.setDestStationId(rs.getInt("dest_station_id"));
        r.setSourceName(rs.getString("source_name"));
        r.setDestName(rs.getString("dest_name"));
        r.setSatelliteCount(rs.getInt("satellite_count"));
        r.setPathJson(rs.getString("path_json"));
        r.setTotalHops(rs.getInt("total_hops"));
        r.setTotalDistanceKm(rs.getDouble("total_distance_km"));
        r.setEstimatedLatencyMs(rs.getDouble("estimated_latency_ms"));
        r.setSuccess(rs.getInt("success") == 1);
        r.setTimestamp(rs.getString("timestamp"));

        // Parse JSON path
        if (r.getPathJson() != null && !r.getPathJson().isEmpty()) {
            Type listType = new TypeToken<List<String>>(){}.getType();
            r.setPathNodes(gson.fromJson(r.getPathJson(), listType));
        }
        return r;
    }
}
