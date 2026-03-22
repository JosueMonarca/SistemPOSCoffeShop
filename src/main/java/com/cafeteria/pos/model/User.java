package com.cafeteria.pos.model;

import java.util.UUID;

public class User {
    private String id;
    private String username;
    private String password;
    private Role role;
    private boolean active;
    private String nombreCompleto;
    private String fechaCreacion;

    public User() {
        this.id = UUID.randomUUID().toString();
        this.active = true;
        this.fechaCreacion = java.time.LocalDateTime.now().toString();
    }

    public User(String username, String password, Role role, String nombreCompleto) {
        this();
        this.username = username;
        this.password = password;
        this.role = role;
        this.nombreCompleto = nombreCompleto;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public String getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public boolean isAdmin() { return role == Role.ADMIN; }
}
