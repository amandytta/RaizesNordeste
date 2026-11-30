package br.com.raizesnordeste.raizesnordeste.controller;

import br.com.raizesnordeste.raizesnordeste.dto.ProdutoUnidadeRequestDTO;
import br.com.raizesnordeste.raizesnordeste.dto.ProdutoUnidadeResponseDTO;
import br.com.raizesnordeste.raizesnordeste.service.ProdutoUnidadeService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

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

    // mapeia uma consulta HTTP GET, com retorno HTTP 200 em caso de sucesso
    @GetMapping
    // consulta todos os registros e retorna os DTOs correspondentes
    public ResponseEntity<List<ProdutoUnidadeResponseDTO>> listarTodos() {

        return ResponseEntity.ok(
                produtoUnidadeService.listarTodos()
        );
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

    // mapeia a consulta do cardápio pelo ID da unidade
    @GetMapping("/cardapio/{unidadeId}")
    // recebe o identificador da unidade e delega a consulta do cardápio ao serviço
    public ResponseEntity<List<ProdutoUnidadeResponseDTO>> listarCardapio(
            @PathVariable Long unidadeId
    ) {

        return ResponseEntity.ok(
                produtoUnidadeService.listarCardapioPorUnidade(unidadeId)
        );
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