package com.cafeteria.pos.service;

import com.cafeteria.pos.model.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class DataService {
    private static DataService instance;
    private final Gson gson;
    private final Path dataDir;

    private List<User> users;
    private List<Product> products;
    private List<Insumo> insumos;
    private List<Sale> sales;
    private List<Discount> discounts;
    private List<Shift> shifts;
    private List<KardexEntry> kardex;
    private List<AuditEntry> auditLog;
    private AppConfig config;

    private DataService() {
        gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();

        String userHome = System.getProperty("user.home");
        dataDir = Paths.get(userHome, "CafeteriaPOS", "data");
        ensureDataDir();
        loadAll();
    }

    public static synchronized DataService getInstance() {
        if (instance == null) {
            instance = new DataService();
        }
        return instance;
    }

    private void ensureDataDir() {
        try {
            if (!Files.exists(dataDir)) {
                Files.createDirectories(dataDir);
            }
        } catch (IOException e) {
            throw new RuntimeException("No se pudo crear el directorio de datos", e);
        }
    }

    private Path getFilePath(String filename) {
        return dataDir.resolve(filename + ".json");
    }

    private <T> T loadFromFile(String filename, Type typeOfT, T defaultValue) {
        Path path = getFilePath(filename);
        try {
            if (Files.exists(path)) {
                String json = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
                return gson.fromJson(json, typeOfT);
            }
        } catch (IOException e) {
            System.err.println("Error cargando " + filename + ": " + e.getMessage());
        }
        return defaultValue;
    }

    private <T> void saveToFile(String filename, T data) {
        Path path = getFilePath(filename);
        try {
            String json = gson.toJson(data);
            Files.write(path, json.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new RuntimeException("Error guardando " + filename, e);
        }
    }

    public void loadAll() {
        users = loadFromFile("users", new TypeToken<List<User>>(){}.getType(), new ArrayList<>());
        products = loadFromFile("products", new TypeToken<List<Product>>(){}.getType(), new ArrayList<>());
        insumos = loadFromFile("insumos", new TypeToken<List<Insumo>>(){}.getType(), new ArrayList<>());
        sales = loadFromFile("sales", new TypeToken<List<Sale>>(){}.getType(), new ArrayList<>());
        discounts = loadFromFile("discounts", new TypeToken<List<Discount>>(){}.getType(), new ArrayList<>());
        shifts = loadFromFile("shifts", new TypeToken<List<Shift>>(){}.getType(), new ArrayList<>());
        kardex = loadFromFile("kardex", new TypeToken<List<KardexEntry>>(){}.getType(), new ArrayList<>());
        auditLog = loadFromFile("audit", new TypeToken<List<AuditEntry>>(){}.getType(), new ArrayList<>());
        config = loadFromFile("config", new TypeToken<AppConfig>(){}.getType(), new AppConfig());

        if (users.isEmpty()) {
            inicializarDatosDemo();
        }
    }

    private void inicializarDatosDemo() {
        User admin = new User("admin", hashPassword("admin123"), Role.ADMIN, "Juana Perez Sanchez");
        User cajero = new User("cajero", hashPassword("cajero123"), Role.CASHIER, "Maria Lopez");

        users = new ArrayList<>();
        users.add(admin);
        users.add(cajero);

        insumos = new ArrayList<>();
        insumos.add(new Insumo("Granos de Café", "kg", 10, 3, 150.0));
        insumos.add(new Insumo("Leche", "litros", 20, 5, 25.0));
        insumos.add(new Insumo("Azúcar", "kg", 8, 2, 30.0));
        insumos.add(new Insumo("Harina", "kg", 15, 4, 28.0));
        insumos.add(new Insumo("Chocolate", "kg", 5, 2, 120.0));
        insumos.add(new Insumo("Canela", "kg", 2, 0.5, 80.0));
        insumos.add(new Insumo("Pan", "piezas", 50, 10, 5.0));
        insumos.add(new Insumo("Croissant", "piezas", 20, 5, 15.0));
        insumos.add(new Insumo("Hielo", "kg", 10, 3, 10.0));
        insumos.add(new Insumo("Jarabe de Vainilla", "ml", 500, 100, 2.0));

        products = new ArrayList<>();
        
        Product cafe = new Product("Café Americano", 45.0, "Bebidas Calientes");
        cafe.setCodigoRapido("CAF01");
        cafe.getReceta().add(new RecetaItem(insumos.get(0).getId(), 0.03));
        products.add(cafe);

        Product capuchino = new Product("Capuchino", 65.0, "Bebidas Calientes");
        capuchino.setCodigoRapido("CAP01");
        capuchino.getReceta().add(new RecetaItem(insumos.get(0).getId(), 0.02));
        capuchino.getReceta().add(new RecetaItem(insumos.get(1).getId(), 0.2));
        capuchino.getReceta().add(new RecetaItem(insumos.get(2).getId(), 0.01));
        products.add(capuchino);

        Product latte = new Product("Latte", 60.0, "Bebidas Calientes");
        latte.setCodigoRapido("LAT01");
        latte.getReceta().add(new RecetaItem(insumos.get(0).getId(), 0.02));
        latte.getReceta().add(new RecetaItem(insumos.get(1).getId(), 0.25));
        products.add(latte);

        Product mocachino = new Product("Mocachino", 70.0, "Bebidas Calientes");
        mocachino.setCodigoRapido("MOC01");
        mocachino.getReceta().add(new RecetaItem(insumos.get(0).getId(), 0.02));
        mocachino.getReceta().add(new RecetaItem(insumos.get(1).getId(), 0.2));
        mocachino.getReceta().add(new RecetaItem(insumos.get(4).getId(), 0.02));
        products.add(mocachino);

        Product cafeCanela = new Product("Café con Canela", 50.0, "Bebidas Calientes");
        cafeCanela.setCodigoRapido("CAN01");
        cafeCanela.getReceta().add(new RecetaItem(insumos.get(0).getId(), 0.03));
        cafeCanela.getReceta().add(new RecetaItem(insumos.get(5).getId(), 0.005));
        products.add(cafeCanela);

        Product frappe = new Product("Frappé de Café", 75.0, "Bebidas Frías");
        frappe.setCodigoRapido("FRA01");
        frappe.getReceta().add(new RecetaItem(insumos.get(0).getId(), 0.03));
        frappe.getReceta().add(new RecetaItem(insumos.get(8).getId(), 0.15));
        frappe.getReceta().add(new RecetaItem(insumos.get(2).getId(), 0.02));
        products.add(frappe);

        Product frappeVainilla = new Product("Frappé de Vainilla", 80.0, "Bebidas Frías");
        frappeVainilla.setCodigoRapido("FVA01");
        frappeVainilla.getReceta().add(new RecetaItem(insumos.get(0).getId(), 0.02));
        frappeVainilla.getReceta().add(new RecetaItem(insumos.get(8).getId(), 0.15));
        frappeVainilla.getReceta().add(new RecetaItem(insumos.get(9).getId(), 20));
        products.add(frappeVainilla);

        Product teFrio = new Product("Té Helado", 45.0, "Bebidas Frías");
        teFrio.setCodigoRapido("THE01");
        teFrio.getReceta().add(new RecetaItem(insumos.get(8).getId(), 0.2));
        products.add(teFrio);

        Product croissant = new Product("Croissant", 35.0, "Panadería");
        croissant.setCodigoRapido("CRO01");
        croissant.getReceta().add(new RecetaItem(insumos.get(7).getId(), 1));
        products.add(croissant);

        Product panChocolate = new Product("Pan con Chocolate", 40.0, "Panadería");
        panChocolate.setCodigoRapido("PCH01");
        panChocolate.getReceta().add(new RecetaItem(insumos.get(6).getId(), 1));
        panChocolate.getReceta().add(new RecetaItem(insumos.get(4).getId(), 0.02));
        products.add(panChocolate);

        Product toast = new Product("Tostadas", 30.0, "Panadería");
        toast.setCodigoRapido("TOS01");
        toast.getReceta().add(new RecetaItem(insumos.get(6).getId(), 2));
        products.add(toast);

        discounts = new ArrayList<>();
        discounts.add(new Discount("Descuento Empleado", 15, admin.getId()));
        discounts.add(new Discount("Promoción 2x1", 50, admin.getId()));

        saveAll();
    }

    public void saveAll() {
        saveToFile("users", users);
        saveToFile("products", products);
        saveToFile("insumos", insumos);
        saveToFile("sales", sales);
        saveToFile("discounts", discounts);
        saveToFile("shifts", shifts);
        saveToFile("kardex", kardex);
        saveToFile("audit", auditLog);
        saveToFile("config", config);
    }

    public String hashPassword(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            return password;
        }
    }

    public boolean verifyPassword(String password, String hashed) {
        return hashPassword(password).equals(hashed);
    }

    public User authenticate(String username, String password) {
        return users.stream()
                .filter(u -> u.getUsername().equals(username) && u.isActive())
                .filter(u -> verifyPassword(password, u.getPassword()))
                .findFirst()
                .orElse(null);
    }

    public void addAuditEntry(String usuarioId, String usuarioNombre, String accion, String modulo, String detalles) {
        auditLog.add(new AuditEntry(usuarioId, usuarioNombre, accion, modulo, detalles));
        saveToFile("audit", auditLog);
    }

    public List<User> getUsers() { return users; }
    public List<Product> getProducts() { return products; }
    public List<Insumo> getInsumos() { return insumos; }
    public List<Sale> getSales() { return sales; }
    public List<Discount> getDiscounts() { return discounts; }
    public List<Shift> getShifts() { return shifts; }
    public List<KardexEntry> getKardex() { return kardex; }
    public List<AuditEntry> getAuditLog() { return auditLog; }
    public AppConfig getConfig() { return config; }

    public Product getProductById(String id) {
        return products.stream().filter(p -> p.getId().equals(id)).findFirst().orElse(null);
    }

    public Insumo getInsumoById(String id) {
        return insumos.stream().filter(i -> i.getId().equals(id)).findFirst().orElse(null);
    }

    public User getUserById(String id) {
        return users.stream().filter(u -> u.getId().equals(id)).findFirst().orElse(null);
    }

    public List<Product> getProductsByCategory(String category) {
        return products.stream()
                .filter(p -> p.getCategoria().equals(category) && p.isActivo())
                .collect(Collectors.toList());
    }

    public List<Product> searchProducts(String query) {
        String lowerQuery = query.toLowerCase();
        return products.stream()
                .filter(p -> p.isActivo())
                .filter(p -> p.getNombre().toLowerCase().contains(lowerQuery) ||
                            (p.getCodigoRapido() != null && p.getCodigoRapido().toLowerCase().contains(lowerQuery)))
                .collect(Collectors.toList());
    }

    public List<Insumo> getInsumosConStockBajo() {
        return insumos.stream()
                .filter(i -> i.isActivo() && i.isStockBajo())
                .collect(Collectors.toList());
    }

    public List<Discount> getActiveDiscounts() {
        return discounts.stream().filter(Discount::isActivo).collect(Collectors.toList());
    }

    public void saveUser(User user) {
        if (user.getId() == null) {
            user.setId(UUID.randomUUID().toString());
            users.add(user);
        } else {
            int index = -1;
            for (int i = 0; i < users.size(); i++) {
                if (users.get(i).getId().equals(user.getId())) {
                    index = i;
                    break;
                }
            }
            if (index >= 0) {
                users.set(index, user);
            }
        }
        saveToFile("users", users);
    }

    public void saveProduct(Product product) {
        if (product.getId() == null) {
            product.setId(UUID.randomUUID().toString());
            products.add(product);
        } else {
            int index = -1;
            for (int i = 0; i < products.size(); i++) {
                if (products.get(i).getId().equals(product.getId())) {
                    index = i;
                    break;
                }
            }
            if (index >= 0) {
                products.set(index, product);
            }
        }
        saveToFile("products", products);
    }

    public void saveInsumo(Insumo insumo) {
        if (insumo.getId() == null) {
            insumo.setId(UUID.randomUUID().toString());
            insumos.add(insumo);
        } else {
            int index = -1;
            for (int i = 0; i < insumos.size(); i++) {
                if (insumos.get(i).getId().equals(insumo.getId())) {
                    index = i;
                    break;
                }
            }
            if (index >= 0) {
                insumos.set(index, insumo);
            }
        }
        saveToFile("insumos", insumos);
    }

    public void saveDiscount(Discount discount) {
        if (discount.getId() == null) {
            discount.setId(UUID.randomUUID().toString());
            discounts.add(discount);
        } else {
            int index = -1;
            for (int i = 0; i < discounts.size(); i++) {
                if (discounts.get(i).getId().equals(discount.getId())) {
                    index = i;
                    break;
                }
            }
            if (index >= 0) {
                discounts.set(index, discount);
            }
        }
        saveToFile("discounts", discounts);
    }

    public void saveSale(Sale sale) {
        if (sale.getId() == null) {
            sale.setId(UUID.randomUUID().toString());
            sales.add(sale);
        } else {
            int index = -1;
            for (int i = 0; i < sales.size(); i++) {
                if (sales.get(i).getId().equals(sale.getId())) {
                    index = i;
                    break;
                }
            }
            if (index >= 0) {
                sales.set(index, sale);
            }
        }
        saveToFile("sales", sales);
    }

    public void saveShift(Shift shift) {
        if (shift.getId() == null) {
            shift.setId(UUID.randomUUID().toString());
            shifts.add(shift);
        } else {
            int index = -1;
            for (int i = 0; i < shifts.size(); i++) {
                if (shifts.get(i).getId().equals(shift.getId())) {
                    index = i;
                    break;
                }
            }
            if (index >= 0) {
                shifts.set(index, shift);
            }
        }
        saveToFile("shifts", shifts);
    }

    public void addKardexEntry(KardexEntry entry) {
        kardex.add(entry);
        saveToFile("kardex", kardex);
    }

    public void saveConfig(AppConfig config) {
        this.config = config;
        saveToFile("config", config);
    }

    public boolean descontarInsumos(Product product, int cantidad) {
        for (RecetaItem item : product.getReceta()) {
            Insumo insumo = getInsumoById(item.getInsumoId());
            if (insumo == null) continue;

            double totalRequerido = item.getCantidad() * cantidad;
            if (!insumo.puedeDescontar(totalRequerido)) {
                return false;
            }
        }

        for (RecetaItem item : product.getReceta()) {
            Insumo insumo = getInsumoById(item.getInsumoId());
            if (insumo == null) continue;

            double stockAnterior = insumo.getStockActual();
            double totalRequerido = item.getCantidad() * cantidad;
            insumo.descontarStock(totalRequerido);

            KardexEntry entry = new KardexEntry(
                    insumo.getId(),
                    insumo.getNombre(),
                    MovementType.EXIT,
                    totalRequerido,
                    "Venta de producto: " + product.getNombre() + " x" + cantidad,
                    "SYSTEM",
                    stockAnterior,
                    insumo.getStockActual()
            );
            addKardexEntry(entry);
        }

        saveToFile("insumos", insumos);
        return true;
    }

    public Shift getOpenShift() {
        return shifts.stream()
                .filter(s -> s.getStatus() == ShiftStatus.OPEN)
                .findFirst()
                .orElse(null);
    }

    public List<Sale> getSalesByDateRange(java.time.LocalDateTime start, java.time.LocalDateTime end) {
        return sales.stream()
                .filter(s -> !s.getFecha().isBefore(start) && !s.getFecha().isAfter(end))
                .collect(Collectors.toList());
    }

    public List<Sale> getSalesByShift(String shiftId) {
        return sales.stream()
                .filter(s -> s.getTurnoId() != null && s.getTurnoId().equals(shiftId))
                .collect(Collectors.toList());
    }

    public List<Product> getTopSellingProducts(int limit, java.time.LocalDateTime start, java.time.LocalDateTime end) {
        java.util.Map<String, Integer> salesCount = new java.util.HashMap<>();
        java.util.Map<String, Product> productMap = new java.util.HashMap<>();

        for (Sale sale : sales) {
            if (!sale.getFecha().isBefore(start) && !sale.getFecha().isAfter(end)) {
                for (SaleItem item : sale.getItems()) {
                    salesCount.merge(item.getProductoId(), item.getCantidad(), Integer::sum);
                    if (!productMap.containsKey(item.getProductoId())) {
                        Product p = getProductById(item.getProductoId());
                        if (p != null) {
                            productMap.put(item.getProductoId(), p);
                        }
                    }
                }
            }
        }

        return salesCount.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .limit(limit)
                .map(e -> productMap.get(e.getKey()))
                .filter(p -> p != null)
                .collect(Collectors.toList());
    }

    public double getTotalSalesByDateRange(java.time.LocalDateTime start, java.time.LocalDateTime end) {
        return getSalesByDateRange(start, end).stream()
                .mapToDouble(Sale::getTotal)
                .sum();
    }

    public double getAverageTicket(java.time.LocalDateTime start, java.time.LocalDateTime end) {
        List<Sale> salesInRange = getSalesByDateRange(start, end);
        if (salesInRange.isEmpty()) return 0;
        return salesInRange.stream().mapToDouble(Sale::getTotal).average().orElse(0);
    }

    public void resetData() {
        users.clear();
        products.clear();
        insumos.clear();
        sales.clear();
        discounts.clear();
        shifts.clear();
        kardex.clear();
        auditLog.clear();
        saveAll();
        inicializarDatosDemo();
    }
}
