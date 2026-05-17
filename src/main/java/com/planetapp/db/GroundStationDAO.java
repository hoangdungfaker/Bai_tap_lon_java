package com.planetapp.db;

import com.planetapp.model.GroundStation;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object cho bảng ground_stations
 */
public class GroundStationDAO {
    private final DatabaseManager db = DatabaseManager.getInstance();

    public List<GroundStation> findByPlanet(int planetId) throws SQLException {
        List<GroundStation> list = new ArrayList<>();
        try (ResultSet rs = db.query(
                "SELECT * FROM ground_stations WHERE planet_id = ? ORDER BY id", planetId)) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public GroundStation findById(int id) throws SQLException {
        try (ResultSet rs = db.query("SELECT * FROM ground_stations WHERE id = ?", id)) {
            if (rs.next()) return map(rs);
        }
        return null;
    }

    public long insert(GroundStation gs) throws SQLException {
        return db.insert(
                "INSERT INTO ground_stations (planet_id, name, latitude, longitude, color_hex) VALUES (?,?,?,?,?)",
                gs.getPlanetId(), gs.getName(), gs.getLatitude(), gs.getLongitude(), gs.getColorHex()
        );
    }

    public int update(GroundStation gs) throws SQLException {
        return db.update(
                "UPDATE ground_stations SET name=?, latitude=?, longitude=?, color_hex=? WHERE id=?",
                gs.getName(), gs.getLatitude(), gs.getLongitude(), gs.getColorHex(), gs.getId()
        );
    }

    public int delete(int id) throws SQLException {
        return db.update("DELETE FROM ground_stations WHERE id = ?", id);
    }

    private GroundStation map(ResultSet rs) throws SQLException {
        GroundStation gs = new GroundStation();
        gs.setId(rs.getInt("id"));
        gs.setPlanetId(rs.getInt("planet_id"));
        gs.setName(rs.getString("name"));
        gs.setLatitude(rs.getDouble("latitude"));
        gs.setLongitude(rs.getDouble("longitude"));
        gs.setColorHex(rs.getString("color_hex"));
        gs.setCreatedAt(rs.getString("created_at"));
        return gs;
    }
}
