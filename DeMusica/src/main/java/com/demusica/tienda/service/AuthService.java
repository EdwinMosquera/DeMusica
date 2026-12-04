package com.demusica.tienda.service;

import com.demusica.tienda.dto.RegistroClienteDTO;
import com.demusica.tienda.dto.RegistroEmpleadoDTO;
import com.demusica.tienda.model.Cliente;
import com.demusica.tienda.model.Empleado;
import com.demusica.tienda.model.Persona;
import com.demusica.tienda.model.Rol;
import com.demusica.tienda.repository.ClienteRepository;
import com.demusica.tienda.repository.EmpleadoRepository;
import com.demusica.tienda.repository.PersonaRepository;
import com.demusica.tienda.repository.RolRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final PersonaRepository personaRepository;
    private final ClienteRepository clienteRepository;
    private final EmpleadoRepository empleadoRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    /** Registra un cliente nuevo: crea PERSONA + CLIENTE en una transaccion. */
    @Transactional
    public Cliente registrarCliente(RegistroClienteDTO dto) {
        if (personaRepository.existsByCorreoPerso(dto.getCorreo())) {
            throw new IllegalArgumentException("El correo ya esta registrado");
        }
        if (personaRepository.existsById(dto.getDocumento())) {
            throw new IllegalArgumentException("Ya existe una persona con ese documento");
        }

        // 1) Crear persona
        Persona p = new Persona();
        p.setIdPersonaPerso(dto.getDocumento());
        p.setNombrePerso(dto.getNombre());
        p.setApellido1Perso(dto.getApellido1());
        p.setApellido2Perso(dto.getApellido2());
        p.setTelefonoPerso(dto.getTelefono());
        p.setCorreoPerso(dto.getCorreo());
        p.setContrasenaPerso(passwordEncoder.encode(dto.getContrasena()));
        p.setFechaNacimientoPerso(dto.getFechaNacimiento());
        p.setFechaCreacionPerso(LocalDateTime.now());
        personaRepository.save(p);

        // 2) Crear cliente vinculado al rol CLIENTE
        Optional<Rol> rolCliente = rolRepository.findById(3);
        Rol rol = rolCliente
                .orElseThrow(() -> new IllegalStateException("Rol CLIENTE no existe"));

        Cliente c = new Cliente();
        c.setDocumentoCli(dto.getDocumento());
        c.setDireccionCli(dto.getDireccion());
        c.setPersona(p);
        c.setRol(rol);
        return clienteRepository.save(c);
    }

    /** Alta de empleado (rol ADMIN o EMPLEADO). Solo lo invocan administradores. */
    @Transactional
    public Empleado registrarEmpleado(RegistroEmpleadoDTO dto) {
        if (personaRepository.existsByCorreoPerso(dto.getCorreo())) {
            throw new IllegalArgumentException("El correo ya esta registrado");
        }
        if (personaRepository.existsById(dto.getDocumento())) {
            throw new IllegalArgumentException("Ya existe una persona con ese documento");
        }

        Rol rol = rolRepository.findById(dto.getIdRol())
                .orElseThrow(() -> new IllegalArgumentException("Rol no valido"));
        String nombreRol = rol.getNombreRol().toUpperCase();
        if (!nombreRol.equals("ADMINISTRADOR") && !nombreRol.equals("EMPLEADO")) {
            throw new IllegalArgumentException("El rol seleccionado no aplica a empleados");
        }

        Persona p = new Persona();
        p.setIdPersonaPerso(dto.getDocumento());
        p.setNombrePerso(dto.getNombre());
        p.setApellido1Perso(dto.getApellido1());
        p.setApellido2Perso(dto.getApellido2());
        p.setTelefonoPerso(dto.getTelefono());
        p.setCorreoPerso(dto.getCorreo());
        p.setContrasenaPerso(passwordEncoder.encode(dto.getContrasena()));
        p.setFechaNacimientoPerso(dto.getFechaNacimiento());
        p.setFechaCreacionPerso(LocalDateTime.now());
        personaRepository.save(p);

        Empleado e = new Empleado();
        e.setDocumentoEmp(dto.getDocumento());
        e.setActivoEmp("1");
        e.setPersona(p);
        e.setRol(rol);
        return empleadoRepository.save(e);
    }
}
