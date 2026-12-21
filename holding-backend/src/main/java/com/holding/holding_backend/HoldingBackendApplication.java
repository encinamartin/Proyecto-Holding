package com.holding.holding_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Habilita autoconfiguración y escaneo de componentes para la aplicación Spring Boot.
@SpringBootApplication
public class HoldingBackendApplication {

    // Arranca el contexto de Spring y el servidor embebido del backend.
    public static void main(String[] args) {
        SpringApplication.run(HoldingBackendApplication.class, args);
    }
}