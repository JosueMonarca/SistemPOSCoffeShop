package com.cafeteria.pos.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Sale {
    private String id;
    private LocalDateTime fecha;
    private String cajeroId;
    private String cajeroNombre;
    private String turnoId;
    private List<SaleItem> items;
    private double subtotal;
    private double iva;
    private double total;
    private List<Payment> metodosPago;
    private double efectivoRecibido;
    private double cambio;
    private String descuentoGeneralId;

    public Sale() {
        this.id = UUID.randomUUID().toString();
        this.fecha = LocalDateTime.now();
        this.items = new ArrayList<>();
        this.metodosPago = new ArrayList<>();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public String getCajeroId() { return cajeroId; }
    public void setCajeroId(String cajeroId) { this.cajeroId = cajeroId; }

    public String getCajeroNombre() { return cajeroNombre; }
    public void setCajeroNombre(String cajeroNombre) { this.cajeroNombre = cajeroNombre; }

    public String getTurnoId() { return turnoId; }
    public void setTurnoId(String turnoId) { this.turnoId = turnoId; }

    public List<SaleItem> getItems() { return items; }
    public void setItems(List<SaleItem> items) { this.items = items; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public double getIva() { return iva; }
    public void setIva(double iva) { this.iva = iva; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public List<Payment> getMetodosPago() { return metodosPago; }
    public void setMetodosPago(List<Payment> metodosPago) { this.metodosPago = metodosPago; }

    public double getEfectivoRecibido() { return efectivoRecibido; }
    public void setEfectivoRecibido(double efectivoRecibido) { this.efectivoRecibido = efectivoRecibido; }

    public double getCambio() { return cambio; }
    public void setCambio(double cambio) { this.cambio = cambio; }

    public String getDescuentoGeneralId() { return descuentoGeneralId; }
    public void setDescuentoGeneralId(String descuentoGeneralId) { this.descuentoGeneralId = descuentoGeneralId; }

    public void addItem(SaleItem item) {
        this.items.add(item);
        recalcular();
    }

    public void removeItem(int index) {
        if (index >= 0 && index < items.size()) {
            this.items.remove(index);
            recalcular();
        }
    }

    public void recalcular() {
        double suma = 0;
        for (SaleItem item : items) {
            suma += item.getSubtotal();
        }
        this.subtotal = suma;
    }

    public double getTotalPagado() {
        double total = 0;
        for (Payment p : metodosPago) {
            total += p.getMonto();
        }
        return total;
    }

    public boolean isCompletamentePagado() {
        return getTotalPagado() >= total;
    }
}
