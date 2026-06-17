package br.com.paulo.solarpedidos.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
    name = "produto_fornecedor",
    uniqueConstraints = @UniqueConstraint(columnNames = {"produto_id", "fornecedor_id"})
)
@Getter
@Setter
public class ProdutoFornecedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;

    @ManyToOne(optional = false)
    @JoinColumn(name = "fornecedor_id", nullable = false)
    private Fornecedor fornecedor;

    @Column(nullable = false)
    private Boolean permitido = true;

    @Column(nullable = false)
    private Boolean exclusivo = false;

    @Column(nullable = false)
    private Boolean preferencial = false;

    @Column(columnDefinition = "TEXT")
    private String observacao;
}
