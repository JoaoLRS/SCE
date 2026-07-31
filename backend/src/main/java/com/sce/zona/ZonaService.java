package com.sce.zona;

import com.sce.local.LocalVotacao;
import com.sce.local.LocalVotacaoRepository;
import com.sce.municipio.Municipio;
import com.sce.secao.Secao;
import com.sce.secao.SecaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ZonaService {

    @Autowired
    private ZonaRepository zonaRepository;

    @Autowired
    private SecaoRepository secaoRepository;

    @Autowired
    private LocalVotacaoRepository localVotacaoRepository;

    public List<Zona> listarTodas() {
        return zonaRepository.findAll();
    }

    public Optional<Zona> buscarPorNumero(Integer numero) {
        return zonaRepository.findByNumero(numero);
    }

    public List<Municipio> listarMunicipios(Integer numero) {
        Optional<Zona> zonaOpt = zonaRepository.findByNumero(numero);
        if (zonaOpt.isPresent()) {
            return zonaOpt.get().getMunicipios();
        }
        return List.of();
    }

    public Page<Secao> listarSecoes(Integer numero, Pageable pageable) {
        Optional<Zona> zonaOpt = zonaRepository.findByNumero(numero);
        if (zonaOpt.isPresent()) {
            return secaoRepository.findAllByZona(zonaOpt.get(), pageable);
        }
        return Page.empty();
    }

    public List<LocalVotacao> listarLocais(Integer numero) {
        Optional<Zona> zonaOpt = zonaRepository.findByNumero(numero);
        if (zonaOpt.isPresent()) {
            return localVotacaoRepository.findByZona(zonaOpt.get());
        }
        return List.of();
    }
}
