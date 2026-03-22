package com.cafeteria.pos.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import com.cafeteria.pos.MainApp;
import com.cafeteria.pos.model.*;
import com.cafeteria.pos.service.DataService;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class POSView {
    private BorderPane root;
    private DataService dataService;
    private User currentUser;
    private Stage primaryStage;
    
    private ListView<String> orderListView;
    private List<SaleItem> currentOrderItems;
    private double currentSubtotal = 0;
    private double currentIva = 0;
    private double currentTotal = 0;
    private String selectedCategory = "Todos";
    private List<Payment> currentPayments;
    private Discount selectedDiscount;
    private Shift currentShift;

    private Label subtotalLabel;
    private Label ivaLabel;
    private Label totalLabel;
    private Label efectivoLabel;
    private Label cambioLabel;
    private Label itemsCountLabel;
    private GridPane productsGrid;

    public POSView(Stage primaryStage, User currentUser) {
        this.primaryStage = primaryStage;
        this.currentUser = currentUser;
        this.dataService = MainApp.getDataService();
        this.currentOrderItems = new ArrayList<>();
        this.currentPayments = new ArrayList<>();
        buildUI();
        checkShift();
    }

    private void checkShift() {
        currentShift = dataService.getOpenShift();
        if (currentShift == null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Turno");
            alert.setHeaderText("No hay un turno abierto");
            alert.setContentText("¿Desea abrir un turno ahora?");
            alert.initOwner(primaryStage);
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                openShift();
            }
        }
    }

    private void openShift() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Abrir Turno");
        dialog.setHeaderText("Ingrese el monto de efectivo inicial");
        dialog.initOwner(primaryStage);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 20, 20));

        TextField efectivoField = new TextField();
        efectivoField.setPromptText("0.00");
        efectivoField.setText("500");

        grid.add(new Label("Efectivo Inicial:"), 0, 0);
        grid.add(efectivoField, 1, 0);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                double efectivoInicial = Double.parseDouble(efectivoField.getText());
                Shift shift = new Shift(currentUser.getId(), currentUser.getNombreCompleto());
                shift.setEfectivoInicial(efectivoInicial);
                dataService.saveShift(shift);
                currentShift = shift;
                dataService.addAuditEntry(currentUser.getId(), currentUser.getNombreCompleto(), "OPEN_SHIFT", "POS", "Turno abierto con $" + efectivoInicial);
            } catch (NumberFormatException e) {
                MainApp.showAlert(primaryStage, "Error", "Monto inválido", Alert.AlertType.ERROR);
            }
        }
    }

    private void buildUI() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #F5F5F5;");

        HBox mainContent = new HBox();
        mainContent.setSpacing(0);

        VBox leftPanel = createProductsPanel();
        VBox rightPanel = createOrderPanel();

        mainContent.getChildren().addAll(leftPanel, rightPanel);
        mainContent.setHgrow(leftPanel, Priority.ALWAYS);

        root.setCenter(mainContent);
        root.setTop(createTopBar());
    }

    private HBox createTopBar() {
        HBox topBar = new HBox();
        topBar.setStyle("-fx-background-color: white; -fx-border-color: #DDDDDD; -fx-border-width: 0 0 1 0;");
        topBar.setPadding(new Insets(10, 20, 10, 20));
        topBar.setSpacing(20);
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("💰 Punto de Venta");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        titleLabel.setStyle("-fx-text-fill: #6F4E37;");

        if (currentShift != null) {
            Label shiftLabel = new Label("📋 Turno: " + currentShift.getUsuarioNombre() + " | Ventas: " + currentShift.getNumeroVentas());
            shiftLabel.setStyle("-fx-text-fill: #666666;");
        }

        Button cerrarTurnoButton = new Button("Cerrar Turno");
        cerrarTurnoButton.setStyle("-fx-background-color: #E67E22; -fx-text-fill: white; -fx-padding: 8 16; -fx-background-radius: 5; -fx-cursor: hand;");
        cerrarTurnoButton.setOnAction(e -> cerrarTurno());

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topBar.getChildren().addAll(titleLabel, spacer, cerrarTurnoButton);

        return topBar;
    }

    private VBox createProductsPanel() {
        VBox panel = new VBox();
        panel.setStyle("-fx-background-color: white; -fx-pref-width: 700;");
        panel.setPadding(new Insets(15));

        HBox searchBox = new HBox();
        searchBox.setSpacing(10);

        TextField searchField = new TextField();
        searchField.setPromptText("🔍 Buscar producto por nombre o código...");
        searchField.setStyle("-fx-background-radius: 20; -fx-border-radius: 20; -fx-padding: 10 15; -fx-pref-width: 400;");
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.length() >= 2) {
                filterProducts(newVal);
            } else if (newVal.isEmpty()) {
                showProductsByCategory(selectedCategory);
            }
        });

        searchBox.getChildren().add(searchField);

        HBox categoryBox = new HBox();
        categoryBox.setSpacing(10);
        categoryBox.setPadding(new Insets(10, 0, 10, 0));

        Button allBtn = createCategoryButton("Todos", true);
        allBtn.setOnAction(e -> selectCategory("Todos", allBtn));
        
        List<String> categories = getCategories();
        categoryBox.getChildren().add(allBtn);

        for (String cat : categories) {
            Button btn = createCategoryButton(cat, false);
            btn.setOnAction(e -> selectCategory(cat, btn));
            categoryBox.getChildren().add(btn);
        }

        productsGrid = new GridPane();
        productsGrid.setHgap(10);
        productsGrid.setVgap(10);
        productsGrid.setPadding(new Insets(10, 0, 10, 0));

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setContent(productsGrid);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-border-width: 0;");
        scrollPane.setFitToWidth(true);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        panel.getChildren().addAll(searchBox, categoryBox, scrollPane);

        showProductsByCategory("Todos");

        return panel;
    }

    private List<String> getCategories() {
        Set<String> categories = new LinkedHashSet<>();
        for (Product p : dataService.getProducts()) {
            if (p.isActivo()) {
                categories.add(p.getCategoria());
            }
        }
        return new ArrayList<>(categories);
    }

    private Button createCategoryButton(String text, boolean selected) {
        Button btn = new Button(text);
        if (selected) {
            btn.setStyle("-fx-background-color: #6F4E37; -fx-text-fill: white; -fx-padding: 8 20; -fx-background-radius: 20; -fx-cursor: hand;");
        } else {
            btn.setStyle("-fx-background-color: #EEEEEE; -fx-text-fill: #333333; -fx-padding: 8 20; -fx-background-radius: 20; -fx-cursor: hand;");
        }
        btn.setOnMouseEntered(e -> {
            if (!btn.getStyle().contains("#6F4E37")) {
                btn.setStyle("-fx-background-color: #DDDDDD; -fx-text-fill: #333333; -fx-padding: 8 20; -fx-background-radius: 20; -fx-cursor: hand;");
            }
        });
        btn.setOnMouseExited(e -> {
            if (!btn.getStyle().contains("#6F4E37")) {
                btn.setStyle("-fx-background-color: #EEEEEE; -fx-text-fill: #333333; -fx-padding: 8 20; -fx-background-radius: 20; -fx-cursor: hand;");
            }
        });
        return btn;
    }

    private void selectCategory(String category, Button selectedBtn) {
        selectedCategory = category;
        showProductsByCategory(category);
    }

    private void showProductsByCategory(String category) {
        if (productsGrid == null) return;
        productsGrid.getChildren().clear();

        List<Product> products;
        if (category.equals("Todos")) {
            products = dataService.getProducts().stream().filter(Product::isActivo).toList();
        } else {
            products = dataService.getProductsByCategory(category);
        }

        int col = 0;
        int row = 0;
        int maxCols = 4;

        for (Product product : products) {
            VBox productCard = createProductCard(product);
            productsGrid.add(productCard, col, row);
            col++;
            if (col >= maxCols) {
                col = 0;
                row++;
            }
        }
    }

    private void filterProducts(String query) {
        if (productsGrid == null) return;
        productsGrid.getChildren().clear();

        List<Product> products = dataService.searchProducts(query);

        int col = 0;
        int row = 0;
        int maxCols = 4;

        for (Product product : products) {
            VBox productCard = createProductCard(product);
            productsGrid.add(productCard, col, row);
            col++;
            if (col >= maxCols) {
                col = 0;
                row++;
            }
        }
    }

    private VBox createProductCard(Product product) {
        VBox card = new VBox();
        card.setStyle("-fx-background-color: white; -fx-border-color: #DDDDDD; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 10; -fx-cursor: hand; -fx-pref-width: 150;");
        card.setSpacing(5);
        card.setAlignment(Pos.CENTER);

        Label nameLabel = new Label(product.getNombre());
        nameLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        nameLabel.setStyle("-fx-text-fill: #333333;");
        nameLabel.setWrapText(true);
        nameLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        if (product.getCodigoRapido() != null && !product.getCodigoRapido().isEmpty()) {
            Label codeLabel = new Label("[" + product.getCodigoRapido() + "]");
            codeLabel.setFont(Font.font("Segoe UI", 10));
            codeLabel.setStyle("-fx-text-fill: #999999;");
            card.getChildren().add(codeLabel);
        }

        Label priceLabel = new Label(String.format("$%.2f", product.getPrecio()));
        priceLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        priceLabel.setStyle("-fx-text-fill: #E67E22;");

        card.getChildren().addAll(nameLabel, priceLabel);

        card.setOnMouseEntered(e -> card.setStyle("-fx-background-color: #FFFDD0; -fx-border-color: #6F4E37; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 10; -fx-cursor: hand; -fx-pref-width: 150;"));
        card.setOnMouseExited(e -> card.setStyle("-fx-background-color: white; -fx-border-color: #DDDDDD; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 10; -fx-cursor: hand; -fx-pref-width: 150;"));
        card.setOnMouseClicked(e -> addToOrder(product));

        return card;
    }

    private VBox createOrderPanel() {
        VBox panel = new VBox();
        panel.setStyle("-fx-background-color: #FAFAFA; -fx-pref-width: 380; -fx-border-color: #DDDDDD; -fx-border-width: 0 0 0 1;");
        panel.setPadding(new Insets(15));
        panel.setSpacing(10);

        HBox headerBox = new HBox();
        headerBox.setSpacing(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("📝 Orden Actual");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        titleLabel.setStyle("-fx-text-fill: #333333;");

        itemsCountLabel = new Label("(0 items)");
        itemsCountLabel.setFont(Font.font("Segoe UI", 12));
        itemsCountLabel.setStyle("-fx-text-fill: #666666;");

        Button clearButton = new Button("🗑️");
        clearButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #E74C3C; -fx-cursor: hand; -fx-padding: 5 10;");
        clearButton.setOnAction(e -> clearOrder());

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        headerBox.getChildren().addAll(titleLabel, itemsCountLabel, spacer, clearButton);

        orderListView = new ListView<>();
        orderListView.setStyle("-fx-background-color: white; -fx-border-color: #DDDDDD; -fx-border-radius: 5;");
        orderListView.setCellFactory(lv -> new OrderItemCell());

        HBox totalsBox = new HBox();
        totalsBox.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-border-radius: 5; -fx-border-color: #DDDDDD;");
        totalsBox.setSpacing(10);

        VBox labelsCol = new VBox();
        labelsCol.setSpacing(8);
        labelsCol.getChildren().addAll(
                new Label("Subtotal:"),
                new Label("IVA (16%):"),
                new Label("Total:")
        );

        VBox valuesCol = new VBox();
        valuesCol.setSpacing(8);
        valuesCol.setAlignment(Pos.CENTER_RIGHT);
        
        subtotalLabel = new Label("$0.00");
        ivaLabel = new Label("$0.00");
        totalLabel = new Label("$0.00");
        totalLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 20px; -fx-text-fill: #E67E22;");

        valuesCol.getChildren().addAll(subtotalLabel, ivaLabel, totalLabel);

        totalsBox.getChildren().addAll(labelsCol, valuesCol);

        VBox paymentBox = createPaymentSection();

        HBox actionButtons = new HBox();
        actionButtons.setSpacing(10);

        Button cobrarButton = new Button("💳 Cobrar");
        cobrarButton.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-padding: 15 40; -fx-background-radius: 8; -fx-cursor: hand;");
        cobrarButton.setOnAction(e -> processPayment());

        Button descuentoButton = new Button("🏷️ Descuento");
        descuentoButton.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-padding: 15 20; -fx-background-radius: 8; -fx-cursor: hand;");
        descuentoButton.setOnAction(e -> applyDiscount());

        if (!currentUser.isAdmin()) {
            descuentoButton.setDisable(true);
            descuentoButton.setOpacity(0.5);
        }

        actionButtons.getChildren().addAll(descuentoButton, cobrarButton);

        VBox.setVgrow(orderListView, Priority.ALWAYS);

        panel.getChildren().addAll(headerBox, orderListView, totalsBox, paymentBox, actionButtons);

        return panel;
    }

    private VBox createPaymentSection() {
        VBox box = new VBox();
        box.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-border-radius: 5; -fx-border-color: #DDDDDD;");
        box.setSpacing(10);

        Label titleLabel = new Label("Pago Rápido");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        titleLabel.setStyle("-fx-text-fill: #333333;");

        HBox buttonsBox = new HBox();
        buttonsBox.setSpacing(10);

        double[] quickAmounts = {20, 50, 100, 200, 500};
        for (double amount : quickAmounts) {
            Button btn = new Button("$" + (int) amount);
            btn.setStyle("-fx-background-color: #6F4E37; -fx-text-fill: white; -fx-padding: 10 15; -fx-background-radius: 5; -fx-cursor: hand;");
            btn.setOnAction(e -> addQuickCash(amount));
            btn.setOnMouseEntered(ev -> btn.setStyle("-fx-background-color: #5A3E2B; -fx-text-fill: white; -fx-padding: 10 15; -fx-background-radius: 5; -fx-cursor: hand;"));
            btn.setOnMouseExited(ev -> btn.setStyle("-fx-background-color: #6F4E37; -fx-text-fill: white; -fx-padding: 10 15; -fx-background-radius: 5; -fx-cursor: hand;"));
            buttonsBox.getChildren().add(btn);
        }

        box.getChildren().addAll(titleLabel, buttonsBox);

        return box;
    }

    private void addToOrder(Product product) {
        boolean found = false;
        for (SaleItem item : currentOrderItems) {
            if (item.getProductoId().equals(product.getId())) {
                item.setCantidad(item.getCantidad() + 1);
                found = true;
                break;
            }
        }

        if (!found) {
            SaleItem newItem = new SaleItem(product.getId(), product.getNombre(), 1, product.getPrecio());
            currentOrderItems.add(newItem);
        }

        recalculateOrder();
        updateOrderList();
    }

    private void addQuickCash(double amount) {
        Payment cashPayment = new Payment(PaymentMethod.CASH, amount);
        currentPayments.add(cashPayment);
        updatePaymentDisplay();
    }

    private void clearOrder() {
        if (!currentOrderItems.isEmpty()) {
            Optional<ButtonType> result = MainApp.showConfirmation(primaryStage, "Limpiar Orden", "¿Está seguro de limpiar la orden actual?");
            if (result.isPresent() && result.get() == ButtonType.OK) {
                currentOrderItems.clear();
                currentPayments.clear();
                selectedDiscount = null;
                recalculateOrder();
                updateOrderList();
                updatePaymentDisplay();
            }
        }
    }

    private void recalculateOrder() {
        double subtotal = 0;
        for (SaleItem item : currentOrderItems) {
            subtotal += item.getSubtotal();
        }

        if (selectedDiscount != null) {
            subtotal = subtotal * (1 - selectedDiscount.getPorcentaje() / 100);
        }

        currentSubtotal = subtotal / 1.16;
        currentIva = subtotal - currentSubtotal;
        currentTotal = subtotal;

        subtotalLabel.setText(String.format("$%.2f", currentSubtotal));
        ivaLabel.setText(String.format("$%.2f", currentIva));
        totalLabel.setText(String.format("$%.2f", currentTotal));
        itemsCountLabel.setText("(" + currentOrderItems.stream().mapToInt(SaleItem::getCantidad).sum() + " items)");
    }

    private void updateOrderList() {
        orderListView.getItems().clear();
        for (int i = 0; i < currentOrderItems.size(); i++) {
            orderListView.getItems().add(i + "|" + currentOrderItems.get(i).toDisplayString());
        }
    }

    private void updatePaymentDisplay() {
        double efectivo = currentPayments.stream()
                .filter(p -> p.getTipo() == PaymentMethod.CASH)
                .mapToDouble(Payment::getMonto)
                .sum();
        double cambio = efectivo - currentTotal;
        
        if (efectivoLabel != null) {
            efectivoLabel.setText(String.format("$%.2f", efectivo));
        }
        if (cambioLabel != null) {
            cambioLabel.setText(String.format("$%.2f", Math.max(0, cambio)));
        }
    }

    private void applyDiscount() {
        if (!currentUser.isAdmin()) {
            MainApp.showAlert(primaryStage, "Acceso Denegado", "Solo los administradores pueden crear descuentos", Alert.AlertType.WARNING);
            return;
        }

        Dialog<Discount> dialog = new Dialog<>();
        dialog.setTitle("Aplicar Descuento");
        dialog.setHeaderText("Seleccione un descuento");
        dialog.initOwner(primaryStage);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        VBox content = new VBox();
        content.setSpacing(10);
        content.setPadding(new Insets(20));

        List<Discount> discounts = dataService.getActiveDiscounts();
        ToggleGroup group = new ToggleGroup();
        java.util.Map<RadioButton, Discount> discountMap = new java.util.HashMap<>();
        RadioButton selectedRadio = null;

        for (Discount d : discounts) {
            RadioButton rb = new RadioButton(d.getNombre() + " (" + d.getPorcentaje() + "%)");
            rb.setToggleGroup(group);
            discountMap.put(rb, d);
            if (selectedDiscount != null && selectedDiscount.getId().equals(d.getId())) {
                rb.setSelected(true);
                selectedRadio = rb;
            }
            content.getChildren().add(rb);
        }

        Button newDiscountBtn = new Button("+ Crear nuevo descuento");
        newDiscountBtn.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-padding: 10;");
        newDiscountBtn.setOnAction(e -> {
            dialog.close();
            createNewDiscount();
        });
        content.getChildren().add(newDiscountBtn);

        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK && group.getSelectedToggle() != null) {
                RadioButton selected = (RadioButton) group.getSelectedToggle();
                return discountMap.get(selected);
            }
            return null;
        });

        Optional<Discount> result = dialog.showAndWait();
        result.ifPresent(d -> {
            selectedDiscount = d;
            recalculateOrder();
        });
    }

    private void createNewDiscount() {
        Dialog<Discount> dialog = new Dialog<>();
        dialog.setTitle("Crear Descuento");
        dialog.setHeaderText("Ingrese los datos del descuento");
        dialog.initOwner(primaryStage);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField();
        TextField percentField = new TextField();

        grid.add(new Label("Nombre:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Porcentaje (%):"), 0, 1);
        grid.add(percentField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    String name = nameField.getText().trim();
                    double percent = Double.parseDouble(percentField.getText());
                    if (name.isEmpty() || percent <= 0 || percent > 100) {
                        throw new NumberFormatException();
                    }
                    Discount discount = new Discount(name, percent, currentUser.getId());
                    dataService.saveDiscount(discount);
                    dataService.addAuditEntry(currentUser.getId(), currentUser.getNombreCompleto(), "CREATE_DISCOUNT", "DISCOUNTS", "Creó descuento: " + name + " " + percent + "%");
                    return discount;
                } catch (NumberFormatException e) {
                    MainApp.showAlert(primaryStage, "Error", "Datos inválidos", Alert.AlertType.ERROR);
                }
            }
            return null;
        });

        Optional<Discount> result = dialog.showAndWait();
        result.ifPresent(d -> {
            selectedDiscount = d;
            recalculateOrder();
        });
    }

    private void processPayment() {
        if (currentOrderItems.isEmpty()) {
            MainApp.showAlert(primaryStage, "Orden Vacía", "Agregue productos a la orden antes de cobrar", Alert.AlertType.WARNING);
            return;
        }

        if (currentPayments.isEmpty()) {
            MainApp.showAlert(primaryStage, "Sin Pago", "Seleccione un método de pago", Alert.AlertType.WARNING);
            return;
        }

        double totalPagado = currentPayments.stream().mapToDouble(Payment::getMonto).sum();
        if (totalPagado < currentTotal) {
            MainApp.showAlert(primaryStage, "Pago Insuficiente", "El monto pagado es menor al total. Faltan $" + String.format("%.2f", currentTotal - totalPagado), Alert.AlertType.WARNING);
            return;
        }

        Sale sale = new Sale();
        sale.setCajeroId(currentUser.getId());
        sale.setCajeroNombre(currentUser.getNombreCompleto());
        sale.setTurnoId(currentShift != null ? currentShift.getId() : null);
        sale.setItems(new ArrayList<>(currentOrderItems));
        sale.setSubtotal(currentSubtotal);
        sale.setIva(currentIva);
        sale.setTotal(currentTotal);
        sale.setMetodosPago(new ArrayList<>(currentPayments));
        sale.setDescuentoGeneralId(selectedDiscount != null ? selectedDiscount.getId() : null);

        double efectivoTotal = currentPayments.stream()
                .filter(p -> p.getTipo() == PaymentMethod.CASH)
                .mapToDouble(Payment::getMonto)
                .sum();
        double tarjetaTotal = currentPayments.stream()
                .filter(p -> p.getTipo() == PaymentMethod.CARD)
                .mapToDouble(Payment::getMonto)
                .sum();

        sale.setEfectivoRecibido(efectivoTotal);
        sale.setCambio(Math.max(0, efectivoTotal - currentTotal));

        for (SaleItem item : sale.getItems()) {
            Product product = dataService.getProductById(item.getProductoId());
            if (product != null) {
                boolean descontado = dataService.descontarInsumos(product, item.getCantidad());
                if (!descontado) {
                    MainApp.showAlert(primaryStage, "Stock Insuficiente", "No hay suficiente inventario para: " + product.getNombre(), Alert.AlertType.WARNING);
                    return;
                }
            }
        }

        dataService.saveSale(sale);

        if (currentShift != null) {
            currentShift.agregarVenta(currentTotal, efectivoTotal, tarjetaTotal);
            dataService.saveShift(currentShift);
        }

        dataService.addAuditEntry(currentUser.getId(), currentUser.getNombreCompleto(), "SALE", "POS", 
                "Venta #" + sale.getId().substring(0, 8) + " - Total: $" + String.format("%.2f", currentTotal));

        showReceipt(sale);

        currentOrderItems.clear();
        currentPayments.clear();
        selectedDiscount = null;
        recalculateOrder();
        updateOrderList();
        updatePaymentDisplay();
    }

    private void showReceipt(Sale sale) {
        Alert receipt = new Alert(Alert.AlertType.INFORMATION);
        receipt.setTitle("Venta Completada");
        receipt.setHeaderText("✅ ¡Venta procesada exitosamente!");
        receipt.initOwner(primaryStage);

        StringBuilder receiptText = new StringBuilder();
        receiptText.append("═══════════════════════════════\n");
        receiptText.append("   CAFETERÍA LA SEMILLA\n");
        receiptText.append("   RFC: ").append(dataService.getConfig().getRfc()).append("\n");
        receiptText.append("   ").append(dataService.getConfig().getDireccion()).append("\n");
        receiptText.append("═══════════════════════════════\n");
        receiptText.append("Fecha: ").append(sale.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
        receiptText.append("Cajero: ").append(sale.getCajeroNombre()).append("\n");
        receiptText.append("──────────────────────────────────\n");

        for (SaleItem item : sale.getItems()) {
            receiptText.append(String.format("%-20s x%d\n", item.getNombreProducto(), item.getCantidad()));
            receiptText.append(String.format("%24s $%.2f\n", "", item.getSubtotal()));
        }

        receiptText.append("──────────────────────────────────\n");
        receiptText.append(String.format("%-20s $%.2f\n", "Subtotal:", sale.getSubtotal()));
        receiptText.append(String.format("%-20s $%.2f\n", "IVA (16%):", sale.getIva()));
        receiptText.append(String.format("%-20s $%.2f\n", "TOTAL:", sale.getTotal()));
        receiptText.append("─────────────────────────────────\n");

        for (Payment p : sale.getMetodosPago()) {
            receiptText.append(String.format("%-20s $%.2f\n", p.getTipo() == PaymentMethod.CASH ? "Efectivo:" : "Tarjeta:", p.getMonto()));
        }

        if (sale.getCambio() > 0) {
            receiptText.append(String.format("%-20s $%.2f\n", "Cambio:", sale.getCambio()));
        }

        receiptText.append("═══════════════════════════════\n");
        receiptText.append("   ¡Gracias por su compra!\n");
        receiptText.append("═══════════════════════════════\n");

        TextArea textArea = new TextArea(receiptText.toString());
        textArea.setEditable(false);
        textArea.setStyle("-fx-font-family: monospace; -fx-font-size: 12px;");

        VBox content = new VBox();
        content.getChildren().add(textArea);

        HBox buttonsBox = new HBox();
        buttonsBox.setSpacing(10);
        buttonsBox.setPadding(new Insets(10, 0, 0, 0));

        Button saveBtn = new Button("💾 Guardar Comprobante");
        saveBtn.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-padding: 10 20;");
        saveBtn.setOnAction(e -> saveReceipt(sale, receiptText.toString()));

        Button okBtn = new Button("Aceptar");
        okBtn.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-padding: 10 20;");
        okBtn.setOnAction(e -> receipt.close());

        buttonsBox.getChildren().addAll(saveBtn, okBtn);
        content.getChildren().add(buttonsBox);

        receipt.getDialogPane().setContent(content);
        receipt.show();
    }

    private void saveReceipt(Sale sale, String receiptText) {
        try {
            String userHome = System.getProperty("user.home");
            java.nio.file.Path receiptsDir = java.nio.file.Paths.get(userHome, "CafeteriaPOS", "receipts");
            java.nio.file.Files.createDirectories(receiptsDir);

            String filename = "ticket_" + sale.getFecha().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt";
            java.nio.file.Path filePath = receiptsDir.resolve(filename);

            try (PrintWriter writer = new PrintWriter(new FileWriter(filePath.toFile()))) {
                writer.print(receiptText);
            }

            MainApp.showAlert(primaryStage, "Guardado", "Comprobante guardado en:\n" + filePath, Alert.AlertType.INFORMATION);
        } catch (Exception e) {
            MainApp.showAlert(primaryStage, "Error", "No se pudo guardar el comprobante", Alert.AlertType.ERROR);
        }
    }

    private void cerrarTurno() {
        if (currentShift == null) {
            MainApp.showAlert(primaryStage, "Sin Turno", "No hay un turno abierto", Alert.AlertType.WARNING);
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Cerrar Turno");
        dialog.setHeaderText("Ingrese el monto de efectivo final");
        dialog.initOwner(primaryStage);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        VBox content = new VBox();
        content.setSpacing(15);
        content.setPadding(new Insets(20));

        Label infoLabel = new Label("Resumen del Turno");
        infoLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        infoLabel.setStyle("-fx-text-fill: #333333;");

        Label ventasLabel = new Label("Total Ventas: $" + String.format("%.2f", currentShift.getTotalVentas()));
        Label efectivoLabel = new Label("Ventas Efectivo: $" + String.format("%.2f", currentShift.getVentasEfectivo()));
        Label tarjetaLabel = new Label("Ventas Tarjeta: $" + String.format("%.2f", currentShift.getVentasTarjeta()));
        Label numVentasLabel = new Label("Número de Ventas: " + currentShift.getNumeroVentas());

        TextField efectivoFinalField = new TextField();
        efectivoFinalField.setPromptText("Efectivo en caja");
        efectivoFinalField.setText(String.format("%.2f", currentShift.getEfectivoInicial() + currentShift.getVentasEfectivo()));

        content.getChildren().addAll(infoLabel, numVentasLabel, ventasLabel, efectivoLabel, tarjetaLabel, 
                new Label("Efectivo Final en Caja:"), efectivoFinalField);

        dialog.getDialogPane().setContent(content);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                double efectivoFinal = Double.parseDouble(efectivoFinalField.getText());
                currentShift.cerrar(efectivoFinal);
                dataService.saveShift(currentShift);
                dataService.addAuditEntry(currentUser.getId(), currentUser.getNombreCompleto(), "CLOSE_SHIFT", "POS", 
                        "Turno cerrado. Total: $" + currentShift.getTotalVentas() + ", Efectivo final: $" + efectivoFinal);
                currentShift = null;
                MainApp.showAlert(primaryStage, "Turno Cerrado", "El turno ha sido cerrado exitosamente", Alert.AlertType.INFORMATION);
            } catch (NumberFormatException e) {
                MainApp.showAlert(primaryStage, "Error", "Monto inválido", Alert.AlertType.ERROR);
            }
        }
    }

    class OrderItemCell extends ListCell<String> {
        @Override
        protected void updateItem(String item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setGraphic(null);
                setText(null);
            } else {
                String[] parts = item.split("\\|");
                int index = Integer.parseInt(parts[0]);
                SaleItem saleItem = currentOrderItems.get(index);

                HBox hbox = new HBox();
                hbox.setSpacing(10);
                hbox.setAlignment(Pos.CENTER_LEFT);
                hbox.setPadding(new Insets(8));

                VBox infoBox = new VBox();
                infoBox.setSpacing(2);

                Label nameLabel = new Label(saleItem.getNombreProducto());
                nameLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #333333;");

                Label priceLabel = new Label(String.format("$%.2f c/u", saleItem.getPrecioUnitario()));
                priceLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");

                infoBox.getChildren().addAll(nameLabel, priceLabel);

                HBox quantityBox = new HBox();
                quantityBox.setSpacing(5);
                quantityBox.setAlignment(Pos.CENTER);

                Button minusBtn = new Button("-");
                minusBtn.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white; -fx-pref-width: 30; -fx-cursor: hand;");
                minusBtn.setOnAction(e -> {
                    if (saleItem.getCantidad() > 1) {
                        saleItem.setCantidad(saleItem.getCantidad() - 1);
                        recalculateOrder();
                        updateOrderList();
                    } else {
                        currentOrderItems.remove(index);
                        recalculateOrder();
                        updateOrderList();
                    }
                });

                Label qtyLabel = new Label(String.valueOf(saleItem.getCantidad()));
                qtyLabel.setStyle("-fx-font-weight: bold; -fx-pref-width: 30; -fx-alignment: center;");

                Button plusBtn = new Button("+");
                plusBtn.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-pref-width: 30; -fx-cursor: hand;");
                plusBtn.setOnAction(e -> {
                    saleItem.setCantidad(saleItem.getCantidad() + 1);
                    recalculateOrder();
                    updateOrderList();
                });

                quantityBox.getChildren().addAll(minusBtn, qtyLabel, plusBtn);

                VBox.setVgrow(infoBox, Priority.ALWAYS);

                Label subtotalLabel = new Label(String.format("$%.2f", saleItem.getSubtotal()));
                subtotalLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #E67E22; -fx-min-width: 70; -fx-alignment: center;");

                Button deleteBtn = new Button("×");
                deleteBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #999999; -fx-font-size: 18px; -fx-cursor: hand;");
                deleteBtn.setOnAction(e -> {
                    currentOrderItems.remove(index);
                    recalculateOrder();
                    updateOrderList();
                });

                HBox.setHgrow(infoBox, Priority.ALWAYS);

                hbox.getChildren().addAll(infoBox, quantityBox, subtotalLabel, deleteBtn);

                setGraphic(hbox);
                setText(null);
            }
        }
    }

    public BorderPane getRoot() {
        return root;
    }
}

class SaleItemDisplay {
    private SaleItem item;

    public SaleItemDisplay(SaleItem item) {
        this.item = item;
    }

    public SaleItem getItem() {
        return item;
    }

    @Override
    public String toString() {
        return item.getNombreProducto() + " x" + item.getCantidad() + " = $" + String.format("%.2f", item.getSubtotal());
    }

    public String toDisplayString() {
        return item.getNombreProducto() + " | x" + item.getCantidad() + " | $" + String.format("%.2f", item.getSubtotal());
    }
}
