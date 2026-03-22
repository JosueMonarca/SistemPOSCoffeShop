package com.cafeteria.pos.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class KardexEntry {
    private String id;
    private String insumoId;
    private String insumoNombre;
    private MovementType tipo;
    private double cantidad;
    private LocalDateTime fecha;
    private String razon;
    private String usuarioId;
    private double stockAnterior;
    private double stockNuevo;

    public KardexEntry() {
        this.id = UUID.randomUUID().toString();
        this.fecha = LocalDateTime.now();
    }

    public KardexEntry(String insumoId, String insumoNombre, MovementType tipo, double cantidad, String razon, String usuarioId, double stockAnterior, double stockNuevo) {
        this();
        this.insumoId = insumoId;
        this.insumoNombre = insumoNombre;
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.razon = razon;
        this.usuarioId = usuarioId;
        this.stockAnterior = stockAnterior;
        this.stockNuevo = stockNuevo;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getInsumoId() { return insumoId; }
    public void setInsumoId(String insumoId) { this.insumoId = insumoId; }

    public String getInsumoNombre() { return insumoNombre; }
    public void setInsumoNombre(String insumoNombre) { this.insumoNombre = insumoNombre; }

    public MovementType getTipo() { return tipo; }
    public void setTipo(MovementType tipo) { this.tipo = tipo; }

    public double getCantidad() { return cantidad; }
    public void setCantidad(double cantidad) { this.cantidad = cantidad; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public String getRazon() { return razon; }
    public void setRazon(String razon) { this.razon = razon; }

    public String getUsuarioId() { return usuarioId; }
    public void setUsuarioId(String usuarioId) { this.usuarioId = usuarioId; }

    public double getStockAnterior() { return stockAnterior; }
    public void setStockAnterior(double stockAnterior) { this.stockAnterior = stockAnterior; }

    public double getStockNuevo() { return stockNuevo; }
    public void setStockNuevo(double stockNuevo) { this.stockNuevo = stockNuevo; }
}
