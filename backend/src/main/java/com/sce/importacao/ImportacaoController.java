package com.sce.importacao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/importacao")
public class ImportacaoController {

    @Autowired
    private ImportacaoService importacaoService;

    @PostMapping("/csv/polos")
    public ResponseEntity<?> importarPolos(@RequestParam("file") MultipartFile file) {
        try {
            importacaoService.importarPolos(file);
            return ResponseEntity.ok("Polos importados com sucesso!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro: " + e.getMessage());
        }
    }

    @PostMapping("/csv/zonas")
    public ResponseEntity<?> importarZonas(@RequestParam("file") MultipartFile file) {
        try {
            importacaoService.importarZonasSedes(file);
            return ResponseEntity.ok("Zonas importadas com sucesso!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro: " + e.getMessage());
        }
    }

    @PostMapping("/csv/secoes")
    public ResponseEntity<?> importarSecoes(@RequestParam("file") MultipartFile file) {
        try {
            importacaoService.importarSecoes(file);
            return ResponseEntity.ok("Seções importadas com sucesso!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro: " + e.getMessage());
        }
    }

    @PostMapping("/json/locais")
    public ResponseEntity<?> importarLocais(@RequestParam("file") MultipartFile file) {
        try {
            importacaoService.importarLocais(file);
            return ResponseEntity.ok("Locais importados com sucesso!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro: " + e.getMessage());
        }
    }
}
