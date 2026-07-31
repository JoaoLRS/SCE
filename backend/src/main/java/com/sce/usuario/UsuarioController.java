package com.sce.usuario;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public List<UsuarioResponse> listar() {
        return usuarioService.listarTodos().stream()
                .map(u -> new UsuarioResponse(u.getId(), u.getCpf(), u.getNome(), u.getEmail(), u.getEstado(), u.getRole()))
                .toList();
    }

    @PostMapping
    public ResponseEntity<?> criar(@RequestBody UsuarioDto dto) {
        try {
            Usuario usuario = usuarioService.salvar(dto);
            return ResponseEntity.ok(new UsuarioResponse(
                    usuario.getId(), usuario.getCpf(), usuario.getNome(),
                    usuario.getEmail(), usuario.getEstado(), usuario.getRole()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro ao cadastrar: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody UsuarioDto dto) {
        try {
            Usuario usuario = usuarioService.atualizar(id, dto);
            return ResponseEntity.ok(new UsuarioResponse(
                    usuario.getId(), usuario.getCpf(), usuario.getNome(),
                    usuario.getEmail(), usuario.getEstado(), usuario.getRole()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro ao atualizar: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletar(@PathVariable Long id) {
        usuarioService.deletar(id);
        return ResponseEntity.ok("Usuário removido.");
    }
}
