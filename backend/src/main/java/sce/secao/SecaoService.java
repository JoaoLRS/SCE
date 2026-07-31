package sce.secao;

import sce.municipio.Municipio;
import sce.municipio.MunicipioRepository;
import sce.zona.Zona;
import sce.zona.ZonaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SecaoService {

    @Autowired
    private SecaoRepository secaoRepository;

    @Autowired
    private MunicipioRepository municipioRepository;

    @Autowired
    private ZonaRepository zonaRepository;

    public Page<Secao> listarTodas(Pageable pageable) {
        return secaoRepository.findAll(pageable);
    }

    public Page<Secao> listarPorMunicipio(Integer codTse, Pageable pageable) {
        Optional<Municipio> mOpt = municipioRepository.findById(codTse);
        if (mOpt.isPresent()) {
            return secaoRepository.findByMunicipio(mOpt.get(), pageable);
        }
        return Page.empty();
    }

    public Page<Secao> listarPorZona(Integer numeroZona, Pageable pageable) {
        Optional<Zona> zOpt = zonaRepository.findById(numeroZona);
        if (zOpt.isPresent()) {
            return secaoRepository.findAllByZona(zOpt.get(), pageable);
        }
        return Page.empty();
    }

    public List<Secao> listarPorPolo(Integer numeroPolo) {
        return secaoRepository.findByPolo_Numero(numeroPolo);
    }
}
