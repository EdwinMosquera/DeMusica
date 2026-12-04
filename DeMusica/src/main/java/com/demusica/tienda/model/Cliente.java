package com.demusica.tienda.model;

import jakarta.persistence.*;

/** Entidad que representa la tabla CLIENTES */
@Entity
@Table(name = "CLIENTES")
public class Cliente {

    @Id
    @Column(name = "DOCUMENTO_CLI", length = 20)
    private String documentoCli;

    @Column(name = "DIRECCION_CLI", length = 100)
    private String direccionCli;

    @ManyToOne
    @JoinColumn(name = "PERSONAS_ID_PERSONA_CLI", nullable = false)
    private Persona persona;

    @ManyToOne
    @JoinColumn(name = "ROLES_ID_CLI", nullable = false)
    private Rol rol;

    public Cliente() {}

    public String getDocumentoCli() { return documentoCli; }
    public void setDocumentoCli(String v) { this.documentoCli = v; }
    public String getDireccionCli() { return direccionCli; }
    public void setDireccionCli(String v) { this.direccionCli = v; }
    public Persona getPersona() { return persona; }
    public void setPersona(Persona v) { this.persona = v; }
    public Rol getRol() { return rol; }
    public void setRol(Rol v) { this.rol = v; }
}
