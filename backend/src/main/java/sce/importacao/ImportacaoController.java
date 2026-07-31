package sce.importacao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/importacao")
public class ImportacaoController {

    @Autowired
    private ImportacaoService importacaoService;

    @PostMapping({"/polos", "/csv/polos"})
    public ResponseEntity<?> importarPolos(@RequestParam("file") MultipartFile file) {
        try {
            importacaoService.importarPolos(file);
            return ResponseEntity.ok(Map.of("mensagem", "Polos importados com sucesso!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Erro ao importar polos: " + e.getMessage()));
        }
    }

    @PostMapping({"/zonas", "/csv/zonas"})
    public ResponseEntity<?> importarZonas(@RequestParam("file") MultipartFile file) {
        try {
            importacaoService.importarZonasSedes(file);
            return ResponseEntity.ok(Map.of("mensagem", "Zonas importadas com sucesso!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Erro ao importar zonas: " + e.getMessage()));
        }
    }

    @PostMapping({"/secoes", "/csv/secoes"})
    public ResponseEntity<?> importarSecoes(@RequestParam("file") MultipartFile file) {
        try {
            importacaoService.importarSecoes(file);
            return ResponseEntity.ok(Map.of("mensagem", "Seções importadas com sucesso!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Erro ao importar seções: " + e.getMessage()));
        }
    }

    @PostMapping({"/locais", "/json/locais"})
    public ResponseEntity<?> importarLocais(@RequestParam("file") MultipartFile file) {
        try {
            importacaoService.importarLocais(file);
            return ResponseEntity.ok(Map.of("mensagem", "Locais importados com sucesso!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Erro ao importar locais: " + e.getMessage()));
        }
    }
}
