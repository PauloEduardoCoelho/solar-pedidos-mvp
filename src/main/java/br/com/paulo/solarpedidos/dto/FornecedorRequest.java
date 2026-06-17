package br.com.paulo.solarpedidos.dto;

import jakarta.validation.constraints.NotBlank;

public record FornecedorRequest(
        @NotBlank String nome,
        String cnpj,
        String email,
        String telefone,
        @NotBlank String whatsapp,
        String contato
) {
}
