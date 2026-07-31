package com.sce.usuario;

public record UsuarioResponse(Long id, String cpf, String nome, String email, String estado, String role) {
}
