package br.com.paulo.solarpedidos.service;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.paulo.solarpedidos.domain.CanalContato;
import br.com.paulo.solarpedidos.domain.ItemPedido;
import br.com.paulo.solarpedidos.domain.MensagemPedido;
import br.com.paulo.solarpedidos.domain.MensagemStatus;
import br.com.paulo.solarpedidos.domain.Pedido;
import br.com.paulo.solarpedidos.domain.PedidoStatus;
import br.com.paulo.solarpedidos.domain.TemplateMensagem;
import br.com.paulo.solarpedidos.dto.MensagemWhatsappResponse;
import br.com.paulo.solarpedidos.repository.MensagemPedidoRepository;
import br.com.paulo.solarpedidos.repository.TemplateMensagemRepository;

@Service
public class MensagemPedidoService {

    private static final Locale LOCALE_BR = Locale.of("pt", "BR");

    private final MensagemPedidoRepository mensagemPedidoRepository;
    private final TemplateMensagemRepository templateMensagemRepository;
    private final WhatsAppLinkService whatsAppLinkService;

    public MensagemPedidoService(
            MensagemPedidoRepository mensagemPedidoRepository,
            TemplateMensagemRepository templateMensagemRepository,
            WhatsAppLinkService whatsAppLinkService
    ) {
        this.mensagemPedidoRepository = mensagemPedidoRepository;
        this.templateMensagemRepository = templateMensagemRepository;
        this.whatsAppLinkService = whatsAppLinkService;
    }

    @Transactional
    public MensagemPedido gerarMensagemWhatsapp(Pedido pedido) {
        String mensagem = montarMensagem(pedido);
        String link = whatsAppLinkService.gerarLink(pedido.getFornecedor().getWhatsapp(), mensagem);

        MensagemPedido mensagemPedido = new MensagemPedido();
        mensagemPedido.setPedido(pedido);
        mensagemPedido.setFornecedor(pedido.getFornecedor());
        mensagemPedido.setCanal(CanalContato.WHATSAPP);
        mensagemPedido.setTelefoneDestino(pedido.getFornecedor().getWhatsapp());
        mensagemPedido.setMensagem(mensagem);
        mensagemPedido.setLinkWhatsapp(link);
        mensagemPedido.setStatus(MensagemStatus.GERADO);

        return mensagemPedidoRepository.save(mensagemPedido);
    }

    private String montarMensagem(Pedido pedido) {
        String template = templateMensagemRepository
                .findFirstByCanalAndAtivoTrueOrderByIdDesc(CanalContato.WHATSAPP)
                .map(TemplateMensagem::getConteudo)
                .orElse(getTemplatePadrao());

        String contato = pedido.getFornecedor().getContato() == null || pedido.getFornecedor().getContato().isBlank()
                ? pedido.getFornecedor().getNome()
                : pedido.getFornecedor().getContato();

        String valorTotal = formatarMoeda(pedido.calcularTotal());

        return template
                .replace("{nomeContato}", contato)
                .replace("{itens}", montarListaItens(pedido))
                .replace("{valorTotal}", valorTotal);
    }

    private String montarListaItens(Pedido pedido) {
        StringBuilder builder = new StringBuilder();

        for (ItemPedido item : pedido.getItens()) {
            builder.append("- ")
                    .append(item.getProduto().getNome())
                    .append(" | Quantidade: ")
                    .append(item.getQuantidade())
                    .append(" | Valor unitário registrado: ")
                    .append(formatarMoeda(item.getValorUnitarioRegistrado()))
                    .append(" | Subtotal: ")
                    .append(formatarMoeda(item.getSubtotal()));

            if (item.getObservacao() != null && !item.getObservacao().isBlank()) {
                builder.append(" | Obs: ").append(item.getObservacao());
            }

            builder.append("\n");
        }

        return builder.toString().trim();
    }

    private String formatarMoeda(BigDecimal valor) {
        BigDecimal valorSeguro = valor == null ? BigDecimal.ZERO : valor;
        return NumberFormat.getCurrencyInstance(LOCALE_BR).format(valorSeguro);
    }

    private String getTemplatePadrao() {
        return "Olá, {nomeContato}! Tudo bem?\n\n" +
                "Segue o pedido para confirmação.\n\n" +
                "Itens do pedido:\n" +
                "{itens}\n\n" +
                "Valor total registrado: {valorTotal}\n\n" +
                "O valor que temos registrado aqui é {valorTotal}. Continua o mesmo? Se sim, pode considerar o pedido confirmado.\n\n" +
                // "Caso o valor atual não seja esse que informamos, ficamos no aguardo do orçamento. \n\n" +
                "Obrigado!";
    }

    @Transactional
    public MensagemPedido marcarComoAberto(Long mensagemId) {
        MensagemPedido mensagem = mensagemPedidoRepository.findById(mensagemId)
                .orElseThrow(() -> new NoSuchElementException("Mensagem não encontrada: " + mensagemId));

        if (mensagem.getStatus() != MensagemStatus.ENVIADO_MANUALMENTE) {
            mensagem.setStatus(MensagemStatus.ABERTO_WHATSAPP);
        }

        if (mensagem.getDataAbertura() == null) {
            mensagem.setDataAbertura(java.time.LocalDateTime.now());
        }

        if (mensagem.getPedido().getStatus() != PedidoStatus.FINALIZADO) {
            mensagem.getPedido().setStatus(PedidoStatus.WHATSAPP_ABERTO);
        }

        return mensagemPedidoRepository.save(mensagem);
    }

    @Transactional
    public MensagemPedido confirmarEnvioManual(Long mensagemId) {
        MensagemPedido mensagem = mensagemPedidoRepository.findById(mensagemId)
                .orElseThrow(() -> new NoSuchElementException("Mensagem não encontrada: " + mensagemId));

        mensagem.setStatus(MensagemStatus.ENVIADO_MANUALMENTE);
        mensagem.setDataConfirmacaoManual(java.time.LocalDateTime.now());
        mensagem.getPedido().setStatus(PedidoStatus.FINALIZADO);
        return mensagemPedidoRepository.save(mensagem);
    }

    public MensagemWhatsappResponse toResponse(MensagemPedido mensagem) {
        if (mensagem == null) {
            return null;
        }

        return new MensagemWhatsappResponse(
                mensagem.getId(),
                mensagem.getTelefoneDestino(),
                mensagem.getMensagem(),
                mensagem.getLinkWhatsapp(),
                mensagem.getStatus().name()
        );
    }
}
