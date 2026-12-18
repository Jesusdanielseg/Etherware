package com.etherware.springboot.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Registra el interceptor de autenticación para las rutas de la API.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final InterceptorSesion interceptorSesion;

    public WebConfig(InterceptorSesion interceptorSesion) {
        this.interceptorSesion = interceptorSesion;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(interceptorSesion).addPathPatterns("/api/**");
    }
}
