package com.demusica.tienda.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Entidad que representa la tabla EMPLEADOS */
@Entity
@Table(name = "EMPLEADOS")
public class Empleado {

    @Id
    @Column(name = "DOCUMENTO_EMP", length = 20)
    private String documentoEmp;

    @Column(name = "ACTIVO_EMP", nullable = false, length = 1)
    private String activoEmp = "S";

    @Column(name = "ULTIMO_ACCESO_EMP")
    private LocalDateTime ultimoAccesoEmp;

    @ManyToOne
    @JoinColumn(name = "PERSONAS_ID_PERSONA_EMP", nullable = false)
    private Persona persona;

    @ManyToOne
    @JoinColumn(name = "ROLES_ID_EMP", nullable = false)
    private Rol rol;

    public Empleado() {}

    public String getDocumentoEmp() { return documentoEmp; }
    public void setDocumentoEmp(String v) { this.documentoEmp = v; }
    public String getActivoEmp() { return activoEmp; }
    public void setActivoEmp(String v) { this.activoEmp = v; }
    public LocalDateTime getUltimoAccesoEmp() { return ultimoAccesoEmp; }
    public void setUltimoAccesoEmp(LocalDateTime v) { this.ultimoAccesoEmp = v; }
    public Persona getPersona() { return persona; }
    public void setPersona(Persona v) { this.persona = v; }
    public Rol getRol() { return rol; }
    public void setRol(Rol v) { this.rol = v; }
}
