package com.demusica.tienda.service;

import com.demusica.tienda.model.Persona;
import com.demusica.tienda.repository.PersonaRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;

/**
 * Cambio de contrasena.
 *
 * Dos caminos, ninguno necesita correo:
 *   1. El usuario esta conectado -> cambiarConClaveActual() le pide su clave
 *      vieja antes de cambiarla.
 *   2. El usuario la olvido      -> le escribe a la tienda y el administrador
 *      usa generarClaveTemporal() para darle una clave nueva.
 *
 * Las claves se guardan siempre cifradas con BCrypt, igual que en el registro:
 * nadie, ni el administrador, puede ver la contrasena de un usuario.
 */
@Service
@RequiredArgsConstructor
public class RecuperacionService {

    private static final Logger log = LoggerFactory.getLogger(RecuperacionService.class);

    /** Minimo de caracteres de una contrasena nueva. */
    public static final int LARGO_MINIMO = 8;

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final PersonaRepository personaRepository;
    private final PasswordEncoder passwordEncoder;

    /* ============ 1. El usuario cambia su propia clave ============ */

    /**
     * @throws IllegalArgumentException si la clave actual no coincide o la
     *         nueva no cumple las reglas
     */
    @Transactional
    public void cambiarConClaveActual(String correo, String claveActual,
                                      String claveNueva, String claveConfirmada) {

        Persona persona = personaRepository.findByCorreoPerso(correo)
                .orElseThrow(() -> new IllegalArgumentException("No se encontro tu cuenta"));

        if (claveActual == null
                || !passwordEncoder.matches(claveActual, persona.getContrasenaPerso())) {
            throw new IllegalArgumentException("La contrasena actual no es correcta");
        }

        validarClaveNueva(claveNueva, claveConfirmada);

        if (passwordEncoder.matches(claveNueva, persona.getContrasenaPerso())) {
            throw new IllegalArgumentException("La contrasena nueva debe ser distinta de la actual");
        }

        persona.setContrasenaPerso(passwordEncoder.encode(claveNueva));
        personaRepository.save(persona);

        log.info("Contrasena cambiada por el propio usuario {}", persona.getIdPersonaPerso());
    }

    /* ============ 2. El administrador restablece ============ */

    /**
     * Genera una clave temporal, la guarda cifrada y la devuelve en texto plano
     * UNA sola vez, para que el administrador se la entregue al usuario.
     *
     * No se puede "recordar" la contrasena anterior: esta cifrada y no hay
     * forma de leerla, por eso se genera una nueva.
     */
    @Transactional
    public String generarClaveTemporal(String idPersona) {
        Persona persona = personaRepository.findById(idPersona)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontro la persona: " + idPersona));

        String temporal = claveTemporal();
        persona.setContrasenaPerso(passwordEncoder.encode(temporal));
        personaRepository.save(persona);

        log.info("Clave temporal generada para {}", idPersona);
        return temporal;
    }

    /* ============ apoyo ============ */

    /** Reglas minimas de una contrasena nueva. */
    public void validarClaveNueva(String clave, String confirmada) {
        if (clave == null || clave.isBlank()) {
            throw new IllegalArgumentException("Escribe la contrasena nueva");
        }
        if (clave.length() < LARGO_MINIMO) {
            throw new IllegalArgumentException(
                    "La contrasena debe tener al menos " + LARGO_MINIMO + " caracteres");
        }
        if (clave.chars().noneMatch(Character::isDigit)
                || clave.chars().noneMatch(Character::isLetter)) {
            throw new IllegalArgumentException("La contrasena debe combinar letras y numeros");
        }
        if (!clave.equals(confirmada)) {
            throw new IllegalArgumentException("Las dos contrasenas no coinciden");
        }
    }

    /**
     * Clave temporal de 8 letras y 3 numeros. Se evitan las letras y numeros
     * que se confunden al dictarlos (l, I, O, 0, 1) para que el administrador
     * se la pueda leer al usuario sin equivocarse.
     */
    private String claveTemporal() {
        String letras = "abcdefghijkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ";
        String numeros = "23456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            sb.append(letras.charAt(ALEATORIO.nextInt(letras.length())));
        }
        for (int i = 0; i < 3; i++) {
            sb.append(numeros.charAt(ALEATORIO.nextInt(numeros.length())));
        }
        return sb.toString();
    }
}
