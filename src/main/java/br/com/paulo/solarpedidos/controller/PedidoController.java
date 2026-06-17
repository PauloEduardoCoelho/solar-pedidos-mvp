package br.com.paulo.solarpedidos.controller;

import br.com.paulo.solarpedidos.dto.CriarPedidoRequest;
import br.com.paulo.solarpedidos.dto.PedidoResponse;
import br.com.paulo.solarpedidos.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse criar(@RequestBody @Valid CriarPedidoRequest request) {
        return pedidoService.criarPedido(request);
    }

    @GetMapping
    public List<PedidoResponse> listar() {
        return pedidoService.listarPedidos();
    }

    @GetMapping("/{pedidoId}")
    public PedidoResponse buscar(@PathVariable Long pedidoId) {
        return pedidoService.buscarPedido(pedidoId);
    }
}
