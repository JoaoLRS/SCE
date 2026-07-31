package sce.zona;

public record ZonaResponse(Integer numero, String municipioSede, String municipioSedeNome) {
    public ZonaResponse(Integer numero, String municipioSede) {
        this(numero, municipioSede, municipioSede);
    }
}
