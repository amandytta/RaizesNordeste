package br.com.raizesnordeste.raizesnordeste.controller;

import br.com.raizesnordeste.raizesnordeste.dto.ProdutoUnidadeRequestDTO;
import br.com.raizesnordeste.raizesnordeste.dto.ProdutoUnidadeResponseDTO;
import br.com.raizesnordeste.raizesnordeste.dto.PaginaResponseDTO;
import br.com.raizesnordeste.raizesnordeste.service.ProdutoUnidadeService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

// expõe os endpoints REST de ProdutoUnidade; a camada de serviço executa as regras de negócio
@RestController
@RequestMapping("/api/produtos-unidades")
public class ProdutoUnidadeController {

    private final ProdutoUnidadeService produtoUnidadeService;

    // construtor utilizado para receber as dependências pelo Spring
    public ProdutoUnidadeController(
            ProdutoUnidadeService produtoUnidadeService
    ) {
        this.produtoUnidadeService = produtoUnidadeService;
    }

    // consulta os registros com paginação e retorna HTTP 200
    @GetMapping
    public ResponseEntity<PaginaResponseDTO<ProdutoUnidadeResponseDTO>> listarTodos(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanho
    ) {
        return ResponseEntity.ok(PaginaResponseDTO.fromPage(
                produtoUnidadeService.listarTodos(pagina, tamanho)
        ));
    }

    // mapeia a consulta por ID recebido na URL
    @GetMapping("/{id}")
    // busca pelo identificador informado; a ausência do registro é tratada como erro
    public ResponseEntity<ProdutoUnidadeResponseDTO> buscarPorId(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                produtoUnidadeService.buscarPorId(id)
        );
    }

    // consulta o cardápio paginado da unidade informada
    @GetMapping("/cardapio/{unidadeId}")
    public ResponseEntity<PaginaResponseDTO<ProdutoUnidadeResponseDTO>> listarCardapio(
            @PathVariable Long unidadeId,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanho
    ) {
        return ResponseEntity.ok(PaginaResponseDTO.fromPage(
                produtoUnidadeService.listarCardapioPorUnidade(unidadeId, pagina, tamanho)
        ));
    }

    // mapeia o cadastro HTTP POST; @Valid valida o corpo e o sucesso retorna HTTP 201
    @PostMapping
    // executa o cadastro, aplicando as regras de negócio antes da persistência
    public ResponseEntity<ProdutoUnidadeResponseDTO> cadastrar(
            @Valid @RequestBody ProdutoUnidadeRequestDTO dto
    ) {

        ProdutoUnidadeResponseDTO produtoUnidade =
                produtoUnidadeService.cadastrar(dto);

        // monta o endereço do recurso criado para o cabeçalho Location
        URI localizacao = URI.create(
                "/api/produtos-unidades/" + produtoUnidade.id()
        );

        // retorna HTTP 201 com a representação do recurso criado
        return ResponseEntity.created(localizacao)
                .body(produtoUnidade);
    }
}
