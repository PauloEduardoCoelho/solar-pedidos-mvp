package br.com.paulo.solarpedidos.dto;

public record MensagemWhatsappResponse(
        Long id,
        String telefoneDestino,
        String mensagem,
        String linkWhatsapp,
        String status
) {
}
