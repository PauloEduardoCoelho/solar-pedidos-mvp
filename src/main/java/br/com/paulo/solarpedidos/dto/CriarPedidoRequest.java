package br.com.paulo.solarpedidos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CriarPedidoRequest(
        @NotNull Long fornecedorId,
        @NotEmpty List<@Valid ItemPedidoRequest> itens
) {
}
