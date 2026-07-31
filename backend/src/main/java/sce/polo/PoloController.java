package sce.polo;

import sce.municipio.MunicipioResponse;
import sce.zona.ZonaResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/polos")
public class PoloController {

    @Autowired
    private PoloService poloService;

    @GetMapping
    public List<PoloResponse> listar() {
        return poloService.listarTodos().stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{numero}")
    public PoloResponse buscar(@PathVariable Integer numero) {
        Optional<Polo> pOpt = poloService.buscarPorNumero(numero);
        return pOpt.map(this::toResponse).orElse(null);
    }

    @GetMapping("/{numero}/municipios")
    public List<MunicipioResponse> listarMunicipios(@PathVariable Integer numero) {
        return poloService.listarMunicipios(numero).stream()
                .map(m -> new MunicipioResponse(m.getCodTse(), m.getNome(), m.getNumeroPolo()))
                .toList();
    }

    @GetMapping("/{numero}/zonas")
    public List<ZonaResponse> listarZonas(@PathVariable Integer numero) {
        return poloService.listarZonas(numero).stream()
                .map(z -> new ZonaResponse(z.getNumero(), z.getMunicipioSede() != null ? z.getMunicipioSede().getNome() : null))
                .toList();
    }

    @GetMapping("/por-municipio/{codTse}")
    public ResponseEntity<?> porMunicipio(@PathVariable Integer codTse) {
        Optional<Integer> poloNumeroOpt = poloService.buscarPorMunicipio(codTse);
        if (poloNumeroOpt.isPresent()) {
            Optional<Polo> poloOpt = poloService.buscarPorNumero(poloNumeroOpt.get());
            return poloOpt.map(p -> ResponseEntity.ok(toResponse(p)))
                    .orElse(ResponseEntity.ok().body(new PoloResponse(poloNumeroOpt.get(), "PE", "PE", List.of())));
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/por-zona/{numero}")
    public ResponseEntity<?> porZona(@PathVariable Integer numero) {
        List<Integer> polos = poloService.buscarPorZona(numero);
        if (polos.isEmpty()) return ResponseEntity.notFound().build();
        
        Integer poloNumero = polos.get(0);
        Optional<Polo> poloOpt = poloService.buscarPorNumero(poloNumero);
        return poloOpt.map(p -> ResponseEntity.ok(toResponse(p)))
                .orElse(ResponseEntity.ok().body(new PoloResponse(poloNumero, "PE", "PE", List.of())));
    }

    private PoloResponse toResponse(Polo p) {
        String sedeNome = null;
        if (p.getMunicipioSede() != null && p.getMunicipioSede().getNome() != null) {
            sedeNome = p.getMunicipioSede().getNome();
        } else if (p.getMunicipios() != null && !p.getMunicipios().isEmpty()) {
            sedeNome = p.getMunicipios().stream()
                    .filter(m -> m.getNome() != null)
                    .map(m -> m.getNome())
                    .findFirst()
                    .orElse(null);
        }

        List<MunicipioResponse> municipiosList = p.getMunicipios() != null
                ? p.getMunicipios().stream()
                    .filter(m -> m.getNome() != null)
                    .map(m -> new MunicipioResponse(m.getCodTse(), m.getNome(), m.getNumeroPolo()))
                    .toList()
                : List.of();

        return new PoloResponse(p.getNumero(), sedeNome, sedeNome, municipiosList);
    }
}
