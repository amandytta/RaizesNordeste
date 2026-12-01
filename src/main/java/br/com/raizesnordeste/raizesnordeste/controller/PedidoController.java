package br.com.raizesnordeste.raizesnordeste.controller;

import br.com.raizesnordeste.raizesnordeste.dto.PaginaResponseDTO;
import br.com.raizesnordeste.raizesnordeste.dto.PedidoRequestDTO;
import br.com.raizesnordeste.raizesnordeste.dto.PedidoResponseDTO;
import br.com.raizesnordeste.raizesnordeste.dto.PedidoStatusRequestDTO;
import br.com.raizesnordeste.raizesnordeste.enums.CanalPedido;
import br.com.raizesnordeste.raizesnordeste.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;


// disponibiliza os endpoints REST relacionados aos pedidos
// agrupa as operações na documentação interativa
@Tag(name = "Pedidos")
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    // serviço responsável pelas regras de negócio dos pedidos
    private final PedidoService pedidoService;

    // realiza a injeção da dependência pelo construtor
    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // cadastra um novo pedido utilizando o usuário autenticado
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Cadastrar pedido aguardando pagamento", description = "Acesso: Todos os perfis, conforme acesso à unidade. ADMIN, GERENTE, ATENDENTE e CLIENTE.",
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
    public ResponseEntity<PedidoResponseDTO> cadastrar(
            @Valid @RequestBody PedidoRequestDTO dto,
            @Parameter(hidden = true) Authentication authentication
    ) {

        // recupera o e-mail do usuário a partir da autenticação
        String emailUsuario = authentication.getName();

        // cadastra o pedido e seus respectivos itens
        PedidoResponseDTO pedido = pedidoService.cadastrar(
                dto,
                emailUsuario
        );

        // define a localização do recurso criado
        URI location = URI.create(
                "/api/pedidos/" + pedido.id()
        );

        // retorna HTTP 201 e impede o armazenamento da resposta em cache
        return ResponseEntity.created(location)
                .cacheControl(CacheControl.noStore())
                .body(pedido);
    }

    // lista todos os pedidos da rede
    // permite filtrar os pedidos pelo canal de atendimento
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Listar pedidos da rede", description = "Acesso: ADMIN.",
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
    public ResponseEntity<PaginaResponseDTO<PedidoResponseDTO>> listarTodos(
            @RequestParam(required = false) CanalPedido canalPedido,
            @Parameter(description = "Índice da página, iniciado em zero", example = "0")
            @RequestParam(defaultValue = "0") int pagina,
            @Parameter(description = "Quantidade de registros por página", example = "20")
            @RequestParam(defaultValue = "20") int tamanho,
            @Parameter(hidden = true) Authentication authentication
    ) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(PaginaResponseDTO.fromPage(pedidoService.listarTodos(
                        canalPedido,
                        authentication.getName(),
                        pagina,
                        tamanho
                )));
    }

    // recupera um pedido específico respeitando as permissões
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Consultar pedido", description = "Acesso: Todos os perfis, conforme acesso ao pedido. ADMIN, GERENTE, ATENDENTE e CLIENTE.",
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
    public ResponseEntity<PedidoResponseDTO> buscarPorId(
            @Parameter(description = "Identificador: id", example = "1") @PathVariable Long id,
            @Parameter(hidden = true) Authentication authentication
    ) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(pedidoService.buscarPorId(
                        id,
                        authentication.getName()
                ));
    }

    // lista os pedidos de uma unidade autorizada
    // permite utilizar o canal como filtro opcional
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Listar pedidos por unidade", description = "Acesso: Funcionários autorizados na unidade. Perfis ADMIN, GERENTE e ATENDENTE; vínculo validado quando aplicável.",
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
    @GetMapping("/unidade/{unidadeId}")
    public ResponseEntity<PaginaResponseDTO<PedidoResponseDTO>> listarPorUnidade(
            @Parameter(description = "Identificador: unidadeId", example = "1") @PathVariable Long unidadeId,
            @RequestParam(required = false) CanalPedido canalPedido,
            @Parameter(description = "Índice da página, iniciado em zero", example = "0")
            @RequestParam(defaultValue = "0") int pagina,
            @Parameter(description = "Quantidade de registros por página", example = "20")
            @RequestParam(defaultValue = "20") int tamanho,
            @Parameter(hidden = true) Authentication authentication
    ) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(PaginaResponseDTO.fromPage(pedidoService.listarPorUnidade(
                        unidadeId,
                        canalPedido,
                        authentication.getName(),
                        pagina,
                        tamanho
                )));
    }

    // lista os pedidos do próprio cliente autenticado
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Listar próprios pedidos", description = "Acesso: CLIENTE.",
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
    @GetMapping("/meus")
    public ResponseEntity<PaginaResponseDTO<PedidoResponseDTO>> listarMeusPedidos(
            @RequestParam(required = false) CanalPedido canalPedido,
            @Parameter(description = "Índice da página, iniciado em zero", example = "0")
            @RequestParam(defaultValue = "0") int pagina,
            @Parameter(description = "Quantidade de registros por página", example = "20")
            @RequestParam(defaultValue = "20") int tamanho,
            @Parameter(hidden = true) Authentication authentication
    ) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(PaginaResponseDTO.fromPage(pedidoService.listarMeusPedidos(
                        canalPedido,
                        authentication.getName(),
                        pagina,
                        tamanho
                )));
    }

    // atualiza o status operacional de um pedido
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Atualizar status operacional", description = "Acesso: Funcionários autorizados na unidade. Perfis ADMIN, GERENTE e ATENDENTE; vínculo validado quando aplicável.",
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
    @PatchMapping("/{id}/status")
    public ResponseEntity<PedidoResponseDTO> atualizarStatus(
            @Parameter(description = "Identificador: id", example = "1") @PathVariable Long id,
            @Valid @RequestBody PedidoStatusRequestDTO dto,
            @Parameter(hidden = true) Authentication authentication
    ) {

        // solicita a atualização do status ao serviço responsável
        PedidoResponseDTO pedido =
                pedidoService.atualizarStatus(
                        id,
                        dto,
                        authentication.getName()
                );

        // retorna os dados atualizados sem armazenamento em cache
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(pedido);
    }

    // cancela um pedido que ainda aguarda pagamento
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Cancelar pedido que aguarda pagamento", description = "Acesso: Todos os perfis, conforme acesso ao pedido. ADMIN, GERENTE, ATENDENTE e CLIENTE.",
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
    @PatchMapping("/{id}/cancelamento")
    public ResponseEntity<PedidoResponseDTO> cancelar(
            @Parameter(description = "Identificador: id", example = "1") @PathVariable Long id,
            @Parameter(hidden = true) Authentication authentication
    ) {

        // solicita o cancelamento ao serviço responsável
        PedidoResponseDTO pedido =
                pedidoService.cancelar(
                        id,
                        authentication.getName()
                );

        // retorna os dados do pedido cancelado
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(pedido);
    }
}
