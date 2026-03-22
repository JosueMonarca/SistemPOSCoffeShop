package com.cafeteria.pos.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import com.cafeteria.pos.MainApp;
import com.cafeteria.pos.model.*;
import com.cafeteria.pos.service.DataService;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class ReportsView {
    private BorderPane root;
    private DataService dataService;
    private User currentUser;
    private Stage primaryStage;

    private DatePicker startDatePicker;
    private DatePicker endDatePicker;
    private TextArea reportTextArea;
    private Label summaryLabel;

    public ReportsView(Stage primaryStage, User currentUser) {
        this.primaryStage = primaryStage;
        this.currentUser = currentUser;
        this.dataService = MainApp.getDataService();
        buildUI();
    }

    private void buildUI() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #F5F5F5;");

        VBox topSection = new VBox();
        topSection.setStyle("-fx-background-color: white; -fx-border-color: #DDDDDD; -fx-border-width: 0 0 1 0;");
        topSection.setPadding(new Insets(15, 20, 15, 20));
        topSection.setSpacing(15);

        Label titleLabel = new Label("📊 Reportes e Inteligencia de Negocio");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        titleLabel.setStyle("-fx-text-fill: #6F4E37;");

        HBox filtersBox = new HBox();
        filtersBox.setSpacing(15);
        filtersBox.setAlignment(Pos.CENTER_LEFT);

        Label dateLabel = new Label("Período:");
        dateLabel.setStyle("-fx-font-weight: bold;");

        startDatePicker = new DatePicker(LocalDate.now().minusDays(7));
        endDatePicker = new DatePicker(LocalDate.now());

        Button todayBtn = new Button("Hoy");
        todayBtn.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-padding: 8 15; -fx-cursor: hand;");
        todayBtn.setOnAction(e -> {
            LocalDate today = LocalDate.now();
            startDatePicker.setValue(today);
            endDatePicker.setValue(today);
        });

        Button weekBtn = new Button("Esta Semana");
        weekBtn.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-padding: 8 15; -fx-cursor: hand;");
        weekBtn.setOnAction(e -> {
            startDatePicker.setValue(LocalDate.now().minusDays(LocalDate.now().getDayOfWeek().getValue() - 1));
            endDatePicker.setValue(LocalDate.now());
        });

        Button monthBtn = new Button("Este Mes");
        monthBtn.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-padding: 8 15; -fx-cursor: hand;");
        monthBtn.setOnAction(e -> {
            startDatePicker.setValue(LocalDate.now().withDayOfMonth(1));
            endDatePicker.setValue(LocalDate.now());
        });

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        filtersBox.getChildren().addAll(dateLabel, startDatePicker, endDatePicker, todayBtn, weekBtn, monthBtn, spacer);

        HBox buttonsBox = new HBox();
        buttonsBox.setSpacing(10);

        Button salesReportBtn = new Button("📈 Reporte de Ventas");
        salesReportBtn.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white; -fx-padding: 10 20; -fx-cursor: hand;");
        salesReportBtn.setOnAction(e -> generateSalesReport());

        Button productsReportBtn = new Button("🏆 Top Productos");
        productsReportBtn.setStyle("-fx-background-color: #9B59B6; -fx-text-fill: white; -fx-padding: 10 20; -fx-cursor: hand;");
        productsReportBtn.setOnAction(e -> generateTopProductsReport());

        Button cashReportBtn = new Button("💰 Corte de Caja");
        cashReportBtn.setStyle("-fx-background-color: #E67E22; -fx-text-fill: white; -fx-padding: 10 20; -fx-cursor: hand;");
        cashReportBtn.setOnAction(e -> generateCashReport());

        Button exportBtn = new Button("💾 Exportar CSV");
        exportBtn.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-padding: 10 20; -fx-cursor: hand;");
        exportBtn.setOnAction(e -> exportToCSV());

        buttonsBox.getChildren().addAll(salesReportBtn, productsReportBtn, cashReportBtn, exportBtn);

        topSection.getChildren().addAll(titleLabel, filtersBox, buttonsBox);

        VBox contentBox = new VBox();
        contentBox.setPadding(new Insets(15));
        contentBox.setSpacing(10);

        summaryLabel = new Label("Seleccione un reporte para generar");
        summaryLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        summaryLabel.setStyle("-fx-text-fill: #333333;");

        reportTextArea = new TextArea();
        reportTextArea.setStyle("-fx-font-family: monospace; -fx-font-size: 13px; -fx-background-color: white; -fx-border-color: #DDDDDD;");
        reportTextArea.setEditable(false);
        reportTextArea.setWrapText(true);

        VBox.setVgrow(reportTextArea, Priority.ALWAYS);
        contentBox.getChildren().addAll(summaryLabel, reportTextArea);

        root.setTop(topSection);
        root.setCenter(contentBox);
    }

    private LocalDateTime getStartDateTime() {
        return startDatePicker.getValue().atStartOfDay();
    }

    private LocalDateTime getEndDateTime() {
        return endDatePicker.getValue().atTime(LocalTime.MAX);
    }

    private void generateSalesReport() {
        LocalDateTime start = getStartDateTime();
        LocalDateTime end = getEndDateTime();
        
        List<Sale> sales = dataService.getSalesByDateRange(start, end);
        
        double totalSales = sales.stream().mapToDouble(Sale::getTotal).sum();
        double totalIva = sales.stream().mapToDouble(Sale::getIva).sum();
        double totalSubtotal = sales.stream().mapToDouble(Sale::getSubtotal).sum();
        double avgTicket = sales.isEmpty() ? 0 : totalSales / sales.size();
        
        double cashSales = sales.stream()
                .filter(s -> s.getMetodosPago().stream().anyMatch(p -> p.getTipo() == PaymentMethod.CASH))
                .mapToDouble(Sale::getTotal)
                .sum();
        
        double cardSales = sales.stream()
                .filter(s -> s.getMetodosPago().stream().anyMatch(p -> p.getTipo() == PaymentMethod.CARD))
                .mapToDouble(Sale::getTotal)
                .sum();

        StringBuilder report = new StringBuilder();
        report.append("═══════════════════════════════════════════════════════════════\n");
        report.append("                 REPORTE DE VENTAS\n");
        report.append("═══════════════════════════════════════════════════════════════\n");
        report.append("Período: ").append(start.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append(" - ")
              .append(end.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append("\n");
        report.append("Generado: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
        report.append("───────────────────────────────────────────────────────────────\n");
        report.append("RESUMEN GENERAL\n");
        report.append("───────────────────────────────────────────────────────────────\n");
        report.append(String.format("Número de Transacciones:  %d\n", sales.size()));
        report.append(String.format("Ventas Totales:           $%,.2f\n", totalSales));
        report.append(String.format("Subtotal (sin IVA):       $%,.2f\n", totalSubtotal));
        report.append(String.format("IVA (16%%):                $%,.2f\n", totalIva));
        report.append(String.format("Ticket Promedio:          $%,.2f\n", avgTicket));
        report.append("───────────────────────────────────────────────────────────────\n");
        report.append("VENTAS POR MÉTODO DE PAGO\n");
        report.append("───────────────────────────────────────────────────────────────\n");
        report.append(String.format("Efectivo:                 $%,.2f (%.1f%%)\n", cashSales, totalSales > 0 ? (cashSales/totalSales)*100 : 0));
        report.append(String.format("Tarjeta:                  $%,.2f (%.1f%%)\n", cardSales, totalSales > 0 ? (cardSales/totalSales)*100 : 0));
        report.append("═══════════════════════════════════════════════════════════════\n");

        summaryLabel.setText("Reporte de Ventas - " + sales.size() + " transacciones");
        reportTextArea.setText(report.toString());
    }

    private void generateTopProductsReport() {
        LocalDateTime start = getStartDateTime();
        LocalDateTime end = getEndDateTime();

        List<Sale> sales = dataService.getSalesByDateRange(start, end);
        
        java.util.Map<String, Integer> salesCount = new java.util.HashMap<>();
        java.util.Map<String, Double> salesAmount = new java.util.HashMap<>();
        java.util.Map<String, Product> productMap = new java.util.HashMap<>();

        for (Sale sale : sales) {
            for (SaleItem item : sale.getItems()) {
                salesCount.merge(item.getProductoId(), item.getCantidad(), Integer::sum);
                salesAmount.merge(item.getProductoId(), item.getSubtotal(), Double::sum);
                if (!productMap.containsKey(item.getProductoId())) {
                    Product p = dataService.getProductById(item.getProductoId());
                    if (p != null) {
                        productMap.put(item.getProductoId(), p);
                    }
                }
            }
        }

        List<java.util.Map.Entry<String, Integer>> sortedByCount = new java.util.ArrayList<>(salesCount.entrySet());
        sortedByCount.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));

        StringBuilder report = new StringBuilder();
        report.append("═══════════════════════════════════════════════════════════════\n");
        report.append("              TOP 10 PRODUCTOS MÁS VENDIDOS\n");
        report.append("═══════════════════════════════════════════════════════════════\n");
        report.append("Período: ").append(start.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append(" - ")
              .append(end.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append("\n");
        report.append("───────────────────────────────────────────────────────────────\n");
        report.append(String.format("%-4s %-25s %10s %15s\n", "#", "PRODUCTO", "CANTIDAD", "MONTO"));
        report.append("───────────────────────────────────────────────────────────────\n");

        int rank = 1;
        for (java.util.Map.Entry<String, Integer> entry : sortedByCount) {
            if (rank > 10) break;
            Product product = productMap.get(entry.getKey());
            if (product != null) {
                double amount = salesAmount.get(entry.getKey());
                report.append(String.format("%-4d %-25s %10d $%,14.2f\n", 
                        rank, 
                        product.getNombre().length() > 25 ? product.getNombre().substring(0, 22) + "..." : product.getNombre(),
                        entry.getValue(),
                        amount));
                rank++;
            }
        }

        report.append("═══════════════════════════════════════════════════════════════\n");

        summaryLabel.setText("Top 10 Productos - Período seleccionado");
        reportTextArea.setText(report.toString());
    }

    private void generateCashReport() {
        LocalDateTime start = getStartDateTime();
        LocalDateTime end = getEndDateTime();

        List<Sale> sales = dataService.getSalesByDateRange(start, end);
        
        List<Shift> shifts = dataService.getShifts().stream()
                .filter(s -> s.getStatus() == ShiftStatus.CLOSED)
                .filter(s -> !s.getHoraApertura().isBefore(start) && !s.getHoraApertura().isAfter(end))
                .toList();

        double totalSales = sales.stream().mapToDouble(Sale::getTotal).sum();
        double cashSales = sales.stream()
                .flatMap(s -> s.getMetodosPago().stream())
                .filter(p -> p.getTipo() == PaymentMethod.CASH)
                .mapToDouble(Payment::getMonto)
                .sum();
        
        double cardSales = sales.stream()
                .flatMap(s -> s.getMetodosPago().stream())
                .filter(p -> p.getTipo() == PaymentMethod.CARD)
                .mapToDouble(Payment::getMonto)
                .sum();

        StringBuilder report = new StringBuilder();
        report.append("═══════════════════════════════════════════════════════════════\n");
        report.append("                    CORTE DE CAJA\n");
        report.append("═══════════════════════════════════════════════════════════════\n");
        report.append("Período: ").append(start.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append(" - ")
              .append(end.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append("\n");
        report.append("Generado: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
        report.append("───────────────────────────────────────────────────────────────\n");
        report.append("RESUMEN DE VENTAS\n");
        report.append("───────────────────────────────────────────────────────────────\n");
        report.append(String.format("Total de Ventas:          $%,.2f\n", totalSales));
        report.append(String.format("Ventas en Efectivo:       $%,.2f\n", cashSales));
        report.append(String.format("Ventas con Tarjeta:       $%,.2f\n", cardSales));
        report.append(String.format("Número de Transacciones:  %d\n", sales.size()));
        report.append("───────────────────────────────────────────────────────────────\n");
        report.append("TURNOS CERRADOS EN EL PERÍODO\n");
        report.append("───────────────────────────────────────────────────────────────\n");

        if (shifts.isEmpty()) {
            report.append("No hay turnos cerrados en este período\n");
        } else {
            for (Shift shift : shifts) {
                report.append(String.format("Cajero: %s\n", shift.getUsuarioNombre()));
                report.append(String.format("  Apertura: %s\n", shift.getHoraApertura().format(DateTimeFormatter.ofPattern("dd/MM HH:mm"))));
                report.append(String.format("  Cierre: %s\n", shift.getHoraCierre().format(DateTimeFormatter.ofPattern("dd/MM HH:mm"))));
                report.append(String.format("  Efectivo Inicial: $%.2f\n", shift.getEfectivoInicial()));
                report.append(String.format("  Efectivo Final:   $%.2f\n", shift.getEfectivoFinal()));
                report.append(String.format("  Ventas:           %d ($%.2f)\n", shift.getNumeroVentas(), shift.getTotalVentas()));
                report.append("───────────────────────────────────────────────────────────────\n");
            }
        }

        report.append("═══════════════════════════════════════════════════════════════\n");

        summaryLabel.setText("Corte de Caja - " + shifts.size() + " turnos");
        reportTextArea.setText(report.toString());
    }

    private void exportToCSV() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exportar Reporte a CSV");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        fileChooser.setInitialFileName("reporte_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".csv");

        java.io.File file = fileChooser.showSaveDialog(primaryStage);
        if (file == null) return;

        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println("Fecha,Venta #,Cajero,Subtotal,IVA,Total,Efectivo,Tarjeta,Cambio");

            LocalDateTime start = getStartDateTime();
            LocalDateTime end = getEndDateTime();
            List<Sale> sales = dataService.getSalesByDateRange(start, end);

            for (Sale sale : sales) {
                double efectivo = sale.getMetodosPago().stream()
                        .filter(p -> p.getTipo() == PaymentMethod.CASH)
                        .mapToDouble(Payment::getMonto)
                        .sum();
                double tarjeta = sale.getMetodosPago().stream()
                        .filter(p -> p.getTipo() == PaymentMethod.CARD)
                        .mapToDouble(Payment::getMonto)
                        .sum();

                writer.println(String.format("%s,%s,%s,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f",
                        sale.getFecha().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                        sale.getId().substring(0, 8),
                        sale.getCajeroNombre(),
                        sale.getSubtotal(),
                        sale.getIva(),
                        sale.getTotal(),
                        efectivo,
                        tarjeta,
                        sale.getCambio()));
            }

            MainApp.showAlert(primaryStage, "Éxito", "Reporte exportado a:\n" + file.getAbsolutePath(), Alert.AlertType.INFORMATION);
        } catch (Exception e) {
            MainApp.showAlert(primaryStage, "Error", "No se pudo exportar el archivo", Alert.AlertType.ERROR);
        }
    }

    public BorderPane getRoot() {
        return root;
    }
}
