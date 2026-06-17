package br.com.paulo.solarpedidos.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "produtos")
@Getter
@Setter
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, unique = true, length = 40)
    private String codigo;

    @Column(length = 80)
    private String categoria;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "valor_unitario", precision = 12, scale = 2)
    private BigDecimal valorUnitario;

    @Column(name = "unidade_medida", nullable = false, length = 30)
    private String unidadeMedida = "un";

    @Column(name = "fonte_preco", columnDefinition = "TEXT")
    private String fontePreco;

    @Column(name = "data_referencia_preco")
    private LocalDate dataReferenciaPreco;

    @Column(nullable = false)
    private Boolean ativo = true;
}
