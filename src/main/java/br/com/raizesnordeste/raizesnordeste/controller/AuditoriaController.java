package br.com.raizesnordeste.raizesnordeste.controller;

import br.com.raizesnordeste.raizesnordeste.dto.AuditoriaResponseDTO;
import br.com.raizesnordeste.raizesnordeste.dto.PaginaResponseDTO;
import br.com.raizesnordeste.raizesnordeste.service.AuditoriaService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


// disponibiliza os endpoints administrativos de auditoria
// agrupa as operações na documentação interativa
@Tag(name = "Auditoria")
@RestController
@RequestMapping("/api/auditorias")
public class AuditoriaController {

    // serviço responsável pelas operações de auditoria
    private final AuditoriaService auditoriaService;

    // realiza a injeção da dependência pelo construtor
    public AuditoriaController(
            AuditoriaService auditoriaService
    ) {
        this.auditoriaService = auditoriaService;
    }

    // consulta os eventos com paginação e filtros opcionais
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Listar eventos de auditoria", description = "Acesso: ADMIN.",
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
    public ResponseEntity<PaginaResponseDTO<AuditoriaResponseDTO>> listar(
            @RequestParam(required = false) String entidade,
            @RequestParam(required = false) String acao,
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) Long registroId,
            @Parameter(description = "Índice da página, iniciado em zero", example = "0")
            @RequestParam(defaultValue = "0") int pagina,
            @Parameter(description = "Quantidade de registros por página", example = "20")
            @RequestParam(defaultValue = "20") int tamanho,
            @Parameter(hidden = true) Authentication authentication
    ) {

        // consulta os registros de auditoria
        Page<AuditoriaResponseDTO> resultado =
                auditoriaService.listar(
                        entidade,
                        acao,
                        usuarioId,
                        registroId,
                        pagina,
                        tamanho,
                        authentication.getName()
                );

        // converte a página utilizando o contrato compartilhado da API
        PaginaResponseDTO<AuditoriaResponseDTO> resposta =
                PaginaResponseDTO.fromPage(resultado);

        // retorna os dados sem permitir armazenamento em cache
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(resposta);
    }

    // consulta um registro específico de auditoria
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Consultar evento por ID", description = "Acesso: ADMIN.",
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
    public ResponseEntity<AuditoriaResponseDTO> buscarPorId(
            @Parameter(description = "Identificador: id", example = "1") @PathVariable Long id,
            @Parameter(hidden = true) Authentication authentication
    ) {

        // consulta o registro solicitado
        AuditoriaResponseDTO auditoria =
                auditoriaService.buscarPorId(
                        id,
                        authentication.getName()
                );

        // protege os dados contra armazenamento em cache
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(auditoria);
    }
}
