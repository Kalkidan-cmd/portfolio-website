package com.pharmacy.app.db;

import com.pharmacy.app.UserRole;
import com.pharmacy.app.auth.User;
import com.pharmacy.app.model.Medicine;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Properties;

public final class DatabaseManager {
    private static final Properties FILE_PROPERTIES = loadProperties();
    private static final String DB_URL = resolveSetting(
            "pharmacy.db.url",
            "PHARMACY_DB_URL",
            "pharmacy.db.url",
            "jdbc:mysql://localhost:3306/pharmacy_center?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    private static final String DB_USER = resolveSetting(
            "pharmacy.db.user",
            "PHARMACY_DB_USER",
            "pharmacy.db.user",
            "root");
    private static final String DB_PASSWORD = resolveSetting(
            "pharmacy.db.password",
            "PHARMACY_DB_PASSWORD",
            "pharmacy.db.password",
            "");

    private static volatile boolean initialized;
    private static volatile boolean databaseAvailable = true;
    private static volatile String lastErrorMessage = "";

    private DatabaseManager() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    public static synchronized void initialize(List<Medicine> defaultMedicines) {
        if (initialized) {
            return;
        }

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            System.out.println("Database connected successfully: " + connection.getCatalog());

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS users (
                        email VARCHAR(255) PRIMARY KEY,
                        username VARCHAR(255) NOT NULL,
                        password_hash VARCHAR(512) NOT NULL,
                        role VARCHAR(20) NOT NULL
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS medicines (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                        name VARCHAR(255) NOT NULL,
                        gram VARCHAR(80) NOT NULL,
                        description TEXT NOT NULL,
                        price DOUBLE NOT NULL,
                        stock INT NOT NULL
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS purchases (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                        user_email VARCHAR(255) NOT NULL,
                        medicine_name VARCHAR(255) NOT NULL,
                        quantity INT NOT NULL,
                        total_price DOUBLE NOT NULL,
                        purchased_at TIMESTAMP NOT NULL,
                        CONSTRAINT fk_purchase_user
                            FOREIGN KEY (user_email) REFERENCES users(email)
                            ON DELETE CASCADE
                    )
                    """);
            System.out.println("Tables created successfully: users, medicines, purchases");
        } catch (SQLException exception) {
            databaseAvailable = false;
            lastErrorMessage = exception.getMessage();
            initialized = true;
            System.err.println("MySQL unavailable. Falling back to in-memory storage: " + exception.getMessage());
            return;
        }

        DatabaseSeeder.seedUsers(List.of(new User("admin", "Admin@123", "admin@pharmacy.com", UserRole.ADMIN)));
        DatabaseSeeder.seedMedicines(defaultMedicines);
        databaseAvailable = true;
        lastErrorMessage = "";
        initialized = true;
    }

    public static boolean isDatabaseAvailable() {
        return databaseAvailable;
    }

    public static String getLastErrorMessage() {
        return lastErrorMessage;
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream inputStream = DatabaseManager.class.getResourceAsStream("/database.properties")) {
            if (inputStream != null) {
                properties.load(inputStream);
            }
        } catch (IOException exception) {
            throw new RuntimeException("Unable to read database.properties.", exception);
        }
        return properties;
    }

    private static String resolveSetting(String systemProperty, String environmentVariable, String fileProperty, String defaultValue) {
        String systemValue = System.getProperty(systemProperty);
        if (systemValue != null && !systemValue.isBlank()) {
            return systemValue;
        }

        String environmentValue = System.getenv(environmentVariable);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue;
        }

        String fileValue = FILE_PROPERTIES.getProperty(fileProperty);
        if (fileValue != null && !fileValue.isBlank()) {
            return fileValue.trim();
        }

        return defaultValue;
    }
}
