package br.com.paulo.solarpedidos.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record ProdutoRequest(
        @NotBlank String nome,
        @NotBlank String codigo,
        String categoria,
        String descricao,
        @NotNull @DecimalMin(value = "0.00") BigDecimal valorUnitario,
        String unidadeMedida,
        String fontePreco,
        List<Long> fornecedorIds,
        Long fornecedorExclusivoId,
        Long fornecedorPreferencialId
) {
}
