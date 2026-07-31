package sce.polo;

import sce.municipio.MunicipioResponse;
import java.util.List;

public record PoloResponse(
        Integer numero,
        String municipioSede,
        String municipioSedeNome,
        List<MunicipioResponse> municipios
) {
}
