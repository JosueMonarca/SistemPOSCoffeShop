package com.cafeteria.pos.model;

import java.util.UUID;

public class Payment {
    private String id;
    private PaymentMethod tipo;
    private double monto;

    public Payment() {
        this.id = UUID.randomUUID().toString();
    }

    public Payment(PaymentMethod tipo, double monto) {
        this();
        this.tipo = tipo;
        this.monto = monto;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public PaymentMethod getTipo() { return tipo; }
    public void setTipo(PaymentMethod tipo) { this.tipo = tipo; }

    public double getMonto() { return monto; }
    public void setMonto(double monto) { this.monto = monto; }
}
