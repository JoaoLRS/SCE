package com.sce.importacao;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.opencsv.CSVReader;
import com.sce.local.LocalVotacao;
import com.sce.local.LocalVotacaoRepository;
import com.sce.municipio.Municipio;
import com.sce.municipio.MunicipioRepository;
import com.sce.polo.Polo;
import com.sce.polo.PoloRepository;
import com.sce.secao.Secao;
import com.sce.secao.SecaoRepository;
import com.sce.zona.Zona;
import com.sce.zona.ZonaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ImportacaoService {

    private static final Logger log = LoggerFactory.getLogger(ImportacaoService.class);

    @Autowired
    private MunicipioRepository municipioRepo;

    @Autowired
    private ZonaRepository zonaRepo;

    @Autowired
    private PoloRepository poloRepo;

    @Autowired
    private SecaoRepository secaoRepo;

    @Autowired
    private LocalVotacaoRepository localVotacaoRepo;

    // Importar polos-sedes.csv (lógica igual ao CEPE)
    public void importarPolos(MultipartFile file) {
        try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream()))) {
            String[] linha;
            boolean header = true;

            while ((linha = reader.readNext()) != null) {
                if (header) { header = false; continue; }
                if (linha.length < 2) continue;

                Integer numeroPolo = Integer.parseInt(linha[0].trim());
                Integer codMunicipioSede = Integer.parseInt(linha[1].trim());

                Municipio municipio = municipioRepo.findById(codMunicipioSede)
                        .orElseGet(() -> {
                            Municipio m = new Municipio();
                            m.setCodTse(codMunicipioSede);
                            return municipioRepo.save(m);
                        });

                Polo polo = poloRepo.findById(numeroPolo)
                        .orElseGet(() -> {
                            Polo p = new Polo();
                            p.setNumero(numeroPolo);
                            p.setMunicipioSede(municipio);
                            return poloRepo.save(p);
                        });

                polo.setMunicipioSede(municipio);
                poloRepo.save(polo);
            }
            log.info("Importação de polos concluída com sucesso!");
        } catch (Exception e) {
            log.error("Erro importando polos", e);
            throw new RuntimeException("Erro importando polos: " + e.getMessage(), e);
        }
    }

    // Importar zonas-sedes.csv (lógica igual ao CEPE)
    public void importarZonasSedes(MultipartFile file) {
        try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream()))) {
            String[] linha;
            boolean header = true;

            while ((linha = reader.readNext()) != null) {
                if (header) { header = false; continue; }
                if (linha.length < 2) continue;

                Integer numeroZona = Integer.parseInt(linha[0].trim());
                Integer codMunicipioSede = Integer.parseInt(linha[1].trim());

                Municipio municipio = municipioRepo.findById(codMunicipioSede)
                        .orElseGet(() -> {
                            Municipio m = new Municipio();
                            m.setCodTse(codMunicipioSede);
                            return municipioRepo.save(m);
                        });

                Zona zona = zonaRepo.findById(numeroZona)
                        .orElseGet(() -> {
                            Zona z = new Zona();
                            z.setNumero(numeroZona);
                            z.setMunicipioSede(municipio);
                            return zonaRepo.save(z);
                        });

                zona.setMunicipioSede(municipio);
                zonaRepo.save(zona);
            }
            log.info("Importação de zonas-sedes concluída com sucesso!");
        } catch (Exception e) {
            log.error("Erro importando zonas-sedes", e);
            throw new RuntimeException("Erro importando zonas-sedes: " + e.getMessage(), e);
        }
    }

    // Importar secoes.csv (lógica igual ao CEPE)
    public void importarSecoes(MultipartFile file) {
        try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream()))) {
            String[] linha;
            boolean header = true;

            while ((linha = reader.readNext()) != null) {
                if (header) { header = false; continue; }
                if (linha.length < 5) continue;

                Integer codMunicipio = Integer.parseInt(linha[0].trim());
                String nomeMunicipio = linha[1].trim();
                Integer numeroSecao = Integer.parseInt(linha[2].trim());
                Integer numeroZona = Integer.parseInt(linha[3].trim());
                Integer numeroPolo = Integer.parseInt(linha[4].trim());

                Municipio municipio = municipioRepo.findById(codMunicipio)
                        .orElseGet(() -> {
                            Municipio m = new Municipio();
                            m.setCodTse(codMunicipio);
                            m.setNome(nomeMunicipio);
                            m.setNumeroPolo(numeroPolo);
                            return municipioRepo.save(m);
                        });

                Polo polo = poloRepo.findById(numeroPolo)
                        .orElseGet(() -> {
                            Polo p = new Polo();
                            p.setNumero(numeroPolo);
                            p.setMunicipioSede(municipio);
                            return poloRepo.save(p);
                        });

                if (municipio.getPolo() == null) {
                    municipio.setPolo(polo);
                    municipioRepo.save(municipio);
                }

                Zona zona = zonaRepo.findById(numeroZona)
                        .orElseGet(() -> {
                            Zona z = new Zona();
                            z.setNumero(numeroZona);
                            z.setMunicipioSede(municipio);
                            return zonaRepo.save(z);
                        });

                if (!zona.getMunicipios().contains(municipio)) {
                    zona.getMunicipios().add(municipio);
                    zonaRepo.save(zona);
                }

                Secao secao = new Secao();
                secao.setNumero(numeroSecao);
                secao.setMunicipio(municipio);
                secao.setZona(zona);
                secao.setPolo(polo);
                secaoRepo.save(secao);
            }
            log.info("Importação de seções concluída com sucesso!");
        } catch (Exception e) {
            log.error("Erro importando seções", e);
            throw new RuntimeException("Erro importando seções: " + e.getMessage(), e);
        }
    }

    // Importar locaisJSON.json (lógica nova do SCE)
    @SuppressWarnings("unchecked")
    public void importarLocais(MultipartFile file) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            List<Map<String, Object>> municipios = mapper.readValue(file.getInputStream(), new TypeReference<>() {});

            for (Map<String, Object> mun : municipios) {
                String nomeMunicipio = (String) mun.get("nome");
                List<Map<String, Object>> zonas = (List<Map<String, Object>>) mun.get("zonas");
                if (zonas == null) continue;

                for (Map<String, Object> zonaMap : zonas) {
                    Integer numeroZona = (Integer) zonaMap.get("numero");
                    Zona zona = zonaRepo.findById(numeroZona).orElse(null);

                    Municipio municipio = municipioRepo.findByNome(nomeMunicipio.toUpperCase()).orElse(null);

                    List<Map<String, Object>> bairros = (List<Map<String, Object>>) zonaMap.get("bairros");
                    if (bairros == null) continue;

                    for (Map<String, Object> bairroMap : bairros) {
                        String nomeBairro = (String) bairroMap.get("nome");
                        List<Map<String, Object>> locais = (List<Map<String, Object>>) bairroMap.get("locais");
                        if (locais == null) continue;

                        for (Map<String, Object> localMap : locais) {
                            LocalVotacao local = new LocalVotacao();
                            local.setCodigo((String) localMap.get("codigo"));
                            local.setNome((String) localMap.get("nome"));
                            local.setEndereco((String) localMap.get("endereco"));
                            local.setCep((String) localMap.get("cep"));
                            local.setBairro(nomeBairro);
                            local.setMunicipio(municipio);
                            local.setZona(zona);

                            Object latObj = localMap.get("latitude");
                            Object lngObj = localMap.get("longitude");
                            local.setLatitude(latObj instanceof Number ? ((Number) latObj).doubleValue() : 0.0);
                            local.setLongitude(lngObj instanceof Number ? ((Number) lngObj).doubleValue() : 0.0);

                            LocalVotacao localSalvo = localVotacaoRepo.save(local);

                            List<Map<String, Object>> secoes = (List<Map<String, Object>>) localMap.get("secoes");
                            if (secoes != null) {
                                for (Map<String, Object> secaoMap : secoes) {
                                    String numStr = String.valueOf(secaoMap.get("numero"));
                                    Integer numSecao = Integer.parseInt(numStr);
                                    Object aptosObj = secaoMap.get("aptos");
                                    Integer aptos = aptosObj instanceof Number ? ((Number) aptosObj).intValue() : 0;

                                    if (municipio != null) {
                                        secaoRepo.findByNumeroAndMunicipio(numSecao, municipio)
                                                .ifPresent(secao -> {
                                                    secao.setLocalVotacao(localSalvo);
                                                    secao.setAptos(aptos);
                                                    secaoRepo.save(secao);
                                                });
                                    }
                                }
                            }
                        }
                    }
                }
            }
            log.info("Importação de locais de votação concluída com sucesso!");
        } catch (Exception e) {
            log.error("Erro importando locais", e);
            throw new RuntimeException("Erro importando locais: " + e.getMessage(), e);
        }
    }
}
