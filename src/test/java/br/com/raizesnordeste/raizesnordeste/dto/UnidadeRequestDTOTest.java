package br.com.raizesnordeste.raizesnordeste.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

// valida as restrições do DTO com Jakarta Bean Validation, sem iniciar o Spring ou acessar o banco
class UnidadeRequestDTOTest {

    // teste 1: rejeita CNPJ com quantidade incorreta de dígitos
    @Test
    void naoDeveAceitarCnpjComQuantidadeIncorretaDeDigitos() {

        // prepara os dados de entrada utilizados pelo cenário de teste
        UnidadeRequestDTO dto = new UnidadeRequestDTO(
                "Raizes do Nordeste - Centro",
                "12345",
                "21999999999",
                "centro@raizes.local",
                "20040002",
                "Rua do Comercio",
                "100",
                "Loja 1",
                "Centro",
                "Rio de Janeiro",
                "RJ"
        );

        // cria a fábrica de validação e garante seu fechamento ao final do bloco
        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            // obtém o validador que interpreta as restrições declaradas no DTO
            Validator validator = factory.getValidator();

            // executa as validações e reúne as violações encontradas
            var violacoes = validator.validate(dto);

            // verifica a condição esperada sobre as violações retornadas
            assertTrue(
                    violacoes.stream().anyMatch(
                            violacao -> violacao
                                    .getPropertyPath()
                                    .toString()
                                    .equals("cnpj")
                    )
            );
        }
    }

    // teste 2: confirma violações nos campos nome e CNPJ quando os dados estão vazios
    @Test
    void naoDeveAceitarCamposObrigatoriosVazios() {

        // prepara os dados de entrada utilizados pelo cenário de teste
        UnidadeRequestDTO dto = new UnidadeRequestDTO(
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                ""
        );

        // cria a fábrica de validação e garante seu fechamento ao final do bloco
        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            // obtém o validador que interpreta as restrições declaradas no DTO
            Validator validator = factory.getValidator();

            // executa as validações e reúne as violações encontradas
            var violacoes = validator.validate(dto);

            // Vvrifica a condição esperada sobre as violações retornadas
            assertTrue(
                    violacoes.stream().anyMatch(
                            violacao -> violacao
                                    .getPropertyPath()
                                    .toString()
                                    .equals("nome")
                    )
            );

            assertTrue(
                    violacoes.stream().anyMatch(
                            violacao -> violacao
                                    .getPropertyPath()
                                    .toString()
                                    .equals("cnpj")
                    )
            );
        }
    }

    // teste 3: confirma que os dados fornecidos não produzem violações de validação
    @Test
    void deveAceitarUnidadeComDadosValidos() {

        // prepara os dados de entrada utilizados pelo cenário de teste
        UnidadeRequestDTO dto = new UnidadeRequestDTO(
                "Raizes do Nordeste - Centro",
                "12345678000195",
                "21999999999",
                "centro@raizes.local",
                "20040002",
                "Rua do Comercio",
                "100",
                "Loja 1",
                "Centro",
                "Rio de Janeiro",
                "RJ"
        );

        // cria a fábrica de validação e garante seu fechamento ao final do bloco
        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            // obtém o validador que interpreta as restrições declaradas no DTO
            Validator validator = factory.getValidator();

            // executa as validações e reúne as violações encontradas
            var violacoes = validator.validate(dto);

            // verifica a condição esperada sobre as violações retornadas
            assertTrue(violacoes.isEmpty());
        }
    }

    // teste 4: confirma que o e-mail informado não produz violação no campo email
    @Test
    void deveAceitarEmailComFormatoValido() {

        // prepara os dados de entrada utilizados pelo cenário de teste
        UnidadeRequestDTO dto = new UnidadeRequestDTO(
                "Raizes do Nordeste - Centro",
                "12345678000195",
                "21999999999",
                "contato@raizesnordeste.com.br",
                "20040002",
                "Rua do Comercio",
                "100",
                "Loja 1",
                "Centro",
                "Rio de Janeiro",
                "RJ"
        );

        // cria a fábrica de validação e garante seu fechamento ao final do bloco
        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            // obtém o validador que interpreta as restrições declaradas no DTO
            Validator validator = factory.getValidator();

            // executa as validações e reúne as violações encontradas
            var violacoes = validator.validate(dto);

            // verifica a condição esperada sobre as violações retornadas
            assertTrue(
                    violacoes.stream().noneMatch(
                            violacao -> violacao
                                    .getPropertyPath()
                                    .toString()
                                    .equals("email")
                    )
            );
        }
    }
}