package com.sce.local;

import com.sce.municipio.Municipio;
import com.sce.secao.Secao;
import com.sce.zona.Zona;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "local_votacao")
@Getter
@Setter
@NoArgsConstructor
public class LocalVotacao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String codigo;
    private String nome;
    private String endereco;
    private String cep;
    private String bairro;
    private Double latitude;
    private Double longitude;

    @ManyToOne
    @JoinColumn(name = "municipio_id")
    private Municipio municipio;

    @ManyToOne
    @JoinColumn(name = "zona_id")
    private Zona zona;

    @OneToMany(mappedBy = "localVotacao")
    private List<Secao> secoes = new ArrayList<>();
}
