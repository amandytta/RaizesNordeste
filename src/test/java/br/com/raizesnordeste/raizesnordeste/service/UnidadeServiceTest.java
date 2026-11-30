package br.com.raizesnordeste.raizesnordeste.service;

import br.com.raizesnordeste.raizesnordeste.dto.UnidadeRequestDTO;
import br.com.raizesnordeste.raizesnordeste.repository.UnidadeRepository;
import br.com.raizesnordeste.raizesnordeste.exception.DadosInvalidosException;
import br.com.raizesnordeste.raizesnordeste.entity.Unidade;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.Optional;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;


// testa as regras de cadastro e consulta de unidades sem acessar o banco de dados
class UnidadeServiceTest {

    private UnidadeRepository unidadeRepository;
    private UnidadeService unidadeService;

    // executa a preparação antes de cada teste, mantendo os cenários independentes
    @BeforeEach
    void preparar() {
        unidadeRepository = Mockito.mock(UnidadeRepository.class);
        unidadeService = new UnidadeService(unidadeRepository);
    }

    // teste 1: impede o cadastro de uma unidade com CNPJ já utilizado
    @Test
    void naoDeveCadastrarUnidadeComCnpjDuplicado() {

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

        // configura a resposta simulada da consulta de duplicidade
        when(unidadeRepository.existsByCnpj(dto.cnpj()))
                .thenReturn(true);

        // executa o serviço e exige que a exceção esperada seja lançada
        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> unidadeService.cadastrar(dto)
        );

        // confere os dados ou a condição esperada para este cenário
        assertEquals(
                "Já existe uma unidade cadastrada com este CNPJ.",
                excecao.getMessage()
        );

        // confirma que nenhuma gravação foi solicitada
        verify(unidadeRepository, never()).save(any());
    }

    // teste 2: confirma o cadastro quando o CNPJ está disponível
    @Test
    void deveCadastrarUnidadeComCnpjDisponivel() {

        // prepara os dados de entrada utilizados pelo cenário de teste
        UnidadeRequestDTO dto = new UnidadeRequestDTO(
                "Raizes do Nordeste - Copacabana",
                "98765432000110",
                "21988888888",
                "copacabana@raizes.local",
                "22050002",
                "Avenida Atlantica",
                "500",
                "Loja 2",
                "Copacabana",
                "Rio de Janeiro",
                "RJ"
        );

        // configura a resposta simulada da consulta de duplicidade
        when(unidadeRepository.existsByCnpj(dto.cnpj()))
                .thenReturn(false);

        // simula a persistência retornando a entidade recebida, sem gravar no banco
        when(unidadeRepository.save(any(Unidade.class)))
                .thenAnswer(invocacao -> {
                    Unidade unidade = invocacao.getArgument(0);
                    return unidade;
                });

        // executa o método real do serviço com as dependências simuladas
        var resposta = unidadeService.cadastrar(dto);

        // confere os dados ou a condição esperada para este cenário
        assertEquals(
                "Raizes do Nordeste - Copacabana",
                resposta.nome()
        );

        assertEquals(
                "98765432000110",
                resposta.cnpj()
        );

        // verifica a interação esperada com o repositório simulado
        verify(unidadeRepository).save(any(Unidade.class));
    }

    // teste 3: confirma os dados retornados ao consultar uma unidade existente
    @Test
    void deveBuscarUnidadePorIdQuandoExistir() {

        // prepara uma entidade fictícia para representar os dados deste cenário
        Unidade unidade = new Unidade();

        unidade.setNome("Raizes do Nordeste - Centro");
        unidade.setCnpj("12345678000195");
        unidade.setCidade("Rio de Janeiro");
        unidade.setEstado("RJ");

        // define o resultado que o repositório simulado deve retornar nesta consulta
        when(unidadeRepository.findById(1L))
                .thenReturn(Optional.of(unidade));

        // executa o método real do serviço com as dependências simuladas
        var resposta = unidadeService.buscarPorId(1L);

        // confere os dados ou a condição esperada para este cenário
        assertEquals(
                "Raizes do Nordeste - Centro",
                resposta.nome()
        );

        assertEquals(
                "12345678000195",
                resposta.cnpj()
        );

        assertEquals(
                "Rio de Janeiro",
                resposta.cidade()
        );

        // verifica a interação esperada com o repositório simulado
        verify(unidadeRepository).findById(1L);
    }

    // teste 4: verifica a exceção e a mensagem para um ID inexistente.
    @Test
    void naoDeveBuscarUnidadeQuandoIdNaoExistir() {

        // define o resultado que o repositório simulado deve retornar nesta consulta
        when(unidadeRepository.findById(999L))
                .thenReturn(Optional.empty());

        // executa o serviço e exige que a exceção esperada seja lançada
        NoSuchElementException excecao = assertThrows(
                NoSuchElementException.class,
                () -> unidadeService.buscarPorId(999L)
        );

        // confere os dados ou a condição esperada para este cenário
        assertEquals(
                "Unidade não encontrada: 999",
                excecao.getMessage()
        );

        // verifica a interação esperada com o repositório simulado
        verify(unidadeRepository).findById(999L);
    }

    // teste 5: confirma a listagem das unidades fornecidas pelo repositório simulado
    @Test
    void deveListarTodasAsUnidadesCadastradas() {

        // prepara uma entidade fictícia para representar os dados deste cenário
        Unidade unidade1 = new Unidade();
        unidade1.setNome("Raizes do Nordeste - Centro");
        unidade1.setCnpj("12345678000195");
        unidade1.setCidade("Rio de Janeiro");
        unidade1.setEstado("RJ");

        Unidade unidade2 = new Unidade();
        unidade2.setNome("Raizes do Nordeste - Copacabana");
        unidade2.setCnpj("98765432000110");
        unidade2.setCidade("Rio de Janeiro");
        unidade2.setEstado("RJ");

        // define o resultado que o repositório simulado deve retornar nesta consulta
        when(unidadeRepository.findAll(PageRequest.of(0, 20, Sort.by("id").ascending())))
                .thenReturn(new PageImpl<>(List.of(unidade1, unidade2), PageRequest.of(0, 20, Sort.by("id").ascending()), 2));

        // executa o método real do serviço com as dependências simuladas
        var resposta = unidadeService.listarTodas(0, 20);

        // confere os dados ou a condição esperada para este cenário
        assertEquals(2, resposta.getNumberOfElements());
        assertEquals(2L, resposta.getTotalElements());
        assertEquals(1, resposta.getTotalPages());
        assertEquals(20, resposta.getSize());

        assertEquals(
                "Raizes do Nordeste - Centro",
                resposta.getContent().get(0).nome()
        );

        assertEquals(
                "Raizes do Nordeste - Copacabana",
                resposta.getContent().get(1).nome()
        );

        // verifica a interação esperada com o repositório simulado
        verify(unidadeRepository).findAll(PageRequest.of(0, 20, Sort.by("id").ascending()));
    }

    // teste 6: confirma que a listagem fica vazia quando não existem unidades
    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremUnidades() {

        // define o resultado que o repositório simulado deve retornar nesta consulta
        when(unidadeRepository.findAll(PageRequest.of(0, 20, Sort.by("id").ascending())))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 20, Sort.by("id").ascending()), 0));

        // executa o método real do serviço com as dependências simuladas
        var resposta = unidadeService.listarTodas(0, 20);

        // confere os dados ou a condição esperada para este cenário
        assertEquals(0, resposta.getNumberOfElements());

        // verifica a interação esperada com o repositório simulado
        verify(unidadeRepository).findAll(PageRequest.of(0, 20, Sort.by("id").ascending()));
    }
    // rejeita parâmetros inválidos antes de consultar o banco de dados
    @Test
    void deveRejeitarPaginacaoInvalida() {
        assertThrows(DadosInvalidosException.class, () -> unidadeService.listarTodas(-1, 20));
        assertThrows(DadosInvalidosException.class, () -> unidadeService.listarTodas(0, 0));
        assertThrows(DadosInvalidosException.class, () -> unidadeService.listarTodas(0, 101));
        verifyNoInteractions(unidadeRepository);
    }
}
