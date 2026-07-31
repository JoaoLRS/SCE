package com.sce.local;

import com.sce.municipio.Municipio;
import com.sce.zona.Zona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LocalVotacaoRepository extends JpaRepository<LocalVotacao, Long> {
    List<LocalVotacao> findByMunicipio(Municipio municipio);
    List<LocalVotacao> findByZona(Zona zona);

    @Query("SELECT l FROM LocalVotacao l WHERE l.latitude != 0 AND l.longitude != 0")
    List<LocalVotacao> findAllWithValidCoordinates();

    @Query("SELECT l FROM LocalVotacao l WHERE l.latitude BETWEEN :lat1 AND :lat2 AND l.longitude BETWEEN :lng1 AND :lng2 AND l.latitude != 0 AND l.longitude != 0")
    List<LocalVotacao> findByBoundingBox(@Param("lat1") Double lat1, @Param("lng1") Double lng1, @Param("lat2") Double lat2, @Param("lng2") Double lng2);
}
