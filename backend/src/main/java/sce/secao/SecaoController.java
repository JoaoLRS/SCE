package sce.secao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/secoes")
public class SecaoController {

    @Autowired
    private SecaoService secaoService;

    @GetMapping
    public Page<SecaoResponse> listar(@RequestParam(required = false) Integer municipioId,
                                      @RequestParam(required = false) Integer zonaNumero,
                                      @RequestParam(required = false) Integer poloNumero,
                                      @RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "15") int size) {
        Page<Secao> secoesPage;
        if (municipioId != null) {
            secoesPage = secaoService.listarPorMunicipio(municipioId, PageRequest.of(page, size));
        } else if (zonaNumero != null) {
            secoesPage = secaoService.listarPorZona(zonaNumero, PageRequest.of(page, size));
        } else {
            secoesPage = secaoService.listarTodas(PageRequest.of(page, size));
        }

        return secoesPage.map(s -> new SecaoResponse(
                s.getId(),
                s.getNumero(),
                s.getAptos() != null ? s.getAptos() : 0,
                s.getZona() != null ? s.getZona().getNumero() : null,
                s.getMunicipio() != null ? s.getMunicipio().getNome() : null,
                s.getPolo() != null ? s.getPolo().getNumero() : null
        ));
    }
}
