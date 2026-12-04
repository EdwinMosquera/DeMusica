package com.demusica.tienda.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter @Setter
public class RegistroEmpleadoDTO {
    private String documento;
    private String nombre;
    private String apellido1;
    private String apellido2;
    private Long telefono;
    private String correo;
    private String contrasena;
    private LocalDate fechaNacimiento;
    private Integer idRol;
}
