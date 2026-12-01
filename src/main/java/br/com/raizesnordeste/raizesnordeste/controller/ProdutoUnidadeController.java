package br.com.raizesnordeste.raizesnordeste.controller;

import br.com.raizesnordeste.raizesnordeste.dto.PaginaResponseDTO;
import br.com.raizesnordeste.raizesnordeste.dto.ProdutoUnidadeRequestDTO;
import br.com.raizesnordeste.raizesnordeste.dto.ProdutoUnidadeResponseDTO;
import br.com.raizesnordeste.raizesnordeste.service.ProdutoUnidadeService;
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

// expõe os endpoints REST de ProdutoUnidade; a camada de serviço executa as regras de negócio
// agrupa as operações na documentação interativa
@Tag(name = "Cardápio e estoque por unidade")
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
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Listar associações de produtos e unidades", description = "Acesso: ADMIN.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operação realizada com sucesso", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Requisição inválida",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class))),
        @ApiResponse(responseCode = "401", description = "Credenciais inválidas ou autenticação ausente",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class))),
        @ApiResponse(responseCode = "403", description = "Acesso negado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class))),
        @ApiResponse(responseCode = "409", description = "Conflito de regra de negócio ou restrição de dados",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class)))
    })
    @GetMapping
    public ResponseEntity<PaginaResponseDTO<ProdutoUnidadeResponseDTO>> listarTodos(
            @Parameter(description = "Índice da página, iniciado em zero", example = "0")
            @RequestParam(defaultValue = "0") int pagina,
            @Parameter(description = "Quantidade de registros por página", example = "20")
            @RequestParam(defaultValue = "20") int tamanho
    ) {
        return ResponseEntity.ok(PaginaResponseDTO.fromPage(
                produtoUnidadeService.listarTodos(pagina, tamanho)
        ));
    }

    // mapeia a consulta por ID recebido na URL
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Consultar associação", description = "Acesso: ADMIN.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operação realizada com sucesso", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Requisição inválida",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class))),
        @ApiResponse(responseCode = "401", description = "Credenciais inválidas ou autenticação ausente",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class))),
        @ApiResponse(responseCode = "403", description = "Acesso negado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Recurso não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class)))
    })
    @GetMapping("/{id}")
    // busca pelo identificador informado; a ausência do registro é tratada como erro
    public ResponseEntity<ProdutoUnidadeResponseDTO> buscarPorId(
            @Parameter(description = "Identificador: id", example = "1") @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                produtoUnidadeService.buscarPorId(id)
        );
    }

    // consulta o cardápio paginado da unidade informada
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Consultar cardápio da unidade", description = "Acesso: Público.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operação realizada com sucesso", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Requisição inválida",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Recurso não encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class))),
        @ApiResponse(responseCode = "409", description = "Conflito de regra de negócio ou restrição de dados",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class)))
    })
    @GetMapping("/cardapio/{unidadeId}")
    public ResponseEntity<PaginaResponseDTO<ProdutoUnidadeResponseDTO>> listarCardapio(
            @Parameter(description = "Identificador: unidadeId", example = "1") @PathVariable Long unidadeId,
            @Parameter(description = "Índice da página, iniciado em zero", example = "0")
            @RequestParam(defaultValue = "0") int pagina,
            @Parameter(description = "Quantidade de registros por página", example = "20")
            @RequestParam(defaultValue = "20") int tamanho
    ) {
        return ResponseEntity.ok(PaginaResponseDTO.fromPage(
                produtoUnidadeService.listarCardapioPorUnidade(unidadeId, pagina, tamanho)
        ));
    }

    // mapeia o cadastro HTTP POST; @Valid valida o corpo e o sucesso retorna HTTP 201
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Associar produto à unidade", description = "Acesso: ADMIN.",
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
