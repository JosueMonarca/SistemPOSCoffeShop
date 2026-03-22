package com.cafeteria.pos;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import com.cafeteria.pos.model.User;
import com.cafeteria.pos.service.DataService;
import com.cafeteria.pos.view.MainView;

import java.util.Optional;

public class MainApp extends Application {
    private static Stage primaryStage;
    private static User currentUser;
    private static DataService dataService;

    public static void main(String[] args) {
        dataService = DataService.getInstance();
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("Cafetería La Semilla - Sistema POS");
        primaryStage.setMaximized(true);
        primaryStage.setMinWidth(1024);
        primaryStage.setMinHeight(768);
        
        showLoginScreen();
    }

    public static void showLoginScreen() {
        VBox loginContainer = new VBox();
        loginContainer.setAlignment(Pos.CENTER);
        loginContainer.setSpacing(0);
        loginContainer.setStyle("-fx-background-color: linear-gradient(to bottom, #6F4E37, #8B6F47);");

        VBox loginCard = new VBox();
        loginCard.setAlignment(Pos.CENTER);
        loginCard.setSpacing(20);
        loginCard.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 15, 0, 0, 0);");
        loginCard.setMaxWidth(400);
        loginCard.setPadding(new Insets(40));

        Label titleLabel = new Label("Cafetería La Semilla");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        titleLabel.setStyle("-fx-text-fill: #6F4E37;");

        Label subtitleLabel = new Label("Sistema de Punto de Venta");
        subtitleLabel.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 14));
        subtitleLabel.setStyle("-fx-text-fill: #666666;");

        Separator separator = new Separator();
        separator.setStyle("-fx-max-width: 200;");

        Label userLabel = new Label("Usuario");
        userLabel.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 14));
        userLabel.setStyle("-fx-text-fill: #333333;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Ingrese su usuario");
        usernameField.setStyle("-fx-background-radius: 5; -fx-border-radius: 5; -fx-border-color: #CCCCCC; -fx-padding: 12; -fx-font-size: 14; -fx-pref-width: 300;");
        usernameField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                usernameField.setStyle("-fx-background-radius: 5; -fx-border-radius: 5; -fx-border-color: #6F4E37; -fx-padding: 12; -fx-font-size: 14; -fx-pref-width: 300;");
            } else {
                usernameField.setStyle("-fx-background-radius: 5; -fx-border-radius: 5; -fx-border-color: #CCCCCC; -fx-padding: 12; -fx-font-size: 14; -fx-pref-width: 300;");
            }
        });

        Label passLabel = new Label("Contraseña");
        passLabel.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 14));
        passLabel.setStyle("-fx-text-fill: #333333;");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Ingrese su contraseña");
        passwordField.setStyle("-fx-background-radius: 5; -fx-border-radius: 5; -fx-border-color: #CCCCCC; -fx-padding: 12; -fx-font-size: 14; -fx-pref-width: 300;");
        passwordField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                passwordField.setStyle("-fx-background-radius: 5; -fx-border-radius: 5; -fx-border-color: #6F4E37; -fx-padding: 12; -fx-font-size: 14; -fx-pref-width: 300;");
            } else {
                passwordField.setStyle("-fx-background-radius: 5; -fx-border-radius: 5; -fx-border-color: #CCCCCC; -fx-padding: 12; -fx-font-size: 14; -fx-pref-width: 300;");
            }
        });

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #E74C3C; -fx-font-size: 12px;");
        errorLabel.setVisible(false);

        Button loginButton = new Button("Iniciar Sesión");
        loginButton.setStyle("-fx-background-color: #6F4E37; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 15 60; -fx-background-radius: 8; -fx-cursor: hand;");
        loginButton.setOnMouseEntered(e -> loginButton.setStyle("-fx-background-color: #5A3E2B; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 15 60; -fx-background-radius: 8; -fx-cursor: hand;"));
        loginButton.setOnMouseExited(e -> loginButton.setStyle("-fx-background-color: #6F4E37; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 15 60; -fx-background-radius: 8; -fx-cursor: hand;"));

        Label demoLabel = new Label("Demo: admin/admin123 | cajero/cajero123");
        demoLabel.setStyle("-fx-text-fill: #999999; -fx-font-size: 11px;");

        loginButton.setOnAction(e -> {
            try {
                String username = usernameField.getText().trim();
                String password = passwordField.getText();

                if (username.isEmpty() || password.isEmpty()) {
                    errorLabel.setText("Por favor complete todos los campos");
                    errorLabel.setVisible(true);
                    return;
                }

                System.out.println("Intentando login: " + username);
                User user = dataService.authenticate(username, password);
                System.out.println("Usuario encontrado: " + (user != null ? user.getUsername() : "null"));
                
                if (user != null) {
                    currentUser = user;
                    dataService.addAuditEntry(user.getId(), user.getNombreCompleto(), "LOGIN", "AUTH", "Inicio de sesión exitoso");
                    showMainScreen();
                } else {
                    errorLabel.setText("Usuario o contraseña incorrectos");
                    errorLabel.setVisible(true);
                    passwordField.clear();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                errorLabel.setText("Error: " + ex.getMessage());
                errorLabel.setVisible(true);
            }
        });

        passwordField.setOnAction(e -> loginButton.fire());

        loginCard.getChildren().addAll(
                titleLabel,
                subtitleLabel,
                separator,
                userLabel,
                usernameField,
                passLabel,
                passwordField,
                errorLabel,
                loginButton,
                demoLabel
        );

        loginContainer.getChildren().add(loginCard);

        Scene scene = new Scene(loginContainer);
        scene.getStylesheets().add(MainApp.class.getResource("/com/cafeteria/pos/css/styles.css").toExternalForm());
        
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void showMainScreen() {
        MainView mainView = new MainView(primaryStage, currentUser);
        Scene scene = new Scene(mainView.getRoot());
        scene.getStylesheets().add(MainApp.class.getResource("/com/cafeteria/pos/css/styles.css").toExternalForm());
        primaryStage.setScene(scene);
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static DataService getDataService() {
        return dataService;
    }

    public static void logout() {
        if (currentUser != null) {
            dataService.addAuditEntry(currentUser.getId(), currentUser.getNombreCompleto(), "LOGOUT", "AUTH", "Cierre de sesión");
        }
        currentUser = null;
        showLoginScreen();
    }

    public static void showAlert(Stage owner, String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.initOwner(owner);
        alert.showAndWait();
    }

    public static Optional<ButtonType> showConfirmation(Stage owner, String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.initOwner(owner);
        return alert.showAndWait();
    }
}
