package br.com.raizesnordeste.raizesnordeste.controller;

import br.com.raizesnordeste.raizesnordeste.dto.PaginaResponseDTO;
import br.com.raizesnordeste.raizesnordeste.dto.ProdutoRequestDTO;
import br.com.raizesnordeste.raizesnordeste.dto.ProdutoResponseDTO;
import br.com.raizesnordeste.raizesnordeste.service.ProdutoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

// expõe os endpoints REST de Produto; a camada de serviço executa as regras de negócio
// agrupa as operações na documentação interativa
@Tag(name = "Produtos")
@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {

    private final ProdutoService produtoService;

    // construtor utilizado para receber as dependências pelo Spring
    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    // consulta os registros com paginação e retorna HTTP 200
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Listar produtos", description = "Acesso: Público.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operação realizada com sucesso", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Requisição inválida",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class))),
        @ApiResponse(responseCode = "409", description = "Conflito de regra de negócio ou restrição de dados",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class)))
    })
    @GetMapping
    public ResponseEntity<PaginaResponseDTO<ProdutoResponseDTO>> listarTodos(
            @Parameter(description = "Índice da página, iniciado em zero", example = "0")
            @RequestParam(defaultValue = "0") int pagina,
            @Parameter(description = "Quantidade de registros por página", example = "20")
            @RequestParam(defaultValue = "20") int tamanho
    ) {
        return ResponseEntity.ok(PaginaResponseDTO.fromPage(
                produtoService.listarTodos(pagina, tamanho)
        ));
    }

    // mapeia a consulta por ID recebido na URL
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Consultar produto", description = "Acesso: Público.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operação realizada com sucesso", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Requisição inválida",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Recurso não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class)))
    })
    @GetMapping("/{id}")
    // busca pelo identificador informado; a ausência do registro é tratada como erro
    public ResponseEntity<ProdutoResponseDTO> buscarPorId(
            @Parameter(description = "Identificador: id", example = "1") @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                produtoService.buscarPorId(id)
        );
    }

    // mapeia o cadastro HTTP POST; @Valid valida o corpo e o sucesso retorna HTTP 201
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Cadastrar produto", description = "Acesso: ADMIN.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso criado", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Requisição inválida",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class))),
        @ApiResponse(responseCode = "401", description = "Credenciais inválidas ou autenticação ausente",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class))),
        @ApiResponse(responseCode = "403", description = "Acesso negado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Recurso não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class))),
        @ApiResponse(responseCode = "409", description = "Conflito de regra de negócio ou restrição de dados",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class)))
    })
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
