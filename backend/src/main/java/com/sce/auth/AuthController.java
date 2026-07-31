package com.sce.auth;

import com.sce.usuario.Usuario;
import com.sce.usuario.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request, HttpSession session) {
        Optional<Usuario> usuarioOpt = usuarioService.buscarPorCpf(request.cpf());
        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.status(401).body("CPF não encontrado.");
        }

        Usuario usuario = usuarioOpt.get();
        if (!passwordEncoder.matches(request.senha(), usuario.getSenha())) {
            return ResponseEntity.status(401).body("Senha incorreta.");
        }

        session.setAttribute("usuario", usuario.getId());
        return ResponseEntity.ok(new AuthResponse(
                usuario.getId(), usuario.getCpf(), usuario.getNome(),
                usuario.getEmail(), usuario.getEstado(), usuario.getRole()
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok("Logout realizado com sucesso.");
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(HttpSession session) {
        Long userId = (Long) session.getAttribute("usuario");
        if (userId == null) {
            return ResponseEntity.status(401).body("Não autenticado.");
        }
        Optional<Usuario> usuarioOpt = usuarioService.buscarPorId(userId);
        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.status(401).body("Usuário não encontrado.");
        }
        Usuario usuario = usuarioOpt.get();
        return ResponseEntity.ok(new AuthResponse(
                usuario.getId(), usuario.getCpf(), usuario.getNome(),
                usuario.getEmail(), usuario.getEstado(), usuario.getRole()
        ));
    }
}
