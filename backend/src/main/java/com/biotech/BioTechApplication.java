package com.biotech;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada da API Bio-Tech.
 * Ao rodar (F5 ou mvn spring-boot:run), sobe o Tomcat na porta 8080
 * e escaneia automaticamente: controllers, services, repositories, config, entities, dto, calculos.
 */
@SpringBootApplication(scanBasePackages = "com.biotech")
public class BioTechApplication {

    public static void main(String[] args) {
        SpringApplication.run(BioTechApplication.class, args);
    }
}
