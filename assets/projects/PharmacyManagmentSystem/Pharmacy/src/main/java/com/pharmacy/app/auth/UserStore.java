package com.pharmacy.app.auth;

import com.pharmacy.app.UserRole;
import com.pharmacy.app.db.DatabaseManager;
import com.pharmacy.app.model.MedicineStore;
import com.pharmacy.app.model.Purchase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;

public final class UserStore {
    private static final Map<String, User> MEMORY_USERS = new LinkedHashMap<>();

    static {
        DatabaseManager.initialize(MedicineStore.defaultMedicines());
        if (!DatabaseManager.isDatabaseAvailable()) {
            seedDefaults();
        }
    }

    private UserStore() {
    }

    public static boolean authenticate(String email, String password, UserRole role) {
        User user = getUser(email);
        return user != null && user.getRole() == role && user.matchesPassword(password);
    }

    public static boolean userExists(String email) {
        String normalizedEmail = normalizeEmail(email);
        if (!DatabaseManager.isDatabaseAvailable()) {
            return MEMORY_USERS.containsKey(normalizedEmail);
        }
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT 1 FROM users WHERE email = ?")) {
            statement.setString(1, normalizedEmail);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Unable to check whether the user exists.", exception);
        }
    }

    public static void addUser(User user) {
        if (!DatabaseManager.isDatabaseAvailable()) {
            MEMORY_USERS.put(normalizeEmail(user.getEmail()), copyUser(user));
            return;
        }
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO users (email, username, password_hash, role) VALUES (?, ?, ?, ?)")) {
            statement.setString(1, normalizeEmail(user.getEmail()));
            statement.setString(2, user.getUsername());
            statement.setString(3, user.getPasswordHash());
            statement.setString(4, user.getRole().name());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new RuntimeException("Unable to add the user to MySQL.", exception);
        }
    }

    public static void updateUser(String previousEmail, User user) {
        if (!DatabaseManager.isDatabaseAvailable()) {
            MEMORY_USERS.remove(normalizeEmail(previousEmail));
            MEMORY_USERS.put(normalizeEmail(user.getEmail()), copyUser(user));
            return;
        }
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE users SET email = ?, username = ?, password_hash = ?, role = ? WHERE email = ?")) {
            statement.setString(1, normalizeEmail(user.getEmail()));
            statement.setString(2, user.getUsername());
            statement.setString(3, user.getPasswordHash());
            statement.setString(4, user.getRole().name());
            statement.setString(5, normalizeEmail(previousEmail));
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new RuntimeException("Unable to update the user in MySQL.", exception);
        }
    }

    public static void removeUser(String email) {
        if (!DatabaseManager.isDatabaseAvailable()) {
            MEMORY_USERS.remove(normalizeEmail(email));
            return;
        }
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM users WHERE email = ?")) {
            statement.setString(1, normalizeEmail(email));
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new RuntimeException("Unable to delete the user from MySQL.", exception);
        }
    }

    public static User getUser(String email) {
        if (!DatabaseManager.isDatabaseAvailable()) {
            User user = MEMORY_USERS.get(normalizeEmail(email));
            return user == null ? null : copyUser(user);
        }
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT email, username, password_hash, role FROM users WHERE email = ?")) {
            statement.setString(1, normalizeEmail(email));
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return mapUser(connection, resultSet);
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Unable to load the user from MySQL.", exception);
        }
    }

    public static Collection<User> getAllUsers() {
        if (!DatabaseManager.isDatabaseAvailable()) {
            return MEMORY_USERS.values().stream()
                    .map(UserStore::copyUser)
                    .sorted(Comparator.comparing(User::getUsername, String.CASE_INSENSITIVE_ORDER))
                    .toList();
        }
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT email, username, password_hash, role FROM users");
             ResultSet resultSet = statement.executeQuery()) {
            Collection<User> users = new ArrayList<>();
            while (resultSet.next()) {
                users.add(mapUser(connection, resultSet));
            }
            return users.stream()
                    .sorted(Comparator.comparing(User::getUsername, String.CASE_INSENSITIVE_ORDER))
                    .toList();
        } catch (SQLException exception) {
            throw new RuntimeException("Unable to load users from MySQL.", exception);
        }
    }

    public static void addPurchase(User user, Purchase purchase) {
        user.addPurchase(purchase);
        if (!DatabaseManager.isDatabaseAvailable()) {
            User storedUser = MEMORY_USERS.get(normalizeEmail(user.getEmail()));
            if (storedUser != null) {
                storedUser.addPurchase(purchase);
            }
            return;
        }
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO purchases (user_email, medicine_name, quantity, total_price, purchased_at) VALUES (?, ?, ?, ?, ?)")) {
            statement.setString(1, normalizeEmail(user.getEmail()));
            statement.setString(2, purchase.getMedicineName());
            statement.setInt(3, purchase.getQuantity());
            statement.setDouble(4, purchase.getTotalPrice());
            statement.setTimestamp(5, Timestamp.valueOf(purchase.getDateTime()));
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new RuntimeException("Unable to save the purchase in MySQL.", exception);
        }
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private static User copyUser(User user) {
        User copy = User.fromStoredHash(
                user.getUsername(),
                user.getPasswordHash(),
                user.getEmail(),
                user.getRole());
        copy.getPurchaseHistory().addAll(new ArrayList<>(user.getPurchaseHistory()));
        return copy;
    }

    private static User mapUser(Connection connection, ResultSet resultSet) throws SQLException {
        User user = User.fromStoredHash(
                resultSet.getString("username"),
                resultSet.getString("password_hash"),
                resultSet.getString("email"),
                UserRole.valueOf(resultSet.getString("role")));
        user.getPurchaseHistory().addAll(loadPurchases(connection, user.getEmail()));
        return user;
    }

    private static Collection<Purchase> loadPurchases(Connection connection, String email) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT medicine_name, quantity, total_price, purchased_at FROM purchases WHERE user_email = ? ORDER BY purchased_at DESC")) {
            statement.setString(1, normalizeEmail(email));
            try (ResultSet resultSet = statement.executeQuery()) {
                Collection<Purchase> purchases = new ArrayList<>();
                while (resultSet.next()) {
                    purchases.add(new Purchase(
                            resultSet.getString("medicine_name"),
                            resultSet.getInt("quantity"),
                            resultSet.getDouble("total_price"),
                            resultSet.getTimestamp("purchased_at").toLocalDateTime()));
                }
                return purchases;
            }
        }
    }

    private static void seedDefaults() {
        User admin = new User("admin", "Admin@123", "admin@pharmacy.com", UserRole.ADMIN);
        MEMORY_USERS.put(normalizeEmail(admin.getEmail()), admin);
    }
}
