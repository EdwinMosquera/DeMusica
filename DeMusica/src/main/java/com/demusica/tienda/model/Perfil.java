package com.demusica.tienda.model;

import jakarta.persistence.*;

/** Entidad que representa la tabla PERFILES */
@Entity
@Table(name = "PERFILES")
public class Perfil {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_PERFIL_PER")
    private Integer idPerfilPer;

    @Column(name = "NOMBRE_PER", nullable = false, length = 80)
    private String nombrePer;

    @ManyToOne
    @JoinColumn(name = "ROLES_ID_PER", nullable = false)
    private Rol rol;

    public Perfil() {}

    public Integer getIdPerfilPer() { return idPerfilPer; }
    public void setIdPerfilPer(Integer idPerfilPer) { this.idPerfilPer = idPerfilPer; }
    public String getNombrePer() { return nombrePer; }
    public void setNombrePer(String nombrePer) { this.nombrePer = nombrePer; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
}
