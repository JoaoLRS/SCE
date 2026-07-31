package com.sce.municipio;

import com.sce.polo.Polo;
import com.sce.zona.Zona;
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
public class Municipio {
    @Id
    private Integer codTse;

    private String nome;

    private Integer numeroPolo;

    @ManyToMany(mappedBy = "municipios")
    private List<Zona> zonas = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "polo_id")
    private Polo polo;
}
