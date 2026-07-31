package com.sce.polo;

import com.sce.municipio.Municipio;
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
public class Polo {
    @Id
    private Integer numero;

    @OneToOne
    @JoinColumn(name = "municipio_sede_id")
    private Municipio municipioSede;

    @OneToMany(mappedBy = "polo")
    private List<Municipio> municipios = new ArrayList<>();
}
