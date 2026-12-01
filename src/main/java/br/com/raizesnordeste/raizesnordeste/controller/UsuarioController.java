package br.com.raizesnordeste.raizesnordeste.controller;

import br.com.raizesnordeste.raizesnordeste.dto.*;
import br.com.raizesnordeste.raizesnordeste.service.UsuarioService;
import br.com.raizesnordeste.raizesnordeste.service.UsuarioUnidadeService;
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
import org.springframework.web.bind.annotation.*;

import java.net.URI;


// responsável pelos endpoints de cadastro e gerenciamento de usuários
// agrupa as operações na documentação interativa
@Tag(name = "Usuários")
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    // serviço responsável pelo gerenciamento de usuários
    private final UsuarioService usuarioService;

    // serviço responsável pelo gerenciamento dos vínculos com unidades
    private final UsuarioUnidadeService usuarioUnidadeService;

    // realiza a injeção das dependências pelo construtor
    public UsuarioController(
            UsuarioService usuarioService,
            UsuarioUnidadeService usuarioUnidadeService) {

        this.usuarioService = usuarioService;
        this.usuarioUnidadeService = usuarioUnidadeService;
    }

    // disponibiliza o cadastro público de clientes
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Cadastrar cliente", description = "Acesso: Público.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recurso criado", useReturnTypeSchema = true),
        @ApiResponse(responseCode = "400", description = "Requisição inválida",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class))),
        @ApiResponse(responseCode = "409", description = "Conflito de regra de negócio ou restrição de dados",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO.class)))
    })
    @PostMapping("/cadastro")
    public ResponseEntity<UsuarioResponseDTO> cadastrarCliente(
            @Valid @RequestBody UsuarioCadastroRequestDTO dto) {

        // realiza o cadastro do cliente
        UsuarioResponseDTO resposta = usuarioService.cadastrarCliente(dto);

        // retorna HTTP 201 e impede o armazenamento da resposta em cache
        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(resposta);
    }

    // lista os usuários cadastrados no sistema
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Listar usuários", description = "Acesso: ADMIN.",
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
    public ResponseEntity<PaginaResponseDTO<UsuarioResponseDTO>> listarTodos(
            @Parameter(description = "Índice da página, iniciado em zero", example = "0")
            @RequestParam(defaultValue = "0") int pagina,
            @Parameter(description = "Quantidade de registros por página", example = "20")
            @RequestParam(defaultValue = "20") int tamanho) {

        // retorna a lista de usuários sem expor suas senhas
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(PaginaResponseDTO.fromPage(usuarioService.listarTodos(pagina, tamanho)));
    }

    // consulta um usuário pelo seu identificador
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Consultar usuário", description = "Acesso: ADMIN.",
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
    public ResponseEntity<UsuarioResponseDTO> buscarPorId(
            @Parameter(description = "Identificador: id", example = "1") @PathVariable Long id) {

        // retorna os dados do usuário encontrado
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(usuarioService.buscarPorId(id));
    }

    // disponibiliza o cadastro administrativo de funcionários
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Cadastrar funcionário", description = "Acesso: ADMIN.",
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
    @PostMapping("/funcionarios")
    public ResponseEntity<UsuarioResponseDTO> cadastrarFuncionario(
            @Valid @RequestBody FuncionarioCadastroRequestDTO dto) {

        // realiza o cadastro do funcionário
        UsuarioResponseDTO resposta =
                usuarioService.cadastrarFuncionario(dto);

        // define o endereço do recurso criado
        URI localizacao = URI.create(
                "/api/usuarios/" + resposta.id()
        );

        // retorna HTTP 201 com a localização do novo usuário
        return ResponseEntity.created(localizacao)
                .cacheControl(CacheControl.noStore())
                .body(resposta);
    }

    // lista os vínculos ativos e inativos de um usuário
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Listar vínculos com unidades", description = "Acesso: ADMIN.",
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
    @GetMapping("/{id}/unidades")
    public ResponseEntity<PaginaResponseDTO<UsuarioUnidadeResponseDTO>> listarVinculos(
            @Parameter(description = "Identificador: id", example = "1") @PathVariable Long id,
            @Parameter(description = "Índice da página, iniciado em zero", example = "0")
            @RequestParam(defaultValue = "0") int pagina,
            @Parameter(description = "Quantidade de registros por página", example = "20")
            @RequestParam(defaultValue = "20") int tamanho) {

        // retorna os vínculos associados ao usuário informado
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(PaginaResponseDTO.fromPage(usuarioUnidadeService.listarPorUsuario(id, pagina, tamanho)));
    }

    // estabelece ou reativa o vínculo de um funcionário com uma unidade
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Estabelecer ou reativar vínculo", description = "Acesso: ADMIN.",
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
    @PostMapping("/{id}/unidades")
    public ResponseEntity<UsuarioUnidadeResponseDTO> vincular(
            @Parameter(description = "Identificador: id", example = "1") @PathVariable Long id,
            @Valid @RequestBody UsuarioUnidadeRequestDTO dto) {

        // realiza a associação do funcionário com a unidade
        UsuarioUnidadeResponseDTO resposta =
                usuarioUnidadeService.vincular(id, dto);

        // retorna os dados do vínculo estabelecido ou reativado
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(resposta);
    }

    // desativa o vínculo entre um funcionário e uma unidade
    // documenta a operação, as permissões e as respostas HTTP
    @Operation(summary = "Desativar vínculo preservando histórico", description = "Acesso: ADMIN.",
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
    @DeleteMapping("/{id}/unidades/{unidadeId}")
    public ResponseEntity<UsuarioUnidadeResponseDTO> desvincular(
            @Parameter(description = "Identificador: id", example = "1") @PathVariable Long id,
            @Parameter(description = "Identificador: unidadeId", example = "1") @PathVariable Long unidadeId) {

        // desativa o vínculo preservando seu registro no banco
        UsuarioUnidadeResponseDTO resposta =
                usuarioUnidadeService.desvincular(id, unidadeId);

        // retorna os dados atualizados do vínculo
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(resposta);
    }
}
