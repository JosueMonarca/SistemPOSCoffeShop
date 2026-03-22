package com.cafeteria.pos.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import com.cafeteria.pos.MainApp;
import com.cafeteria.pos.model.*;
import com.cafeteria.pos.service.DataService;

import java.util.List;
import java.util.Optional;

public class UsersView {
    private BorderPane root;
    private DataService dataService;
    private User currentUser;
    private Stage primaryStage;
    private TableView<User> tableView;

    public UsersView(Stage primaryStage, User currentUser) {
        this.primaryStage = primaryStage;
        this.currentUser = currentUser;
        this.dataService = MainApp.getDataService();
        buildUI();
    }

    private void buildUI() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #F5F5F5;");

        HBox headerBox = new HBox();
        headerBox.setStyle("-fx-background-color: white; -fx-border-color: #DDDDDD; -fx-border-width: 0 0 1 0;");
        headerBox.setPadding(new Insets(15, 20, 15, 20));
        headerBox.setSpacing(15);
        headerBox.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("👥 Gestión de Usuarios");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        titleLabel.setStyle("-fx-text-fill: #6F4E37;");

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        if (!currentUser.isAdmin()) {
            MainApp.showAlert(primaryStage, "Acceso Denegado", "Solo los administradores pueden gestionar usuarios", Alert.AlertType.WARNING);
        }

        Button addButton = new Button("➕ Agregar Usuario");
        addButton.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand;");
        addButton.setOnAction(e -> showAddUserDialog());
        addButton.setDisable(!currentUser.isAdmin());

        headerBox.getChildren().addAll(titleLabel, spacer, addButton);

        VBox contentBox = new VBox();
        contentBox.setPadding(new Insets(15));
        contentBox.setSpacing(10);

        tableView = new TableView<>();
        tableView.setStyle("-fx-background-color: white; -fx-border-color: #DDDDDD;");
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<User, String> nameCol = new TableColumn<>("Nombre Completo");
        nameCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getNombreCompleto()));

        TableColumn<User, String> usernameCol = new TableColumn<>("Usuario");
        usernameCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getUsername()));
        usernameCol.setPrefWidth(120);

        TableColumn<User, String> roleCol = new TableColumn<>("Rol");
        roleCol.setCellValueFactory(cell -> {
            Role role = cell.getValue().getRole();
            String roleStr = role == Role.ADMIN ? "👑 Administrador" : "💼 Cajero";
            return new javafx.beans.property.SimpleStringProperty(roleStr);
        });
        roleCol.setPrefWidth(140);

        TableColumn<User, String> statusCol = new TableColumn<>("Estado");
        statusCol.setCellValueFactory(cell -> {
            User u = cell.getValue();
            String status = u.isActive() ? "✅ Activo" : "❌ Inactivo";
            return new javafx.beans.property.SimpleStringProperty(status);
        });
        statusCol.setPrefWidth(100);

        TableColumn<User, String> dateCol = new TableColumn<>("Fecha Creación");
        dateCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getFechaCreacion()));
        dateCol.setPrefWidth(120);

        TableColumn<User, Void> actionsCol = new TableColumn<>("Acciones");
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn = new Button("✏️");
            private final Button resetBtn = new Button("🔑");
            private final Button toggleBtn = new Button("");
            private final HBox hbox = new HBox(5, editBtn, resetBtn, toggleBtn);

            {
                editBtn.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-padding: 5 10; -fx-cursor: hand;");
                resetBtn.setStyle("-fx-background-color: #F39C12; -fx-text-fill: white; -fx-padding: 5 10; -fx-cursor: hand;");
                editBtn.setOnAction(e -> {
                    User user = getTableView().getItems().get(getIndex());
                    showEditUserDialog(user);
                });
                resetBtn.setOnAction(e -> {
                    User user = getTableView().getItems().get(getIndex());
                    showResetPasswordDialog(user);
                });
                hbox.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (!empty) {
                    User user = getTableView().getItems().get(getIndex());
                    if (user.isActive()) {
                        toggleBtn.setText("🚫");
                        toggleBtn.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white; -fx-padding: 5 10; -fx-cursor: hand;");
                    } else {
                        toggleBtn.setText("✅");
                        toggleBtn.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-padding: 5 10; -fx-cursor: hand;");
                    }
                    toggleBtn.setOnAction(e -> toggleUserStatus(user));
                    setGraphic(hbox);
                } else {
                    setGraphic(null);
                }
            }
        });
        actionsCol.setPrefWidth(150);

        tableView.getColumns().addAll(nameCol, usernameCol, roleCol, statusCol, dateCol, actionsCol);

        refreshData();

        VBox.setVgrow(tableView, Priority.ALWAYS);
        contentBox.getChildren().add(tableView);

        root.setTop(headerBox);
        root.setCenter(contentBox);
    }

    private void refreshData() {
        tableView.getItems().clear();
        tableView.getItems().addAll(dataService.getUsers());
    }

    private void showAddUserDialog() {
        if (!currentUser.isAdmin()) {
            return;
        }

        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle("Agregar Usuario");
        dialog.setHeaderText("Ingrese los datos del nuevo usuario");
        dialog.initOwner(primaryStage);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField();
        TextField usernameField = new TextField();
        PasswordField passwordField = new PasswordField();
        PasswordField confirmField = new PasswordField();
        ComboBox<Role> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll(Role.ADMIN, Role.CASHIER);
        roleCombo.setValue(Role.CASHIER);

        grid.add(new Label("Nombre Completo:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Usuario:"), 0, 1);
        grid.add(usernameField, 1, 1);
        grid.add(new Label("Contraseña:"), 0, 2);
        grid.add(passwordField, 1, 2);
        grid.add(new Label("Confirmar Contraseña:"), 0, 3);
        grid.add(confirmField, 1, 3);
        grid.add(new Label("Rol:"), 0, 4);
        grid.add(roleCombo, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                String name = nameField.getText().trim();
                String username = usernameField.getText().trim();
                String password = passwordField.getText();
                String confirm = confirmField.getText();
                Role role = roleCombo.getValue();

                if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
                    MainApp.showAlert(primaryStage, "Error", "Todos los campos son requeridos", Alert.AlertType.ERROR);
                    return null;
                }

                if (!password.equals(confirm)) {
                    MainApp.showAlert(primaryStage, "Error", "Las contraseñas no coinciden", Alert.AlertType.ERROR);
                    return null;
                }

                for (User u : dataService.getUsers()) {
                    if (u.getUsername().equalsIgnoreCase(username)) {
                        MainApp.showAlert(primaryStage, "Error", "El nombre de usuario ya existe", Alert.AlertType.ERROR);
                        return null;
                    }
                }

                User user = new User(username, dataService.hashPassword(password), role, name);
                dataService.saveUser(user);
                dataService.addAuditEntry(currentUser.getId(), currentUser.getNombreCompleto(), "CREATE_USER", "USERS", "Creó usuario: " + username);
                
                return user;
            }
            return null;
        });

        Optional<User> result = dialog.showAndWait();
        result.ifPresent(u -> refreshData());
    }

    private void showEditUserDialog(User user) {
        if (!currentUser.isAdmin()) {
            return;
        }

        Dialog<User> dialog = new Dialog<>();
        dialog.setTitle("Editar Usuario");
        dialog.setHeaderText("Modifique los datos del usuario: " + user.getNombreCompleto());
        dialog.initOwner(primaryStage);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField(user.getNombreCompleto());
        ComboBox<Role> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll(Role.ADMIN, Role.CASHIER);
        roleCombo.setValue(user.getRole());

        grid.add(new Label("Nombre Completo:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Rol:"), 0, 1);
        grid.add(roleCombo, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                String name = nameField.getText().trim();
                Role role = roleCombo.getValue();

                if (name.isEmpty()) {
                    MainApp.showAlert(primaryStage, "Error", "El nombre es requerido", Alert.AlertType.ERROR);
                    return null;
                }

                user.setNombreCompleto(name);
                user.setRole(role);
                dataService.saveUser(user);
                dataService.addAuditEntry(currentUser.getId(), currentUser.getNombreCompleto(), "UPDATE_USER", "USERS", "Editó usuario: " + user.getUsername());
                
                return user;
            }
            return null;
        });

        Optional<User> result = dialog.showAndWait();
        result.ifPresent(u -> refreshData());
    }

    private void showResetPasswordDialog(User user) {
        if (!currentUser.isAdmin()) {
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Restablecer Contraseña");
        dialog.setHeaderText("Nueva contraseña para: " + user.getNombreCompleto());
        dialog.initOwner(primaryStage);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        VBox content = new VBox();
        content.setSpacing(15);
        content.setPadding(new Insets(20));

        PasswordField newPassField = new PasswordField();
        newPassField.setPromptText("Nueva contraseña");
        PasswordField confirmPassField = new PasswordField();
        confirmPassField.setPromptText("Confirmar contraseña");

        content.getChildren().addAll(new Label("Nueva Contraseña:"), newPassField, new Label("Confirmar:"), confirmPassField);
        dialog.getDialogPane().setContent(content);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String newPass = newPassField.getText();
            String confirm = confirmPassField.getText();

            if (!newPass.equals(confirm)) {
                MainApp.showAlert(primaryStage, "Error", "Las contraseñas no coinciden", Alert.AlertType.ERROR);
                return;
            }

            if (newPass.length() < 4) {
                MainApp.showAlert(primaryStage, "Error", "La contraseña debe tener al menos 4 caracteres", Alert.AlertType.ERROR);
                return;
            }

            user.setPassword(dataService.hashPassword(newPass));
            dataService.saveUser(user);
            dataService.addAuditEntry(currentUser.getId(), currentUser.getNombreCompleto(), "RESET_PASSWORD", "USERS", 
                    "Restableció contraseña de: " + user.getUsername());
            
            MainApp.showAlert(primaryStage, "Éxito", "Contraseña actualizada correctamente", Alert.AlertType.INFORMATION);
        }
    }

    private void toggleUserStatus(User user) {
        if (!currentUser.isAdmin()) {
            return;
        }

        if (user.getId().equals(currentUser.getId())) {
            MainApp.showAlert(primaryStage, "Error", "No puede desactivar su propio usuario", Alert.AlertType.WARNING);
            return;
        }

        String action = user.isActive() ? "desactivar" : "activar";
        Optional<ButtonType> result = MainApp.showConfirmation(primaryStage, "Confirmar", 
                "¿Está seguro de " + action + " al usuario " + user.getNombreCompleto() + "?");

        if (result.isPresent() && result.get() == ButtonType.OK) {
            user.setActive(!user.isActive());
            dataService.saveUser(user);
            dataService.addAuditEntry(currentUser.getId(), currentUser.getNombreCompleto(), "TOGGLE_USER", "USERS", 
                    (user.isActive() ? "Activó" : "Desactivó") + " usuario: " + user.getUsername());
            refreshData();
        }
    }

    public BorderPane getRoot() {
        return root;
    }
}
