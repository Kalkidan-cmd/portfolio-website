package com.pharmacy.app;

import java.util.prefs.Preferences;
import java.util.function.Consumer;
import com.pharmacy.app.UserRole;
import com.pharmacy.app.auth.User;
import com.pharmacy.app.auth.UserStore;
import javafx.scene.paint.Color;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public final class AuthView {
    private static final Preferences LOGIN_PREFERENCES = Preferences.userNodeForPackage(AuthView.class);
    private static final String SAVED_EMAIL_KEY = "savedLoginEmail";
    private static final String SAVED_PASSWORD_KEY = "savedLoginPassword";

    private AuthView() {
    }

    public static StackPane createLogin(Consumer<User> onSuccess, Runnable showRegistration) {
        VBox form = createAuthCard(
            "Welcome to Pharmacy",
            "Login to continue to your pharmacy workspace.",
            buildLoginFields(onSuccess),
            "Need a new account?",
            "Create account",
            showRegistration);

        return wrapAuthLayout(
                "Pharmacy system for patients and administrators",
                "Track medicines, manage orders, and move between user and admin workflows from one JavaFX app.",
                form);
    }

    public static StackPane createRegistration(Consumer<User> onSuccess, Runnable showLogin) {
        VBox form = createAuthCard(
            "Create Account",
            "Create your account, then continue into the pharmacy workspace.",
            buildRegistrationFields(onSuccess),
            "Already have an account?",
            "Login",
            showLogin);

        return wrapAuthLayout(
                "Create your pharmacy profile",
                "Register your account and sign in to manage your pharmacy activity.",
                form);
    }

    private static StackPane wrapAuthLayout(String title, String subtitle, VBox form) {
        VBox intro = new VBox(16);
        intro.setAlignment(Pos.CENTER_LEFT);
        intro.setMaxWidth(480);

        Label eyebrow = new Label("PHARMACY SYSTEM");
        eyebrow.getStyleClass().add("eyebrow");

        Label heroTitle = new Label(title);
        heroTitle.getStyleClass().add("hero-title");
        heroTitle.setWrapText(true);

        Label heroSubtitle = new Label(subtitle);
        heroSubtitle.getStyleClass().add("hero-subtitle");
        heroSubtitle.setWrapText(true);

        intro.getChildren().addAll(eyebrow, heroTitle, heroSubtitle);

        HBox content = new HBox(42, intro, form);
        content.setAlignment(Pos.CENTER);
        content.setMaxWidth(1080);

        Label headerTitle = new Label("Pharmacy Center");
        headerTitle.getStyleClass().add("app-header-title");
        Label headerSubtitle = new Label("Secure access to prescriptions, stock updates, and pharmacy support.");
        headerSubtitle.getStyleClass().add("app-header-subtitle");
        VBox header = new VBox(4, headerTitle, headerSubtitle);
        header.getStyleClass().add("app-header");

        Label footer = new Label("Open daily 24/7 for medicine access, refill support, and account assistance.");
        footer.getStyleClass().add("app-footer");

        BorderPane shell = new BorderPane();
        shell.getStyleClass().add("landing-root");
        shell.setTop(header);
        shell.setCenter(content);
        shell.setBottom(footer);
        shell.setPadding(new Insets(28, 48, 28, 48));

        return new StackPane(shell);
    }

    private static VBox createAuthCard(
            String title,
            String subtitle,
            VBox fields,
            String switchLabel,
            String switchActionText,
            Runnable switchAction) {
        VBox card = new VBox(18);
        card.getStyleClass().add("auth-card");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxWidth(420);
        card.setPadding(new Insets(32));

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("auth-title");

        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.getStyleClass().add("auth-subtitle");
        subtitleLabel.setWrapText(true);

        HBox switchRow = new HBox(8);
        switchRow.setAlignment(Pos.CENTER_LEFT);

        Label switchText = new Label(switchLabel);
        switchText.getStyleClass().add("switch-text");

        Hyperlink switchLink = new Hyperlink(switchActionText);
        switchLink.getStyleClass().add("switch-link");
        switchLink.setOnAction(event -> switchAction.run());

        switchRow.getChildren().addAll(switchText, switchLink);
        card.getChildren().addAll(titleLabel, subtitleLabel, fields, switchRow);
        return card;
    }

    private static VBox buildLoginFields(Consumer<User> onSuccess) {
        TextField emailField = createTextField("Email address");
        PasswordField passwordField = createPasswordField("Password");
        ComboBox<UserRole> roleBox = createRoleBox();
        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);
        Label reminderLabel = new Label();
        reminderLabel.getStyleClass().add("saved-login-reminder");
        configureSavedCredentialsReminder(emailField, passwordField, reminderLabel);

        Button submitButton = new Button("Login");
        submitButton.getStyleClass().add("primary-action");
        submitButton.setMaxWidth(Double.MAX_VALUE);
        submitButton.setOnAction(event -> {
            String email = emailField.getText().trim();
            String password = passwordField.getText();
            UserRole role = roleBox.getValue();
            if (email.isEmpty() || password.isEmpty()) {
                errorLabel.setText("Email and password are required.");
            } else if (!UserStore.authenticate(email, password, role)) {
                errorLabel.setText("Invalid credentials or role.");
            } else {
                errorLabel.setText("");
                rememberCredentials(email, password);
                onSuccess.accept(UserStore.getUser(email));
            }
        });

        VBox box = new VBox(14,
                reminderLabel,
                fieldGroup("Email", emailField),
                fieldGroup("Password", passwordField),
                fieldGroup("Role", roleBox),
                submitButton,
                errorLabel);
        return box;
    }

    private static VBox buildRegistrationFields(Consumer<User> onSuccess) {
        TextField fullNameField = createTextField("Full name");
        TextField emailField = createTextField("Email address");
        TextField phoneField = createTextField("Phone number");
        PasswordField passwordField = createPasswordField("Create password");
        PasswordField confirmPasswordField = createPasswordField("Confirm password");
        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);

        Button submitButton = new Button("Register");
        submitButton.getStyleClass().add("primary-action");
        submitButton.setMaxWidth(Double.MAX_VALUE);
        submitButton.setOnAction(event -> {
            String fullName = fullNameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String password = passwordField.getText();
            String confirmPassword = confirmPasswordField.getText();
            if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                errorLabel.setText("All fields are required.");
            } else if (!isValidPhone(phone)) {
                errorLabel.setText("Invalid phone number. Use 10-15 digits, optional +.");
            } else if (!isValidEmail(email)) {
                errorLabel.setText("Invalid email format.");
            } else if (!isValidPassword(password)) {
                errorLabel.setText("Password must be 8+ chars, upper, number, symbol.");
            } else if (!password.equals(confirmPassword)) {
                errorLabel.setText("Passwords do not match.");
            } else if (UserStore.userExists(email)) {
                errorLabel.setText("Email already registered.");
            } else {
                User user = new User(fullName, password, email, UserRole.USER);
                UserStore.addUser(user);
                errorLabel.setText("");
                onSuccess.accept(user);
            }
        });

        VBox box = new VBox(14,
                fieldGroup("Full Name", fullNameField),
                fieldGroup("Email", emailField),
                fieldGroup("Phone", phoneField),
                fieldGroup("Password", passwordField),
                fieldGroup("Confirm Password", confirmPasswordField),
                submitButton,
                errorLabel);
        return box;
    }

    private static boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    private static boolean isValidPhone(String phone) {
        String normalized = phone.replaceAll("[\\s()-]", "");
        return normalized.matches("^\\+?[0-9]{10,15}$");
    }

    private static boolean isValidPassword(String password) {
        return password.length() >= 8 && password.matches(".*[A-Z].*") && password.matches(".*[0-9].*") && password.matches(".*[^a-zA-Z0-9].*");
    }

    private static VBox fieldGroup(String labelText, Region input) {
        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");
        VBox box = new VBox(8, label, input);
        VBox.setVgrow(input, Priority.NEVER);
        return box;
    }

    private static TextField createTextField(String prompt) {
        TextField textField = new TextField();
        textField.setPromptText(prompt);
        textField.getStyleClass().add("auth-input");
        return textField;
    }

    private static PasswordField createPasswordField(String prompt) {
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText(prompt);
        passwordField.getStyleClass().add("auth-input");
        return passwordField;
    }

    private static ComboBox<UserRole> createRoleBox() {
        ComboBox<UserRole> comboBox = new ComboBox<>(FXCollections.observableArrayList(UserRole.USER, UserRole.ADMIN));
        comboBox.getStyleClass().add("auth-input");
        comboBox.getSelectionModel().select(UserRole.USER);
        comboBox.setMaxWidth(Double.MAX_VALUE);
        return comboBox;
    }

    private static void configureSavedCredentialsReminder(
            TextField emailField,
            PasswordField passwordField,
            Label reminderLabel) {
        String savedEmail = LOGIN_PREFERENCES.get(SAVED_EMAIL_KEY, "").trim();
        String savedPassword = LOGIN_PREFERENCES.get(SAVED_PASSWORD_KEY, "");
        reminderLabel.setVisible(false);
        reminderLabel.setManaged(false);
        if (savedEmail.isEmpty() || savedPassword.isEmpty()) {
            return;
        }

        emailField.textProperty().addListener((observable, oldValue, newValue) -> {
            String typedEmail = newValue == null ? "" : newValue.trim();
            if (typedEmail.equalsIgnoreCase(savedEmail)) {
                reminderLabel.setText("Saved login found for this email. Your password has been restored.");
                reminderLabel.setVisible(true);
                reminderLabel.setManaged(true);
                passwordField.setText(savedPassword);
            } else {
                reminderLabel.setVisible(false);
                reminderLabel.setManaged(false);
                if (passwordField.getText().equals(savedPassword)) {
                    passwordField.clear();
                }
            }
        });
    }

    private static void rememberCredentials(String email, String password) {
        LOGIN_PREFERENCES.put(SAVED_EMAIL_KEY, email.trim());
        LOGIN_PREFERENCES.put(SAVED_PASSWORD_KEY, password);
    }
}
