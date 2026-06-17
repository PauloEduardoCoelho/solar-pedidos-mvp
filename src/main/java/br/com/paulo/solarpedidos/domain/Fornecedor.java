package br.com.paulo.solarpedidos.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "fornecedores")
@Getter
@Setter
public class Fornecedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(length = 20)
    private String cnpj;

    @Column(length = 120)
    private String email;

    @Column(length = 30)
    private String telefone;

    @Column(nullable = false, length = 30)
    private String whatsapp;

    @Column(length = 100)
    private String contato;

    @Column(nullable = false)
    private Boolean ativo = true;
}
