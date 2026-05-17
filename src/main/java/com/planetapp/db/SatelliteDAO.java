package com.planetapp.db;

import com.planetapp.model.Satellite;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object cho bảng satellites
 */
public class SatelliteDAO {
    private final DatabaseManager db = DatabaseManager.getInstance();

    public List<Satellite> findByPlanet(int planetId) throws SQLException {
        List<Satellite> list = new ArrayList<>();
        try (ResultSet rs = db.query(
                "SELECT * FROM satellites WHERE planet_id = ? ORDER BY id", planetId)) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public List<Satellite> findAll() throws SQLException {
        List<Satellite> list = new ArrayList<>();
        try (ResultSet rs = db.query("SELECT * FROM satellites ORDER BY id")) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public Satellite findById(int id) throws SQLException {
        try (ResultSet rs = db.query("SELECT * FROM satellites WHERE id = ?", id)) {
            if (rs.next()) return map(rs);
        }
        return null;
    }

    public long insert(Satellite s) throws SQLException {
        return db.insert(
                "INSERT INTO satellites (planet_id, name, init_latitude, init_longitude, " +
                "altitude_km, orbital_velocity, orbital_period, orbital_inclination, " +
                "is_communication_sat, color_hex) VALUES (?,?,?,?,?,?,?,?,?,?)",
                s.getPlanetId(), s.getName(), s.getInitLatitude(), s.getInitLongitude(),
                s.getAltitudeKm(), s.getOrbitalVelocity(), s.getOrbitalPeriod(),
                s.getOrbitalInclination(), s.isCommunicationSat() ? 1 : 0,
                s.getColorHex()
        );
    }

    public int update(Satellite s) throws SQLException {
        return db.update(
                "UPDATE satellites SET name=?, init_latitude=?, init_longitude=?, " +
                "altitude_km=?, orbital_velocity=?, orbital_period=?, orbital_inclination=?, " +
                "is_communication_sat=?, color_hex=? WHERE id=?",
                s.getName(), s.getInitLatitude(), s.getInitLongitude(),
                s.getAltitudeKm(), s.getOrbitalVelocity(), s.getOrbitalPeriod(),
                s.getOrbitalInclination(), s.isCommunicationSat() ? 1 : 0,
                s.getColorHex(), s.getId()
        );
    }

    public int delete(int id) throws SQLException {
        return db.update("DELETE FROM satellites WHERE id = ?", id);
    }

    public int countByPlanet(int planetId) throws SQLException {
        try (ResultSet rs = db.query(
                "SELECT COUNT(*) as cnt FROM satellites WHERE planet_id = ?", planetId)) {
            if (rs.next()) return rs.getInt("cnt");
        }
        return 0;
    }

    private Satellite map(ResultSet rs) throws SQLException {
        Satellite s = new Satellite();
        s.setId(rs.getInt("id"));
        s.setPlanetId(rs.getInt("planet_id"));
        s.setName(rs.getString("name"));
        s.setInitLatitude(rs.getDouble("init_latitude"));
        s.setInitLongitude(rs.getDouble("init_longitude"));
        s.setAltitudeKm(rs.getDouble("altitude_km"));
        s.setOrbitalVelocity(rs.getDouble("orbital_velocity"));
        s.setOrbitalPeriod(rs.getDouble("orbital_period"));
        s.setOrbitalInclination(rs.getDouble("orbital_inclination"));
        s.setCommunicationSat(rs.getInt("is_communication_sat") == 1);
        s.setColorHex(rs.getString("color_hex"));
        s.setCreatedAt(rs.getString("created_at"));
        // Set initial phase from init_latitude
        s.setCurrentPhase(Math.toRadians(s.getInitLatitude()));
        return s;
    }
}
