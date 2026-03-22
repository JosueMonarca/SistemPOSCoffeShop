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

import java.util.Optional;

public class ConfigView {
    private BorderPane root;
    private DataService dataService;
    private User currentUser;
    private Stage primaryStage;

    private TextField businessNameField;
    private TextField rfcField;
    private TextField addressField;
    private TextField phoneField;
    private TextField emailField;
    private TextField ivaField;
    private CheckBox lowStockCheck;
    private CheckBox demoModeCheck;

    public ConfigView(Stage primaryStage, User currentUser) {
        this.primaryStage = primaryStage;
        this.currentUser = currentUser;
        this.dataService = MainApp.getDataService();
        buildUI();
    }

    private void buildUI() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #F5F5F5;");

        if (!currentUser.isAdmin()) {
            MainApp.showAlert(primaryStage, "Acceso Denegado", "Solo los administradores pueden acceder a configuración", Alert.AlertType.WARNING);
        }

        VBox headerBox = new VBox();
        headerBox.setStyle("-fx-background-color: white; -fx-border-color: #DDDDDD; -fx-border-width: 0 0 1 0;");
        headerBox.setPadding(new Insets(15, 20, 15, 20));

        Label titleLabel = new Label("⚙️ Configuración del Sistema");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        titleLabel.setStyle("-fx-text-fill: #6F4E37;");

        headerBox.getChildren().add(titleLabel);

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setStyle("-fx-background-color: transparent; -fx-border-width: 0;");
        scrollPane.setFitToWidth(true);

        VBox contentBox = new VBox();
        contentBox.setSpacing(20);
        contentBox.setPadding(new Insets(20));

        VBox businessSection = createSection("🏪 Datos del Negocio",
                "Configure la información que aparecerá en los tickets y reportes");
        
        GridPane businessGrid = new GridPane();
        businessGrid.setHgap(15);
        businessGrid.setVgap(12);

        businessNameField = new TextField(dataService.getConfig().getNombreNegocio());
        businessNameField.setStyle("-fx-font-size: 14px; -fx-pref-width: 300;");
        
        rfcField = new TextField(dataService.getConfig().getRfc());
        rfcField.setStyle("-fx-font-size: 14px; -fx-pref-width: 200;");
        
        addressField = new TextField(dataService.getConfig().getDireccion());
        addressField.setStyle("-fx-font-size: 14px; -fx-pref-width: 400;");
        
        phoneField = new TextField(dataService.getConfig().getTelefono());
        phoneField.setStyle("-fx-font-size: 14px; -fx-pref-width: 200;");

        businessGrid.add(new Label("Nombre del Negocio:"), 0, 0);
        businessGrid.add(businessNameField, 1, 0);
        businessGrid.add(new Label("RFC:"), 0, 1);
        businessGrid.add(rfcField, 1, 1);
        businessGrid.add(new Label("Dirección:"), 0, 2);
        businessGrid.add(addressField, 1, 2);
        businessGrid.add(new Label("Teléfono:"), 0, 3);
        businessGrid.add(phoneField, 1, 3);

        businessSection.getChildren().add(businessGrid);

        VBox fiscalSection = createSection("📋 Configuración Fiscal",
                "Configure los parámetros fiscales del sistema");

        GridPane fiscalGrid = new GridPane();
        fiscalGrid.setHgap(15);
        fiscalGrid.setVgap(12);

        ivaField = new TextField(String.valueOf(dataService.getConfig().getTasaIva() * 100));
        ivaField.setStyle("-fx-font-size: 14px; -fx-pref-width: 100;");

        fiscalGrid.add(new Label("Tasa de IVA (%):"), 0, 0);
        fiscalGrid.add(ivaField, 1, 0);
        fiscalGrid.add(new Label("%"), 2, 0);

        fiscalSection.getChildren().add(fiscalGrid);

        VBox notificationSection = createSection("🔔 Notificaciones",
                "Configure cómo recibir alertas del sistema");

        GridPane notifGrid = new GridPane();
        notifGrid.setHgap(15);
        notifGrid.setVgap(12);

        emailField = new TextField(dataService.getConfig().getEmailNotificaciones());
        emailField.setStyle("-fx-font-size: 14px; -fx-pref-width: 300;");
        emailField.setPromptText("email@ejemplo.com");

        lowStockCheck = new CheckBox("Recibir alertas de stock bajo");
        lowStockCheck.setSelected(dataService.getConfig().isNotificacionesStockBajo());

        notifGrid.add(new Label("Email para notificaciones:"), 0, 0);
        notifGrid.add(emailField, 1, 0);
        notifGrid.add(lowStockCheck, 0, 1, 2, 1);

        notificationSection.getChildren().add(notifGrid);

        VBox systemSection = createSection("🖥️ Sistema",
                "Opciones generales del sistema");

        GridPane systemGrid = new GridPane();
        systemGrid.setHgap(15);
        systemGrid.setVgap(12);

        demoModeCheck = new CheckBox("Modo Demo (datos de ejemplo)");
        demoModeCheck.setSelected(dataService.getConfig().isModoDemo());

        Button resetDataBtn = new Button("🔄 Reiniciar Datos");
        resetDataBtn.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white; -fx-padding: 10 20; -fx-cursor: hand;");
        resetDataBtn.setOnAction(e -> resetData());

        Button backupBtn = new Button("💾 Crear Backup");
        backupBtn.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-padding: 10 20; -fx-cursor: hand;");
        backupBtn.setOnAction(e -> createBackup());

        systemGrid.add(demoModeCheck, 0, 0, 2, 1);
        systemGrid.add(resetDataBtn, 0, 1);
        systemGrid.add(backupBtn, 1, 1);

        systemSection.getChildren().add(systemGrid);

        HBox saveBox = new HBox();
        saveBox.setSpacing(15);
        saveBox.setPadding(new Insets(20));
        saveBox.setAlignment(Pos.CENTER_RIGHT);

        Button saveBtn = new Button("💾 Guardar Cambios");
        saveBtn.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 12 30; -fx-cursor: hand;");
        saveBtn.setOnAction(e -> saveConfig());
        saveBtn.setDisable(!currentUser.isAdmin());

        Button cancelBtn = new Button("Cancelar");
        cancelBtn.setStyle("-fx-background-color: #95A5A6; -fx-text-fill: white; -fx-padding: 12 30; -fx-cursor: hand;");
        cancelBtn.setOnAction(e -> loadConfig());

        saveBox.getChildren().addAll(cancelBtn, saveBtn);

        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        contentBox.getChildren().addAll(businessSection, fiscalSection, notificationSection, systemSection);
        scrollPane.setContent(contentBox);

        VBox mainContent = new VBox();
        mainContent.getChildren().addAll(scrollPane, saveBox);

        root.setTop(headerBox);
        root.setCenter(mainContent);
    }

    private VBox createSection(String title, String description) {
        VBox section = new VBox();
        section.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 20;");
        section.setSpacing(10);

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        titleLabel.setStyle("-fx-text-fill: #333333;");

        Label descLabel = new Label(description);
        descLabel.setStyle("-fx-text-fill: #666666; -fx-font-size: 12px;");

        section.getChildren().addAll(titleLabel, descLabel);

        return section;
    }

    private void loadConfig() {
        AppConfig config = dataService.getConfig();
        businessNameField.setText(config.getNombreNegocio());
        rfcField.setText(config.getRfc());
        addressField.setText(config.getDireccion());
        phoneField.setText(config.getTelefono());
        emailField.setText(config.getEmailNotificaciones());
        ivaField.setText(String.valueOf(config.getTasaIva() * 100));
        lowStockCheck.setSelected(config.isNotificacionesStockBajo());
        demoModeCheck.setSelected(config.isModoDemo());
    }

    private void saveConfig() {
        if (!currentUser.isAdmin()) {
            MainApp.showAlert(primaryStage, "Acceso Denegado", "Solo los administradores pueden guardar configuración", Alert.AlertType.WARNING);
            return;
        }

        try {
            AppConfig config = dataService.getConfig();
            config.setNombreNegocio(businessNameField.getText().trim());
            config.setRfc(rfcField.getText().trim());
            config.setDireccion(addressField.getText().trim());
            config.setTelefono(phoneField.getText().trim());
            config.setEmailNotificaciones(emailField.getText().trim());
            config.setTasaIva(Double.parseDouble(ivaField.getText()) / 100);
            config.setNotificacionesStockBajo(lowStockCheck.isSelected());
            config.setModoDemo(demoModeCheck.isSelected());

            dataService.saveConfig(config);
            dataService.addAuditEntry(currentUser.getId(), currentUser.getNombreCompleto(), "UPDATE_CONFIG", "CONFIG", "Actualizó configuración del sistema");

            MainApp.showAlert(primaryStage, "Éxito", "Configuración guardada correctamente", Alert.AlertType.INFORMATION);
        } catch (NumberFormatException e) {
            MainApp.showAlert(primaryStage, "Error", "Verifique que el valor de IVA sea numérico", Alert.AlertType.ERROR);
        }
    }

    private void resetData() {
        Optional<ButtonType> result = MainApp.showConfirmation(primaryStage, "Reiniciar Datos", 
                "⚠️ ¿Está seguro de reiniciar todos los datos?\n\nEsta acción eliminará todas las ventas, usuarios personalizados y cambios realizados.\n\nSe restaurarán los datos de demo iniciales.");

        if (result.isPresent() && result.get() == ButtonType.OK) {
            dataService.resetData();
            dataService.addAuditEntry(currentUser.getId(), currentUser.getNombreCompleto(), "RESET_DATA", "CONFIG", "Reinició todos los datos a valores de demo");
            loadConfig();
            MainApp.showAlert(primaryStage, "Datos Reiniciados", "Los datos han sido restaurados a los valores iniciales", Alert.AlertType.INFORMATION);
        }
    }

    private void createBackup() {
        try {
            String userHome = System.getProperty("user.home");
            java.nio.file.Path backupDir = java.nio.file.Paths.get(userHome, "CafeteriaPOS", "backups");
            java.nio.file.Files.createDirectories(backupDir);

            java.nio.file.Path dataDir = java.nio.file.Paths.get(userHome, "CafeteriaPOS", "data");
            String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            java.nio.file.Path backupFile = backupDir.resolve("backup_" + timestamp + ".zip");

            java.util.zip.ZipOutputStream zos = new java.util.zip.ZipOutputStream(
                    new java.io.FileOutputStream(backupFile.toFile()));

            java.nio.file.DirectoryStream<java.nio.file.Path> stream = java.nio.file.Files.newDirectoryStream(dataDir, "*.json");
            for (java.nio.file.Path file : stream) {
                java.nio.file.Path entry = dataDir.relativize(file);
                zos.putNextEntry(new java.util.zip.ZipEntry(entry.toString()));
                java.nio.file.Files.copy(file, zos);
                zos.closeEntry();
            }
            zos.close();

            dataService.addAuditEntry(currentUser.getId(), currentUser.getNombreCompleto(), "BACKUP", "CONFIG", "Creó backup: " + backupFile.getFileName());
            
            MainApp.showAlert(primaryStage, "Backup Creado", "Copia de seguridad guardada en:\n" + backupFile, Alert.AlertType.INFORMATION);
        } catch (Exception e) {
            MainApp.showAlert(primaryStage, "Error", "No se pudo crear el backup: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    public BorderPane getRoot() {
        return root;
    }
}
