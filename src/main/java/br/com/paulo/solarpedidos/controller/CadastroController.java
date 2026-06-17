package br.com.paulo.solarpedidos.controller;

import br.com.paulo.solarpedidos.domain.Fornecedor;
import br.com.paulo.solarpedidos.domain.Produto;
import br.com.paulo.solarpedidos.domain.ProdutoFornecedor;
import br.com.paulo.solarpedidos.dto.FornecedorRequest;
import br.com.paulo.solarpedidos.dto.FornecedorResponse;
import br.com.paulo.solarpedidos.dto.ProdutoRequest;
import br.com.paulo.solarpedidos.dto.ProdutoResponse;
import br.com.paulo.solarpedidos.exception.RegraNegocioException;
import br.com.paulo.solarpedidos.repository.FornecedorRepository;
import br.com.paulo.solarpedidos.repository.ProdutoFornecedorRepository;
import br.com.paulo.solarpedidos.repository.ProdutoRepository;
import br.com.paulo.solarpedidos.service.FornecedorRegraService;
import org.springframework.transaction.annotation.Transactional;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

@RestController
@RequestMapping("/api")
public class CadastroController {

    private final ProdutoRepository produtoRepository;
    private final FornecedorRepository fornecedorRepository;
    private final ProdutoFornecedorRepository produtoFornecedorRepository;
    private final FornecedorRegraService fornecedorRegraService;

    public CadastroController(
            ProdutoRepository produtoRepository,
            FornecedorRepository fornecedorRepository,
            ProdutoFornecedorRepository produtoFornecedorRepository,
            FornecedorRegraService fornecedorRegraService
    ) {
        this.produtoRepository = produtoRepository;
        this.fornecedorRepository = fornecedorRepository;
        this.produtoFornecedorRepository = produtoFornecedorRepository;
        this.fornecedorRegraService = fornecedorRegraService;
    }

    @GetMapping("/produtos")
    public List<ProdutoResponse> listarProdutos() {
        return produtoRepository.findByAtivoTrueOrderByNomeAsc()
                .stream()
                .map(this::toProdutoResponse)
                .toList();
    }

    @PostMapping("/produtos")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public ProdutoResponse criarProduto(@RequestBody @Valid ProdutoRequest request) {
        String codigo = normalizarCodigo(request.codigo());

        if (produtoRepository.existsByCodigo(codigo)) {
            throw new RegraNegocioException("Já existe um produto cadastrado com o código '" + codigo + "'.");
        }

        Produto produto = new Produto();
        aplicarProdutoRequest(produto, request, codigo);
        produto.setAtivo(true);
        produto = produtoRepository.save(produto);

        aplicarRegrasProdutoFornecedor(produto, request);

        return toProdutoResponse(produto);
    }

    @PutMapping("/produtos/{produtoId}")
    @Transactional
    public ProdutoResponse editarProduto(@PathVariable Long produtoId, @RequestBody @Valid ProdutoRequest request) {
        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new NoSuchElementException("Produto não encontrado: " + produtoId));

        String codigo = normalizarCodigo(request.codigo());
        if (produtoRepository.existsByCodigoAndIdNot(codigo, produtoId)) {
            throw new RegraNegocioException("Já existe outro produto cadastrado com o código '" + codigo + "'.");
        }

        aplicarProdutoRequest(produto, request, codigo);
        produto.setAtivo(true);
        produto = produtoRepository.save(produto);

        aplicarRegrasProdutoFornecedor(produto, request);

        return toProdutoResponse(produto);
    }

    @DeleteMapping("/produtos/{produtoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirProduto(@PathVariable Long produtoId) {
        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new NoSuchElementException("Produto não encontrado: " + produtoId));

        produto.setAtivo(false);
        produtoRepository.save(produto);
    }

    @GetMapping("/fornecedores")
    public List<FornecedorResponse> listarFornecedores() {
        return fornecedorRepository.findByAtivoTrueOrderByNomeAsc()
                .stream()
                .map(this::toFornecedorResponse)
                .toList();
    }

    @PostMapping("/fornecedores")
    @ResponseStatus(HttpStatus.CREATED)
    public FornecedorResponse criarFornecedor(@RequestBody @Valid FornecedorRequest request) {
        Fornecedor fornecedor = new Fornecedor();
        aplicarFornecedorRequest(fornecedor, request);
        fornecedor.setAtivo(true);

        return toFornecedorResponse(fornecedorRepository.save(fornecedor));
    }

    @PutMapping("/fornecedores/{fornecedorId}")
    public FornecedorResponse editarFornecedor(@PathVariable Long fornecedorId, @RequestBody @Valid FornecedorRequest request) {
        Fornecedor fornecedor = fornecedorRepository.findById(fornecedorId)
                .orElseThrow(() -> new NoSuchElementException("Fornecedor não encontrado: " + fornecedorId));

        aplicarFornecedorRequest(fornecedor, request);
        fornecedor.setAtivo(true);

        return toFornecedorResponse(fornecedorRepository.save(fornecedor));
    }

    @DeleteMapping("/fornecedores/{fornecedorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirFornecedor(@PathVariable Long fornecedorId) {
        Fornecedor fornecedor = fornecedorRepository.findById(fornecedorId)
                .orElseThrow(() -> new NoSuchElementException("Fornecedor não encontrado: " + fornecedorId));

        fornecedor.setAtivo(false);
        fornecedorRepository.save(fornecedor);
    }

    @GetMapping("/produtos/{produtoId}/fornecedores-permitidos")
    public List<FornecedorResponse> listarFornecedoresPermitidos(@PathVariable Long produtoId) {
        return fornecedorRegraService.listarFornecedoresPermitidos(produtoId);
    }

    private void aplicarProdutoRequest(Produto produto, ProdutoRequest request, String codigo) {
        produto.setNome(request.nome().trim());
        produto.setCodigo(codigo);
        produto.setCategoria(limpar(request.categoria()));
        produto.setDescricao(limpar(request.descricao()));
        produto.setValorUnitario(request.valorUnitario());
        produto.setUnidadeMedida(limpar(request.unidadeMedida()) == null ? "un" : limpar(request.unidadeMedida()));
        produto.setFontePreco(limpar(request.fontePreco()));
        produto.setDataReferenciaPreco(LocalDate.now());
    }

    private void aplicarRegrasProdutoFornecedor(Produto produto, ProdutoRequest request) {
        Set<Long> fornecedorIds = new LinkedHashSet<>();

        if (request.fornecedorIds() != null) {
            request.fornecedorIds().stream()
                    .filter(id -> id != null && id > 0)
                    .forEach(fornecedorIds::add);
        }

        Long fornecedorExclusivoId = request.fornecedorExclusivoId();
        if (fornecedorExclusivoId != null && fornecedorExclusivoId > 0) {
            fornecedorIds.clear();
            fornecedorIds.add(fornecedorExclusivoId);
        }

        if (fornecedorIds.isEmpty()) {
            throw new RegraNegocioException("Selecione ao menos um fornecedor que entrega este produto.");
        }

        Long fornecedorPreferencialId = fornecedorExclusivoId != null && fornecedorExclusivoId > 0
                ? fornecedorExclusivoId
                : request.fornecedorPreferencialId();
        if (fornecedorPreferencialId != null && fornecedorPreferencialId > 0 && !fornecedorIds.contains(fornecedorPreferencialId)) {
            throw new RegraNegocioException("O fornecedor preferencial precisa estar na lista de fornecedores permitidos.");
        }

        produtoFornecedorRepository.deleteByProdutoId(produto.getId());
        produtoFornecedorRepository.flush();

        for (Long fornecedorId : fornecedorIds) {
            Fornecedor fornecedor = fornecedorRepository.findById(fornecedorId)
                    .orElseThrow(() -> new NoSuchElementException("Fornecedor não encontrado: " + fornecedorId));

            if (!Boolean.TRUE.equals(fornecedor.getAtivo())) {
                throw new RegraNegocioException("O fornecedor '" + fornecedor.getNome() + "' está inativo.");
            }

            ProdutoFornecedor regra = new ProdutoFornecedor();
            regra.setProduto(produto);
            regra.setFornecedor(fornecedor);
            regra.setPermitido(true);
            regra.setExclusivo(fornecedorExclusivoId != null && fornecedorExclusivoId > 0 && fornecedor.getId().equals(fornecedorExclusivoId));
            regra.setPreferencial(
                    regra.getExclusivo()
                            || (fornecedorPreferencialId != null && fornecedorPreferencialId > 0 && fornecedor.getId().equals(fornecedorPreferencialId))
                            || (fornecedorPreferencialId == null && fornecedorIds.iterator().next().equals(fornecedor.getId()))
            );
            regra.setObservacao(regra.getExclusivo() ? "Fornecedor exclusivo definido no cadastro do produto" : "Fornecedor permitido definido no cadastro do produto");

            produtoFornecedorRepository.save(regra);
        }
    }

    private void aplicarFornecedorRequest(Fornecedor fornecedor, FornecedorRequest request) {
        fornecedor.setNome(request.nome().trim());
        fornecedor.setCnpj(limpar(request.cnpj()));
        fornecedor.setEmail(limpar(request.email()));
        fornecedor.setTelefone(limpar(request.telefone()));
        fornecedor.setWhatsapp(normalizarTelefone(request.whatsapp()));
        fornecedor.setContato(limpar(request.contato()));
    }

    private ProdutoResponse toProdutoResponse(Produto produto) {
        return new ProdutoResponse(
                produto.getId(),
                produto.getNome(),
                produto.getCodigo(),
                produto.getCategoria(),
                produto.getDescricao(),
                produto.getValorUnitario(),
                produto.getUnidadeMedida(),
                produto.getFontePreco(),
                produto.getAtivo(),
                listarRegrasProduto(produto.getId())
        );
    }

    private List<FornecedorResponse> listarRegrasProduto(Long produtoId) {
        return produtoFornecedorRepository.findByProdutoIdAndPermitidoTrue(produtoId)
                .stream()
                .filter(regra -> Boolean.TRUE.equals(regra.getFornecedor().getAtivo()))
                .map(regra -> new FornecedorResponse(
                        regra.getFornecedor().getId(),
                        regra.getFornecedor().getNome(),
                        regra.getFornecedor().getCnpj(),
                        regra.getFornecedor().getEmail(),
                        regra.getFornecedor().getTelefone(),
                        regra.getFornecedor().getWhatsapp(),
                        regra.getFornecedor().getContato(),
                        regra.getFornecedor().getAtivo(),
                        regra.getPermitido(),
                        regra.getExclusivo(),
                        regra.getPreferencial()
                ))
                .toList();
    }

    private FornecedorResponse toFornecedorResponse(Fornecedor fornecedor) {
        return new FornecedorResponse(
                fornecedor.getId(),
                fornecedor.getNome(),
                fornecedor.getCnpj(),
                fornecedor.getEmail(),
                fornecedor.getTelefone(),
                fornecedor.getWhatsapp(),
                fornecedor.getContato(),
                fornecedor.getAtivo(),
                null,
                null,
                null
        );
    }

    private String normalizarCodigo(String codigo) {
        return codigo.trim().toUpperCase().replaceAll("\\s+", "-");
    }

    private String normalizarTelefone(String telefone) {
        String somenteNumeros = telefone.replaceAll("\\D", "");
        if (somenteNumeros.isBlank()) {
            throw new RegraNegocioException("O WhatsApp precisa conter um número válido.");
        }
        return somenteNumeros;
    }

    private String limpar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
