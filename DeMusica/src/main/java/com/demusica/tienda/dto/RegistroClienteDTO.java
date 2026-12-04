package com.demusica.tienda.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Datos que el cliente envia desde el formulario de registro.
 */
@Getter @Setter
public class RegistroClienteDTO {
    private String documento;       // ID_PERSONA_PERSO y DOCUMENTO_CLI
    private String nombre;
    private String apellido1;
    private String apellido2;
    private Long telefono;
    private String correo;
    private String contrasena;
    private LocalDate fechaNacimiento;
    private String direccion;
}
