package com.cafeteria.pos.model;

import java.util.UUID;

public class Insumo {
    private String id;
    private String nombre;
    private String unidad;
    private double stockActual;
    private double stockMinimo;
    private double costoUnitario;
    private boolean activo;

    public Insumo() {
        this.id = UUID.randomUUID().toString();
        this.activo = true;
    }

    public Insumo(String nombre, String unidad, double stockActual, double stockMinimo, double costoUnitario) {
        this();
        this.nombre = nombre;
        this.unidad = unidad;
        this.stockActual = stockActual;
        this.stockMinimo = stockMinimo;
        this.costoUnitario = costoUnitario;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getUnidad() { return unidad; }
    public void setUnidad(String unidad) { this.unidad = unidad; }

    public double getStockActual() { return stockActual; }
    public void setStockActual(double stockActual) { this.stockActual = stockActual; }

    public double getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(double stockMinimo) { this.stockMinimo = stockMinimo; }

    public double getCostoUnitario() { return costoUnitario; }
    public void setCostoUnitario(double costoUnitario) { this.costoUnitario = costoUnitario; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public boolean isStockBajo() { return stockActual < stockMinimo; }

    public boolean puedeDescontar(double cantidad) {
        return stockActual - cantidad >= 0;
    }

    public void descontarStock(double cantidad) {
        this.stockActual -= cantidad;
    }

    public void agregarStock(double cantidad) {
        this.stockActual += cantidad;
    }
}
