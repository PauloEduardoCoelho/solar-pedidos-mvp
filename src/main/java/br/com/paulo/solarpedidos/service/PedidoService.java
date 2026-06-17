package br.com.paulo.solarpedidos.service;

import br.com.paulo.solarpedidos.domain.MensagemPedido;
import br.com.paulo.solarpedidos.domain.Pedido;
import br.com.paulo.solarpedidos.domain.PedidoStatus;
import br.com.paulo.solarpedidos.dto.*;
import br.com.paulo.solarpedidos.exception.RegraNegocioException;
import br.com.paulo.solarpedidos.repository.FornecedorRepository;
import br.com.paulo.solarpedidos.repository.MensagemPedidoRepository;
import br.com.paulo.solarpedidos.repository.PedidoRepository;
import br.com.paulo.solarpedidos.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final FornecedorRepository fornecedorRepository;
    private final ProdutoRepository produtoRepository;
    private final MensagemPedidoRepository mensagemPedidoRepository;
    private final FornecedorRegraService fornecedorRegraService;
    private final MensagemPedidoService mensagemPedidoService;

    public PedidoService(
            PedidoRepository pedidoRepository,
            FornecedorRepository fornecedorRepository,
            ProdutoRepository produtoRepository,
            MensagemPedidoRepository mensagemPedidoRepository,
            FornecedorRegraService fornecedorRegraService,
            MensagemPedidoService mensagemPedidoService
    ) {
        this.pedidoRepository = pedidoRepository;
        this.fornecedorRepository = fornecedorRepository;
        this.produtoRepository = produtoRepository;
        this.mensagemPedidoRepository = mensagemPedidoRepository;
        this.fornecedorRegraService = fornecedorRegraService;
        this.mensagemPedidoService = mensagemPedidoService;
    }

    @Transactional
    public PedidoResponse criarPedido(CriarPedidoRequest request) {
        if (request.itens() == null || request.itens().isEmpty()) {
            throw new RegraNegocioException("O pedido precisa ter pelo menos um item.");
        }

        var fornecedor = fornecedorRepository.findById(request.fornecedorId())
                .orElseThrow(() -> new NoSuchElementException("Fornecedor não encontrado: " + request.fornecedorId()));

        if (!Boolean.TRUE.equals(fornecedor.getAtivo())) {
            throw new RegraNegocioException("Este fornecedor está inativo.");
        }

        for (ItemPedidoRequest item : request.itens()) {
            fornecedorRegraService.validarProdutoFornecedor(item.produtoId(), request.fornecedorId());
        }

        Pedido pedido = new Pedido();
        pedido.setFornecedor(fornecedor);
        pedido.setStatus(PedidoStatus.CRIADO);

        for (ItemPedidoRequest item : request.itens()) {
            var produto = produtoRepository.findById(item.produtoId())
                    .orElseThrow(() -> new NoSuchElementException("Produto não encontrado: " + item.produtoId()));

            pedido.adicionarItem(produto, item.quantidade(), item.observacao());
        }

        pedido = pedidoRepository.save(pedido);

        MensagemPedido mensagem = mensagemPedidoService.gerarMensagemWhatsapp(pedido);
        pedido.setStatus(PedidoStatus.WHATSAPP_GERADO);
        pedido = pedidoRepository.save(pedido);

        return toResponse(pedido, mensagem);
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscarPedido(Long pedidoId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new NoSuchElementException("Pedido não encontrado: " + pedidoId));

        var mensagem = mensagemPedidoRepository.findFirstByPedidoIdOrderByIdDesc(pedidoId).orElse(null);
        return toResponse(pedido, mensagem);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPedidos() {
        return pedidoRepository.findByStatusOrderByIdDesc(PedidoStatus.FINALIZADO)
                .stream()
                .map(pedido -> {
                    var mensagem = mensagemPedidoRepository
                            .findFirstByPedidoIdOrderByIdDesc(pedido.getId())
                            .orElse(null);

                    return toResponse(pedido, mensagem);
                })
                .toList();
    }

    public PedidoResponse toResponse(Pedido pedido, MensagemPedido mensagem) {
        var itens = pedido.getItens()
                .stream()
                .map(item -> new ItemPedidoResponse(
                        item.getProduto().getId(),
                        item.getProduto().getNome(),
                        item.getQuantidade(),
                        item.getValorUnitarioRegistrado(),
                        item.getSubtotal(),
                        item.getObservacao()
                ))
                .toList();

        BigDecimal total = pedido.calcularTotal();

        return new PedidoResponse(
                pedido.getId(),
                pedido.getFornecedor().getId(),
                pedido.getFornecedor().getNome(),
                pedido.getStatus().name(),
                total,
                itens,
                mensagemPedidoService.toResponse(mensagem)
        );
    }
}
