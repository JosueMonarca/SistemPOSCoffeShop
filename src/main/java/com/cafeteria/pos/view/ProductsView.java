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

public class ProductsView {
    private BorderPane root;
    private DataService dataService;
    private User currentUser;
    private Stage primaryStage;
    private TableView<Product> tableView;

    public ProductsView(Stage primaryStage, User currentUser) {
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

        Label titleLabel = new Label("🧾 Gestión de Productos");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        titleLabel.setStyle("-fx-text-fill: #6F4E37;");

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        TextField searchField = new TextField();
        searchField.setPromptText("🔍 Buscar productos...");
        searchField.setStyle("-fx-background-radius: 20; -fx-border-radius: 20; -fx-padding: 8 15; -fx-pref-width: 250;");
        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterProducts(newVal));

        Button addButton = new Button("➕ Agregar Producto");
        addButton.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand;");
        addButton.setOnAction(e -> showAddProductDialog());
        
        if (!currentUser.isAdmin()) {
            addButton.setDisable(true);
        }

        headerBox.getChildren().addAll(titleLabel, spacer, searchField, addButton);

        VBox contentBox = new VBox();
        contentBox.setPadding(new Insets(15));
        contentBox.setSpacing(10);

        tableView = new TableView<>();
        tableView.setStyle("-fx-background-color: white; -fx-border-color: #DDDDDD;");
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Product, String> codeCol = new TableColumn<>("Código");
        codeCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getCodigoRapido() != null ? cell.getValue().getCodigoRapido() : "-"));
        codeCol.setPrefWidth(80);

        TableColumn<Product, String> nameCol = new TableColumn<>("Nombre");
        nameCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getNombre()));

        TableColumn<Product, String> categoryCol = new TableColumn<>("Categoría");
        categoryCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getCategoria()));
        categoryCol.setPrefWidth(120);

        TableColumn<Product, String> priceCol = new TableColumn<>("Precio");
        priceCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty("$" + String.format("%.2f", cell.getValue().getPrecio())));
        priceCol.setPrefWidth(80);

        TableColumn<Product, String> recipeCol = new TableColumn<>("Receta");
        recipeCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getReceta() != null && !cell.getValue().getReceta().isEmpty() ? 
                        cell.getValue().getReceta().size() + " ingredientes" : "Sin receta"));
        recipeCol.setPrefWidth(120);

        TableColumn<Product, String> statusCol = new TableColumn<>("Estado");
        statusCol.setCellValueFactory(cell -> {
            Product p = cell.getValue();
            String status = p.isActivo() ? "✅ Activo" : "❌ Inactivo";
            return new javafx.beans.property.SimpleStringProperty(status);
        });
        statusCol.setPrefWidth(80);

        TableColumn<Product, Void> actionsCol = new TableColumn<>("Acciones");
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn = new Button("✏️");
            private final Button recipeBtn = new Button("🍽️");
            private final HBox hbox = new HBox(5, editBtn, recipeBtn);

            {
                editBtn.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-padding: 5 10; -fx-cursor: hand;");
                recipeBtn.setStyle("-fx-background-color: #9B59B6; -fx-text-fill: white; -fx-padding: 5 10; -fx-cursor: hand;");
                editBtn.setOnAction(e -> {
                    Product product = getTableView().getItems().get(getIndex());
                    showEditProductDialog(product);
                });
                recipeBtn.setOnAction(e -> {
                    Product product = getTableView().getItems().get(getIndex());
                    showRecipeDialog(product);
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

        tableView.getColumns().addAll(codeCol, nameCol, categoryCol, priceCol, recipeCol, statusCol, actionsCol);

        refreshData();

        VBox.setVgrow(tableView, Priority.ALWAYS);
        contentBox.getChildren().add(tableView);

        root.setTop(headerBox);
        root.setCenter(contentBox);
    }

    private void refreshData() {
        tableView.getItems().clear();
        tableView.getItems().addAll(dataService.getProducts());
    }

    private void filterProducts(String query) {
        tableView.getItems().clear();
        if (query.isEmpty()) {
            tableView.getItems().addAll(dataService.getProducts());
        } else {
            tableView.getItems().addAll(dataService.searchProducts(query));
        }
    }

    private void showAddProductDialog() {
        if (!currentUser.isAdmin()) {
            MainApp.showAlert(primaryStage, "Acceso Denegado", "Solo los administradores pueden agregar productos", Alert.AlertType.WARNING);
            return;
        }

        Dialog<Product> dialog = new Dialog<>();
        dialog.setTitle("Agregar Producto");
        dialog.setHeaderText("Ingrese los datos del nuevo producto");
        dialog.initOwner(primaryStage);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField();
        TextField priceField = new TextField();
        ComboBox<String> categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll("Bebidas Calientes", "Bebidas Frías", "Panadería", "Botanas");
        categoryCombo.setValue("Bebidas Calientes");
        TextField codeField = new TextField();

        grid.add(new Label("Nombre:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Precio:"), 0, 1);
        grid.add(priceField, 1, 1);
        grid.add(new Label("Categoría:"), 0, 2);
        grid.add(categoryCombo, 1, 2);
        grid.add(new Label("Código Rápido:"), 0, 3);
        grid.add(codeField, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    String name = nameField.getText().trim();
                    double price = Double.parseDouble(priceField.getText());
                    String category = categoryCombo.getValue();
                    String code = codeField.getText().trim();

                    if (name.isEmpty()) {
                        throw new NumberFormatException();
                    }

                    Product product = new Product(name, price, category);
                    product.setCodigoRapido(code);
                    dataService.saveProduct(product);
                    dataService.addAuditEntry(currentUser.getId(), currentUser.getNombreCompleto(), "CREATE", "PRODUCTS", "Creó producto: " + name);
                    
                    return product;
                } catch (NumberFormatException e) {
                    MainApp.showAlert(primaryStage, "Error", "Datos inválidos. Verifique el nombre y precio.", Alert.AlertType.ERROR);
                }
            }
            return null;
        });

        Optional<Product> result = dialog.showAndWait();
        result.ifPresent(p -> refreshData());
    }

    private void showEditProductDialog(Product product) {
        if (!currentUser.isAdmin()) {
            MainApp.showAlert(primaryStage, "Acceso Denegado", "Solo los administradores pueden editar productos", Alert.AlertType.WARNING);
            return;
        }

        Dialog<Product> dialog = new Dialog<>();
        dialog.setTitle("Editar Producto");
        dialog.setHeaderText("Modifique los datos del producto: " + product.getNombre());
        dialog.initOwner(primaryStage);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField(product.getNombre());
        TextField priceField = new TextField(String.valueOf(product.getPrecio()));
        ComboBox<String> categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll("Bebidas Calientes", "Bebidas Frías", "Panadería", "Botanas");
        categoryCombo.setValue(product.getCategoria());
        TextField codeField = new TextField(product.getCodigoRapido() != null ? product.getCodigoRapido() : "");
        CheckBox activeCheck = new CheckBox("Producto Activo");
        activeCheck.setSelected(product.isActivo());

        grid.add(new Label("Nombre:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Precio:"), 0, 1);
        grid.add(priceField, 1, 1);
        grid.add(new Label("Categoría:"), 0, 2);
        grid.add(categoryCombo, 1, 2);
        grid.add(new Label("Código Rápido:"), 0, 3);
        grid.add(codeField, 1, 3);
        grid.add(activeCheck, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    String name = nameField.getText().trim();
                    double price = Double.parseDouble(priceField.getText());
                    String category = categoryCombo.getValue();
                    String code = codeField.getText().trim();

                    if (name.isEmpty()) {
                        throw new NumberFormatException();
                    }

                    product.setNombre(name);
                    product.setPrecio(price);
                    product.setCategoria(category);
                    product.setCodigoRapido(code);
                    product.setActivo(activeCheck.isSelected());
                    
                    dataService.saveProduct(product);
                    dataService.addAuditEntry(currentUser.getId(), currentUser.getNombreCompleto(), "UPDATE", "PRODUCTS", "Editó producto: " + name);
                    
                    return product;
                } catch (NumberFormatException e) {
                    MainApp.showAlert(primaryStage, "Error", "Datos inválidos.", Alert.AlertType.ERROR);
                }
            }
            return null;
        });

        Optional<Product> result = dialog.showAndWait();
        result.ifPresent(p -> refreshData());
    }

    private void showRecipeDialog(Product product) {
        if (!currentUser.isAdmin()) {
            MainApp.showAlert(primaryStage, "Acceso Denegado", "Solo los administradores pueden editar recetas", Alert.AlertType.WARNING);
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Receta de " + product.getNombre());
        dialog.setHeaderText("Configure los ingredientes y cantidades");
        dialog.initOwner(primaryStage);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        VBox content = new VBox();
        content.setSpacing(10);
        content.setPadding(new Insets(20));

        Label infoLabel = new Label("Ingredientes necesarios por unidad:");
        infoLabel.setStyle("-fx-font-weight: bold;");

        ListView<HBox> recipeList = new ListView<>();
        recipeList.setStyle("-fx-pref-height: 250;");

        List<Insumo> allInsumos = dataService.getInsumos();
        
        for (Insumo insumo : allInsumos) {
            HBox row = new HBox();
            row.setSpacing(10);
            row.setAlignment(Pos.CENTER_LEFT);

            Label nameLabel = new Label(insumo.getNombre() + " (" + insumo.getUnidad() + ")");
            nameLabel.setPrefWidth(200);

            TextField qtyField = new TextField();
            qtyField.setPrefWidth(80);
            
            for (RecetaItem item : product.getReceta()) {
                if (item.getInsumoId().equals(insumo.getId())) {
                    qtyField.setText(String.valueOf(item.getCantidad()));
                    break;
                }
            }

            row.getChildren().addAll(nameLabel, qtyField);
            row.setUserData(insumo);
            recipeList.getItems().add(row);
        }

        Button addInsumoBtn = new Button("+ Agregar Insumo");
        addInsumoBtn.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-padding: 5 10;");

        content.getChildren().addAll(infoLabel, recipeList);
        dialog.getDialogPane().setContent(content);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            product.getReceta().clear();
            for (HBox row : recipeList.getItems()) {
                TextField qtyField = (TextField) row.getChildren().get(1);
                Insumo insumo = (Insumo) row.getUserData();
                
                try {
                    double qty = Double.parseDouble(qtyField.getText());
                    if (qty > 0) {
                        product.getReceta().add(new RecetaItem(insumo.getId(), qty));
                    }
                } catch (NumberFormatException ignored) {
                }
            }
            
            dataService.saveProduct(product);
            dataService.addAuditEntry(currentUser.getId(), currentUser.getNombreCompleto(), "UPDATE_RECIPE", "PRODUCTS", 
                    "Actualizó receta de: " + product.getNombre());
            refreshData();
        }
    }

    public BorderPane getRoot() {
        return root;
    }
}
