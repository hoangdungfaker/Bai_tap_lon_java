package com.planetapp.db;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.*;
import java.util.stream.Collectors;

/**
 * Quản lý kết nối SQLite database
 * Singleton pattern
 */
public class DatabaseManager {
    private static DatabaseManager instance;
    private Connection connection;

    private static final String DB_FILE = "planet_satellite.db";
    private static final String DB_URL = "jdbc:sqlite:" + DB_FILE;

    private DatabaseManager() {}

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /**
     * Khởi tạo database: tạo kết nối và chạy schema.sql nếu chưa có
     */
    public void initialize() throws Exception {
        // Load SQLite JDBC driver
        Class.forName("org.sqlite.JDBC");

        connection = DriverManager.getConnection(DB_URL);
        connection.setAutoCommit(true);

        // Bật foreign keys
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }

        // Chạy schema SQL
        runSchema();

        System.out.println("[DB] Database initialized: " + DB_FILE);
    }

    /**
     * Đọc và thực thi schema.sql từ resources
     * Lọc bỏ comment lines trước khi split
     */
    private void runSchema() throws Exception {
        InputStream is = getClass().getResourceAsStream("/database/schema.sql");
        if (is == null) {
            throw new RuntimeException("Cannot find schema.sql in resources");
        }

        // Đọc từng dòng, bỏ qua comment
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (!trimmed.startsWith("--") && !trimmed.isEmpty()) {
                    sb.append(trimmed).append(" ");
                }
            }
        }

        // Tách và thực thi từng statement
        String[] statements = sb.toString().split(";");
        try (Statement stmt = connection.createStatement()) {
            for (String s : statements) {
                String trimmed = s.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }
        }
    }

    public Connection getConnection() {
        return connection;
    }

    /**
     * Lấy PreparedStatement tiện dụng
     */
    public PreparedStatement prepareStatement(String sql) throws SQLException {
        return connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
    }

    /**
     * Thực thi query trả về ResultSet
     */
    public ResultSet query(String sql, Object... params) throws SQLException {
        PreparedStatement ps = connection.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
        return ps.executeQuery();
    }

    /**
     * Thực thi update/insert/delete, trả về số rows affected
     */
    public int update(String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            return ps.executeUpdate();
        }
    }

    /**
     * Thực thi insert, trả về generated key
     */
    public long insert(String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        return -1;
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
