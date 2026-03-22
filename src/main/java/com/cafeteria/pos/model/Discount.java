package com.cafeteria.pos.model;

import java.util.UUID;

public class Discount {
    private String id;
    private String nombre;
    private double porcentaje;
    private boolean activo;
    private String creadoPor;
    private String fechaCreacion;

    public Discount() {
        this.id = UUID.randomUUID().toString();
        this.activo = true;
        this.fechaCreacion = java.time.LocalDateTime.now().toString();
    }

    public Discount(String nombre, double porcentaje, String creadoPor) {
        this();
        this.nombre = nombre;
        this.porcentaje = porcentaje;
        this.creadoPor = creadoPor;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public double getPorcentaje() { return porcentaje; }
    public void setPorcentaje(double porcentaje) { this.porcentaje = porcentaje; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public String getCreadoPor() { return creadoPor; }
    public void setCreadoPor(String creadoPor) { this.creadoPor = creadoPor; }

    public String getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public double aplicarDescuento(double monto) {
        return monto * (1 - porcentaje / 100);
    }
}
