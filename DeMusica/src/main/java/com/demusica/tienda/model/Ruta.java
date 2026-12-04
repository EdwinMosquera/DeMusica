package com.demusica.tienda.model;

import jakarta.persistence.*;

/** Entidad que representa la tabla RUTAS (auto-referencial) */
@Entity
@Table(name = "RUTAS")
public class Ruta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_RUTAS_RUT")
    private Integer idRutasRut;

    @Column(name = "TITULO_RUT", nullable = false, length = 80)
    private String tituloRut;

    @Column(name = "RUTA_RUT", length = 150)
    private String rutaRut;

    @Column(name = "NODO_RUT", length = 80)
    private String nodoRut;

    @Column(name = "PADRE_RUT", length = 80)
    private String padreRut;

    @ManyToOne
    @JoinColumn(name = "RUTAS_ID_RUTAS_RUT")
    private Ruta rutaPadre;

    public Ruta() {}

    public Integer getIdRutasRut() { return idRutasRut; }
    public void setIdRutasRut(Integer idRutasRut) { this.idRutasRut = idRutasRut; }
    public String getTituloRut() { return tituloRut; }
    public void setTituloRut(String tituloRut) { this.tituloRut = tituloRut; }
    public String getRutaRut() { return rutaRut; }
    public void setRutaRut(String rutaRut) { this.rutaRut = rutaRut; }
    public String getNodoRut() { return nodoRut; }
    public void setNodoRut(String nodoRut) { this.nodoRut = nodoRut; }
    public String getPadreRut() { return padreRut; }
    public void setPadreRut(String padreRut) { this.padreRut = padreRut; }
    public Ruta getRutaPadre() { return rutaPadre; }
    public void setRutaPadre(Ruta rutaPadre) { this.rutaPadre = rutaPadre; }
}
