package com.sce.polo;

import com.sce.municipio.Municipio;
import com.sce.municipio.MunicipioRepository;
import com.sce.secao.Secao;
import com.sce.secao.SecaoRepository;
import com.sce.zona.Zona;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class PoloService {

    @Autowired
    private PoloRepository poloRepository;

    @Autowired
    private MunicipioRepository municipioRepository;

    @Autowired
    private SecaoRepository secaoRepository;

    public List<Polo> listarTodos() {
        return poloRepository.findAll();
    }

    public Optional<Polo> buscarPorNumero(Integer numero) {
        return poloRepository.findById(numero);
    }

    public List<Municipio> listarMunicipios(Integer numero) {
        return municipioRepository.findByPolo_Numero(numero);
    }

    public List<Zona> listarZonas(Integer numero) {
        List<Secao> secoesDoPolo = secaoRepository.findByPolo_Numero(numero);
        Set<Zona> zonasUnicas = secoesDoPolo.stream()
                .map(Secao::getZona)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        return new ArrayList<>(zonasUnicas);
    }

    public Optional<Integer> buscarPorMunicipio(Integer codTse) {
        Optional<Municipio> municipioOpt = municipioRepository.findById(codTse);
        if (municipioOpt.isPresent()) {
            Municipio municipio = municipioOpt.get();
            if (municipio.getPolo() != null) {
                return Optional.of(municipio.getPolo().getNumero());
            } else if (municipio.getNumeroPolo() != null) {
                return Optional.of(municipio.getNumeroPolo());
            }
        }
        return Optional.empty();
    }

    public List<Integer> buscarPorZona(Integer numeroZona) {
        List<Secao> secoesDaZona = secaoRepository.findByZona_Numero(numeroZona);
        return secoesDaZona.stream()
                .map(Secao::getPolo)
                .filter(Objects::nonNull)
                .map(Polo::getNumero)
                .distinct()
                .collect(Collectors.toList());
    }
}
