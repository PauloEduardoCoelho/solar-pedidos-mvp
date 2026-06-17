package br.com.paulo.solarpedidos.repository;

import br.com.paulo.solarpedidos.domain.Pedido;
import br.com.paulo.solarpedidos.domain.PedidoStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByStatusOrderByIdDesc(PedidoStatus status);
}
