package com.sce.local;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/locais")
public class LocalVotacaoController {

    @Autowired
    private LocalVotacaoService localVotacaoService;

    @GetMapping
    public List<LocalVotacaoResponse> listar() {
        return localVotacaoService.listarTodosComCoordenadas().stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public LocalVotacaoResponse buscar(@PathVariable Long id) {
        return localVotacaoService.buscarPorId(id)
                .map(this::toResponse)
                .orElse(null);
    }

    @GetMapping("/geo")
    public List<LocalVotacaoResponse> geo(@RequestParam Double lat1, @RequestParam Double lng1,
                                          @RequestParam Double lat2, @RequestParam Double lng2) {
        return localVotacaoService.buscarPorBoundingBox(lat1, lng1, lat2, lng2).stream()
                .map(this::toResponse)
                .toList();
    }

    private LocalVotacaoResponse toResponse(LocalVotacao l) {
        return new LocalVotacaoResponse(l.getId(), l.getCodigo(), l.getNome(), l.getEndereco(), l.getCep(), l.getBairro(),
                l.getLatitude(), l.getLongitude(),
                l.getMunicipio() != null ? l.getMunicipio().getNome() : null,
                l.getZona() != null ? l.getZona().getNumero() : null,
                l.getSecoes() != null ? l.getSecoes().size() : 0,
                l.getSecoes() != null ? l.getSecoes().stream().mapToInt(s -> s.getAptos() != null ? s.getAptos() : 0).sum() : 0);
    }
}
