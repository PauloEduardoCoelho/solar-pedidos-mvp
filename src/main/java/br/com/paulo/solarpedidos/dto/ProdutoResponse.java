package br.com.paulo.solarpedidos.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProdutoResponse(
        Long id,
        String nome,
        String codigo,
        String categoria,
        String descricao,
        BigDecimal valorUnitario,
        String unidadeMedida,
        String fontePreco,
        Boolean ativo,
        List<FornecedorResponse> fornecedoresPermitidos
) {
}
