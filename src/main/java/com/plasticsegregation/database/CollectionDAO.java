 package com.plasticsegregation.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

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
}
