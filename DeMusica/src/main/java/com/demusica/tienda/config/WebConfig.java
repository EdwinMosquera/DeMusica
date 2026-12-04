package com.demusica.tienda.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Registra el control de permisos por perfil/ruta en todo el panel. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private PermisosInterceptor permisosInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(permisosInterceptor)
                .addPathPatterns("/admin", "/admin/**");
    }
}
