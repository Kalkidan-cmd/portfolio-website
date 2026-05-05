package com.pharmacy.app.db;

import com.pharmacy.app.auth.User;
import com.pharmacy.app.model.Medicine;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

final class DatabaseSeeder {
    private DatabaseSeeder() {
    }

    static void seedUsers(List<User> users) {
        try (Connection connection = DatabaseManager.getConnection()) {
            if (!tableIsEmpty(connection, "users")) {
                return;
            }

            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO users (email, username, password_hash, role) VALUES (?, ?, ?, ?)")) {
                for (User user : users) {
                    statement.setString(1, user.getEmail().trim().toLowerCase());
                    statement.setString(2, user.getUsername());
                    statement.setString(3, user.getPasswordHash());
                    statement.setString(4, user.getRole().name());
                    statement.addBatch();
                }
                statement.executeBatch();
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Unable to seed default users.", exception);
        }
    }

    static void seedMedicines(List<Medicine> medicines) {
        try (Connection connection = DatabaseManager.getConnection()) {
            if (!tableIsEmpty(connection, "medicines")) {
                return;
            }

            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO medicines (name, gram, description, price, stock) VALUES (?, ?, ?, ?, ?)")) {
                for (Medicine medicine : medicines) {
                    statement.setString(1, medicine.getName());
                    statement.setString(2, medicine.getGram());
                    statement.setString(3, medicine.getDescription());
                    statement.setDouble(4, medicine.getPrice());
                    statement.setInt(5, medicine.getStock());
                    statement.addBatch();
                }
                statement.executeBatch();
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Unable to seed default medicines.", exception);
        }
    }

    private static boolean tableIsEmpty(Connection connection, String tableName) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM " + tableName);
             ResultSet resultSet = statement.executeQuery()) {
            resultSet.next();
            return resultSet.getInt(1) == 0;
        }
    }
}
