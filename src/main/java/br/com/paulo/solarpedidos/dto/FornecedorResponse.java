package br.com.paulo.solarpedidos.dto;

public record FornecedorResponse(
        Long id,
        String nome,
        String cnpj,
        String email,
        String telefone,
        String whatsapp,
        String contato,
        Boolean ativo,
        Boolean permitido,
        Boolean exclusivo,
        Boolean preferencial
) {
}
