package br.com.raizesnordeste.raizesnordeste.controller;

import br.com.raizesnordeste.raizesnordeste.dto.FidelidadeResponseDTO;
import br.com.raizesnordeste.raizesnordeste.dto.MovimentacaoFidelidadeResponseDTO;
import br.com.raizesnordeste.raizesnordeste.dto.PaginaResponseDTO;
import br.com.raizesnordeste.raizesnordeste.service.FidelidadeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


// disponibiliza os endpoints do programa de fidelidade
// agrupa as operações na documentação interativa
@Tag(name = "Fidelidade")
@RestController
@RequestMapping("/api/fidelidade")
public class FidelidadeController {

    private final FidelidadeService fidelidadeService;

    // realiza a injeção da dependência pelo construtor
    public FidelidadeController(
            FidelidadeService fidelidadeService
    ) {
        this.fidelidadeService = fidelidadeService;
    }

    // consulta o saldo e a situação do consentimento do cliente
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Consultar próprio saldo e consentimento", description = "Acesso: CLIENTE.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Operação realizada com sucesso", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Requisição inválida",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class))),
        @ApiResponse(responseCode = "401", description = "Credenciais inválidas ou autenticação ausente",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class))),
        @ApiResponse(responseCode = "403", description = "Acesso negado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class)))
    })
    @GetMapping("/meu-saldo")
    public ResponseEntity<FidelidadeResponseDTO> consultarSaldo(
            @Parameter(hidden = true) Authentication authentication
    ) {

        FidelidadeResponseDTO resposta =
                fidelidadeService.consultarSaldo(
                        authentication.getName()
                );

        // impede o armazenamento da resposta em cache
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(resposta);
    }

    // consulta o histórico paginado de movimentações do cliente
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Consultar histórico de pontos", description = "Acesso: CLIENTE.",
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
    @GetMapping("/meu-historico")
    public ResponseEntity<PaginaResponseDTO<MovimentacaoFidelidadeResponseDTO>> listarHistorico(
            @Parameter(description = "Índice da página, iniciado em zero", example = "0")
            @RequestParam(defaultValue = "0") int pagina,
            @Parameter(description = "Quantidade de registros por página", example = "20")
            @RequestParam(defaultValue = "20") int tamanho,
            @Parameter(hidden = true) Authentication authentication
    ) {

        Page<MovimentacaoFidelidadeResponseDTO> resultado =
                fidelidadeService.listarHistorico(
                        authentication.getName(),
                        pagina,
                        tamanho
                );

        // converte o historico utilizando o contrato compartilhado da API
        PaginaResponseDTO<MovimentacaoFidelidadeResponseDTO> resposta =
                PaginaResponseDTO.fromPage(resultado);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(resposta);
    }

    // realiza o resgate de 100 pontos por um benefício simulado
    // não aplica descontos financeiros aos pedidos nesta versão
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Resgatar 100 pontos por benefício simulado de R$ 5,00, sem desconto real", description = "Acesso: CLIENTE.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso criado", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Requisição inválida",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class))),
        @ApiResponse(responseCode = "401", description = "Credenciais inválidas ou autenticação ausente",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class))),
        @ApiResponse(responseCode = "403", description = "Acesso negado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class))),
        @ApiResponse(responseCode = "409", description = "Conflito de regra de negócio ou restrição de dados",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class)))
    })
    @PostMapping("/resgates")
    public ResponseEntity<MovimentacaoFidelidadeResponseDTO> resgatar(
            @Parameter(hidden = true) Authentication authentication
    ) {

        MovimentacaoFidelidadeResponseDTO resposta =
                fidelidadeService.resgatar(
                        authentication.getName()
                );

        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(resposta);
    }
}
