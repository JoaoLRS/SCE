package sce.zona;

import sce.local.LocalVotacaoResponse;
import sce.municipio.MunicipioResponse;
import sce.secao.SecaoResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/zonas")
public class ZonaController {

    @Autowired
    private ZonaService zonaService;

    @GetMapping
    public List<ZonaResponse> listar() {
        return zonaService.listarTodas().stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{numero}")
    public ZonaResponse buscar(@PathVariable Integer numero) {
        Optional<Zona> zOpt = zonaService.buscarPorNumero(numero);
        return zOpt.map(this::toResponse).orElse(null);
    }

    @GetMapping("/{numero}/municipios")
    public List<MunicipioResponse> listarMunicipios(@PathVariable Integer numero) {
        return zonaService.listarMunicipios(numero).stream()
                .map(m -> new MunicipioResponse(m.getCodTse(), m.getNome(), m.getNumeroPolo()))
                .toList();
    }

    @GetMapping("/{numero}/secoes")
    public Page<SecaoResponse> listarSecoes(@PathVariable Integer numero,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        return zonaService.listarSecoes(numero, PageRequest.of(page, size))
                .map(s -> new SecaoResponse(s.getId(), s.getNumero(), s.getAptos(),
                        s.getZona() != null ? s.getZona().getNumero() : null,
                        s.getMunicipio() != null ? s.getMunicipio().getNome() : null,
                        s.getPolo() != null ? s.getPolo().getNumero() : null));
    }

    @GetMapping("/{numero}/locais")
    public List<LocalVotacaoResponse> listarLocais(@PathVariable Integer numero) {
        return zonaService.listarLocais(numero).stream()
                .map(l -> new LocalVotacaoResponse(l.getId(), l.getCodigo(), l.getNome(), l.getEndereco(), l.getCep(), l.getBairro(),
                        l.getLatitude(), l.getLongitude(),
                        l.getMunicipio() != null ? l.getMunicipio().getNome() : null,
                        l.getZona() != null ? l.getZona().getNumero() : null,
                        l.getSecoes() != null ? l.getSecoes().size() : 0,
                        l.getSecoes() != null ? l.getSecoes().stream().mapToInt(s -> s.getAptos() != null ? s.getAptos() : 0).sum() : 0))
                .toList();
    }

    private ZonaResponse toResponse(Zona z) {
        String sedeNome = null;
        if (z.getMunicipioSede() != null && z.getMunicipioSede().getNome() != null) {
            sedeNome = z.getMunicipioSede().getNome();
        } else if (z.getMunicipios() != null && !z.getMunicipios().isEmpty()) {
            sedeNome = z.getMunicipios().stream()
                    .filter(m -> m.getNome() != null)
                    .map(m -> m.getNome())
                    .findFirst()
                    .orElse(null);
        }
        return new ZonaResponse(z.getNumero(), sedeNome);
    }
}
