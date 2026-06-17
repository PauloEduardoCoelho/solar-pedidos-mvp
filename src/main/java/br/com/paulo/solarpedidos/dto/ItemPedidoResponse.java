package br.com.paulo.solarpedidos.dto;

import java.math.BigDecimal;

public record ItemPedidoResponse(
        Long produtoId,
        String produto,
        Integer quantidade,
        BigDecimal valorUnitario,
        BigDecimal subtotal,
        String observacao
) {
}
