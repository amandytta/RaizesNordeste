package br.com.raizesnordeste.raizesnordeste.controller;

import br.com.raizesnordeste.raizesnordeste.dto.UnidadeRequestDTO;
import br.com.raizesnordeste.raizesnordeste.dto.UnidadeResponseDTO;
import br.com.raizesnordeste.raizesnordeste.dto.PaginaResponseDTO;
import br.com.raizesnordeste.raizesnordeste.service.UnidadeService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

// expõe os endpoints REST de Unidade; a camada de serviço executa as regras de negócio
@RestController
@RequestMapping("/api/unidades")
public class UnidadeController {

    private final UnidadeService unidadeService;

    // construtor utilizado para receber as dependências pelo Spring
    public UnidadeController(UnidadeService unidadeService) {
        this.unidadeService = unidadeService;
    }

    // consulta os registros com paginação e retorna HTTP 200
    @GetMapping
    public ResponseEntity<PaginaResponseDTO<UnidadeResponseDTO>> listarTodas(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanho
    ) {
        return ResponseEntity.ok(PaginaResponseDTO.fromPage(
                unidadeService.listarTodas(pagina, tamanho)
        ));
    }

    // mapeia a consulta por ID recebido na URL
    @GetMapping("/{id}")
    // busca pelo identificador informado; a ausência do registro é tratada como erro
    public ResponseEntity<UnidadeResponseDTO> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(unidadeService.buscarPorId(id));
    }

    // mapeia o cadastro HTTP POST; @Valid valida o corpo e o sucesso retorna HTTP 201
    @PostMapping
    // executa o cadastro, aplicando as regras de negócio antes da persistência
    public ResponseEntity<UnidadeResponseDTO> cadastrar(
            @Valid @RequestBody UnidadeRequestDTO dto) {

        UnidadeResponseDTO unidade = unidadeService.cadastrar(dto);

        // monta o endereço do recurso criado para o cabeçalho Location
        URI localizacao = URI.create("/api/unidades/" + unidade.id());

        return ResponseEntity
                .created(localizacao)
                .body(unidade);
    }
}
