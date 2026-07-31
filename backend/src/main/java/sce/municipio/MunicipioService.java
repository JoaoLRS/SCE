package sce.municipio;

import sce.local.LocalVotacao;
import sce.local.LocalVotacaoRepository;
import sce.secao.Secao;
import sce.secao.SecaoRepository;
import sce.zona.Zona;
import sce.zona.ZonaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MunicipioService {

    @Autowired
    private MunicipioRepository municipioRepository;

    @Autowired
    private ZonaRepository zonaRepository;

    @Autowired
    private SecaoRepository secaoRepository;

    @Autowired
    private LocalVotacaoRepository localVotacaoRepository;

    public List<Municipio> listarTodos() {
        return municipioRepository.findAll();
    }

    public List<Municipio> buscarPorNome(String search) {
        return municipioRepository.findByNomeContainingIgnoreCase(search);
    }

    public Optional<Municipio> buscarPorCodigo(Integer codTse) {
        return municipioRepository.findById(codTse);
    }

    public List<Zona> listarZonas(Integer codTse) {
        Optional<Municipio> municipioOpt = municipioRepository.findById(codTse);
        if (municipioOpt.isPresent()) {
            Municipio m = municipioOpt.get();
            List<Zona> zonas = zonaRepository.findByMunicipioSedeOrMunicipiosContaining(m, m);
            if (zonas.isEmpty()) {
                zonas = zonaRepository.findAllByMunicipiosIn(List.of(m));
            }
            return zonas;
        }
        return List.of();
    }

    public Page<Secao> listarSecoes(Integer codTse, Pageable pageable) {
        Optional<Municipio> municipioOpt = municipioRepository.findById(codTse);
        if (municipioOpt.isPresent()) {
            return secaoRepository.findByMunicipio(municipioOpt.get(), pageable);
        }
        return Page.empty();
    }

    public List<LocalVotacao> listarLocais(Integer codTse) {
        Optional<Municipio> municipioOpt = municipioRepository.findById(codTse);
        if (municipioOpt.isPresent()) {
            return localVotacaoRepository.findByMunicipio(municipioOpt.get());
        }
        return List.of();
    }
}
