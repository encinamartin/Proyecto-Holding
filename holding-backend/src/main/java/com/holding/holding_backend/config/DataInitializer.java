package com.holding.holding_backend.config;

import com.holding.holding_backend.model.Administrador;
import com.holding.holding_backend.repository.AdministradorRepository;
import com.holding.holding_backend.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Componente de inicialización que garantiza la existencia de un usuario Administrador
 * por defecto al arrancar el servidor por primera vez.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final AdministradorRepository administradorRepository;
    private final UsuarioRepository usuarioRepository;

    public DataInitializer(AdministradorRepository administradorRepository,
                           UsuarioRepository usuarioRepository) {
        this.administradorRepository = administradorRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public void run(String... args) {
        if (!usuarioRepository.existsByUsername("admin")) {
            Administrador admin = new Administrador(
                    "admin",
                    "admin123",
                    "Administrador General",
                    "Sede Central Holding"
            );
            administradorRepository.save(admin);
            System.out.println(">>> Usuario administrador inicial creado: admin / admin123");
        }
    }
}