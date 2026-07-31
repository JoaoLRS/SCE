package sce.usuario;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioDto {
    private String cpf;
    private String nome;
    private String email;
    private String senha;
    private String estado;
    private String role;
}
