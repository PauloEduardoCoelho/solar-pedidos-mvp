package br.com.paulo.solarpedidos.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "mensagens_pedido")
@Getter
@Setter
public class MensagemPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @ManyToOne(optional = false)
    @JoinColumn(name = "fornecedor_id", nullable = false)
    private Fornecedor fornecedor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CanalContato canal = CanalContato.WHATSAPP;

    @Column(name = "telefone_destino", nullable = false, length = 30)
    private String telefoneDestino;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String mensagem;

    @Column(name = "link_whatsapp", nullable = false, columnDefinition = "TEXT")
    private String linkWhatsapp;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private MensagemStatus status = MensagemStatus.GERADO;

    @Column(name = "data_criacao", nullable = false)
    private LocalDateTime dataCriacao;

    @Column(name = "data_abertura")
    private LocalDateTime dataAbertura;

    @Column(name = "data_confirmacao_manual")
    private LocalDateTime dataConfirmacaoManual;

    @PrePersist
    public void prePersist() {
        this.dataCriacao = LocalDateTime.now();
    }
}
