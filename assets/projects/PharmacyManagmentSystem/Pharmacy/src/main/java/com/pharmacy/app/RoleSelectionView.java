package com.pharmacy.app;

import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public final class RoleSelectionView {
    private RoleSelectionView() {
    }

    public static StackPane create(Consumer<UserRole> onRoleSelected) {
        VBox card = new VBox(18);
        card.getStyleClass().add("role-card");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxWidth(520);
        card.setPadding(new Insets(34));

        Label eyebrow = new Label("PHARMACY SYSTEM");
        eyebrow.getStyleClass().add("eyebrow");

        Label title = new Label("Choose the panel you want to open");
        title.getStyleClass().add("hero-title");
        title.setWrapText(true);

        Label subtitle = new Label(
                "Start with the user flow for browsing and history, or open the admin workspace for stock and operations.");
        subtitle.getStyleClass().add("hero-subtitle");
        subtitle.setWrapText(true);

        HBox actions = new HBox(14);

        Button userButton = createRoleButton(
                "Open User Panel",
                "Dashboard, browse medicine, history, and settings",
                () -> onRoleSelected.accept(UserRole.USER));

        Button adminButton = createRoleButton(
                "Open Admin Panel",
                "Dashboard, inventory tools, orders, users, reports, and settings",
                () -> onRoleSelected.accept(UserRole.ADMIN));

        HBox.setHgrow(userButton, Priority.ALWAYS);
        HBox.setHgrow(adminButton, Priority.ALWAYS);
        userButton.setMaxWidth(Double.MAX_VALUE);
        adminButton.setMaxWidth(Double.MAX_VALUE);
        actions.getChildren().addAll(userButton, adminButton);

        card.getChildren().addAll(eyebrow, title, subtitle, actions);

        StackPane root = new StackPane(card);
        root.getStyleClass().add("landing-root");
        root.setPadding(new Insets(48));
        return root;
    }

    private static Button createRoleButton(String title, String description, Runnable action) {
        Button button = new Button(title + "\n" + description);
        button.getStyleClass().add("role-button");
        button.setAlignment(Pos.CENTER_LEFT);
        button.setOnAction(event -> action.run());
        return button;
    }
}
