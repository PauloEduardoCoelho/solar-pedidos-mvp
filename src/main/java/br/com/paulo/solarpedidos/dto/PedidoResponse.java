package br.com.paulo.solarpedidos.dto;

import java.math.BigDecimal;
import java.util.List;

public record PedidoResponse(
        Long pedidoId,
        Long fornecedorId,
        String fornecedor,
        String status,
        BigDecimal totalPedido,
        List<ItemPedidoResponse> itens,
        MensagemWhatsappResponse whatsapp
) {
}
