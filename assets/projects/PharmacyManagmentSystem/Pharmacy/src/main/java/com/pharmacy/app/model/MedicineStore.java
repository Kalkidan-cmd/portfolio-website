package com.pharmacy.app.model;

import com.pharmacy.app.db.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public final class MedicineStore {
    private static final List<Medicine> MEMORY_MEDICINES = new ArrayList<>();
    private static final AtomicLong NEXT_ID = new AtomicLong(1);

    static {
        DatabaseManager.initialize(defaultMedicines());
        if (!DatabaseManager.isDatabaseAvailable()) {
            seedMemoryDefaults();
        }
    }

    private MedicineStore() {
    }

    public static List<Medicine> getMedicines() {
        if (!DatabaseManager.isDatabaseAvailable()) {
            return MEMORY_MEDICINES.stream()
                    .map(MedicineStore::copyMedicine)
                    .sorted(Comparator.comparing(Medicine::getName, String.CASE_INSENSITIVE_ORDER))
                    .toList();
        }
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT id, name, gram, description, price, stock FROM medicines");
             ResultSet resultSet = statement.executeQuery()) {
            return mapMedicines(resultSet).stream()
                    .sorted(Comparator.comparing(Medicine::getName, String.CASE_INSENSITIVE_ORDER))
                    .toList();
        } catch (SQLException exception) {
            throw new RuntimeException("Unable to load medicines from MySQL.", exception);
        }
    }

    public static void addMedicine(Medicine medicine) {
        if (!DatabaseManager.isDatabaseAvailable()) {
            Medicine storedMedicine = copyMedicine(medicine);
            if (storedMedicine.getId() == null) {
                storedMedicine.setId(NEXT_ID.getAndIncrement());
            }
            medicine.setId(storedMedicine.getId());
            MEMORY_MEDICINES.add(storedMedicine);
            return;
        }
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO medicines (name, gram, description, price, stock) VALUES (?, ?, ?, ?, ?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            bindMedicine(statement, medicine);
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    medicine.setId(generatedKeys.getLong(1));
                }
            }
        } catch (SQLException exception) {
            throw new RuntimeException("Unable to add the medicine to MySQL.", exception);
        }
    }

    public static void updateMedicine(Long medicineId, Medicine medicine) {
        if (!DatabaseManager.isDatabaseAvailable()) {
            for (int index = 0; index < MEMORY_MEDICINES.size(); index++) {
                Medicine storedMedicine = MEMORY_MEDICINES.get(index);
                if (storedMedicine.getId() != null && storedMedicine.getId().equals(medicineId)) {
                    MEMORY_MEDICINES.set(index, copyMedicine(medicine));
                    return;
                }
            }
            return;
        }
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE medicines SET name = ?, gram = ?, description = ?, price = ?, stock = ? WHERE id = ?")) {
            bindMedicine(statement, medicine);
            statement.setLong(6, medicineId);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new RuntimeException("Unable to update the medicine in MySQL.", exception);
        }
    }

    public static void removeMedicine(Medicine medicine) {
        if (medicine.getId() == null) {
            return;
        }
        if (!DatabaseManager.isDatabaseAvailable()) {
            MEMORY_MEDICINES.removeIf(storedMedicine -> medicine.getId().equals(storedMedicine.getId()));
            return;
        }
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM medicines WHERE id = ?")) {
            statement.setLong(1, medicine.getId());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new RuntimeException("Unable to delete the medicine from MySQL.", exception);
        }
    }

    public static List<Medicine> defaultMedicines() {
        return List.of(
                new Medicine(
                        "Amoxicillin",
                        "500mg",
                        "Broad-spectrum antibiotic commonly used for bacterial throat, ear, and chest infections. Take exactly as prescribed and complete the full dose schedule.",
                        12.50,
                        150),
                new Medicine(
                        "Paracetamol",
                        "500mg",
                        "Pain reliever and fever reducer for mild to moderate symptoms such as headache, body aches, and flu discomfort. Avoid exceeding the recommended daily dose.",
                        5.00,
                        12),
                new Medicine(
                        "Cetirizine",
                        "10mg",
                        "Once-daily antihistamine that helps reduce sneezing, itchy eyes, runny nose, and skin allergy flare-ups with low daytime drowsiness for many users.",
                        8.75,
                        85),
                new Medicine(
                        "Ibuprofen",
                        "400mg",
                        "Anti-inflammatory medicine used for pain, swelling, cramps, and fever. Best taken after food and with caution for patients with ulcers or kidney concerns.",
                        6.20,
                        240),
                new Medicine(
                        "Metformin",
                        "850mg",
                        "Oral diabetes medicine that helps lower blood sugar and improve insulin response. Usually taken with meals to reduce stomach upset.",
                        15.30,
                        5),
                new Medicine(
                        "Azithromycin",
                        "250mg",
                        "Antibiotic often prescribed for respiratory, sinus, and skin infections. Follow the full treatment plan even if symptoms improve early.",
                        18.40,
                        42),
                new Medicine(
                        "Omeprazole",
                        "20mg",
                        "Reduces stomach acid and is commonly used for ulcers, reflux, and heartburn relief. Best taken before meals as directed.",
                        9.60,
                        73),
                new Medicine(
                        "Salbutamol",
                        "100mcg",
                        "Quick-relief inhaler medicine used to ease wheezing, chest tightness, and shortness of breath during asthma flare-ups.",
                        14.20,
                        31),
                new Medicine(
                        "Vitamin C",
                        "1000mg",
                        "Immune-support supplement commonly used during recovery and general wellness routines. Use within the recommended daily intake guidance.",
                        7.90,
                        96),
                new Medicine(
                        "Losartan",
                        "50mg",
                        "Blood-pressure medicine used to help control hypertension and protect heart and kidney health in long-term treatment plans.",
                        16.75,
                        58),
                new Medicine(
                        "Insulin Glargine",
                        "100IU/ml",
                        "Long-acting insulin used to maintain steady blood sugar control through the day. Store correctly and use exactly as prescribed.",
                        32.50,
                        18));
    }

    private static List<Medicine> mapMedicines(ResultSet resultSet) throws SQLException {
        java.util.List<Medicine> medicines = new java.util.ArrayList<>();
        while (resultSet.next()) {
            medicines.add(new Medicine(
                    resultSet.getLong("id"),
                    resultSet.getString("name"),
                    resultSet.getString("gram"),
                    resultSet.getString("description"),
                    resultSet.getDouble("price"),
                    resultSet.getInt("stock")));
        }
        return medicines;
    }

    private static Medicine copyMedicine(Medicine medicine) {
        return new Medicine(
                medicine.getId(),
                medicine.getName(),
                medicine.getGram(),
                medicine.getDescription(),
                medicine.getPrice(),
                medicine.getStock());
    }

    private static void bindMedicine(PreparedStatement statement, Medicine medicine) throws SQLException {
        statement.setString(1, medicine.getName());
        statement.setString(2, medicine.getGram());
        statement.setString(3, medicine.getDescription());
        statement.setDouble(4, medicine.getPrice());
        statement.setInt(5, medicine.getStock());
    }

    private static void seedMemoryDefaults() {
        if (!MEMORY_MEDICINES.isEmpty()) {
            return;
        }
        for (Medicine medicine : defaultMedicines()) {
            addMedicine(medicine);
        }
    }
}
