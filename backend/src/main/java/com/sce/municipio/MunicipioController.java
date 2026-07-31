package com.sce.municipio;

import com.sce.local.LocalVotacao;
import com.sce.local.LocalVotacaoResponse;
import com.sce.secao.Secao;
import com.sce.secao.SecaoResponse;
import com.sce.zona.Zona;
import com.sce.zona.ZonaResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/municipios")
public class MunicipioController {

    @Autowired
    private MunicipioService municipioService;

    @GetMapping
    public List<MunicipioResponse> listar(@RequestParam(required = false) String search) {
        List<Municipio> municipios = (search != null && !search.isEmpty())
                ? municipioService.buscarPorNome(search)
                : municipioService.listarTodos();
        return municipios.stream()
                .map(m -> new MunicipioResponse(m.getCodTse(), m.getNome(), m.getNumeroPolo()))
                .toList();
    }

    @GetMapping("/{codTse}")
    public MunicipioResponse buscar(@PathVariable Integer codTse) {
        Optional<Municipio> mOpt = municipioService.buscarPorCodigo(codTse);
        return mOpt.map(m -> new MunicipioResponse(m.getCodTse(), m.getNome(), m.getNumeroPolo())).orElse(null);
    }

    @GetMapping("/{codTse}/zonas")
    public List<ZonaResponse> listarZonas(@PathVariable Integer codTse) {
        return municipioService.listarZonas(codTse).stream()
                .map(z -> new ZonaResponse(z.getNumero(), z.getMunicipioSede() != null ? z.getMunicipioSede().getNome() : null))
                .toList();
    }

    @GetMapping("/{codTse}/secoes")
    public Page<SecaoResponse> listarSecoes(@PathVariable Integer codTse,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        return municipioService.listarSecoes(codTse, PageRequest.of(page, size))
                .map(s -> new SecaoResponse(s.getId(), s.getNumero(), s.getAptos(),
                        s.getZona() != null ? s.getZona().getNumero() : null,
                        s.getMunicipio() != null ? s.getMunicipio().getNome() : null,
                        s.getPolo() != null ? s.getPolo().getNumero() : null));
    }

    @GetMapping("/{codTse}/locais")
    public List<LocalVotacaoResponse> listarLocais(@PathVariable Integer codTse) {
        return municipioService.listarLocais(codTse).stream()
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
