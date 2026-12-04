package com.demusica.tienda.controller;

import com.demusica.tienda.dto.RegistroClienteDTO;
import com.demusica.tienda.repository.EmpleadoRepository;
import com.demusica.tienda.repository.PersonaRepository;
import com.demusica.tienda.repository.RolRepository;
import com.demusica.tienda.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.demusica.tienda.model.Empleado;
import com.demusica.tienda.model.Persona;
import com.demusica.tienda.model.Rol;

import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
public class AuthController implements CommandLineRunner {

    private final AuthService authService;
    private final PersonaRepository personaRepository;
    private final EmpleadoRepository empleadoRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    // ===== Datos del administrador inicial — cambialos a tu gusto =====
    private static final String  DOCUMENTO     = "100020357";
    private static final String  CORREO        = "admin@demusica.com";
    private static final String  CONTRASENA    = "Admin2026";  // texto plano: se cifra al guardar
    private static final Integer ID_ROL_ADMIN  = 1;             // id del rol ADMIN en la tabla ROLES

    @Override
    @Transactional
    public void run(String... args) {
        // ===== 1) Asegurar rol ADMINISTRADOR =====
        Rol rolAdmin = rolRepository.findById(ID_ROL_ADMIN).orElseGet(() -> {
            Rol nuevo = new Rol("ADMINISTRADOR");
            nuevo.setIdRol(ID_ROL_ADMIN);
            return rolRepository.save(nuevo);
        });

        // ===== 2) Crear admin SOLO si no existe =====
        if (personaRepository.existsByCorreoPerso(CORREO)) {
            System.out.println(">>> El administrador ya existe: " + CORREO);
        } else {
            Persona p = new Persona();
            p.setIdPersonaPerso(DOCUMENTO);
            p.setNombrePerso("Admin");
            p.setApellido1Perso("Principal");
            p.setApellido2Perso("null");
            p.setTelefonoPerso(3001234567L);
            p.setCorreoPerso(CORREO);
            p.setContrasenaPerso(passwordEncoder.encode(CONTRASENA));
            p.setFechaNacimientoPerso(LocalDate.of(1994, 10, 1));
            p.setFechaCreacionPerso(LocalDateTime.now());
            personaRepository.save(p);

            Empleado e = new Empleado();
            e.setDocumentoEmp(DOCUMENTO);
            e.setActivoEmp("1");
            e.setPersona(p);
            e.setRol(rolAdmin);
            e.setUltimoAccesoEmp(LocalDateTime.now());
            empleadoRepository.save(e);

            System.out.println(">>> Administrador creado: " + CORREO + " / " + CONTRASENA);
        }

        // ===== 3) Empleado SISTEMA — SIEMPRE se evalua (fuera del if del admin) =====
        final String DOC_SISTEMA = "SYSTEM";
        if (!empleadoRepository.existsById(DOC_SISTEMA)) {
            Persona pSys = new Persona();
            pSys.setIdPersonaPerso(DOC_SISTEMA);
            pSys.setNombrePerso("Sistema");
            pSys.setApellido1Perso("DeMusica");
            pSys.setApellido2Perso("DeMusica");
            pSys.setTelefonoPerso(0L);
            pSys.setCorreoPerso("sistema@demusica.local");
            pSys.setContrasenaPerso(passwordEncoder.encode(java.util.UUID.randomUUID().toString()));
            pSys.setFechaNacimientoPerso(LocalDate.of(2000, 1, 1));
            pSys.setFechaCreacionPerso(LocalDateTime.now());
            personaRepository.save(pSys);

            Empleado eSys = new Empleado();
            eSys.setDocumentoEmp(DOC_SISTEMA);
            eSys.setActivoEmp("0");
            eSys.setPersona(pSys);
            eSys.setRol(rolAdmin);
            eSys.setUltimoAccesoEmp(LocalDateTime.now());
            empleadoRepository.save(eSys);
            System.out.println(">>> Empleado SISTEMA creado para checkouts automaticos");
        } else {
            System.out.println(">>> Empleado SISTEMA ya existe");
        }
    }

    @GetMapping("/login")
    public String login(@RequestParam(required = false) String error,
                        @RequestParam(required = false) String logout,
                        Model model) {
        if (error  != null) model.addAttribute("error", "Credenciales invalidas");
        if (logout != null) model.addAttribute("logout", "Sesion cerrada exitosamente");
        model.addAttribute("titulo", "Iniciar sesion");
        return "login";
    }

    @GetMapping("/registro")
    public String registroForm(Model model) {
        model.addAttribute("registro", new RegistroClienteDTO());
        model.addAttribute("titulo", "Crear cuenta");
        return "registro";
    }

    @PostMapping("/registro")
    public String registroSubmit(@ModelAttribute("registro") RegistroClienteDTO dto, Model model) {
        try {
            authService.registrarCliente(dto);
            return "redirect:/login?registered";
        } catch (Exception ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("registro", dto);
            model.addAttribute("titulo", "Crear cuenta");
            return "registro";
        }
    }

}
