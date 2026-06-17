package br.com.paulo.solarpedidos.repository;

import br.com.paulo.solarpedidos.domain.ProdutoFornecedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProdutoFornecedorRepository extends JpaRepository<ProdutoFornecedor, Long> {
    Optional<ProdutoFornecedor> findByProdutoIdAndFornecedorId(Long produtoId, Long fornecedorId);
    Optional<ProdutoFornecedor> findFirstByProdutoIdAndExclusivoTrue(Long produtoId);
    List<ProdutoFornecedor> findByProdutoIdAndPermitidoTrue(Long produtoId);
    List<ProdutoFornecedor> findByProdutoId(Long produtoId);
    void deleteByProdutoId(Long produtoId);
}
