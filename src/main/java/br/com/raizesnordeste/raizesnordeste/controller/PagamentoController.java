package br.com.raizesnordeste.raizesnordeste.controller;

import br.com.raizesnordeste.raizesnordeste.dto.PagamentoRequestDTO;
import br.com.raizesnordeste.raizesnordeste.dto.PagamentoResponseDTO;
import br.com.raizesnordeste.raizesnordeste.dto.PaginaResponseDTO;
import br.com.raizesnordeste.raizesnordeste.service.PagamentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;


// disponibiliza os endpoints relacionados aos pagamentos dos pedidos
// agrupa as operações na documentação interativa
@Tag(name = "Pagamentos")
@RestController
@RequestMapping("/api/pedidos/{pedidoId}/pagamentos")
public class PagamentoController {

    // serviço responsável pelas regras de negócio dos pagamentos
    private final PagamentoService pagamentoService;

    // realiza a injeção da dependência pelo construtor
    public PagamentoController(
            PagamentoService pagamentoService
    ) {
        this.pagamentoService = pagamentoService;
    }

    // processa uma nova tentativa de pagamento simulado
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Processar pagamento simulado; aprovação ou recusa gera uma tentativa", description = "Acesso: Todos os perfis, conforme acesso ao pedido. ADMIN, GERENTE, ATENDENTE e CLIENTE.",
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
    public ResponseEntity<PagamentoResponseDTO> processar(
            @Parameter(description = "Identificador: pedidoId", example = "1") @PathVariable Long pedidoId,
            @Valid @RequestBody PagamentoRequestDTO dto,
            @Parameter(hidden = true) Authentication authentication
    ) {

        // recupera o e-mail do usuário autenticado
        String emailUsuario = authentication.getName();

        // solicita o processamento da tentativa de pagamento
        PagamentoResponseDTO pagamento =
                pagamentoService.processar(
                        pedidoId,
                        dto,
                        emailUsuario
                );

        // define a localização do recurso criado
        URI location = URI.create(
                "/api/pedidos/"
                        + pedidoId
                        + "/pagamentos/"
                        + pagamento.id()
        );

        // retorna HTTP 201 e impede o armazenamento em cache
        return ResponseEntity.created(location)
                .cacheControl(CacheControl.noStore())
                .body(pagamento);
    }

    // consulta o histórico de pagamentos de um pedido
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Listar tentativas de pagamento", description = "Acesso: Todos os perfis, conforme acesso ao pedido. ADMIN, GERENTE, ATENDENTE e CLIENTE.",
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
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class))),
        @ApiResponse(responseCode = "409", description = "Conflito de regra de negócio ou restrição de dados",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class)))
    })
    @GetMapping
    public ResponseEntity<PaginaResponseDTO<PagamentoResponseDTO>> listarPorPedido(
            @Parameter(description = "Identificador: pedidoId", example = "1") @PathVariable Long pedidoId,
            @Parameter(description = "Índice da página, iniciado em zero", example = "0")
            @RequestParam(defaultValue = "0") int pagina,
            @Parameter(description = "Quantidade de registros por página", example = "20")
            @RequestParam(defaultValue = "20") int tamanho,
            @Parameter(hidden = true) Authentication authentication
    ) {

        // recupera as tentativas de pagamento autorizadas
        Page<PagamentoResponseDTO> pagamentos =
                pagamentoService.listarPorPedido(
                        pedidoId,
                        authentication.getName(),
                        pagina,
                        tamanho
                );

        // retorna HTTP 200 sem permitir armazenamento em cache
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(PaginaResponseDTO.fromPage(pagamentos));
    }

    // consulta uma tentativa específica de pagamento
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Consultar tentativa de pagamento", description = "Acesso: Todos os perfis, conforme acesso ao pedido. ADMIN, GERENTE, ATENDENTE e CLIENTE.",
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
    @GetMapping("/{pagamentoId}")
    public ResponseEntity<PagamentoResponseDTO> buscarPorId(
            @Parameter(description = "Identificador: pedidoId", example = "1") @PathVariable Long pedidoId,
            @Parameter(description = "Identificador: pagamentoId", example = "1") @PathVariable Long pagamentoId,
            @Parameter(hidden = true) Authentication authentication
    ) {

        // recupera o pagamento após a validação das permissões
        PagamentoResponseDTO pagamento =
                pagamentoService.buscarPorId(
                        pedidoId,
                        pagamentoId,
                        authentication.getName()
                );

        // retorna os dados da transação sem armazenamento em cache
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(pagamento);
    }
}
