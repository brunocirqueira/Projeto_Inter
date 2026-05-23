package com.biotech.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Endpoint simples para verificar se a API está no ar.
 * Útil na apresentação: abrir http://localhost:8080/api/health no navegador.
 */
@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of(
                "status", "ok",
                "app", "biotech-api",
                "pacoteRaiz", "com.biotech"
        );
    }
}
