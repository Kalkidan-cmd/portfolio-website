package com.pharmacy.app;

import com.pharmacy.app.db.DatabaseManager;
import com.pharmacy.app.model.MedicineStore;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;

import com.pharmacy.app.auth.User;

public class PharmacyApplication extends Application {
    private Stage primaryStage;
    private User currentUser;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.primaryStage.setTitle("Pharmacy Management");
        DatabaseManager.initialize(MedicineStore.defaultMedicines());
        showLogin();
        this.primaryStage.show();
    }


    private void showLogin() {
        setScene(AuthView.createLogin(this::onLoginSuccess, this::showRegistration));
    }


    private void showRegistration() {
        setScene(AuthView.createRegistration(this::onLoginSuccess, this::showLogin));
    }


    private void onLoginSuccess(User user) {
        this.currentUser = user;
        if (user.getRole() == UserRole.USER) {
            showUserPanel();
        } else {
            showAdminPanel();
        }
    }


    private void showUserPanel() {
        setScene(DashboardShell.forUser(currentUser, this::showLogoutPage));
    }

    private void showAdminPanel() {
        setScene(DashboardShell.forAdmin(currentUser, this::showLogoutPage));
    }

    private void showLogoutPage() {
        currentUser = null;
        VBox root = new VBox(24);
        root.setPadding(new javafx.geometry.Insets(80));
        root.setAlignment(javafx.geometry.Pos.CENTER);
        javafx.scene.control.Label label = new javafx.scene.control.Label("You have been logged out.");
        label.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1cb0e6;");
        javafx.scene.control.Button btn = new javafx.scene.control.Button("Return to Login");
        btn.getStyleClass().add("primary-action");
        btn.setOnAction(e -> showLogin());
        root.getChildren().addAll(label, btn);
        setScene(root);
        primaryStage.setTitle("Logged Out");
    }

    private void setScene(Region root) {
        Scene scene = new Scene(root, 1280, 800);
        scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        primaryStage.setWidth(Math.max(1280, screenBounds.getWidth() * 0.82));
        primaryStage.setHeight(Math.max(800, screenBounds.getHeight() * 0.86));
        primaryStage.setMinWidth(1180);
        primaryStage.setMinHeight(760);
        primaryStage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
