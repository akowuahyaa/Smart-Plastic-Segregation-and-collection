 package com.plasticsegregation.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CollectionDAO {

    public void saveCollection(
            String participantName,
            double weight,
            String reward) {

        String sql = "INSERT INTO collection_records "
                + "(participant_name, weight_kg, reward, collection_date) "
                + "VALUES (?, ?, ?, ?)";

        String date = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, participantName);
            statement.setDouble(2, weight);
            statement.setString(3, reward);
            statement.setString(4, date);

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Could not save collection: " + e.getMessage(), e);
        }
    }
        public List<String[]> findAllCollections() {

        List<String[]> collections = new ArrayList<>();

        String sql = "SELECT * FROM collection_records ORDER BY id DESC";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                String[] record = {
                        resultSet.getString("participant_name"),
                        String.valueOf(resultSet.getDouble("weight_kg")),
                        resultSet.getString("reward"),
                        resultSet.getString("collection_date"),
                        String.valueOf(resultSet.getInt("id"))
                };
                collections.add(record);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Could not retrieve collections: " + e.getMessage(), e);
        }

        return collections;
    }
    public void deleteCollection(int id) {

        String sql = "DELETE FROM collection_records WHERE id = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Could not delete collection: " + e.getMessage(), e);
        }
    }

}
