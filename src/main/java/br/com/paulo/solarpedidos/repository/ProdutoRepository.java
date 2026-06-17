package br.com.paulo.solarpedidos.repository;

import br.com.paulo.solarpedidos.domain.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    List<Produto> findByAtivoTrueOrderByNomeAsc();
    boolean existsByCodigoAndIdNot(String codigo, Long id);
    boolean existsByCodigo(String codigo);
}
