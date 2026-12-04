package com.demusica.tienda.config;

import com.demusica.tienda.service.UsuarioDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.AnyRequestMatcher;

/**
 * Configuracion de seguridad. El login se hace con el correo de PERSONAS
 * (campo "email" del formulario) y el password validado con BCrypt.
 */
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final UsuarioDetailsService usuarioDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider auth = new DaoAuthenticationProvider();
        auth.setUserDetailsService(usuarioDetailsService);
        auth.setPasswordEncoder(passwordEncoder());
        return auth;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authenticationProvider(authenticationProvider())
                .csrf(csrf -> csrf.ignoringRequestMatchers(
                        new AntPathRequestMatcher("/api/**")))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/index", "/buscar",
                                "/productos/detalle/**",
                                "/login", "/registro",
                                "/metodos-de-pago", "/pedido-enviado",
                                "/api/carrito/**",
                                "/css/**", "/js/**", "/img/**", "/webjars/**",
                                "/uploads/**")
                        .permitAll()
                        .requestMatchers("/admin/empleados/**", "/admin/auditoria/**",
                                "/admin/clientes/**")
                        .hasRole("ADMINISTRADOR")
                        .requestMatchers("/admin/**")
                        .hasAnyRole("ADMINISTRADOR", "EMPLEADO")
                        .requestMatchers("/api/checkout/**", "/mis-pedidos/**")
                        .hasRole("CLIENTE")
                        .requestMatchers("/factura/**", "/mi-cuenta/**").authenticated()
                        .anyRequest().permitAll())

                // ===== NUEVO: respuestas JSON para endpoints /api/** =====
                // Las dos reglas de entrada son necesarias: con una sola, Spring
                // Security la aplica a TODO e ignora el patron. Por eso cualquier
                // pagina protegida respondia 401 en blanco en vez de llevar al login.
                .exceptionHandling(ex -> ex
                        .defaultAuthenticationEntryPointFor(
                                jsonAuthEntryPoint(),
                                new AntPathRequestMatcher("/api/**"))
                        .defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint("/login"),
                                AnyRequestMatcher.INSTANCE)
                        .defaultAccessDeniedHandlerFor(
                                jsonAccessDeniedHandler(),
                                new AntPathRequestMatcher("/api/**")))
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/?logout")
                        .permitAll());
        return http.build();
    }

    /** Para /api/**: cliente NO autenticado -> 401 JSON (no redirect a /login). */
    private org.springframework.security.web.AuthenticationEntryPoint jsonAuthEntryPoint() {
        return (request, response, authException) -> {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(
                    "{\"ok\":false,\"mensaje\":\"Debes iniciar sesion para hacer un pedido\"}");
        };
    }

    /** Para /api/**: autenticado pero SIN el rol requerido -> 403 JSON. */
    private org.springframework.security.web.access.AccessDeniedHandler jsonAccessDeniedHandler() {
        return (request, response, accessDeniedException) -> {
            response.setStatus(403);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(
                    "{\"ok\":false,\"mensaje\":\"Solo clientes pueden hacer pedidos\"}");
        };
    }
}
