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

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class InventoryView {
    private BorderPane root;
    private DataService dataService;
    private User currentUser;
    private Stage primaryStage;
    private TableView<Insumo> tableView;
    private List<KardexEntry> currentKardex;

    public InventoryView(Stage primaryStage, User currentUser) {
        this.primaryStage = primaryStage;
        this.currentUser = currentUser;
        this.dataService = MainApp.getDataService();
        this.currentKardex = dataService.getKardex();
        buildUI();
    }

    private void buildUI() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #F5F5F5;");

        VBox headerBox = new VBox();
        headerBox.setStyle("-fx-background-color: white; -fx-border-color: #DDDDDD; -fx-border-width: 0 0 1 0;");
        headerBox.setPadding(new Insets(15, 20, 15, 20));
        headerBox.setSpacing(10);

        HBox titleRow = new HBox();
        Label titleLabel = new Label("📦 Gestión de Inventario");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        titleLabel.setStyle("-fx-text-fill: #6F4E37;");

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refreshButton = new Button("🔄 Actualizar");
        refreshButton.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand;");
        refreshButton.setOnAction(e -> refreshData());

        Button addButton = new Button("➕ Agregar Insumo");
        addButton.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand;");
        addButton.setOnAction(e -> showAddInsumoDialog());
        
        if (!currentUser.isAdmin()) {
            addButton.setDisable(true);
        }

        titleRow.getChildren().addAll(titleLabel, spacer, refreshButton, addButton);

        TabPane tabPane = new TabPane();
        tabPane.setStyle("-fx-background-color: transparent;");

        Tab insumosTab = new Tab("📦 Insumos");
        insumosTab.setContent(createInsumosTable());

        Tab kardexTab = new Tab("📋 Kardex (Movimientos)");
        kardexTab.setContent(createKardexTable());

        tabPane.getTabs().addAll(insumosTab, kardexTab);

        VBox.setVgrow(tabPane, Priority.ALWAYS);

        headerBox.getChildren().addAll(titleRow, tabPane);
        root.setTop(headerBox);
    }

    private VBox createInsumosTable() {
        VBox container = new VBox();
        container.setPadding(new Insets(15));
        container.setSpacing(10);

        tableView = new TableView<>();
        tableView.setStyle("-fx-background-color: white; -fx-border-color: #DDDDDD;");
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Insumo, String> nameCol = new TableColumn<>("Nombre");
        nameCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getNombre()));

        TableColumn<Insumo, String> unitCol = new TableColumn<>("Unidad");
        unitCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getUnidad()));
        unitCol.setPrefWidth(80);

        TableColumn<Insumo, String> stockCol = new TableColumn<>("Stock Actual");
        stockCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(String.format("%.2f", cell.getValue().getStockActual())));
        stockCol.setPrefWidth(100);

        TableColumn<Insumo, String> minStockCol = new TableColumn<>("Stock Mín.");
        minStockCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(String.format("%.2f", cell.getValue().getStockMinimo())));
        minStockCol.setPrefWidth(80);

        TableColumn<Insumo, String> costCol = new TableColumn<>("Costo Unit.");
        costCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty("$" + String.format("%.2f", cell.getValue().getCostoUnitario())));
        costCol.setPrefWidth(100);

        TableColumn<Insumo, String> statusCol = new TableColumn<>("Estado");
        statusCol.setCellValueFactory(cell -> {
            Insumo insumo = cell.getValue();
            String status;
            if (insumo.isStockBajo()) {
                status = "⚠️ Stock Bajo";
            } else {
                status = "✅ Normal";
            }
            return new javafx.beans.property.SimpleStringProperty(status);
        });
        statusCol.setPrefWidth(100);

        TableColumn<Insumo, Void> actionsCol = new TableColumn<>("Acciones");
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn = new Button("✏️");
            private final Button adjustBtn = new Button("📝");
            private final HBox hbox = new HBox(5, editBtn, adjustBtn);

            {
                editBtn.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-padding: 5 10; -fx-cursor: hand;");
                adjustBtn.setStyle("-fx-background-color: #F39C12; -fx-text-fill: white; -fx-padding: 5 10; -fx-cursor: hand;");
                editBtn.setOnAction(e -> {
                    Insumo insumo = getTableView().getItems().get(getIndex());
                    showEditInsumoDialog(insumo);
                });
                adjustBtn.setOnAction(e -> {
                    Insumo insumo = getTableView().getItems().get(getIndex());
                    showAdjustStockDialog(insumo);
                });
                hbox.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : hbox);
            }
        });
        actionsCol.setPrefWidth(120);

        tableView.getColumns().addAll(nameCol, unitCol, stockCol, minStockCol, costCol, statusCol, actionsCol);

        List<Insumo> insumos = dataService.getInsumos();
        tableView.getItems().addAll(insumos);

        VBox.setVgrow(tableView, Priority.ALWAYS);
        container.getChildren().add(tableView);

        return container;
    }

    private VBox createKardexTable() {
        VBox container = new VBox();
        container.setPadding(new Insets(15));
        container.setSpacing(10);

        TableView<KardexEntry> table = new TableView<>();
        table.setStyle("-fx-background-color: white; -fx-border-color: #DDDDDD;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<KardexEntry, String> dateCol = new TableColumn<>("Fecha");
        dateCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));
        dateCol.setPrefWidth(140);

        TableColumn<KardexEntry, String> insumoCol = new TableColumn<>("Insumo");
        insumoCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getInsumoNombre()));
        insumoCol.setPrefWidth(150);

        TableColumn<KardexEntry, String> typeCol = new TableColumn<>("Tipo");
        typeCol.setCellValueFactory(cell -> {
            MovementType type = cell.getValue().getTipo();
            String typeStr;
            switch (type) {
                case ENTRY: typeStr = "📥 Entrada"; break;
                case EXIT: typeStr = "📤 Salida"; break;
                case ADJUSTMENT: typeStr = "🔄 Ajuste"; break;
                default: typeStr = type.name();
            }
            return new javafx.beans.property.SimpleStringProperty(typeStr);
        });
        typeCol.setPrefWidth(100);

        TableColumn<KardexEntry, String> qtyCol = new TableColumn<>("Cantidad");
        qtyCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(String.format("%.2f", cell.getValue().getCantidad())));
        qtyCol.setPrefWidth(80);

        TableColumn<KardexEntry, String> prevStockCol = new TableColumn<>("Stock Anterior");
        prevStockCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(String.format("%.2f", cell.getValue().getStockAnterior())));
        prevStockCol.setPrefWidth(100);

        TableColumn<KardexEntry, String> newStockCol = new TableColumn<>("Stock Nuevo");
        newStockCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(String.format("%.2f", cell.getValue().getStockNuevo())));
        newStockCol.setPrefWidth(100);

        TableColumn<KardexEntry, String> reasonCol = new TableColumn<>("Razón");
        reasonCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getRazon()));

        table.getColumns().addAll(dateCol, insumoCol, typeCol, qtyCol, prevStockCol, newStockCol, reasonCol);

        List<KardexEntry> entries = dataService.getKardex();
        table.getItems().addAll(entries);

        VBox.setVgrow(table, Priority.ALWAYS);
        container.getChildren().add(table);

        return container;
    }

    private void showAddInsumoDialog() {
        if (!currentUser.isAdmin()) {
            MainApp.showAlert(primaryStage, "Acceso Denegado", "Solo los administradores pueden agregar insumos", Alert.AlertType.WARNING);
            return;
        }

        Dialog<Insumo> dialog = new Dialog<>();
        dialog.setTitle("Agregar Insumo");
        dialog.setHeaderText("Ingrese los datos del nuevo insumo");
        dialog.initOwner(primaryStage);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField();
        TextField unitField = new TextField();
        TextField stockField = new TextField();
        TextField minStockField = new TextField();
        TextField costField = new TextField();

        grid.add(new Label("Nombre:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Unidad:"), 0, 1);
        grid.add(unitField, 1, 1);
        grid.add(new Label("Stock Actual:"), 0, 2);
        grid.add(stockField, 1, 2);
        grid.add(new Label("Stock Mínimo:"), 0, 3);
        grid.add(minStockField, 1, 3);
        grid.add(new Label("Costo Unitario:"), 0, 4);
        grid.add(costField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    String name = nameField.getText().trim();
                    String unit = unitField.getText().trim();
                    double stock = Double.parseDouble(stockField.getText());
                    double minStock = Double.parseDouble(minStockField.getText());
                    double cost = Double.parseDouble(costField.getText());

                    if (name.isEmpty() || unit.isEmpty()) {
                        throw new NumberFormatException();
                    }

                    Insumo insumo = new Insumo(name, unit, stock, minStock, cost);
                    dataService.saveInsumo(insumo);
                    dataService.addAuditEntry(currentUser.getId(), currentUser.getNombreCompleto(), "CREATE", "INVENTORY", "Creó insumo: " + name);
                    
                    KardexEntry entry = new KardexEntry(insumo.getId(), insumo.getNombre(), MovementType.ENTRY, stock, "Stock inicial", currentUser.getId(), 0, stock);
                    dataService.addKardexEntry(entry);

                    return insumo;
                } catch (NumberFormatException e) {
                    MainApp.showAlert(primaryStage, "Error", "Datos inválidos. Verifique los campos numéricos.", Alert.AlertType.ERROR);
                }
            }
            return null;
        });

        Optional<Insumo> result = dialog.showAndWait();
        result.ifPresent(i -> {
            refreshData();
        });
    }

    private void showEditInsumoDialog(Insumo insumo) {
        if (!currentUser.isAdmin()) {
            MainApp.showAlert(primaryStage, "Acceso Denegado", "Solo los administradores pueden editar insumos", Alert.AlertType.WARNING);
            return;
        }

        Dialog<Insumo> dialog = new Dialog<>();
        dialog.setTitle("Editar Insumo");
        dialog.setHeaderText("Modifique los datos del insumo: " + insumo.getNombre());
        dialog.initOwner(primaryStage);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField(insumo.getNombre());
        TextField unitField = new TextField(insumo.getUnidad());
        TextField minStockField = new TextField(String.valueOf(insumo.getStockMinimo()));
        TextField costField = new TextField(String.valueOf(insumo.getCostoUnitario()));

        grid.add(new Label("Nombre:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Unidad:"), 0, 1);
        grid.add(unitField, 1, 1);
        grid.add(new Label("Stock Mínimo:"), 0, 2);
        grid.add(minStockField, 1, 2);
        grid.add(new Label("Costo Unitario:"), 0, 3);
        grid.add(costField, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    String name = nameField.getText().trim();
                    String unit = unitField.getText().trim();
                    double minStock = Double.parseDouble(minStockField.getText());
                    double cost = Double.parseDouble(costField.getText());

                    if (name.isEmpty() || unit.isEmpty()) {
                        throw new NumberFormatException();
                    }

                    insumo.setNombre(name);
                    insumo.setUnidad(unit);
                    insumo.setStockMinimo(minStock);
                    insumo.setCostoUnitario(cost);
                    
                    dataService.saveInsumo(insumo);
                    dataService.addAuditEntry(currentUser.getId(), currentUser.getNombreCompleto(), "UPDATE", "INVENTORY", "Editó insumo: " + name);
                    
                    return insumo;
                } catch (NumberFormatException e) {
                    MainApp.showAlert(primaryStage, "Error", "Datos inválidos. Verifique los campos numéricos.", Alert.AlertType.ERROR);
                }
            }
            return null;
        });

        Optional<Insumo> result = dialog.showAndWait();
        result.ifPresent(i -> refreshData());
    }

    private void showAdjustStockDialog(Insumo insumo) {
        if (!currentUser.isAdmin()) {
            MainApp.showAlert(primaryStage, "Acceso Denegado", "Solo los administradores pueden ajustar stock", Alert.AlertType.WARNING);
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Ajustar Stock");
        dialog.setHeaderText("Ajustar stock para: " + insumo.getNombre());
        dialog.initOwner(primaryStage);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        VBox content = new VBox();
        content.setSpacing(15);
        content.setPadding(new Insets(20));

        Label currentLabel = new Label("Stock Actual: " + String.format("%.2f %s", insumo.getStockActual(), insumo.getUnidad()));
        currentLabel.setStyle("-fx-font-size: 16px;");

        TextField qtyField = new TextField();
        qtyField.setPromptText("Cantidad (+ para entrada, - para salida)");
        qtyField.setStyle("-fx-font-size: 14px;");

        TextField reasonField = new TextField();
        reasonField.setPromptText("Razón del ajuste");
        reasonField.setStyle("-fx-font-size: 14px;");

        content.getChildren().addAll(currentLabel, new Label("Cantidad a ajustar:"), qtyField, new Label("Razón:"), reasonField);
        dialog.getDialogPane().setContent(content);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                double qty = Double.parseDouble(qtyField.getText());
                String reason = reasonField.getText().trim();

                if (reason.isEmpty()) {
                    reason = "Ajuste manual";
                }

                double stockAnterior = insumo.getStockActual();
                double stockNuevo = stockAnterior + qty;

                if (stockNuevo < 0) {
                    MainApp.showAlert(primaryStage, "Error", "No se puede dejar stock negativo", Alert.AlertType.ERROR);
                    return;
                }

                MovementType type = qty >= 0 ? MovementType.ENTRY : MovementType.EXIT;
                
                insumo.setStockActual(stockNuevo);
                dataService.saveInsumo(insumo);

                KardexEntry entry = new KardexEntry(insumo.getId(), insumo.getNombre(), type, Math.abs(qty), reason, currentUser.getId(), stockAnterior, stockNuevo);
                dataService.addKardexEntry(entry);

                dataService.addAuditEntry(currentUser.getId(), currentUser.getNombreCompleto(), "ADJUST_STOCK", "INVENTORY", 
                        "Ajustó stock de " + insumo.getNombre() + ": " + stockAnterior + " -> " + stockNuevo);

                refreshData();
            } catch (NumberFormatException e) {
                MainApp.showAlert(primaryStage, "Error", "Cantidad inválida", Alert.AlertType.ERROR);
            }
        }
    }

    private void refreshData() {
        tableView.getItems().clear();
        tableView.getItems().addAll(dataService.getInsumos());
    }

    public BorderPane getRoot() {
        return root;
    }
}
