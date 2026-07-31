package com.sce.auth;

public record AuthResponse(Long id, String cpf, String nome, String email, String estado, String role) {
}
