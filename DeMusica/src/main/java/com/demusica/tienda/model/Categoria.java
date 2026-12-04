package com.demusica.tienda.model;

import jakarta.persistence.*;

/** Entidad que representa la tabla CATEGORIAS */
@Entity
@Table(name = "CATEGORIAS")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CATEGORIA_CAT")
    private Integer idCategoriaCat;

    @Column(name = "NOMBRE_CAT", nullable = false, length = 80)
    private String nombreCat;

    public Categoria() {}

    public Integer getIdCategoriaCat() { return idCategoriaCat; }
    public void setIdCategoriaCat(Integer v) { this.idCategoriaCat = v; }
    public String getNombreCat() { return nombreCat; }
    public void setNombreCat(String v) { this.nombreCat = v; }
}
