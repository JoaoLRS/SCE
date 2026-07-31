package com.sce.zona;

import com.sce.municipio.Municipio;
import com.sce.secao.Secao;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Zona {
    @Id
    private Integer numero;

    @ManyToOne
    @JoinColumn(name = "municipio_sede_id")
    private Municipio municipioSede;

    @ManyToMany
    @JoinTable(
            name = "zona_municipio",
            joinColumns = @JoinColumn(name = "zona_numero"),
            inverseJoinColumns = @JoinColumn(name = "municipio_cod_tse")
    )
    private List<Municipio> municipios = new ArrayList<>();

    @OneToMany(mappedBy = "zona")
    private List<Secao> secoes = new ArrayList<>();
}
