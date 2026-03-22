package com.cafeteria.pos.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Product {
    private String id;
    private String nombre;
    private double precio;
    private String categoria;
    private String codigoRapido;
    private boolean activo;
    private List<RecetaItem> receta;
    private String descripcion;

    public Product() {
        this.id = UUID.randomUUID().toString();
        this.activo = true;
        this.receta = new ArrayList<>();
    }

    public Product(String nombre, double precio, String categoria) {
        this();
        this.nombre = nombre;
        this.precio = precio;
        this.categoria = categoria;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getCodigoRapido() { return codigoRapido; }
    public void setCodigoRapido(String codigoRapido) { this.codigoRapido = codigoRapido; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public List<RecetaItem> getReceta() { return receta; }
    public void setReceta(List<RecetaItem> receta) { this.receta = receta; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public double getPrecioConIVA(double ivaRate) {
        return precio * (1 + ivaRate);
    }
}
