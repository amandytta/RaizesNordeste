package br.com.raizesnordeste.raizesnordeste.exception;

import br.com.raizesnordeste.raizesnordeste.dto.ErroResponseDTO;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.http.CacheControl;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;


// centraliza o tratamento de exceções dos controllers REST
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NoSuchElementException.class)
    // converte a ausência de um recurso em HTTP 404
    public ResponseEntity<ErroResponseDTO> tratarNaoEncontrado(NoSuchElementException ex, HttpServletRequest request) {

        return criarResposta(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    // converte conflitos de regras de negócio em HTTP 409
    public ResponseEntity<ErroResponseDTO> tratarArgumentoInvalido(IllegalArgumentException ex, HttpServletRequest request) {

        return criarResposta(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    // agrupa mensagens de validação dos campos e retorna HTTP 400
    public ResponseEntity<ErroResponseDTO> tratarValidacao(MethodArgumentNotValidException ex, HttpServletRequest request) {

        // extrai os erros de campos, elimina duplicidades e reúne as mensagens
        String mensagem = ex.getBindingResult().getFieldErrors().stream().map(erro -> erro.getField() + ": " + erro.getDefaultMessage()).distinct().collect(Collectors.joining("; "));

        return criarResposta(HttpStatus.BAD_REQUEST, mensagem, request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    // retorna HTTP 409 sem expor detalhes internos do banco de dados
    public ResponseEntity<ErroResponseDTO> tratarIntegridade(DataIntegrityViolationException ex, HttpServletRequest request) {

        return criarResposta(HttpStatus.CONFLICT, "A operação viola uma restrição dos dados.", request);
    }

    // centraliza a montagem do corpo de erro com status, mensagem e caminho
    private ResponseEntity<ErroResponseDTO> criarResposta(HttpStatus status, String mensagem, HttpServletRequest request) {

        ErroResponseDTO erro = new ErroResponseDTO(LocalDateTime.now(), status.value(), status.getReasonPhrase(), mensagem, request.getRequestURI());

        // impede o armazenamento das respostas de erro em cache
        return ResponseEntity.status(status)
                .cacheControl(CacheControl.noStore())
                .body(erro);
    }

    // trata falhas de autenticação sem revelar informações sobre a conta
    @ExceptionHandler({BadCredentialsException.class, AccountStatusException.class, UsernameNotFoundException.class})
    public ResponseEntity<ErroResponseDTO> tratarFalhaAutenticacao(HttpServletRequest request) {

        // define o status HTTP 401 para credenciais invalidas
        HttpStatus status = HttpStatus.UNAUTHORIZED;

        // cria uma resposta de erro padronizada e segura
        ErroResponseDTO erro = new ErroResponseDTO(LocalDateTime.now(), status.value(), "Não autorizado", "Credenciais inválidas.", request.getRequestURI());

        // impede o armazenamento das respostas de erro em cache
        return ResponseEntity.status(status)
                .cacheControl(CacheControl.noStore())
                .body(erro);
    }

    // trata erros de validação identificados na camada de serviço
    // retorna HTTP 400 sem alterar o tratamento dos conflitos
    @ExceptionHandler(DadosInvalidosException.class)
    public ResponseEntity<ErroResponseDTO> tratarDadosInvalidos(DadosInvalidosException ex, HttpServletRequest request) {

        // monta a resposta seguindo o padrão de erros da API
        ErroResponseDTO erro = new ErroResponseDTO(LocalDateTime.now(), HttpStatus.BAD_REQUEST.value(), "Requisição inválida", ex.getMessage(), request.getRequestURI());

        // retorna HTTP 400 sem permitir armazenamento em cache
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .cacheControl(CacheControl.noStore())
                .body(erro);
    }

    // trata corpos JSON mal formados ou incompatíveis com o DTO
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponseDTO> tratarCorpoInvalido(HttpServletRequest request) {

        return criarResposta(HttpStatus.BAD_REQUEST, "O corpo da requisição está ausente ou possui formato inválido.", request);
    }

    // trata a ausência de parâmetros obrigatórios na requisição
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErroResponseDTO> tratarParametroAusente(MissingServletRequestParameterException ex, HttpServletRequest request) {

        return criarResposta(HttpStatus.BAD_REQUEST, "O parâmetro '" + ex.getParameterName() + "' é obrigatório.", request);
    }

    // trata parâmetros com tipos ou valores incompatíveis
    // inclui identificadores, números e valores de enumeração inválidos
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponseDTO> tratarTipoInvalido(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {

        return criarResposta(HttpStatus.BAD_REQUEST, "Valor inválido para o parâmetro '" + ex.getName() + "'.", request);
    }
}