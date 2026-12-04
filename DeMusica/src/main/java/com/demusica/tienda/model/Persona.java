package com.demusica.tienda.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Entidad que representa la tabla PERSONAS */
@Entity
@Table(name = "PERSONAS")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Persona {

    @Id
    @Column(name = "ID_PERSONA_PERSO", length = 20)
    private String idPersonaPerso;

    @Column(name = "NOMBRE_PERSO", nullable = false, length = 50)
    private String nombrePerso;

    @Column(name = "APELLIDO1_PERSO", nullable = false, length = 50)
    private String apellido1Perso;

    @Column(name = "APELLIDO2_PERSO", length = 50)
    private String apellido2Perso;

    @Column(name = "TELEFONO_PERSO")
    private Long telefonoPerso;

    @Column(name = "CORREO_PERSO", nullable = false, unique = true, length = 100)
    private String correoPerso;

    @Column(name = "CONTRASENA_PERSO", nullable = false, length = 60)
    private String contrasenaPerso;

    @Column(name = "FECHA_NACIMIENTO_PERSO")
    private LocalDate fechaNacimientoPerso;

    @Column(name = "FECHA_CREACION_PERSO", nullable = false)
    private LocalDateTime fechaCreacionPerso;

    public String getNombreCompleto() {
        return nombrePerso + " " + apellido1Perso + " " + apellido2Perso;
    }
}
