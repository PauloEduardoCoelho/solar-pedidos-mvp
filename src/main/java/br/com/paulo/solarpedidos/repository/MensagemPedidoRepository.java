package br.com.paulo.solarpedidos.repository;

import br.com.paulo.solarpedidos.domain.MensagemPedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MensagemPedidoRepository extends JpaRepository<MensagemPedido, Long> {
    List<MensagemPedido> findByPedidoIdOrderByIdDesc(Long pedidoId);
    Optional<MensagemPedido> findFirstByPedidoIdOrderByIdDesc(Long pedidoId);
}
