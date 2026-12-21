package com.holding.holding_backend.config;

import com.holding.holding_backend.model.Administrador;
import com.holding.holding_backend.repository.AdministradorRepository;
import com.holding.holding_backend.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// Corre una sola vez al iniciar la app para asegurar que exista el admin base.
@Component
public class DataInitializer implements CommandLineRunner {

    // Guarda los repositorios necesarios para consultar y crear el admin.
    private final AdministradorRepository administradorRepository;
    private final UsuarioRepository usuarioRepository;

    // Recibe e inyecta los repositorios que usa el inicializador.
    public DataInitializer(AdministradorRepository administradorRepository,
                           UsuarioRepository usuarioRepository) {
        this.administradorRepository = administradorRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Revisa si falta "admin" y, si no está, lo crea y avisa por consola.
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