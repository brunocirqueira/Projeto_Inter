package com.biotech.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Permite que o front (HTML em outra porta, ex.: Live Server :5500)
 * chame a API em localhost:8080 sem erro de CORS no navegador.
 */
@Configuration
public class CorsConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")           // Todas as rotas da API.
                        .allowedOriginPatterns("*")     // Qualquer origem (dev/apresentação).
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")            // Inclui X-User-Email do front.
                        .allowCredentials(false);       // Sem cookies cross-origin.
            }
        };
    }
}
