package br.com.paulo.solarpedidos.repository;

import br.com.paulo.solarpedidos.domain.CanalContato;
import br.com.paulo.solarpedidos.domain.TemplateMensagem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TemplateMensagemRepository extends JpaRepository<TemplateMensagem, Long> {
    Optional<TemplateMensagem> findFirstByCanalAndAtivoTrueOrderByIdDesc(CanalContato canal);
}
