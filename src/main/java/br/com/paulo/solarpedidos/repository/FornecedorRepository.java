package br.com.paulo.solarpedidos.repository;

import br.com.paulo.solarpedidos.domain.Fornecedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FornecedorRepository extends JpaRepository<Fornecedor, Long> {
    List<Fornecedor> findByAtivoTrueOrderByNomeAsc();
}
