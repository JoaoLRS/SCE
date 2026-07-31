package sce.auth;

import sce.usuario.Usuario;
import sce.usuario.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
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
        Optional<Usuario> usuarioOpt = usuarioService.buscarPorCpf(request.getCpf());
        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.status(401).body("CPF não encontrado.");
        }

        Usuario usuario = usuarioOpt.get();
        if (!passwordEncoder.matches(request.getSenha(), usuario.getSenha())) {
            return ResponseEntity.status(401).body("Senha incorreta.");
        }

        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                usuario.getCpf(), null, List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRole()))
        );
        SecurityContext securityContext = SecurityContextHolder.getContext();
        securityContext.setAuthentication(auth);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, securityContext);
        session.setAttribute("usuario", usuario.getId());

        return ResponseEntity.ok(new AuthResponse(
                usuario.getId(), usuario.getCpf(), usuario.getNome(),
                usuario.getEmail(), usuario.getEstado(), usuario.getRole()
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        SecurityContextHolder.clearContext();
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
