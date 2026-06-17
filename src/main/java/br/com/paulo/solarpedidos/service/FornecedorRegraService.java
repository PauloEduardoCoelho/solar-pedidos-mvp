package br.com.paulo.solarpedidos.service;

import br.com.paulo.solarpedidos.domain.ProdutoFornecedor;
import br.com.paulo.solarpedidos.dto.FornecedorResponse;
import br.com.paulo.solarpedidos.exception.RegraNegocioException;
import br.com.paulo.solarpedidos.repository.ProdutoFornecedorRepository;
import br.com.paulo.solarpedidos.repository.ProdutoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class FornecedorRegraService {

    private final ProdutoFornecedorRepository produtoFornecedorRepository;
    private final ProdutoRepository produtoRepository;

    public FornecedorRegraService(
            ProdutoFornecedorRepository produtoFornecedorRepository,
            ProdutoRepository produtoRepository
    ) {
        this.produtoFornecedorRepository = produtoFornecedorRepository;
        this.produtoRepository = produtoRepository;
    }

    public void validarProdutoFornecedor(Long produtoId, Long fornecedorId) {
        var produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new NoSuchElementException("Produto não encontrado: " + produtoId));

        if (!Boolean.TRUE.equals(produto.getAtivo())) {
            throw new RegraNegocioException("O produto '" + produto.getNome() + "' está inativo.");
        }

        produtoFornecedorRepository.findFirstByProdutoIdAndExclusivoTrue(produtoId)
                .ifPresent(regraExclusiva -> {
                    if (!regraExclusiva.getFornecedor().getId().equals(fornecedorId)) {
                        throw new RegraNegocioException(
                                "O produto '" + produto.getNome() + "' só pode ser pedido ao fornecedor '" +
                                        regraExclusiva.getFornecedor().getNome() + "'."
                        );
                    }
                });

        ProdutoFornecedor regra = produtoFornecedorRepository
                .findByProdutoIdAndFornecedorId(produtoId, fornecedorId)
                .orElseThrow(() -> new RegraNegocioException(
                        "Não existe regra permitindo o produto '" + produto.getNome() + "' para este fornecedor."
                ));

        if (!Boolean.TRUE.equals(regra.getPermitido()) || !Boolean.TRUE.equals(regra.getFornecedor().getAtivo())) {
            throw new RegraNegocioException(
                    "O produto '" + produto.getNome() + "' não pode ser pedido a este fornecedor."
            );
        }
    }

    public List<FornecedorResponse> listarFornecedoresPermitidos(Long produtoId) {
        produtoRepository.findById(produtoId)
                .orElseThrow(() -> new NoSuchElementException("Produto não encontrado: " + produtoId));

        return produtoFornecedorRepository.findByProdutoIdAndPermitidoTrue(produtoId)
                .stream()
                .filter(regra -> Boolean.TRUE.equals(regra.getFornecedor().getAtivo()))
                .map(regra -> new FornecedorResponse(
                        regra.getFornecedor().getId(),
                        regra.getFornecedor().getNome(),
                        regra.getFornecedor().getCnpj(),
                        regra.getFornecedor().getEmail(),
                        regra.getFornecedor().getTelefone(),
                        regra.getFornecedor().getWhatsapp(),
                        regra.getFornecedor().getContato(),
                        regra.getFornecedor().getAtivo(),
                        regra.getPermitido(),
                        regra.getExclusivo(),
                        regra.getPreferencial()
                ))
                .toList();
    }
}
