package com.pharmacy.app.auth;

import com.pharmacy.app.UserRole;
import com.pharmacy.app.model.Purchase;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class User {
    private static final int ITERATIONS = 65_536;
    private static final int KEY_LENGTH = 256;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private String username;
    private String passwordHash;
    private String email;
    private UserRole role;
    private final List<Purchase> purchaseHistory = new ArrayList<>();

    public User(String username, String password, String email, UserRole role) {
        this.username = username;
        this.passwordHash = hashPassword(password);
        this.email = email;
        this.role = role;
    }

    public static User fromStoredHash(String username, String passwordHash, String email, UserRole role) {
        User user = new User(username, "Temp@123", email, role);
        user.passwordHash = passwordHash;
        return user;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getEmail() {
        return email;
    }

    public UserRole getRole() {
        return role;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.passwordHash = hashPassword(password);
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public List<Purchase> getPurchaseHistory() {
        return purchaseHistory;
    }

    public void addPurchase(Purchase purchase) {
        purchaseHistory.add(purchase);
    }

    public boolean matchesPassword(String password) {
        String[] parts = passwordHash.split(":");
        if (parts.length != 3) {
            return false;
        }

        byte[] salt = Base64.getDecoder().decode(parts[1]);
        String expectedHash = parts[2];
        String computedHash = deriveKey(password, salt);
        return expectedHash.equals(computedHash);
    }

    private static String hashPassword(String password) {
        byte[] salt = new byte[16];
        SECURE_RANDOM.nextBytes(salt);
        return "pbkdf2:" + Base64.getEncoder().encodeToString(salt) + ":" + deriveKey(password, salt);
    }

    private static String deriveKey(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = factory.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception exception) {
            throw new RuntimeException("Password hashing is unavailable", exception);
        } finally {
            spec.clearPassword();
        }
    }
}
