package com.cafeteria.pos.model;

import java.util.UUID;

public class SaleItem {
    private String id;
    private String productoId;
    private String nombreProducto;
    private int cantidad;
    private double precioUnitario;
    private double descuentoAplicado;
    private String descuentoId;

    public SaleItem() {
        this.id = UUID.randomUUID().toString();
        this.descuentoAplicado = 0;
    }

    public SaleItem(String productoId, String nombreProducto, int cantidad, double precioUnitario) {
        this();
        this.productoId = productoId;
        this.nombreProducto = nombreProducto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getProductoId() { return productoId; }
    public void setProductoId(String productoId) { this.productoId = productoId; }

    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(double precioUnitario) { this.precioUnitario = precioUnitario; }

    public double getDescuentoAplicado() { return descuentoAplicado; }
    public void setDescuentoAplicado(double descuentoAplicado) { this.descuentoAplicado = descuentoAplicado; }

    public String getDescuentoId() { return descuentoId; }
    public void setDescuentoId(String descuentoId) { this.descuentoId = descuentoId; }

    public double getSubtotal() {
        return (precioUnitario * cantidad) - descuentoAplicado;
    }

    public String toDisplayString() {
        return nombreProducto + " | x" + cantidad + " | $" + String.format("%.2f", getSubtotal());
    }
}
