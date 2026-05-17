package com.planetapp.db;

import com.planetapp.model.Planet;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object cho bảng planets
 */
public class PlanetDAO {
    private final DatabaseManager db = DatabaseManager.getInstance();

    public List<Planet> findAll() throws SQLException {
        List<Planet> list = new ArrayList<>();
        try (ResultSet rs = db.query("SELECT * FROM planets ORDER BY id")) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public Planet findById(int id) throws SQLException {
        try (ResultSet rs = db.query("SELECT * FROM planets WHERE id = ?", id)) {
            if (rs.next()) return map(rs);
        }
        return null;
    }

    public Planet findByName(String name) throws SQLException {
        try (ResultSet rs = db.query("SELECT * FROM planets WHERE name = ?", name)) {
            if (rs.next()) return map(rs);
        }
        return null;
    }

    private Planet map(ResultSet rs) throws SQLException {
        return new Planet(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getDouble("radius_km"),
                rs.getDouble("mass_kg"),
                rs.getDouble("gravitational_param"),
                rs.getString("texture_file"),
                rs.getString("color_hex")
        );
    }
}
