package com.pharmacy.app;

import com.pharmacy.app.auth.User;
import com.pharmacy.app.auth.UserStore;
import com.pharmacy.app.model.Medicine;
import com.pharmacy.app.model.MedicineStore;
import com.pharmacy.app.model.Purchase;

import java.util.List;
import java.util.function.Supplier;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Pagination;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

public final class DashboardShell extends BorderPane {
    private static final AdminSettings ADMIN_SETTINGS = new AdminSettings();
    private final VBox navigation;
    private final VBox contentBox;
    private final Label sectionTitle;
    private final Label sectionSubtitle;
    private final Label badgeLabel;
    private final Label footerLabel;
    private final List<NavigationItem> items;

    private DashboardShell(String panelTitle, String badgeText, List<NavigationItem> items, Runnable onBack) {
        this.items = items;
        getStyleClass().add("dashboard-root");
        applyTheme(this, ADMIN_SETTINGS.themeName);

        navigation = new VBox(12);
        navigation.getStyleClass().add("sidebar");
        navigation.setPadding(new Insets(24));
        navigation.setPrefWidth(285);

        Label appTitle = new Label("Pharmacy Center");
        appTitle.getStyleClass().add("brand-title");
        Label appSubtitle = new Label(panelTitle);
        appSubtitle.getStyleClass().add("brand-subtitle");
        if ("User Workspace".equals(panelTitle)) {
            appSubtitle.getStyleClass().add("user-brand-subtitle");
        }
        if ("Admin Workspace".equals(panelTitle)) {
            appSubtitle.getStyleClass().add("admin-brand-subtitle");
        }

        VBox brandBox = new VBox(4, appTitle, appSubtitle);

        VBox navButtons = new VBox(10);
        VBox.setVgrow(navButtons, Priority.ALWAYS);

        for (NavigationItem item : items) {
            Button button = new Button(item.title());
            button.getStyleClass().add("nav-button");
            button.setMaxWidth(Double.MAX_VALUE);
            button.setAlignment(Pos.CENTER_LEFT);
            button.setOnAction(event -> showItem(item, button));
            navButtons.getChildren().add(button);
            item.setButton(button);
        }

        ScrollPane navigationScroller = new ScrollPane(navButtons);
        navigationScroller.setFitToWidth(true);
        navigationScroller.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        navigationScroller.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        navigationScroller.setPannable(true);
        navigationScroller.getStyleClass().add("sidebar-scroll");
        VBox.setVgrow(navigationScroller, Priority.ALWAYS);

        Button backButton = new Button("Logout");
        backButton.getStyleClass().addAll("nav-button", "secondary-button");
        backButton.setMaxWidth(Double.MAX_VALUE);
        backButton.setOnAction(event -> onBack.run());

        navigation.getChildren().addAll(brandBox, new Separator(), navigationScroller, backButton);

        sectionTitle = new Label();
        sectionTitle.getStyleClass().add("section-title");

        sectionSubtitle = new Label();
        sectionSubtitle.getStyleClass().add("section-subtitle");
        sectionSubtitle.setWrapText(true);

        badgeLabel = new Label(badgeText);
        badgeLabel.getStyleClass().add("badge");

        footerLabel = new Label("Pharmacy Center | Safe ordering, live stock awareness, and support when you need it.");
        footerLabel.getStyleClass().add("dashboard-footer");

        HBox topBar = new HBox();
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.getChildren().addAll(new VBox(6, sectionTitle, sectionSubtitle), spacer(), badgeLabel);

        VBox headerBox = new VBox(10, createDashboardHeader(panelTitle), topBar);

        contentBox = new VBox(22);
        contentBox.getStyleClass().add("content-panel");
        VBox.setVgrow(contentBox, Priority.ALWAYS);

        VBox center = new VBox(20, headerBox, contentBox, footerLabel);
        center.getStyleClass().add("main-area");
        center.setPadding(new Insets(28));
        VBox.setVgrow(contentBox, Priority.ALWAYS);

        ScrollPane centerScroller = new ScrollPane(center);
        centerScroller.setFitToWidth(true);
        centerScroller.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        centerScroller.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        centerScroller.getStyleClass().add("main-scroll");

        setLeft(navigation);
        setCenter(centerScroller);

        showItem(items.getFirst(), items.getFirst().button());
    }

    public static DashboardShell forUser(User user, Runnable onBack) {
        return new DashboardShell(
                "User Workspace",
                "USER PANEL",
                List.of(
                        new NavigationItem("Dashboard", "Quick overview of prescriptions, savings, and upcoming reminders",
                                () -> createUserDashboard(user)),
                        new NavigationItem("Browse Medicine", "Search medicines, compare stock, and review quick details",
                                () -> createBrowseMedicinePage(user)),
                        new NavigationItem("History", "See recent orders, repeat purchases, and refill activity",
                                () -> createHistoryPage(user)),
                        new NavigationItem("Settings", "Update profile preferences, notifications, and security options",
                                () -> createUserSettingsPage(user))),
                onBack);
    }

    public static DashboardShell forAdmin(User adminUser, Runnable onBack) {
        return new DashboardShell(
                "Admin Workspace",
                "ADMIN PANEL",
                List.of(
                        new NavigationItem("Dashboard", "Track stock health, daily sales, and pending requests",
                                DashboardShell::createAdminDashboard),
                        new NavigationItem("Manage Medicine", "Create, edit, and archive medicine inventory records",
                                DashboardShell::createManageMedicinePage),
                        new NavigationItem("Orders", "Monitor incoming orders and prepare pharmacy fulfillment",
                                DashboardShell::createOrdersPage),
                        new NavigationItem("Users", "Review user accounts, roles, and customer support activity",
                                DashboardShell::createUsersPage),
                        new NavigationItem("Reports", "Inspect revenue, top medicines, and inventory alerts",
                                DashboardShell::createReportsPage),
                        new NavigationItem("Settings", "Configure pharmacy preferences, alerts, and system controls",
                                () -> createAdminSettingsPage(adminUser))),
                onBack);
    }

    private void showItem(NavigationItem item, Button activeButton) {
        for (NavigationItem navigationItem : items) {
            navigationItem.button().getStyleClass().remove("active");
        }

        activeButton.getStyleClass().add("active");
        sectionTitle.setText(item.title());
        sectionSubtitle.setText(item.subtitle());
        contentBox.getChildren().setAll(item.contentFactory().get());
    }

    private static Region spacer() {
        Region region = new Region();
        HBox.setHgrow(region, Priority.ALWAYS);
        return region;
    }

        private static Node createUserDashboard(User user) {
        return page(
                summaryCards(
                        card("Active Orders", "04", "2 ready for pickup"),
                        card("Refill Reminder", "12 Apr", "Vitamin C needs attention soon"),
                        card("Saved This Month", "$38", "Using bundled pharmacy offers")),
                section("Recent Prescriptions",
                        tableRow("Amoxicillin", "500mg", "Ready for pickup", "Today"),
                        tableRow("Paracetamol", "650mg", "Delivered", "08 Apr"),
                        tableRow("Cough Syrup", "100ml", "Processing", "07 Apr")));
    }

        private static Node createBrowseMedicinePage(User user) {
                VBox medicineList = new VBox(10);
                for (com.pharmacy.app.model.Medicine med : com.pharmacy.app.model.MedicineStore.getMedicines()) {
                        HBox row = new HBox(16);
                        row.setAlignment(Pos.CENTER_LEFT);
                        row.getStyleClass().add("medicine-row");
                        Label name = new Label(med.getName());
                        name.getStyleClass().add("row-title");
                        Label description = new Label(med.getDescription());
                        description.getStyleClass().add("row-muted");
                        description.setWrapText(true);
                        description.setMaxWidth(360);
                        Label price = new Label(String.format("$%.2f", med.getPrice()));
                        price.getStyleClass().add("row-value");
                        Label stock = new Label("Stock: " + med.getStock());
                        stock.getStyleClass().addAll("pill", "status-pill");
                        VBox detailsBox = new VBox(6, name, description, new HBox(10, price, stock));
                        detailsBox.setAlignment(Pos.CENTER_LEFT);
                        javafx.scene.control.TextField qtyField = new javafx.scene.control.TextField();
                        qtyField.setPromptText("Qty");
                        qtyField.setPrefWidth(50);
                        qtyField.getStyleClass().add("auth-input");
                        javafx.scene.control.Button buyBtn = new javafx.scene.control.Button("Buy");
                        buyBtn.getStyleClass().add("primary-action");
                        Label msg = new Label();
                        msg.getStyleClass().add("row-muted");
                        buyBtn.setOnAction(e -> {
                                try {
                                        int qty = Integer.parseInt(qtyField.getText());
                                        if (qty <= 0) {
                                                msg.setText("Enter valid quantity.");
                                        } else if (qty > med.getStock()) {
                                                msg.setText("Not enough stock.");
                                        } else {
                                                med.setStock(med.getStock() - qty);
                                                double total = qty * med.getPrice();
                                                MedicineStore.updateMedicine(med.getId(), med);
                                                UserStore.addPurchase(user, new com.pharmacy.app.model.Purchase(
                                                        med.getName(),
                                                        qty,
                                                        total,
                                                        java.time.LocalDateTime.now()));
                                                stock.setText("Stock: " + med.getStock());
                                                msg.setText("Purchased " + qty + "!");
                                                qtyField.clear();
                                        }
                                } catch (NumberFormatException ex) {
                                        msg.setText("Enter valid quantity.");
                                }
                        });
                        VBox actionBox = new VBox(8, qtyField, buyBtn, msg);
                        actionBox.setAlignment(Pos.CENTER_RIGHT);
                        row.getChildren().addAll(detailsBox, spacer(), actionBox);
                        medicineList.getChildren().add(row);
                }
                VBox box = new VBox(18,
                                searchStrip("Search and buy medicines below. Each medicine now includes a fuller description to guide the user."),
                                section("Available Medicines", medicineList));
                return box;
        }

        private static Node createHistoryPage(User user) {
                VBox historyRows = new VBox(10);
                java.util.List<com.pharmacy.app.model.Purchase> purchases = user.getPurchaseHistory();
                if (purchases.isEmpty()) {
                        historyRows.getChildren().add(new Label("No purchases yet."));
                } else {
                        for (com.pharmacy.app.model.Purchase p : purchases) {
                                String date = p.getDateTime().toLocalDate().toString();
                                String details = String.format("Qty: %d, Total: $%.2f", p.getQuantity(), p.getTotalPrice());
                                historyRows.getChildren().add(
                                        tableRow(p.getMedicineName(), details, "Purchased", date)
                                );
                        }
                }
                VBox box = new VBox(18,
                                summaryCards(
                                                card("Orders Completed", String.valueOf(purchases.size()), "Total purchases")),
                                section("Purchase History", historyRows));
                return box;
        }

    private static Node createAdminDashboard() {
        return page(
                summaryCards(
                        card("Daily Sales", "$2,840", "12% above yesterday"),
                        card("Low Stock Alerts", "07", "Needs attention today"),
                        card("Pending Orders", "16", "5 urgent prescriptions")),
                section("Operational Snapshot",
                        tableRow("Inventory Sync", "Warehouse A", "Completed", "10:22 AM"),
                        tableRow("Prescription Queue", "Counter 2", "5 waiting", "10:18 AM"),
                        tableRow("Supplier Delivery", "MediCore Ltd", "Arrived", "09:45 AM")));
    }

    private static Node createManageMedicinePage() {
        ObservableList<Medicine> medicineSource = FXCollections.observableArrayList(MedicineStore.getMedicines());
        FilteredList<Medicine> filteredMedicines = new FilteredList<>(medicineSource, medicine -> true);
        SortedList<Medicine> sortedMedicines = new SortedList<>(filteredMedicines);

        TableView<Medicine> medicineTable = new TableView<>();
        medicineTable.getStyleClass().add("data-grid");
        medicineTable.setPlaceholder(new Label("No medicines match the current filters."));
        medicineTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<Medicine, String> nameColumn = new TableColumn<>("Medicine");
        nameColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getName()));
        nameColumn.setSortable(true);
        nameColumn.setCellFactory(column -> new TableCell<>() {
            private final Button nameButton = new Button();
            {
                nameButton.getStyleClass().add("table-link-button");
                nameButton.setOnAction(event -> {
                    Medicine medicine = getTableRow() == null ? null : (Medicine) getTableRow().getItem();
                    if (medicine != null) {
                        getTableView().getSelectionModel().select(medicine);
                    }
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    nameButton.setText(item);
                    setGraphic(nameButton);
                }
            }
        });

        TableColumn<Medicine, String> gramColumn = new TableColumn<>("Gram");
        gramColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getGram()));
        gramColumn.setSortable(true);

        TableColumn<Medicine, Double> priceColumn = new TableColumn<>("Price");
        priceColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getPrice()));
        priceColumn.setSortable(true);

        TableColumn<Medicine, Integer> stockColumn = new TableColumn<>("Stock");
        stockColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getStock()));
        stockColumn.setSortable(true);

        medicineTable.getColumns().addAll(nameColumn, priceColumn, stockColumn, gramColumn);
        medicineTable.setFixedCellSize(48);
        sortedMedicines.comparatorProperty().bind(medicineTable.comparatorProperty());

        TextField searchField = new TextField();
        searchField.setPromptText("Filter medicines by name");
        searchField.getStyleClass().add("auth-input");

        ComboBox<Integer> pageSizeBox = new ComboBox<>(FXCollections.observableArrayList(5, 10, 20));
        pageSizeBox.getSelectionModel().select(Integer.valueOf(5));
        pageSizeBox.getStyleClass().add("auth-input");

        Pagination pagination = new Pagination(1, 0);
        pagination.getStyleClass().add("grid-pagination");

        TextField nameField = new TextField();
        nameField.setPromptText("Medicine name");
        nameField.getStyleClass().add("auth-input");
        TextField priceField = new TextField();
        priceField.setPromptText("Price");
        priceField.getStyleClass().add("auth-input");
        TextField stockField = new TextField();
        stockField.setPromptText("Stock");
        stockField.getStyleClass().add("auth-input");
        TextField gramField = new TextField();
        gramField.setPromptText("Gram");
        gramField.getStyleClass().add("auth-input");
        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Detailed medicine description");
        descriptionArea.getStyleClass().add("auth-input");
        descriptionArea.setWrapText(true);
        descriptionArea.setPrefRowCount(5);
        Label selectedMedicineTitle = new Label("No medicine selected");
        selectedMedicineTitle.getStyleClass().add("selected-medicine-title");
        Label detailLabel = new Label("Select a medicine from the table to view and edit its details.");
        detailLabel.setWrapText(true);
        detailLabel.getStyleClass().add("row-muted");
        Label descriptionLabel = new Label("Description");
        descriptionLabel.getStyleClass().add("field-label");
        Label feedbackLabel = new Label();
        feedbackLabel.setStyle("-fx-text-fill: #1cb0e6; -fx-font-size: 12px;");

        Medicine[] editingMedicine = new Medicine[1];
        Button saveButton = new Button("Add Medicine");
        saveButton.getStyleClass().add("primary-action");
        Button clearButton = new Button("Clear");
        clearButton.getStyleClass().addAll("nav-button", "secondary-button");
        Button deleteButton = new Button("Delete Medicine");
        deleteButton.getStyleClass().addAll("nav-button", "secondary-button");
        deleteButton.setDisable(true);

        Runnable refreshList = () -> {
            medicineSource.setAll(MedicineStore.getMedicines());
            refreshPagedTable(medicineTable, sortedMedicines, pagination, pageSizeBox.getValue());
        };

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            String filter = newValue == null ? "" : newValue.trim().toLowerCase();
            filteredMedicines.setPredicate(medicine -> filter.isEmpty()
                    || medicine.getName().toLowerCase().contains(filter));
            refreshPagedTable(medicineTable, sortedMedicines, pagination, pageSizeBox.getValue());
        });
        pageSizeBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                refreshPagedTable(medicineTable, sortedMedicines, pagination, newValue);
            }
        });
        sortedMedicines.addListener((ListChangeListener<Medicine>) change ->
                refreshPagedTable(medicineTable, sortedMedicines, pagination, pageSizeBox.getValue()));
        medicineTable.sortPolicyProperty().set(table -> {
            refreshPagedTable(medicineTable, sortedMedicines, pagination, pageSizeBox.getValue());
            return true;
        });
        pagination.currentPageIndexProperty().addListener((observable, oldValue, newValue) ->
                refreshPagedTable(medicineTable, sortedMedicines, pagination, pageSizeBox.getValue()));

        medicineTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, selectedMedicine) -> {
            editingMedicine[0] = selectedMedicine;
            if (selectedMedicine == null) {
                resetMedicineEditor(editingMedicine, nameField, priceField, stockField, gramField, descriptionArea, selectedMedicineTitle, detailLabel, feedbackLabel,
                        saveButton, deleteButton);
                return;
            }

            selectedMedicineTitle.setText(selectedMedicine.getName());
            nameField.setText(selectedMedicine.getName());
            priceField.setText(String.valueOf(selectedMedicine.getPrice()));
            stockField.setText(String.valueOf(selectedMedicine.getStock()));
            gramField.setText(selectedMedicine.getGram());
            descriptionArea.setText(selectedMedicine.getDescription());
            detailLabel.setText(String.format(
                    "Current price is $%.2f, stock level is %d units, and strength is %s.%nDescription: %s",
                    selectedMedicine.getPrice(),
                    selectedMedicine.getStock(),
                    selectedMedicine.getGram(),
                    selectedMedicine.getDescription()));
            feedbackLabel.setText("Medicine loaded into the detail form.");
            saveButton.setText("Update Medicine");
            deleteButton.setDisable(false);
        });

        saveButton.setOnAction(event -> {
            String name = nameField.getText().trim();
            String priceText = priceField.getText().trim();
            String stockText = stockField.getText().trim();
            String gram = gramField.getText().trim();
            String description = descriptionArea.getText().trim();

            if (name.isEmpty() || priceText.isEmpty() || stockText.isEmpty() || gram.isEmpty() || description.isEmpty()) {
                feedbackLabel.setText("Name, gram, description, price, and stock are required.");
                return;
            }

            try {
                double price = Double.parseDouble(priceText);
                int stock = Integer.parseInt(stockText);
                if (price <= 0 || stock < 0) {
                    feedbackLabel.setText("Use a positive price and non-negative stock.");
                    return;
                }

                Medicine medicineToReveal;
                String successMessage;
                if (editingMedicine[0] == null) {
                    medicineToReveal = new Medicine(name, gram, description, price, stock);
                    MedicineStore.addMedicine(medicineToReveal);
                    successMessage = "Medicine added.";
                } else {
                    Long medicineId = editingMedicine[0].getId();
                    editingMedicine[0].setName(name);
                    editingMedicine[0].setGram(gram);
                    editingMedicine[0].setDescription(description);
                    editingMedicine[0].setPrice(price);
                    editingMedicine[0].setStock(stock);
                    MedicineStore.updateMedicine(medicineId, editingMedicine[0]);
                    medicineToReveal = editingMedicine[0];
                    successMessage = "Medicine updated.";
                }

                refreshList.run();
                revealPagedItem(medicineTable, sortedMedicines, pagination, pageSizeBox.getValue(), medicineToReveal);
                feedbackLabel.setText(successMessage + " It is now selected in the table.");
            } catch (NumberFormatException exception) {
                feedbackLabel.setText("Price and stock must be valid numbers.");
            }
        });

        clearButton.setOnAction(event -> {
            medicineTable.getSelectionModel().clearSelection();
            resetMedicineEditor(editingMedicine, nameField, priceField, stockField, gramField, descriptionArea, selectedMedicineTitle, detailLabel, feedbackLabel,
                    saveButton, deleteButton);
        });

        deleteButton.setOnAction(event -> {
            Medicine selectedMedicine = editingMedicine[0];
            if (selectedMedicine == null) {
                feedbackLabel.setText("Select a medicine to delete.");
                return;
            }
            MedicineStore.removeMedicine(selectedMedicine);
            medicineTable.getSelectionModel().clearSelection();
            resetMedicineEditor(editingMedicine, nameField, priceField, stockField, gramField, descriptionArea, selectedMedicineTitle, detailLabel, feedbackLabel,
                    saveButton, deleteButton);
            feedbackLabel.setText("Deleted " + selectedMedicine.getName() + ".");
            refreshList.run();
        });

        refreshList.run();

        HBox gridToolbar = new HBox(12,
                searchField,
                new Label("Page size"),
                pageSizeBox);
        gridToolbar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        VBox gridSection = new VBox(12, gridToolbar, medicineTable, pagination);
        VBox.setVgrow(medicineTable, Priority.ALWAYS);

        VBox detailSection = new VBox(12,
                selectedMedicineTitle,
                detailLabel,
                new HBox(12, nameField, gramField),
                new HBox(12, priceField, stockField),
                descriptionLabel,
                descriptionArea,
                new HBox(12, saveButton, clearButton, deleteButton),
                feedbackLabel);
        detailSection.setPrefWidth(420);
        HBox.setHgrow(detailSection, Priority.SOMETIMES);

        HBox managementLayout = new HBox(20, gridSection, detailSection);
        HBox.setHgrow(gridSection, Priority.ALWAYS);

        return page(
                summaryCards(
                        card("Medicines", String.valueOf(MedicineStore.getMedicines().size()), "Current catalog size"),
                        card("Low Stock", String.valueOf(countLowStockMedicines()), "Items below 20 units"),
                        card("Data Grid", "Sort / Filter / Page", "Editable medicine inventory records with detailed explanations")),
                section("Medicine Management", managementLayout));
    }

    private static Node createOrdersPage() {
        ObservableList<OrderRecord> orderSource = FXCollections.observableArrayList(
                new OrderRecord("PH-2041", "James Kariuki", "Amoxicillin 500mg", 2, "Approved", "Pickup", "Urgent refill request for chest infection treatment."),
                new OrderRecord("PH-2040", "Mercy Atieno", "Cetirizine 10mg", 1, "Pending", "Delivery", "Customer requested home delivery before evening."),
                new OrderRecord("PH-2039", "Linet Wanjiru", "Ibuprofen 400mg", 3, "Packed", "Pickup", "Order packed and waiting at the front counter."));

        FilteredList<OrderRecord> filteredOrders = new FilteredList<>(orderSource, order -> true);
        SortedList<OrderRecord> sortedOrders = new SortedList<>(filteredOrders);

        TableView<OrderRecord> orderTable = new TableView<>(sortedOrders);
        orderTable.getStyleClass().addAll("data-grid", "orders-grid");
        orderTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        orderTable.setPlaceholder(new Label("No orders match the current filters."));
        orderTable.setFixedCellSize(58);
        sortedOrders.comparatorProperty().bind(orderTable.comparatorProperty());

        TextField searchField = new TextField();
        searchField.setPromptText("Search by order ID, customer, or medicine");
        searchField.getStyleClass().add("auth-input");
        ComboBox<String> statusFilterBox = new ComboBox<>(FXCollections.observableArrayList("All", "Pending", "Approved", "Packed", "Dispatched", "Completed"));
        statusFilterBox.getSelectionModel().selectFirst();
        statusFilterBox.getStyleClass().add("auth-input");

        TableColumn<OrderRecord, String> idColumn = new TableColumn<>("Order ID");
        idColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().id()));
        idColumn.setPrefWidth(110);

        TableColumn<OrderRecord, String> customerColumn = new TableColumn<>("Customer");
        customerColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().customer()));
        customerColumn.setPrefWidth(160);

        TableColumn<OrderRecord, String> medicineColumn = new TableColumn<>("Medicine");
        medicineColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().medicine()));
        medicineColumn.setPrefWidth(180);

        TableColumn<OrderRecord, Integer> quantityColumn = new TableColumn<>("Qty");
        quantityColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().quantity()));
        quantityColumn.setPrefWidth(70);

        TableColumn<OrderRecord, String> statusColumn = new TableColumn<>("Status");
        statusColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().status()));
        statusColumn.setPrefWidth(110);
        statusColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    getStyleClass().removeAll("cell-pill-pending", "cell-pill-approved", "cell-pill-packed", "cell-pill-dispatched", "cell-pill-completed");
                    return;
                }
                setText(item);
                getStyleClass().removeAll("cell-pill-pending", "cell-pill-approved", "cell-pill-packed", "cell-pill-dispatched", "cell-pill-completed");
                getStyleClass().add(statusStyleClass(item));
            }
        });

        TableColumn<OrderRecord, String> fulfillmentColumn = new TableColumn<>("Fulfillment");
        fulfillmentColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().fulfillment()));
        fulfillmentColumn.setPrefWidth(110);

        TableColumn<OrderRecord, String> notePreviewColumn = new TableColumn<>("Note");
        notePreviewColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().note()));
        notePreviewColumn.setPrefWidth(260);
        notePreviewColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setTooltip(null);
                    return;
                }
                setText(item);
                setTooltip(new Tooltip(item));
            }
        });

        orderTable.getColumns().addAll(idColumn, customerColumn, medicineColumn, quantityColumn, statusColumn, fulfillmentColumn, notePreviewColumn);

        Label orderSummaryLabel = new Label("Select an order to review or update its workflow.");
        orderSummaryLabel.getStyleClass().add("order-summary-label");
        orderSummaryLabel.setWrapText(true);

        Label selectedIdValue = new Label("None selected");
        Label selectedCustomerValue = new Label("Choose an order from the table");
        Label selectedMedicineValue = new Label("-");
        Label selectedQuantityValue = new Label("-");
        Label selectedFulfillmentValue = new Label("-");
        Label selectedStatusValue = new Label("-");
        Label selectedNoteValue = new Label("No order note yet.");
        for (Label valueLabel : List.of(selectedIdValue, selectedCustomerValue, selectedMedicineValue, selectedQuantityValue, selectedFulfillmentValue, selectedStatusValue, selectedNoteValue)) {
            valueLabel.getStyleClass().add("detail-value");
            valueLabel.setWrapText(true);
        }
        selectedStatusValue.getStyleClass().add("detail-status-value");

        Label orderDetailsArea = new Label("Select an order to see its summary.");
        orderDetailsArea.setWrapText(true);
        orderDetailsArea.getStyleClass().add("detail-readonly-label");

        ComboBox<String> statusBox = new ComboBox<>(FXCollections.observableArrayList("Pending", "Approved", "Packed", "Dispatched", "Completed"));
        statusBox.getStyleClass().add("auth-input");
        ComboBox<String> fulfillmentBox = new ComboBox<>(FXCollections.observableArrayList("Pickup", "Delivery", "Courier"));
        fulfillmentBox.getStyleClass().add("auth-input");
        TextArea adminNoteArea = new TextArea();
        adminNoteArea.setPromptText("Update order note");
        adminNoteArea.getStyleClass().add("auth-input");
        adminNoteArea.setWrapText(true);
        adminNoteArea.setPrefRowCount(4);
        Label feedbackLabel = new Label("Order actions will update the selected row immediately.");
        feedbackLabel.setStyle("-fx-text-fill: #1cb0e6; -fx-font-size: 12px;");

        Button approveButton = new Button("Approve");
        approveButton.getStyleClass().add("primary-action");
        Button readyButton = new Button("Mark Ready");
        readyButton.getStyleClass().addAll("nav-button", "secondary-button");
        Button dispatchButton = new Button("Dispatch");
        dispatchButton.getStyleClass().addAll("nav-button", "secondary-button");
        Button completeButton = new Button("Complete");
        completeButton.getStyleClass().addAll("nav-button", "secondary-button");
        Button saveButton = new Button("Save Order");
        saveButton.getStyleClass().addAll("nav-button", "secondary-button");
        Button resetFiltersButton = new Button("Reset Filters");
        resetFiltersButton.getStyleClass().addAll("nav-button", "secondary-button");

        OrderRecord[] selectedOrder = new OrderRecord[1];
        Runnable refreshOrderView = () -> orderTable.refresh();
        Label queueValue = new Label();
        Label pendingValue = new Label();
        Label dispatchValue = new Label();
        Label deliveryValue = new Label();
        for (Label metricLabel : List.of(queueValue, pendingValue, dispatchValue, deliveryValue)) {
            metricLabel.getStyleClass().add("mini-metric-value");
        }

        Runnable refreshOrderMetrics = () -> {
            queueValue.setText(String.valueOf(orderSource.size()));
            pendingValue.setText(String.valueOf(orderSource.stream().filter(order -> "Pending".equals(order.status())).count()));
            dispatchValue.setText(String.valueOf(orderSource.stream().filter(order -> "Packed".equals(order.status()) || "Dispatched".equals(order.status())).count()));
            deliveryValue.setText(String.valueOf(orderSource.stream().filter(order -> "Delivery".equals(order.fulfillment()) || "Courier".equals(order.fulfillment())).count()));
        };

        Runnable populateOrderDetails = () -> {
            OrderRecord order = selectedOrder[0];
            if (order == null) {
                orderSummaryLabel.setText("Select an order to review or update its workflow.");
                orderDetailsArea.setText("Select an order to see its summary.");
                selectedIdValue.setText("None selected");
                selectedCustomerValue.setText("Choose an order from the table");
                selectedMedicineValue.setText("-");
                selectedQuantityValue.setText("-");
                selectedFulfillmentValue.setText("-");
                selectedStatusValue.setText("-");
                selectedStatusValue.getStyleClass().removeAll("cell-pill-pending", "cell-pill-approved", "cell-pill-packed", "cell-pill-dispatched", "cell-pill-completed");
                selectedNoteValue.setText("No order note yet.");
                statusBox.setValue(null);
                fulfillmentBox.setValue(null);
                adminNoteArea.clear();
                return;
            }
            orderSummaryLabel.setText("Selected order: " + order.id() + " | " + order.customer() + " | " + order.status());
            orderDetailsArea.setText(buildOrderDetailText(order));
            selectedIdValue.setText(order.id());
            selectedCustomerValue.setText(order.customer());
            selectedMedicineValue.setText(order.medicine());
            selectedQuantityValue.setText(String.valueOf(order.quantity()));
            selectedFulfillmentValue.setText(order.fulfillment());
            selectedStatusValue.setText(order.status());
            selectedStatusValue.getStyleClass().removeAll("cell-pill-pending", "cell-pill-approved", "cell-pill-packed", "cell-pill-dispatched", "cell-pill-completed");
            selectedStatusValue.getStyleClass().add(statusStyleClass(order.status()));
            selectedNoteValue.setText(order.note().isBlank() ? "No order note yet." : order.note());
            statusBox.setValue(order.status());
            fulfillmentBox.setValue(order.fulfillment());
            adminNoteArea.setText(order.note());
        };

        Runnable applyOrderFilters = () -> {
            String filter = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
            String selectedStatus = statusFilterBox.getValue() == null ? "All" : statusFilterBox.getValue();
            filteredOrders.setPredicate(order ->
                    ("All".equals(selectedStatus) || order.status().equalsIgnoreCase(selectedStatus))
                            && (filter.isEmpty()
                            || order.id().toLowerCase().contains(filter)
                            || order.customer().toLowerCase().contains(filter)
                            || order.medicine().toLowerCase().contains(filter)));
        };
        searchField.textProperty().addListener((observable, oldValue, newValue) -> applyOrderFilters.run());
        statusFilterBox.valueProperty().addListener((observable, oldValue, newValue) -> applyOrderFilters.run());

        orderTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, order) -> {
            selectedOrder[0] = order;
            populateOrderDetails.run();
        });

        approveButton.setOnAction(event -> {
            if (selectedOrder[0] == null) {
                feedbackLabel.setText("Select an order first.");
                return;
            }
            selectedOrder[0].setStatus("Approved");
            statusBox.setValue("Approved");
            populateOrderDetails.run();
            feedbackLabel.setText("Order approved.");
            refreshOrderView.run();
            refreshOrderMetrics.run();
        });

        readyButton.setOnAction(event -> {
            if (selectedOrder[0] == null) {
                feedbackLabel.setText("Select an order first.");
                return;
            }
            selectedOrder[0].setStatus("Packed");
            statusBox.setValue("Packed");
            populateOrderDetails.run();
            feedbackLabel.setText("Order marked ready.");
            refreshOrderView.run();
            refreshOrderMetrics.run();
        });

        dispatchButton.setOnAction(event -> {
            if (selectedOrder[0] == null) {
                feedbackLabel.setText("Select an order first.");
                return;
            }
            selectedOrder[0].setStatus("Dispatched");
            statusBox.setValue("Dispatched");
            populateOrderDetails.run();
            feedbackLabel.setText("Order dispatched.");
            refreshOrderView.run();
            refreshOrderMetrics.run();
        });

        completeButton.setOnAction(event -> {
            if (selectedOrder[0] == null) {
                feedbackLabel.setText("Select an order first.");
                return;
            }
            selectedOrder[0].setStatus("Completed");
            statusBox.setValue("Completed");
            populateOrderDetails.run();
            feedbackLabel.setText("Order completed.");
            refreshOrderView.run();
            refreshOrderMetrics.run();
        });

        saveButton.setOnAction(event -> {
            if (selectedOrder[0] == null) {
                feedbackLabel.setText("Select an order first.");
                return;
            }
            selectedOrder[0].setStatus(statusBox.getValue() == null ? selectedOrder[0].status() : statusBox.getValue());
            selectedOrder[0].setFulfillment(fulfillmentBox.getValue() == null ? selectedOrder[0].fulfillment() : fulfillmentBox.getValue());
            selectedOrder[0].setNote(adminNoteArea.getText().trim());
            populateOrderDetails.run();
            feedbackLabel.setText("Order " + selectedOrder[0].id() + " updated.");
            refreshOrderView.run();
            refreshOrderMetrics.run();
        });

        resetFiltersButton.setOnAction(event -> {
            searchField.clear();
            statusFilterBox.getSelectionModel().selectFirst();
            applyOrderFilters.run();
            feedbackLabel.setText("Order filters reset.");
        });

        GridPane detailGrid = new GridPane();
        detailGrid.getStyleClass().add("detail-grid");
        detailGrid.setHgap(12);
        detailGrid.setVgap(10);
        detailGrid.add(detailLabel("Order ID"), 0, 0);
        detailGrid.add(selectedIdValue, 1, 0);
        detailGrid.add(detailLabel("Customer"), 0, 1);
        detailGrid.add(selectedCustomerValue, 1, 1);
        detailGrid.add(detailLabel("Medicine"), 0, 2);
        detailGrid.add(selectedMedicineValue, 1, 2);
        detailGrid.add(detailLabel("Quantity"), 0, 3);
        detailGrid.add(selectedQuantityValue, 1, 3);
        detailGrid.add(detailLabel("Fulfillment"), 0, 4);
        detailGrid.add(selectedFulfillmentValue, 1, 4);
        detailGrid.add(detailLabel("Status"), 0, 5);
        detailGrid.add(selectedStatusValue, 1, 5);
        detailGrid.add(detailLabel("Note"), 0, 6);
        detailGrid.add(selectedNoteValue, 1, 6);

        HBox miniMetrics = new HBox(12,
                miniMetricCard("Queue", queueValue, "Orders in this board"),
                miniMetricCard("Pending", pendingValue, "Need review"),
                miniMetricCard("Ready", dispatchValue, "Packed or dispatched"),
                miniMetricCard("Delivery", deliveryValue, "Courier or home drop"));
        miniMetrics.getStyleClass().add("mini-metric-row");

        HBox toolbar = new HBox(12, searchField, statusFilterBox, resetFiltersButton);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        refreshOrderMetrics.run();
        orderTable.getSelectionModel().selectFirst();
        applyOrderFilters.run();

        VBox detailPanel = new VBox(12,
                miniMetrics,
                orderSummaryLabel,
                detailGrid,
                infoBlock("Order Summary", orderDetailsArea),
                new HBox(12, statusBox, fulfillmentBox),
                adminNoteArea,
                new HBox(12, approveButton, readyButton, dispatchButton, completeButton, saveButton),
                feedbackLabel);
        detailPanel.setPrefWidth(430);
        HBox.setHgrow(detailPanel, Priority.SOMETIMES);

        VBox tablePanel = new VBox(12, toolbar, orderTable);
        VBox.setVgrow(orderTable, Priority.ALWAYS);

        HBox orderLayout = new HBox(20, tablePanel, detailPanel);
        HBox.setHgrow(tablePanel, Priority.ALWAYS);

        return page(
                compactSummaryCards(
                        card("New Orders", String.valueOf(orderSource.size()), "Track the current queue"),
                        card("Awaiting Approval", String.valueOf(orderSource.stream().filter(order -> "Pending".equals(order.status())).count()), "Prescription verification needed"),
                        card("Ready to Dispatch", String.valueOf(orderSource.stream().filter(order -> "Packed".equals(order.status()) || "Dispatched".equals(order.status())).count()), "Can be handed to patient or courier")),
                section("Order Management", orderLayout));
    }

    private static Node createUsersPage() {
        ObservableList<User> userSource = FXCollections.observableArrayList(UserStore.getAllUsers());
        FilteredList<User> filteredUsers = new FilteredList<>(userSource, user -> true);
        SortedList<User> sortedUsers = new SortedList<>(filteredUsers);

        TableView<User> userTable = new TableView<>();
        userTable.getStyleClass().add("data-grid");
        userTable.setPlaceholder(new Label("No users match the current filters."));
        userTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<User, String> userNameColumn = new TableColumn<>("Name");
        userNameColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getUsername()));

        TableColumn<User, String> userEmailColumn = new TableColumn<>("Email");
        userEmailColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getEmail()));

        TableColumn<User, String> userRoleColumn = new TableColumn<>("Role");
        userRoleColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getRole().name()));

        TableColumn<User, Integer> purchasesColumn = new TableColumn<>("Purchases");
        purchasesColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getPurchaseHistory().size()));

        userTable.getColumns().addAll(userNameColumn, userEmailColumn, userRoleColumn, purchasesColumn);
        sortedUsers.comparatorProperty().bind(userTable.comparatorProperty());

        TextField searchField = new TextField();
        searchField.setPromptText("Filter by name, email, or role");
        searchField.getStyleClass().add("auth-input");

        ComboBox<Integer> pageSizeBox = new ComboBox<>(FXCollections.observableArrayList(5, 10, 20));
        pageSizeBox.getSelectionModel().select(Integer.valueOf(5));
        pageSizeBox.getStyleClass().add("auth-input");

        Pagination pagination = new Pagination(1, 0);
        pagination.getStyleClass().add("grid-pagination");

        TextArea detailArea = new TextArea("Select a user to view purchase history.");
        detailArea.setEditable(false);
        detailArea.setWrapText(true);
        detailArea.setPrefRowCount(8);

        TextField nameField = new TextField();
        nameField.setPromptText("Full name");
        nameField.getStyleClass().add("auth-input");
        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        emailField.getStyleClass().add("auth-input");
        ComboBox<UserRole> roleBox = new ComboBox<>();
        roleBox.getItems().addAll(UserRole.USER, UserRole.ADMIN);
        roleBox.getSelectionModel().select(UserRole.USER);
        roleBox.getStyleClass().add("auth-input");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Temporary password (optional)");
        passwordField.getStyleClass().add("auth-input");
        Label feedbackLabel = new Label();
        feedbackLabel.setStyle("-fx-text-fill: #1cb0e6; -fx-font-size: 12px;");

        User[] selectedUser = new User[1];
        Button saveButton = new Button("Create User");
        saveButton.getStyleClass().add("primary-action");
        Button clearButton = new Button("Clear");
        clearButton.getStyleClass().addAll("nav-button", "secondary-button");
        Button deleteButton = new Button("Delete User");
        deleteButton.getStyleClass().addAll("nav-button", "secondary-button");
        deleteButton.setDisable(true);

        Runnable refreshUsers = () -> {
            userSource.setAll(UserStore.getAllUsers());
            refreshPagedTable(userTable, sortedUsers, pagination, pageSizeBox.getValue());
        };

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            String filter = newValue == null ? "" : newValue.trim().toLowerCase();
            filteredUsers.setPredicate(user -> filter.isEmpty()
                    || user.getUsername().toLowerCase().contains(filter)
                    || user.getEmail().toLowerCase().contains(filter)
                    || user.getRole().name().toLowerCase().contains(filter));
            refreshPagedTable(userTable, sortedUsers, pagination, pageSizeBox.getValue());
        });
        pageSizeBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                refreshPagedTable(userTable, sortedUsers, pagination, newValue);
            }
        });
        sortedUsers.addListener((ListChangeListener<User>) change ->
                refreshPagedTable(userTable, sortedUsers, pagination, pageSizeBox.getValue()));
        userTable.sortPolicyProperty().set(table -> {
            refreshPagedTable(userTable, sortedUsers, pagination, pageSizeBox.getValue());
            return true;
        });
        pagination.currentPageIndexProperty().addListener((observable, oldValue, newValue) ->
                refreshPagedTable(userTable, sortedUsers, pagination, pageSizeBox.getValue()));

        userTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, user) -> {
            selectedUser[0] = user;
            if (user == null) {
                clearUserSelection(
                        selectedUser, nameField, emailField, roleBox, passwordField, detailArea, feedbackLabel, saveButton, deleteButton);
                return;
            }
            nameField.setText(user.getUsername());
            emailField.setText(user.getEmail());
            roleBox.setValue(user.getRole());
            passwordField.clear();
            detailArea.setText(buildPurchaseHistoryText(user));
            feedbackLabel.setText("Selected " + user.getUsername() + ".");
            saveButton.setText("Update User");
            deleteButton.setDisable(false);
        });

        saveButton.setOnAction(event -> {
            String newName = nameField.getText().trim();
            String newEmail = emailField.getText().trim();
            String newPassword = passwordField.getText();
            UserRole newRole = roleBox.getValue();
            if (newName.isEmpty() || newEmail.isEmpty()) {
                feedbackLabel.setText("Name and email are required.");
                return;
            }
            if (!newEmail.matches("^.+@.+\\..+$")) {
                feedbackLabel.setText("Enter a valid email address.");
                return;
            }
            if (selectedUser[0] == null && newPassword.isEmpty()) {
                feedbackLabel.setText("Provide a temporary password for new users.");
                return;
            }
            if (selectedUser[0] == null && UserStore.userExists(newEmail)) {
                feedbackLabel.setText("Email already registered.");
                return;
            }
            if (selectedUser[0] != null && !selectedUser[0].getEmail().equalsIgnoreCase(newEmail) && UserStore.userExists(newEmail)) {
                feedbackLabel.setText("Another user already has that email.");
                return;
            }
            if (selectedUser[0] != null
                    && selectedUser[0].getRole() == UserRole.ADMIN
                    && newRole == UserRole.USER
                    && countUsersByRole(UserRole.ADMIN) == 1) {
                feedbackLabel.setText("At least one admin account must remain.");
                return;
            }

            String successMessage;
            User userToReveal;
            if (selectedUser[0] == null) {
                userToReveal = new User(newName, newPassword, newEmail, newRole);
                UserStore.addUser(userToReveal);
                successMessage = "User created successfully.";
            } else {
                String previousEmail = selectedUser[0].getEmail();
                selectedUser[0].setUsername(newName);
                selectedUser[0].setEmail(newEmail);
                selectedUser[0].setRole(newRole);
                if (!newPassword.isEmpty()) {
                    selectedUser[0].setPassword(newPassword);
                }
                UserStore.updateUser(previousEmail, selectedUser[0]);
                userToReveal = selectedUser[0];
                successMessage = "User updated successfully.";
            }
            refreshUsers.run();
            revealPagedItem(userTable, sortedUsers, pagination, pageSizeBox.getValue(), userToReveal);
            feedbackLabel.setText(successMessage + " It is now selected in the table.");
        });

        clearButton.setOnAction(event -> {
            userTable.getSelectionModel().clearSelection();
            clearUserSelection(
                    selectedUser, nameField, emailField, roleBox, passwordField, detailArea, feedbackLabel, saveButton, deleteButton);
        });

        deleteButton.setOnAction(event -> {
            if (selectedUser[0] == null) {
                feedbackLabel.setText("Select a user to delete.");
                return;
            }
            if (selectedUser[0].getRole() == UserRole.ADMIN && countUsersByRole(UserRole.ADMIN) == 1) {
                feedbackLabel.setText("You cannot remove the last admin account.");
                return;
            }
            String deletedName = selectedUser[0].getUsername();
            UserStore.removeUser(selectedUser[0].getEmail());
            clearUserSelection(
                    selectedUser, nameField, emailField, roleBox, passwordField, detailArea, feedbackLabel, saveButton, deleteButton);
            feedbackLabel.setText("Deleted " + deletedName + ".");
            userTable.getSelectionModel().clearSelection();
            refreshUsers.run();
        });

        refreshUsers.run();

        HBox gridToolbar = new HBox(12,
                searchField,
                new Label("Page size"),
                pageSizeBox);
        gridToolbar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        VBox gridSection = new VBox(12, gridToolbar, userTable, pagination);
        VBox.setVgrow(userTable, Priority.ALWAYS);

        Label formTitle = new Label("Add Or Edit User");
        formTitle.getStyleClass().add("block-title");
        Label formHint = new Label("Use this form to add a new user account or update the selected one from the table.");
        formHint.getStyleClass().add("row-muted");
        formHint.setWrapText(true);

        VBox detailSection = new VBox(12,
                formTitle,
                formHint,
                detailArea,
                new HBox(12, nameField, emailField, roleBox),
                new HBox(12, passwordField, saveButton, clearButton, deleteButton),
                feedbackLabel);
        detailSection.setPrefWidth(420);
        HBox.setHgrow(detailSection, Priority.SOMETIMES);

        HBox userLayout = new HBox(20, gridSection, detailSection);
        HBox.setHgrow(gridSection, Priority.ALWAYS);

        return page(
                summaryCards(
                        card("Registered Users", String.valueOf(UserStore.getAllUsers().size()), "All user and admin accounts"),
                        card("Customers", String.valueOf(countUsersByRole(UserRole.USER)), "Accounts with shopper access"),
                        card("Admins", String.valueOf(countUsersByRole(UserRole.ADMIN)), "Accounts with admin access")),
                section("User Management",
                        new Label("Add users from the form, then select any user in the table to review purchase history and edit account details."),
                        userLayout));
    }

    private static Node createReportsPage() {
        TextArea previewArea = new TextArea(buildReportPreview());
        previewArea.setEditable(false);
        previewArea.setWrapText(true);
        previewArea.setPrefRowCount(14);

        Label feedbackLabel = new Label("Choose a report export format.");
        feedbackLabel.setStyle("-fx-text-fill: #1cb0e6; -fx-font-size: 12px;");

        Button medicinePdfButton = new Button("Medicines PDF");
        Button medicineExcelButton = new Button("Medicines Excel");
        Button userPdfButton = new Button("Users PDF");
        Button userExcelButton = new Button("Users Excel");
        Button purchasePdfButton = new Button("Purchases PDF");
        Button purchaseExcelButton = new Button("Purchases Excel");

        medicinePdfButton.getStyleClass().add("primary-action");
        medicineExcelButton.getStyleClass().addAll("nav-button", "secondary-button");
        userPdfButton.getStyleClass().add("primary-action");
        userExcelButton.getStyleClass().addAll("nav-button", "secondary-button");
        purchasePdfButton.getStyleClass().add("primary-action");
        purchaseExcelButton.getStyleClass().addAll("nav-button", "secondary-button");

        medicinePdfButton.setOnAction(event -> exportReport(
                medicinePdfButton.getScene().getWindow(),
                "medicines-report.pdf",
                "Medicine Inventory Report",
                List.of("Name", "Gram", "Price", "Stock"),
                buildMedicineReportRows(),
                true,
                feedbackLabel));
        medicineExcelButton.setOnAction(event -> exportReport(
                medicineExcelButton.getScene().getWindow(),
                "medicines-report.xls",
                "Medicine Inventory Report",
                List.of("Name", "Gram", "Price", "Stock"),
                buildMedicineReportRows(),
                false,
                feedbackLabel));
        userPdfButton.setOnAction(event -> exportReport(
                userPdfButton.getScene().getWindow(),
                "users-report.pdf",
                "User Accounts Report",
                List.of("Name", "Email", "Role", "Purchases", "Total Spent"),
                buildUserReportRows(),
                true,
                feedbackLabel));
        userExcelButton.setOnAction(event -> exportReport(
                userExcelButton.getScene().getWindow(),
                "users-report.xls",
                "User Accounts Report",
                List.of("Name", "Email", "Role", "Purchases", "Total Spent"),
                buildUserReportRows(),
                false,
                feedbackLabel));
        purchasePdfButton.setOnAction(event -> exportReport(
                purchasePdfButton.getScene().getWindow(),
                "purchases-report.pdf",
                "Purchase History Report",
                List.of("User", "Medicine", "Quantity", "Total", "Date"),
                buildPurchaseReportRows(),
                true,
                feedbackLabel));
        purchaseExcelButton.setOnAction(event -> exportReport(
                purchaseExcelButton.getScene().getWindow(),
                "purchases-report.xls",
                "Purchase History Report",
                List.of("User", "Medicine", "Quantity", "Total", "Date"),
                buildPurchaseReportRows(),
                false,
                feedbackLabel));

        return page(
                summaryCards(
                        card("Revenue", String.format("$%.2f", calculateTotalRevenue()), "Total recorded purchase value"),
                        card("Best Seller", findBestSellingMedicine(), "Most purchased medicine"),
                        card("Exports", "PDF + Excel", "Ready for medicines, users, and purchases")),
                section("Report Exports",
                        new HBox(12, medicinePdfButton, medicineExcelButton),
                        new HBox(12, userPdfButton, userExcelButton),
                        new HBox(12, purchasePdfButton, purchaseExcelButton),
                        feedbackLabel),
                section("Report Preview", previewArea));
    }

    private static Node createUserSettingsPage(User user) {
        TextField nameField = new TextField(user.getUsername());
        nameField.setPromptText("Full Name");
        applySettingsFieldWidth(nameField);
        TextField emailField = new TextField(user.getEmail());
        emailField.setPromptText("Email");
        applySettingsFieldWidth(emailField);
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("New Password (leave blank to keep)");
        applySettingsFieldWidth(passwordField);
        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("Confirm New Password");
        applySettingsFieldWidth(confirmField);
        Button saveBtn = new Button("Save Changes");
        saveBtn.getStyleClass().add("primary-action");
        Label msg = new Label();
        msg.setStyle("-fx-text-fill: #1cb0e6; -fx-font-size: 12px;");
        saveBtn.setOnAction(e -> {
            String newName = nameField.getText().trim();
            String newEmail = emailField.getText().trim();
            String newPass = passwordField.getText();
            String confirmPass = confirmField.getText();
            if (newName.isEmpty() || newEmail.isEmpty()) {
                msg.setText("Name and email required.");
            } else if (!newEmail.matches("^.+@.+\\..+$")) {
                msg.setText("Invalid email format.");
            } else if (!newPass.isEmpty() && !newPass.equals(confirmPass)) {
                msg.setText("Passwords do not match.");
            } else {
                String previousEmail = user.getEmail();
                user.setUsername(newName);
                user.setEmail(newEmail);
                if (!newPass.isEmpty()) {
                    user.setPassword(newPass);
                }
                UserStore.updateUser(previousEmail, user);
                msg.setText("Profile updated!");
                passwordField.clear();
                confirmField.clear();
            }
        });
        return page(
                summaryCards(
                        card("Account Name", user.getUsername(), "Profile name currently in use"),
                        card("Email", user.getEmail(), "Login and contact address"),
                        card("Security", "Password Update", "Change your password here when needed")),
                section("Profile Settings",
                        new Label("Update your profile details below. Password fields can stay empty if you do not want to change them."),
                        fieldGroup("Full Name", nameField),
                        fieldGroup("Email", emailField),
                        fieldGroup("New Password", passwordField),
                        fieldGroup("Confirm New Password", confirmField),
                        saveBtn,
                        msg));
    }

    private static Node createAdminSettingsPage(User adminUser) {
        TextField storeNameField = new TextField(ADMIN_SETTINGS.storeName);
        storeNameField.setPromptText("Store name");
        applySettingsFieldWidth(storeNameField);
        TextField branchEmailField = new TextField(ADMIN_SETTINGS.branchEmail);
        branchEmailField.setPromptText("Branch email");
        applySettingsFieldWidth(branchEmailField);
        TextField supportPhoneField = new TextField(ADMIN_SETTINGS.supportPhone);
        supportPhoneField.setPromptText("Support phone");
        applySettingsFieldWidth(supportPhoneField);
        TextField alertThresholdField = new TextField(String.valueOf(ADMIN_SETTINGS.lowStockThreshold));
        alertThresholdField.setPromptText("Low-stock threshold");
        applySettingsFieldWidth(alertThresholdField);
        PasswordField currentPasswordField = new PasswordField();
        currentPasswordField.setPromptText("Current password");
        applySettingsFieldWidth(currentPasswordField);
        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("New password");
        applySettingsFieldWidth(newPasswordField);
        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm new password");
        applySettingsFieldWidth(confirmPasswordField);
        Label feedbackLabel = new Label();
        feedbackLabel.setStyle("-fx-text-fill: #1cb0e6; -fx-font-size: 12px;");

        Button saveButton = new Button("Save Settings");
        saveButton.getStyleClass().add("primary-action");
        Button resetButton = new Button("Reset");
        resetButton.getStyleClass().addAll("nav-button", "secondary-button");

        saveButton.setOnAction(event -> {
            String storeName = storeNameField.getText().trim();
            String branchEmail = branchEmailField.getText().trim();
            String supportPhone = supportPhoneField.getText().trim();
            String thresholdText = alertThresholdField.getText().trim();
            if (storeName.isEmpty() || branchEmail.isEmpty() || supportPhone.isEmpty() || thresholdText.isEmpty()) {
                feedbackLabel.setText("Fill in all admin settings fields.");
                return;
            }
            if (!branchEmail.matches("^.+@.+\\..+$")) {
                feedbackLabel.setText("Enter a valid branch email.");
                return;
            }
            try {
                int threshold = Integer.parseInt(thresholdText);
                if (threshold < 0) {
                    feedbackLabel.setText("Threshold must be zero or more.");
                    return;
                }
                ADMIN_SETTINGS.storeName = storeName;
                ADMIN_SETTINGS.branchEmail = branchEmail;
                ADMIN_SETTINGS.supportPhone = supportPhone;
                ADMIN_SETTINGS.lowStockThreshold = threshold;
                feedbackLabel.setText("Admin settings saved.");
            } catch (NumberFormatException exception) {
                feedbackLabel.setText("Threshold must be a number.");
            }
        });

        Button changePasswordButton = new Button("Change Admin Password");
        changePasswordButton.getStyleClass().add("primary-action");
        changePasswordButton.setOnAction(event -> {
            String currentPassword = currentPasswordField.getText();
            String newPassword = newPasswordField.getText();
            String confirmPassword = confirmPasswordField.getText();

            if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                feedbackLabel.setText("Fill in all password fields.");
                return;
            }
            if (!adminUser.matchesPassword(currentPassword)) {
                feedbackLabel.setText("Current password is incorrect.");
                return;
            }
            if (newPassword.length() < 6) {
                feedbackLabel.setText("New password must be at least 6 characters.");
                return;
            }
            if (!newPassword.equals(confirmPassword)) {
                feedbackLabel.setText("New password and confirmation do not match.");
                return;
            }

            adminUser.setPassword(newPassword);
            UserStore.updateUser(adminUser.getEmail(), adminUser);
            currentPasswordField.clear();
            newPasswordField.clear();
            confirmPasswordField.clear();
            feedbackLabel.setText("Admin password updated successfully.");
        });

        resetButton.setOnAction(event -> {
            storeNameField.setText(ADMIN_SETTINGS.storeName);
            branchEmailField.setText(ADMIN_SETTINGS.branchEmail);
            supportPhoneField.setText(ADMIN_SETTINGS.supportPhone);
            alertThresholdField.setText(String.valueOf(ADMIN_SETTINGS.lowStockThreshold));
            feedbackLabel.setText("Form reset to saved values.");
        });

        return page(
                summaryCards(
                        card("Store", ADMIN_SETTINGS.storeName, "Current pharmacy profile"),
                        card("Branch Email", ADMIN_SETTINGS.branchEmail, "Primary pharmacy contact"),
                        card("Low Stock Alert", String.valueOf(ADMIN_SETTINGS.lowStockThreshold), "Alert level for inventory review")),
                section("Admin Preferences",
                        fieldGroup("Store Name", storeNameField),
                        fieldGroup("Branch Email", branchEmailField),
                        fieldGroup("Support Phone", supportPhoneField),
                        fieldGroup("Low-Stock Threshold", alertThresholdField),
                        new HBox(12, saveButton, resetButton),
                        section("Admin Password",
                                fieldGroup("Current Password", currentPasswordField),
                                fieldGroup("New Password", newPasswordField),
                                fieldGroup("Confirm Password", confirmPasswordField),
                                changePasswordButton),
                        feedbackLabel));
    }

    private static void applyTheme(Node node, String themeName) {
        DashboardShell shell;
        if (node instanceof DashboardShell dashboardShell) {
            shell = dashboardShell;
        } else if (node.getScene() != null && node.getScene().getRoot() instanceof DashboardShell dashboardShell) {
            shell = dashboardShell;
        } else {
            return;
        }

        shell.getStyleClass().removeAll("theme-ocean", "theme-forest", "theme-sunset");
        switch (themeName == null ? "Ocean" : themeName) {
            case "Forest" -> shell.getStyleClass().add("theme-forest");
            case "Sunset" -> shell.getStyleClass().add("theme-sunset");
            default -> shell.getStyleClass().add("theme-ocean");
        }
    }

    private static VBox page(Node... nodes) {
        VBox box = new VBox(18, nodes);
        return box;
    }

    private static HBox summaryCards(Node... cards) {
        HBox box = new HBox(16, cards);
        box.getStyleClass().add("card-row");
        return box;
    }

    private static HBox compactSummaryCards(Node... cards) {
        HBox box = summaryCards(cards);
        box.getStyleClass().add("compact-card-row");
        return box;
    }

    private static VBox card(String title, String value, String note) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("metric-title");

        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("metric-value");

        Label noteLabel = new Label(note);
        noteLabel.getStyleClass().add("metric-note");
        noteLabel.setWrapText(true);

        VBox box = new VBox(8, titleLabel, valueLabel, noteLabel);
        box.getStyleClass().add("metric-card");
        HBox.setHgrow(box, Priority.ALWAYS);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    private static VBox section(String title, Node... rows) {
        Label heading = new Label(title);
        heading.getStyleClass().add("block-title");

        VBox rowsBox = new VBox(10, rows);
        VBox wrapper = new VBox(14, heading, rowsBox);
        wrapper.getStyleClass().add("content-block");
        return wrapper;
    }

    private static Label styledSectionLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("block-title");
        return label;
    }

    private static VBox fieldGroup(String labelText, Region input) {
        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");
        VBox box = new VBox(8, label, input);
        VBox.setVgrow(input, Priority.NEVER);
        return box;
    }

    private static void applySettingsFieldWidth(Region input) {
        input.setMaxWidth(420);
        input.setPrefWidth(420);
    }

    private static HBox tableRow(String primary, String secondary, String status, String action) {
        Label primaryLabel = new Label(primary);
        primaryLabel.getStyleClass().add("row-title");

        Label secondaryLabel = new Label(secondary);
        secondaryLabel.getStyleClass().add("row-muted");

        Label statusLabel = new Label(status);
        statusLabel.getStyleClass().addAll("pill", "status-pill");

        Label actionLabel = new Label(action);
        actionLabel.getStyleClass().add("row-action");

        VBox left = new VBox(4, primaryLabel, secondaryLabel);
        HBox row = new HBox(16, left, spacer(), statusLabel, actionLabel);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("table-row");
        return row;
    }

    private static HBox infoRow(String primary, String secondary, String value, String action) {
        Label primaryLabel = new Label(primary);
        primaryLabel.getStyleClass().add("row-title");

        Label secondaryLabel = new Label(secondary);
        secondaryLabel.getStyleClass().add("row-muted");

        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("row-value");

        Label actionLabel = new Label(action);
        actionLabel.getStyleClass().addAll("pill", "action-pill");

        VBox left = new VBox(4, primaryLabel, secondaryLabel);
        HBox row = new HBox(16, left, spacer(), valueLabel, actionLabel);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("table-row");
        return row;
    }

    private static StackPane searchStrip(String prompt) {
        Label label = new Label(prompt);
        label.getStyleClass().add("search-placeholder");
        StackPane pane = new StackPane(label);
        pane.getStyleClass().add("search-strip");
        pane.setPadding(new Insets(18));
        return pane;
    }

    private static void resetMedicineEditor(
            Medicine[] editingMedicine,
            TextField nameField,
            TextField priceField,
            TextField stockField,
            TextField gramField,
            TextArea descriptionArea,
            Label selectedMedicineTitle,
            Label detailLabel,
            Label feedbackLabel,
            Button saveButton,
            Button deleteButton) {
        editingMedicine[0] = null;
        selectedMedicineTitle.setText("No medicine selected");
        nameField.clear();
        priceField.clear();
        stockField.clear();
        gramField.clear();
        descriptionArea.clear();
        detailLabel.setText("Select a medicine from the table to view and edit its details.");
        feedbackLabel.setText("");
        saveButton.setText("Add Medicine");
        deleteButton.setDisable(true);
    }

    private static VBox createDashboardHeader(String panelTitle) {
        Label titleLabel = new Label("Pharmacy Center");
        titleLabel.getStyleClass().add("app-header-title");
        Label subtitleLabel = new Label("Current area: " + panelTitle + " | Review activity, update records, and keep medicine information complete.");
        subtitleLabel.getStyleClass().add("app-header-subtitle");
        VBox box = new VBox(4, titleLabel, subtitleLabel);
        box.getStyleClass().add("dashboard-header");
        return box;
    }

    private static <T> void refreshPagedTable(
            TableView<T> tableView,
            SortedList<T> items,
            Pagination pagination,
            int pageSize) {
        int safePageSize = Math.max(1, pageSize);
        int itemCount = items.size();
        int pageCount = Math.max(1, (int) Math.ceil((double) itemCount / safePageSize));
        int currentPage = Math.min(pagination.getCurrentPageIndex(), pageCount - 1);

        if (pagination.getPageCount() != pageCount) {
            pagination.setPageCount(pageCount);
        }
        pagination.setMaxPageIndicatorCount(pageCount);
        if (pagination.getCurrentPageIndex() != currentPage) {
            pagination.setCurrentPageIndex(currentPage);
        }

        int fromIndex = currentPage * safePageSize;
        int toIndex = Math.min(fromIndex + safePageSize, itemCount);
        if (fromIndex > toIndex) {
            fromIndex = 0;
            toIndex = Math.min(safePageSize, itemCount);
        }

        tableView.setItems(FXCollections.observableArrayList(items.subList(fromIndex, toIndex)));
    }

    private static <T> void revealPagedItem(
            TableView<T> tableView,
            SortedList<T> items,
            Pagination pagination,
            int pageSize,
            T itemToReveal) {
        if (itemToReveal == null) {
            return;
        }

        int safePageSize = Math.max(1, pageSize);
        int itemIndex = items.indexOf(itemToReveal);
        if (itemIndex < 0) {
            refreshPagedTable(tableView, items, pagination, safePageSize);
            return;
        }

        int targetPage = itemIndex / safePageSize;
        if (pagination.getCurrentPageIndex() != targetPage) {
            pagination.setCurrentPageIndex(targetPage);
        }
        refreshPagedTable(tableView, items, pagination, safePageSize);
        tableView.getSelectionModel().select(itemToReveal);
        tableView.scrollTo(itemToReveal);
    }

    private static void clearUserSelection(
            User[] selectedUser,
            TextField nameField,
            TextField emailField,
            ComboBox<UserRole> roleBox,
            PasswordField passwordField,
            TextArea detailArea,
            Label feedbackLabel,
            Button saveButton,
            Button deleteButton) {
        selectedUser[0] = null;
        nameField.clear();
        emailField.clear();
        roleBox.setValue(UserRole.USER);
        passwordField.clear();
        detailArea.setText("Select a user to view purchase history.");
        feedbackLabel.setText("");
        saveButton.setText("Create User");
        deleteButton.setDisable(true);
    }

    private static String buildPurchaseHistoryText(User user) {
        StringBuilder builder = new StringBuilder();
        builder.append("Purchase history for ").append(user.getUsername()).append(System.lineSeparator());
        builder.append("Email: ").append(user.getEmail()).append(System.lineSeparator());
        builder.append("Role: ").append(user.getRole()).append(System.lineSeparator()).append(System.lineSeparator());

        List<Purchase> purchases = user.getPurchaseHistory();
        if (purchases.isEmpty()) {
            builder.append("No purchases yet.");
            return builder.toString();
        }

        for (Purchase purchase : purchases) {
            builder.append(String.format(
                    "%s | Qty: %d | Total: $%.2f | %s%n",
                    purchase.getMedicineName(),
                    purchase.getQuantity(),
                    purchase.getTotalPrice(),
                    purchase.getDateTime().toLocalDate()));
        }
        return builder.toString();
    }

    private static String buildOrderDetailText(OrderRecord order) {
        return "Order ID: " + order.id() + System.lineSeparator()
                + "Customer: " + order.customer() + System.lineSeparator()
                + "Medicine: " + order.medicine() + System.lineSeparator()
                + "Quantity: " + order.quantity() + System.lineSeparator()
                + "Status: " + order.status() + System.lineSeparator()
                + "Fulfillment: " + order.fulfillment() + System.lineSeparator()
                + "Note: " + order.note();
    }

    private static Label detailLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("detail-label");
        return label;
    }

    private static VBox miniMetricCard(String title, Label valueLabel, String subtitle) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("mini-metric-title");
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.getStyleClass().add("mini-metric-note");
        subtitleLabel.setWrapText(true);
        VBox box = new VBox(4, titleLabel, valueLabel, subtitleLabel);
        box.getStyleClass().add("mini-metric-card");
        box.setPrefWidth(120);
        return box;
    }

    private static VBox infoBlock(String title, Label contentLabel) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("block-title");
        VBox box = new VBox(8, titleLabel, contentLabel);
        box.getStyleClass().add("detail-info-block");
        return box;
    }

    private static String statusStyleClass(String status) {
        return switch (status) {
            case "Pending" -> "cell-pill-pending";
            case "Approved" -> "cell-pill-approved";
            case "Packed" -> "cell-pill-packed";
            case "Dispatched" -> "cell-pill-dispatched";
            case "Completed" -> "cell-pill-completed";
            default -> "cell-pill-pending";
        };
    }

    private static void exportReport(
            Window owner,
            String fileName,
            String title,
            List<String> headers,
            List<String[]> rows,
            boolean pdf,
            Label feedbackLabel) {
        try {
            boolean exported = pdf
                    ? ReportExporter.exportPdf(owner, fileName, title, headers, rows)
                    : ReportExporter.exportExcel(owner, fileName, title, headers, rows);
            if (exported) {
                feedbackLabel.setText((pdf ? "PDF" : "Excel") + " report exported successfully.");
            } else {
                feedbackLabel.setText("Export canceled.");
            }
        } catch (java.io.IOException exception) {
            feedbackLabel.setText("Export failed: " + exception.getMessage());
        }
    }

    private static String buildReportPreview() {
        return "Revenue: $" + String.format("%.2f", calculateTotalRevenue()) + System.lineSeparator()
                + "Registered users: " + UserStore.getAllUsers().size() + System.lineSeparator()
                + "Medicines in catalog: " + MedicineStore.getMedicines().size() + System.lineSeparator()
                + "Total purchases: " + buildPurchaseReportRows().size() + System.lineSeparator()
                + "Best seller: " + findBestSellingMedicine();
    }

    private static List<String[]> buildMedicineReportRows() {
        return MedicineStore.getMedicines().stream()
                .map(medicine -> new String[] {
                        medicine.getName(),
                        medicine.getGram(),
                        String.format("$%.2f", medicine.getPrice()),
                        String.valueOf(medicine.getStock())
                })
                .toList();
    }

    private static List<String[]> buildUserReportRows() {
        return UserStore.getAllUsers().stream()
                .map(user -> new String[] {
                        user.getUsername(),
                        user.getEmail(),
                        user.getRole().name(),
                        String.valueOf(user.getPurchaseHistory().size()),
                        String.format("$%.2f", totalSpentBy(user))
                })
                .toList();
    }

    private static List<String[]> buildPurchaseReportRows() {
        return UserStore.getAllUsers().stream()
                .flatMap(user -> user.getPurchaseHistory().stream()
                        .map(purchase -> new String[] {
                                user.getUsername(),
                                purchase.getMedicineName(),
                                String.valueOf(purchase.getQuantity()),
                                String.format("$%.2f", purchase.getTotalPrice()),
                                purchase.getDateTime().toString()
                        }))
                .toList();
    }

    private static double calculateTotalRevenue() {
        return UserStore.getAllUsers().stream()
                .flatMap(user -> user.getPurchaseHistory().stream())
                .mapToDouble(Purchase::getTotalPrice)
                .sum();
    }

    private static double totalSpentBy(User user) {
        return user.getPurchaseHistory().stream()
                .mapToDouble(Purchase::getTotalPrice)
                .sum();
    }

    private static String findBestSellingMedicine() {
        return UserStore.getAllUsers().stream()
                .flatMap(user -> user.getPurchaseHistory().stream())
                .collect(java.util.stream.Collectors.groupingBy(Purchase::getMedicineName, java.util.stream.Collectors.summingInt(Purchase::getQuantity)))
                .entrySet()
                .stream()
                .max(java.util.Map.Entry.comparingByValue())
                .map(java.util.Map.Entry::getKey)
                .orElse("No sales yet");
    }

    private static long countLowStockMedicines() {
        return MedicineStore.getMedicines().stream()
                .filter(medicine -> medicine.getStock() < 20)
                .count();
    }

    private static long countUsersByRole(UserRole role) {
        return UserStore.getAllUsers().stream()
                .filter(user -> user.getRole() == role)
                .count();
    }

    private static final class AdminSettings {
        private String storeName = "Pharmacy Center Main Branch";
        private String branchEmail = "support@mediflow.com";
        private String supportPhone = "+254 700 123 456";
        private int lowStockThreshold = 20;
        private String themeName = "Ocean";
        private boolean notificationsEnabled = true;
        private boolean backupsEnabled = true;
    }

    private static final class NavigationItem {
        private final String title;
        private final String subtitle;
        private final Supplier<Node> contentFactory;
        private Button button;

        private NavigationItem(String title, String subtitle, Supplier<Node> contentFactory) {
            this.title = title;
            this.subtitle = subtitle;
            this.contentFactory = contentFactory;
        }

        private String title() {
            return title;
        }

        private String subtitle() {
            return subtitle;
        }

        private Supplier<Node> contentFactory() {
            return contentFactory;
        }

        private Button button() {
            return button;
        }

        private void setButton(Button button) {
            this.button = button;
        }
    }

    private static final class OrderRecord {
        private final String id;
        private final String customer;
        private final String medicine;
        private final int quantity;
        private String status;
        private String fulfillment;
        private String note;

        private OrderRecord(String id, String customer, String medicine, int quantity, String status, String fulfillment, String note) {
            this.id = id;
            this.customer = customer;
            this.medicine = medicine;
            this.quantity = quantity;
            this.status = status;
            this.fulfillment = fulfillment;
            this.note = note;
        }

        private String id() {
            return id;
        }

        private String customer() {
            return customer;
        }

        private String medicine() {
            return medicine;
        }

        private int quantity() {
            return quantity;
        }

        private String status() {
            return status;
        }

        private String fulfillment() {
            return fulfillment;
        }

        private String note() {
            return note;
        }

        private void setStatus(String status) {
            this.status = status;
        }

        private void setFulfillment(String fulfillment) {
            this.fulfillment = fulfillment;
        }

        private void setNote(String note) {
            this.note = note;
        }
    }
}
