package com.demusica.tienda.model;

import jakarta.persistence.*;

/** Entidad que representa la tabla ROLES */
@Entity
@Table(name = "ROLES")
public class Rol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_ROL")
    private Integer idRol;

    @Column(name = "NOMBRE_ROL", nullable = false, length = 80)
    private String nombreRol;

    // --- Constructores ---
    public Rol() {}
    public Rol(String nombreRol) { this.nombreRol = nombreRol; }

    // --- Getters y Setters ---
    public Integer getIdRol() { return idRol; }
    public void setIdRol(Integer idRol) { this.idRol = idRol; }
    public String getNombreRol() { return nombreRol; }
    public void setNombreRol(String nombreRol) { this.nombreRol = nombreRol; }
}
