package br.com.raizesnordeste.raizesnordeste.controller;

import br.com.raizesnordeste.raizesnordeste.dto.FidelidadeResponseDTO;
import br.com.raizesnordeste.raizesnordeste.dto.MovimentacaoFidelidadeResponseDTO;
import br.com.raizesnordeste.raizesnordeste.service.FidelidadeService;
import br.com.raizesnordeste.raizesnordeste.dto.PaginaResponseDTO;

import org.springframework.data.domain.Page;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


// disponibiliza os endpoints do programa de fidelidade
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
    @GetMapping("/meu-saldo")
    public ResponseEntity<FidelidadeResponseDTO> consultarSaldo(
            Authentication authentication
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
    @GetMapping("/meu-historico")
    public ResponseEntity<PaginaResponseDTO<MovimentacaoFidelidadeResponseDTO>> listarHistorico(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanho,
            Authentication authentication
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
    @PostMapping("/resgates")
    public ResponseEntity<MovimentacaoFidelidadeResponseDTO> resgatar(
            Authentication authentication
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