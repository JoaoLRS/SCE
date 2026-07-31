package com.sce.polo;

import com.sce.municipio.Municipio;
import com.sce.municipio.MunicipioResponse;
import com.sce.zona.Zona;
import com.sce.zona.ZonaResponse;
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
                .map(p -> new PoloResponse(p.getNumero(), p.getMunicipioSede() != null ? p.getMunicipioSede().getNome() : null))
                .toList();
    }

    @GetMapping("/{numero}")
    public PoloResponse buscar(@PathVariable Integer numero) {
        Optional<Polo> pOpt = poloService.buscarPorNumero(numero);
        return pOpt.map(p -> new PoloResponse(p.getNumero(), p.getMunicipioSede() != null ? p.getMunicipioSede().getNome() : null)).orElse(null);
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
        Optional<Integer> poloNumero = poloService.buscarPorMunicipio(codTse);
        return poloNumero.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/por-zona/{numero}")
    public ResponseEntity<?> porZona(@PathVariable Integer numero) {
        List<Integer> polos = poloService.buscarPorZona(numero);
        if (polos.isEmpty()) return ResponseEntity.notFound().build();
        if (polos.size() == 1) return ResponseEntity.ok(polos.get(0));
        return ResponseEntity.ok(polos);
    }
}
