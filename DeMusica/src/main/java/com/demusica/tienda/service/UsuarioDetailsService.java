package com.demusica.tienda.service;


import com.demusica.tienda.model.Cliente;
import com.demusica.tienda.model.Empleado;
import com.demusica.tienda.repository.ClienteRepository;
import com.demusica.tienda.repository.EmpleadoRepository;
import com.demusica.tienda.repository.PersonaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

/**
 * Implementacion de UserDetailsService que resuelve el login por correo
 * consultando primero EMPLEADOS y luego CLIENTES.
 * El rol se prefija con "ROLE_" para que funcionen los .hasRole(...) de Security.
 */
@Service
@RequiredArgsConstructor
public class UsuarioDetailsService implements UserDetailsService {

    private final PersonaRepository personaRepository;
    private final EmpleadoRepository empleadoRepository;
    private final ClienteRepository clienteRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        // 1) Verificar que la persona exista
        var persona = personaRepository.findByCorreoPerso(correo)
            .orElseThrow(() -> new UsernameNotFoundException(
                "No existe usuario con correo: " + correo));

        // 2) Buscar como empleado primero (ADMIN o EMPLEADO)
        Optional<Empleado> emp = empleadoRepository.findByPersona_CorreoPerso(correo);
        if (emp.isPresent()) {
            Empleado e = emp.get();
            if (!"1".equals(e.getActivoEmp())) {
                throw new UsernameNotFoundException("Empleado inactivo: " + correo);
            }
            // Actualizar ultimo acceso
            e.setUltimoAccesoEmp(LocalDateTime.now());
            empleadoRepository.save(e);

            String rol = "ROLE_" + e.getRol().getNombreRol().toUpperCase();

            return new User(persona.getCorreoPerso(), persona.getContrasenaPerso(),
                Collections.singleton(new SimpleGrantedAuthority(rol)));
        }

        // 3) Buscar como cliente
        Optional<Cliente> cli = clienteRepository.findByPersona_CorreoPerso(correo);
        if (cli.isPresent()) {
            Cliente c = cli.get();


            String rol = "ROLE_" + c.getRol().getNombreRol().toUpperCase();
            return new User(persona.getCorreoPerso(), persona.getContrasenaPerso(),
                Collections.singleton(new SimpleGrantedAuthority(rol)));
        }

        throw new UsernameNotFoundException(
            "Persona sin rol asignado (ni empleado ni cliente): " + correo);
    }
}
