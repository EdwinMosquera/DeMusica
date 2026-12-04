package com.demusica.tienda.model;

import jakarta.persistence.*;

/** Entidad que representa la tabla ACCESOS (permisos CRUD por perfil y ruta) */
@Entity
@Table(name = "ACCESOS")
public class Acceso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_ACCESO_ACC")
    private Integer idAccesoAcc;

    @Column(name = "CONSULTA_ACC", nullable = false, length = 1)
    private String consultaAcc = "N";

    @Column(name = "INSERTAR_ACC", nullable = false, length = 1)
    private String insertarAcc = "N";

    @Column(name = "ACTUALIZAR_ACC", nullable = false, length = 1)
    private String actualizarAcc = "N";

    @Column(name = "ELIMINAR_ACC", nullable = false, length = 1)
    private String eliminarAcc = "N";

    @ManyToOne
    @JoinColumn(name = "PERFIL_ID_PERFIL_ACC", nullable = false)
    private Perfil perfil;

    @ManyToOne
    @JoinColumn(name = "RUTAS_ID_RUTAS_ACC", nullable = false)
    private Ruta ruta;

    public Acceso() {}

    public Integer getIdAccesoAcc() { return idAccesoAcc; }
    public void setIdAccesoAcc(Integer id) { this.idAccesoAcc = id; }
    public String getConsultaAcc() { return consultaAcc; }
    public void setConsultaAcc(String v) { this.consultaAcc = v; }
    public String getInsertarAcc() { return insertarAcc; }
    public void setInsertarAcc(String v) { this.insertarAcc = v; }
    public String getActualizarAcc() { return actualizarAcc; }
    public void setActualizarAcc(String v) { this.actualizarAcc = v; }
    public String getEliminarAcc() { return eliminarAcc; }
    public void setEliminarAcc(String v) { this.eliminarAcc = v; }
    public Perfil getPerfil() { return perfil; }
    public void setPerfil(Perfil perfil) { this.perfil = perfil; }
    public Ruta getRuta() { return ruta; }
    public void setRuta(Ruta ruta) { this.ruta = ruta; }
}
