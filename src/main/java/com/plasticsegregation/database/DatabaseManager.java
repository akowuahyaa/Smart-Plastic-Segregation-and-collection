package com.plasticsegregation.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private static final String URL = "jdbc:sqlite:plastic.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void init() {
        String sql = "CREATE TABLE IF NOT EXISTS plastic_items ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "type TEXT NOT NULL, "
                + "weight_kg REAL NOT NULL, "
                + "bin TEXT NOT NULL)";
        try (Connection c = getConnection(); Statement s = c.createStatement()) {
            s.execute(sql);
            String collectionSql = "CREATE TABLE IF NOT EXISTS collection_records ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "participant_name TEXT NOT NULL, "
                    + "weight_kg REAL NOT NULL, "
                    + "reward TEXT NOT NULL, "
                    + "collection_date TEXT NOT NULL)";

            s.execute(collectionSql);
        } catch (SQLException e) {
            throw new RuntimeException("Could not initialise database: " + e.getMessage(), e);
        }
    }
}