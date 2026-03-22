package com.cafeteria.pos.view;

import java.util.List;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import com.cafeteria.pos.MainApp;
import com.cafeteria.pos.model.User;
import com.cafeteria.pos.model.Insumo;

public class MainView {
    private BorderPane root;
    private VBox sidebar;
    private StackPane contentArea;
    private User currentUser;
    private Stage primaryStage;
    private String currentView = "POS";

    public MainView(Stage primaryStage, User currentUser) {
        this.primaryStage = primaryStage;
        this.currentUser = currentUser;
        buildUI();
    }

    private void buildUI() {
        root = new BorderPane();
        
        sidebar = createSidebar();
        root.setLeft(sidebar);
        
        contentArea = new StackPane();
        root.setCenter(contentArea);

        showPOSView();
        checkLowStock();
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox();
        sidebar.setStyle("-fx-background-color: #6F4E37; -fx-pref-width: 220;");
        sidebar.setSpacing(5);
        sidebar.setPadding(new Insets(0));

        Label logoLabel = new Label("☕ Cafetería\nLa Semilla");
        logoLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        logoLabel.setStyle("-fx-text-fill: white; -fx-padding: 20 15;");
        logoLabel.setWrapText(true);

        Separator separator = new Separator();
        separator.setStyle("-fx-background-color: rgba(255,255,255,0.3);");

        VBox menuItems = new VBox();
        menuItems.setSpacing(3);
        menuItems.setPadding(new Insets(10, 0, 10, 0));

        Button posButton = createMenuButton("💰", "Punto de Venta", "POS");
        Button inventoryButton = createMenuButton("📦", "Inventario", "Inventory");
        Button productsButton = createMenuButton("🧾", "Productos", "Products");
        Button usersButton = createMenuButton("👥", "Usuarios", "Users");
        Button reportsButton = createMenuButton("📊", "Reportes", "Reports");
        Button configButton = createMenuButton("⚙️", "Configuración", "Config");

        if (!currentUser.isAdmin()) {
            usersButton.setDisable(true);
            usersButton.setOpacity(0.5);
            configButton.setDisable(true);
            configButton.setOpacity(0.5);
        }

        menuItems.getChildren().addAll(
                posButton,
                inventoryButton,
                productsButton,
                usersButton,
                reportsButton,
                configButton
        );

        VBox bottomSection = new VBox();
        bottomSection.setPadding(new Insets(10, 15, 15, 15));
        bottomSection.setSpacing(10);

        Label userLabel = new Label("👤 " + currentUser.getNombreCompleto());
        userLabel.setFont(Font.font("Segoe UI", 12));
        userLabel.setStyle("-fx-text-fill: rgba(255,255,255,0.8);");

        Label roleLabel = new Label(currentUser.isAdmin() ? "Administrador" : "Cajero");
        roleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
        roleLabel.setStyle("-fx-text-fill: #E67E22;");

        Button logoutButton = new Button("Cerrar Sesión");
        logoutButton.setStyle("-fx-background-color: rgba(231,76,60,0.8); -fx-text-fill: white; -fx-padding: 10; -fx-background-radius: 5; -fx-cursor: hand; -fx-pref-width: 100%;");
        logoutButton.setOnAction(e -> MainApp.logout());

        bottomSection.getChildren().addAll(userLabel, roleLabel, logoutButton);

        VBox.setVgrow(menuItems, javafx.scene.layout.Priority.ALWAYS);

        sidebar.getChildren().addAll(logoLabel, separator, menuItems, bottomSection);

        return sidebar;
    }

    private Button createMenuButton(String icon, String text, String viewName) {
        Button button = new Button(icon + "  " + text);
        button.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 12 15; -fx-cursor: hand; -fx-pref-width: 220; -fx-graphic-text-gap: 10; -fx-content-display: left;");
        button.setAlignment(Pos.CENTER_LEFT);
        
        button.setOnMouseEntered(e -> button.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 12 15; -fx-cursor: hand; -fx-pref-width: 220; -fx-graphic-text-gap: 10; -fx-content-display: left;"));
        button.setOnMouseExited(e -> {
            if (!viewName.equals(currentView)) {
                button.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 12 15; -fx-cursor: hand; -fx-pref-width: 220; -fx-graphic-text-gap: 10; -fx-content-display: left;");
            }
        });

        button.setOnAction(e -> {
            currentView = viewName;
            updateMenuStyles();
            showView(viewName);
        });

        if (viewName.equals(currentView)) {
            button.setStyle("-fx-background-color: rgba(255,255,255,0.2); -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 12 15; -fx-cursor: hand; -fx-pref-width: 220; -fx-graphic-text-gap: 10; -fx-content-display: left;");
        }

        return button;
    }

    private void updateMenuStyles() {
        for (javafx.scene.Node node : ((VBox) sidebar.getChildren().get(2)).getChildren()) {
            if (node instanceof Button) {
                Button btn = (Button) node;
                String currentText = btn.getText();
                if (currentText.contains("Punto de Venta")) {
                    btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 12 15; -fx-cursor: hand; -fx-pref-width: 220; -fx-graphic-text-gap: 10; -fx-content-display: left;");
                } else if (currentText.contains("Inventario")) {
                    btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 12 15; -fx-cursor: hand; -fx-pref-width: 220; -fx-graphic-text-gap: 10; -fx-content-display: left;");
                } else if (currentText.contains("Productos")) {
                    btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 12 15; -fx-cursor: hand; -fx-pref-width: 220; -fx-graphic-text-gap: 10; -fx-content-display: left;");
                } else if (currentText.contains("Usuarios")) {
                    btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 12 15; -fx-cursor: hand; -fx-pref-width: 220; -fx-graphic-text-gap: 10; -fx-content-display: left;");
                } else if (currentText.contains("Reportes")) {
                    btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 12 15; -fx-cursor: hand; -fx-pref-width: 220; -fx-graphic-text-gap: 10; -fx-content-display: left;");
                } else if (currentText.contains("Configuración")) {
                    btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 12 15; -fx-cursor: hand; -fx-pref-width: 220; -fx-graphic-text-gap: 10; -fx-content-display: left;");
                }
            }
        }
    }

    private void showView(String viewName) {
        contentArea.getChildren().clear();
        
        switch (viewName) {
            case "POS":
                POSView posView = new POSView(primaryStage, currentUser);
                contentArea.getChildren().add(posView.getRoot());
                break;
            case "Inventory":
                InventoryView inventoryView = new InventoryView(primaryStage, currentUser);
                contentArea.getChildren().add(inventoryView.getRoot());
                break;
            case "Products":
                ProductsView productsView = new ProductsView(primaryStage, currentUser);
                contentArea.getChildren().add(productsView.getRoot());
                break;
            case "Users":
                UsersView usersView = new UsersView(primaryStage, currentUser);
                contentArea.getChildren().add(usersView.getRoot());
                break;
            case "Reports":
                ReportsView reportsView = new ReportsView(primaryStage, currentUser);
                contentArea.getChildren().add(reportsView.getRoot());
                break;
            case "Config":
                ConfigView configView = new ConfigView(primaryStage, currentUser);
                contentArea.getChildren().add(configView.getRoot());
                break;
        }
    }

    private void showPOSView() {
        showView("POS");
    }

    private void checkLowStock() {
        List<Insumo> lowStockItems = MainApp.getDataService().getInsumosConStockBajo();
        if (!lowStockItems.isEmpty()) {
            StringBuilder message = new StringBuilder("Los siguientes insumos tienen stock bajo:\n\n");
            for (Insumo insumo : lowStockItems) {
                message.append(String.format("• %s: %.2f (mín: %.2f)\n", 
                        insumo.getNombre(), 
                        insumo.getStockActual(), 
                        insumo.getStockMinimo()));
            }
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("⚠️ Alerta de Stock Bajo");
            alert.setHeaderText("Inventario Crítico");
            alert.setContentText(message.toString());
            alert.initOwner(primaryStage);
            alert.show();
        }
    }

    public BorderPane getRoot() {
        return root;
    }
}
