package br.com.raizesnordeste.raizesnordeste.controller;

import br.com.raizesnordeste.raizesnordeste.dto.ConsentimentoAtualResponseDTO;
import br.com.raizesnordeste.raizesnordeste.dto.ConsentimentoRequestDTO;
import br.com.raizesnordeste.raizesnordeste.dto.ConsentimentoResponseDTO;
import br.com.raizesnordeste.raizesnordeste.dto.PaginaResponseDTO;
import br.com.raizesnordeste.raizesnordeste.enums.FinalidadeConsentimento;
import br.com.raizesnordeste.raizesnordeste.service.ConsentimentoService;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;


// disponibiliza os endpoints relacionados aos consentimentos LGPD
// agrupa as operações na documentação interativa
@Tag(name = "Consentimentos LGPD")
@RestController
@RequestMapping("/api/consentimentos")
public class ConsentimentoController {

    // serviço responsável pelas regras de negócio dos consentimentos
    private final ConsentimentoService consentimentoService;

    // realiza a injeção da dependência pelo construtor
    public ConsentimentoController(
            ConsentimentoService consentimentoService
    ) {
        this.consentimentoService = consentimentoService;
    }

    // registra uma concessão, recusa ou revogação de consentimento
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Registrar decisão de consentimento", description = "Acesso: Todos os perfis. ADMIN, GERENTE, ATENDENTE e CLIENTE.",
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
    @PostMapping
    public ResponseEntity<ConsentimentoResponseDTO> registrar(
            @Valid @RequestBody ConsentimentoRequestDTO dto,
            @Parameter(hidden = true) Authentication authentication
    ) {

        // recupera o e-mail do usuário autenticado
        String emailUsuario = authentication.getName();

        // registra a decisão no histórico de consentimentos
        ConsentimentoResponseDTO consentimento =
                consentimentoService.registrar(
                        dto,
                        emailUsuario
                );

        // retorna HTTP 201 sem permitir armazenamento em cache
        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(consentimento);
    }

    // consulta o histórico de consentimentos do próprio usuário
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Consultar próprio histórico de consentimentos", description = "Acesso: Todos os perfis. ADMIN, GERENTE, ATENDENTE e CLIENTE.",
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
    public ResponseEntity<PaginaResponseDTO<ConsentimentoResponseDTO>> listarMeus(
            @RequestParam(required = false)
            FinalidadeConsentimento finalidade,
            @Parameter(description = "Índice da página, iniciado em zero", example = "0")
            @RequestParam(defaultValue = "0") int pagina,
            @Parameter(description = "Quantidade de registros por página", example = "20")
            @RequestParam(defaultValue = "20") int tamanho,
            @Parameter(hidden = true) Authentication authentication
    ) {

        // recupera o histórico com filtro opcional por finalidade
        PaginaResponseDTO<ConsentimentoResponseDTO> consentimentos =
                PaginaResponseDTO.fromPage(consentimentoService.listarMeusConsentimentos(
                        finalidade, pagina, tamanho, authentication.getName()
                ));

        // retorna os registros sem permitir armazenamento em cache
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(consentimentos);
    }

    // consulta a situação atual de todas as finalidades de consentimento
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Consultar situação atual dos consentimentos", description = "Acesso: Todos os perfis. ADMIN, GERENTE, ATENDENTE e CLIENTE.",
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
    @GetMapping("/meus/atuais")
    public ResponseEntity<List<ConsentimentoAtualResponseDTO>> listarAtuais(
            @Parameter(hidden = true) Authentication authentication
    ) {

        // recupera as decisões atuais do usuário autenticado
        List<ConsentimentoAtualResponseDTO> consentimentos =
                consentimentoService.listarMeusConsentimentosAtuais(
                        authentication.getName()
                );

        // retorna a situação atual dos consentimentos
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(consentimentos);
    }
}
