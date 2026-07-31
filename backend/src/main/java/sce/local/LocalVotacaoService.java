package sce.local;

import sce.municipio.Municipio;
import sce.municipio.MunicipioRepository;
import sce.zona.Zona;
import sce.zona.ZonaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LocalVotacaoService {

    @Autowired
    private LocalVotacaoRepository localVotacaoRepository;

    @Autowired
    private MunicipioRepository municipioRepository;

    @Autowired
    private ZonaRepository zonaRepository;

    public List<LocalVotacao> listarTodosComCoordenadas() {
        return localVotacaoRepository.findAllWithValidCoordinates();
    }

    public Optional<LocalVotacao> buscarPorId(Long id) {
        return localVotacaoRepository.findById(id);
    }

    public List<LocalVotacao> buscarPorBoundingBox(Double lat1, Double lng1, Double lat2, Double lng2) {
        return localVotacaoRepository.findByBoundingBox(lat1, lng1, lat2, lng2);
    }

    public List<LocalVotacao> listarPorMunicipio(Integer codTse) {
        Optional<Municipio> municipioOpt = municipioRepository.findById(codTse);
        return municipioOpt.map(localVotacaoRepository::findByMunicipio).orElse(List.of());
    }

    public List<LocalVotacao> listarPorZona(Integer numero) {
        Optional<Zona> zonaOpt = zonaRepository.findByNumero(numero);
        return zonaOpt.map(localVotacaoRepository::findByZona).orElse(List.of());
    }
}
