package br.com.paulo.solarpedidos.dto;

import java.time.LocalDateTime;

public record ErroResponse(
        String mensagem,
        LocalDateTime dataHora
) {
}
