package com.plasticsegregation.database;

import com.plasticsegregation.model.PlasticItem;
import com.plasticsegregation.model.PlasticType;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PlasticItemDAO {

    public void save(PlasticItem item) {
        String sql = "INSERT INTO plastic_items (name, type, weight_kg, bin) VALUES (?, ?, ?, ?)";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, item.getName());
            ps.setString(2, item.getType().name());
            ps.setDouble(3, item.getWeightKg());
            ps.setString(4, item.getBin());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not save item: " + e.getMessage(), e);
        }
    }
    public List<PlasticItem> findAll() {
        String sql = "SELECT id, name, type, weight_kg FROM plastic_items ORDER BY id DESC";
        List<PlasticItem> items = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                items.add(new PlasticItem(
                        rs.getInt("id"),
                        rs.getString("name"),
                        PlasticType.valueOf(rs.getString("type")),
                        rs.getDouble("weight_kg")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load history: " + e.getMessage(), e);
        }
        return items;
    }
     public Map<String, Double> totalWeightPerBin() {
        String sql = "SELECT bin, SUM(weight_kg) AS total FROM plastic_items GROUP BY bin ORDER BY bin";
        Map<String, Double> totals = new LinkedHashMap<>();
        try (Connection c = DatabaseManager.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                totals.put(rs.getString("bin"), rs.getDouble("total"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load totals: " + e.getMessage(), e);
        }
        return totals;
    }
    public void deleteById(int id) {
        String sql = "DELETE FROM plastic_items WHERE id = ?";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not delete item: " + e.getMessage(), e);
        }
    }

    public void deleteAll() {
        try (Connection c = DatabaseManager.getConnection();
             Statement s = c.createStatement()) {
            s.executeUpdate("DELETE FROM plastic_items");
        } catch (SQLException e) {
            throw new RuntimeException("Could not clear history: " + e.getMessage(), e);
        }
    }
}