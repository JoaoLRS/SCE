package com.sce.local;

public record LocalVotacaoResponse(
        Long id,
        String codigo,
        String nome,
        String endereco,
        String cep,
        String bairro,
        Double latitude,
        Double longitude,
        String municipioNome,
        Integer zonaNumero,
        Integer totalSecoes,
        Integer totalAptos
) {
}
