package com.cafeteria.pos.model;

public class AppConfig {
    private String nombreNegocio;
    private String rfc;
    private String direccion;
    private String telefono;
    private double tasaIva;
    private String emailAdministrador;
    private String emailNotificaciones;
    private boolean notificacionesStockBajo;
    private boolean modoDemo;

    public AppConfig() {
        this.nombreNegocio = "Cafetería La Semilla";
        this.rfc = "LASM-123456-ABC";
        this.direccion = "Av. Principal #123";
        this.telefono = "555-123-4567";
        this.tasaIva = 0.16;
        this.notificacionesStockBajo = true;
        this.modoDemo = true;
    }

    public String getNombreNegocio() { return nombreNegocio; }
    public void setNombreNegocio(String nombreNegocio) { this.nombreNegocio = nombreNegocio; }

    public String getRfc() { return rfc; }
    public void setRfc(String rfc) { this.rfc = rfc; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public double getTasaIva() { return tasaIva; }
    public void setTasaIva(double tasaIva) { this.tasaIva = tasaIva; }

    public String getEmailAdministrador() { return emailAdministrador; }
    public void setEmailAdministrador(String emailAdministrador) { this.emailAdministrador = emailAdministrador; }

    public String getEmailNotificaciones() { return emailNotificaciones; }
    public void setEmailNotificaciones(String emailNotificaciones) { this.emailNotificaciones = emailNotificaciones; }

    public boolean isNotificacionesStockBajo() { return notificacionesStockBajo; }
    public void setNotificacionesStockBajo(boolean notificacionesStockBajo) { this.notificacionesStockBajo = notificacionesStockBajo; }

    public boolean isModoDemo() { return modoDemo; }
    public void setModoDemo(boolean modoDemo) { this.modoDemo = modoDemo; }
}
