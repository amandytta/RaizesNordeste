package br.com.raizesnordeste.raizesnordeste.controller;

import br.com.raizesnordeste.raizesnordeste.dto.ProdutoRequestDTO;
import br.com.raizesnordeste.raizesnordeste.dto.ProdutoResponseDTO;
import br.com.raizesnordeste.raizesnordeste.dto.PaginaResponseDTO;
import br.com.raizesnordeste.raizesnordeste.service.ProdutoService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

// expõe os endpoints REST de Produto; a camada de serviço executa as regras de negócio
@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {

    private final ProdutoService produtoService;

    // construtor utilizado para receber as dependências pelo Spring
    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    // consulta os registros com paginação e retorna HTTP 200
    @GetMapping
    public ResponseEntity<PaginaResponseDTO<ProdutoResponseDTO>> listarTodos(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanho
    ) {
        return ResponseEntity.ok(PaginaResponseDTO.fromPage(
                produtoService.listarTodos(pagina, tamanho)
        ));
    }

    // mapeia a consulta por ID recebido na URL
    @GetMapping("/{id}")
    // busca pelo identificador informado; a ausência do registro é tratada como erro
    public ResponseEntity<ProdutoResponseDTO> buscarPorId(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                produtoService.buscarPorId(id)
        );
    }

    // mapeia o cadastro HTTP POST; @Valid valida o corpo e o sucesso retorna HTTP 201
    @PostMapping
    // executa o cadastro, aplicando as regras de negócio antes da persistência
    public ResponseEntity<ProdutoResponseDTO> cadastrar(
            @Valid @RequestBody ProdutoRequestDTO dto
    ) {

        ProdutoResponseDTO produto = produtoService.cadastrar(dto);

        // monta o endereço do recurso criado para o cabeçalho Location
        URI localizacao = URI.create(
                "/api/produtos/" + produto.id()
        );

        // retorna HTTP 201 com a representação do recurso criado
        return ResponseEntity.created(localizacao).body(produto);
    }
}
