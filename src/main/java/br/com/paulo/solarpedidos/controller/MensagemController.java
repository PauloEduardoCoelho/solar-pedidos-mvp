package br.com.paulo.solarpedidos.controller;

import br.com.paulo.solarpedidos.dto.MensagemWhatsappResponse;
import br.com.paulo.solarpedidos.service.MensagemPedidoService;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mensagens")
public class MensagemController {

    private final MensagemPedidoService mensagemPedidoService;

    public MensagemController(MensagemPedidoService mensagemPedidoService) {
        this.mensagemPedidoService = mensagemPedidoService;
    }

    @PatchMapping("/{mensagemId}/abrir-whatsapp")
    public MensagemWhatsappResponse abrirWhatsapp(@PathVariable Long mensagemId) {
        return mensagemPedidoService.toResponse(mensagemPedidoService.marcarComoAberto(mensagemId));
    }

    @PatchMapping("/{mensagemId}/confirmar-envio-manual")
    public MensagemWhatsappResponse confirmarEnvioManual(@PathVariable Long mensagemId) {
        return mensagemPedidoService.toResponse(mensagemPedidoService.confirmarEnvioManual(mensagemId));
    }
}
