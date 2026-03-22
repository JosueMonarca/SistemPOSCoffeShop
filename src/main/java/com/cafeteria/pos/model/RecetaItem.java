package com.cafeteria.pos.model;

import java.util.UUID;

public class RecetaItem {
    private String insumoId;
    private double cantidad;

    public RecetaItem() {}

    public RecetaItem(String insumoId, double cantidad) {
        this.insumoId = insumoId;
        this.cantidad = cantidad;
    }

    public String getInsumoId() { return insumoId; }
    public void setInsumoId(String insumoId) { this.insumoId = insumoId; }

    public double getCantidad() { return cantidad; }
    public void setCantidad(double cantidad) { this.cantidad = cantidad; }
}
