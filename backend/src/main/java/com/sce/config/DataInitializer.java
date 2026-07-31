package com.sce.config;

import com.sce.usuario.Usuario;
import com.sce.usuario.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!usuarioRepo.existsByCpf("00000000000")) {
            Usuario admin = new Usuario();
            admin.setCpf("00000000000");
            admin.setNome("Administrador");
            admin.setEmail("admin@sce.com");
            admin.setSenha(passwordEncoder.encode("1234"));
            admin.setEstado("PE");
            admin.setRole("ADMIN");
            usuarioRepo.save(admin);
            System.out.println("Admin padrão criado com sucesso!");
        } else {
            System.out.println("Admin padrão já existe - pulando criação.");
        }
    }
}
