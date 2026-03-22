package com.cafeteria.pos.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Shift {
    private String id;
    private String usuarioId;
    private String usuarioNombre;
    private LocalDateTime horaApertura;
    private LocalDateTime horaCierre;
    private double efectivoInicial;
    private double efectivoFinal;
    private double totalVentas;
    private double ventasEfectivo;
    private double ventasTarjeta;
    private int numeroVentas;
    private ShiftStatus status;

    public Shift() {
        this.id = UUID.randomUUID().toString();
        this.horaApertura = LocalDateTime.now();
        this.status = ShiftStatus.OPEN;
        this.totalVentas = 0;
        this.ventasEfectivo = 0;
        this.ventasTarjeta = 0;
        this.numeroVentas = 0;
    }

    public Shift(String usuarioId, String usuarioNombre) {
        this();
        this.usuarioId = usuarioId;
        this.usuarioNombre = usuarioNombre;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsuarioId() { return usuarioId; }
    public void setUsuarioId(String usuarioId) { this.usuarioId = usuarioId; }

    public String getUsuarioNombre() { return usuarioNombre; }
    public void setUsuarioNombre(String usuarioNombre) { this.usuarioNombre = usuarioNombre; }

    public LocalDateTime getHoraApertura() { return horaApertura; }
    public void setHoraApertura(LocalDateTime horaApertura) { this.horaApertura = horaApertura; }

    public LocalDateTime getHoraCierre() { return horaCierre; }
    public void setHoraCierre(LocalDateTime horaCierre) { this.horaCierre = horaCierre; }

    public double getEfectivoInicial() { return efectivoInicial; }
    public void setEfectivoInicial(double efectivoInicial) { this.efectivoInicial = efectivoInicial; }

    public double getEfectivoFinal() { return efectivoFinal; }
    public void setEfectivoFinal(double efectivoFinal) { this.efectivoFinal = efectivoFinal; }

    public double getTotalVentas() { return totalVentas; }
    public void setTotalVentas(double totalVentas) { this.totalVentas = totalVentas; }

    public double getVentasEfectivo() { return ventasEfectivo; }
    public void setVentasEfectivo(double ventasEfectivo) { this.ventasEfectivo = ventasEfectivo; }

    public double getVentasTarjeta() { return ventasTarjeta; }
    public void setVentasTarjeta(double ventasTarjeta) { this.ventasTarjeta = ventasTarjeta; }

    public int getNumeroVentas() { return numeroVentas; }
    public void setNumeroVentas(int numeroVentas) { this.numeroVentas = numeroVentas; }

    public ShiftStatus getStatus() { return status; }
    public void setStatus(ShiftStatus status) { this.status = status; }

    public void agregarVenta(double monto, double montoEfectivo, double montoTarjeta) {
        this.totalVentas += monto;
        this.ventasEfectivo += montoEfectivo;
        this.ventasTarjeta += montoTarjeta;
        this.numeroVentas++;
    }

    public void cerrar(double efectivoFinal) {
        this.horaCierre = LocalDateTime.now();
        this.efectivoFinal = efectivoFinal;
        this.status = ShiftStatus.CLOSED;
    }
}
