package br.com.raizesnordeste.raizesnordeste.service;

import br.com.raizesnordeste.raizesnordeste.dto.CategoriaRequestDTO;
import br.com.raizesnordeste.raizesnordeste.repository.CategoriaRepository;
import br.com.raizesnordeste.raizesnordeste.entity.Categoria;
import br.com.raizesnordeste.raizesnordeste.exception.DadosInvalidosException;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.mockito.Mockito;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// testa as regras de cadastro e consulta de categorias isolando o serviço do banco de dados
class CategoriaServiceTest {

    private CategoriaRepository categoriaRepository;
    private CategoriaService categoriaService;

    // executa a preparação antes de cada teste, mantendo os cenários independentes
    @BeforeEach
    void preparar() {
        categoriaRepository = Mockito.mock(CategoriaRepository.class);
        categoriaService = new CategoriaService(categoriaRepository);
    }

    // teste 1: impede o cadastro quando o nome já existe
    @Test
    void naoDeveCadastrarCategoriaComNomeDuplicado() {

        // prepara os dados de entrada utilizados pelo cenário de teste
        CategoriaRequestDTO dto = new CategoriaRequestDTO(
                "Pratos típicos",
                "Pratos tradicionais da culinária nordestina"
        );

        // configura a resposta simulada da consulta de duplicidade
        when(categoriaRepository.existsByNome(dto.nome()))
                .thenReturn(true);

        // executa o serviço e exige que a exceção esperada seja lançada
        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> categoriaService.cadastrar(dto)
        );

        // confere os dados ou a condição esperada para este cenário
        assertEquals(
                "Já existe uma categoria cadastrada com este nome.",
                excecao.getMessage()
        );

        // confirma que nenhuma gravação foi solicitada
        verify(categoriaRepository, never()).save(any());
    }

    // teste 2: permite cadastrar uma categoria com nome disponível e confirma os dados retornados
    @Test
    void deveCadastrarCategoriaComNomeDisponivel() {

        // prepara os dados de entrada utilizados pelo cenário de teste
        CategoriaRequestDTO dto = new CategoriaRequestDTO(
                "Sobremesas",
                "Doces e sobremesas tradicionais do Nordeste"
        );

        // configura a resposta simulada da consulta de duplicidade
        when(categoriaRepository.existsByNome(dto.nome()))
                .thenReturn(false);

        // simula a persistência retornando a entidade recebida, sem gravar no banco
        when(categoriaRepository.save(any(Categoria.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        // executa o método real do serviço com as dependências simuladas
        var resposta = categoriaService.cadastrar(dto);

        // confere os dados ou a condição esperada para este cenário
        assertEquals("Sobremesas", resposta.nome());

        assertEquals(
                "Doces e sobremesas tradicionais do Nordeste",
                resposta.descricao()
        );

        assertEquals(true, resposta.ativa());

        // verifica a interação esperada com o repositório simulado
        verify(categoriaRepository).existsByNome("Sobremesas");
        verify(categoriaRepository).save(any(Categoria.class));
    }

    // teste 3: confirma a conversão da categoria encontrada em resposta
    @Test
    void deveBuscarCategoriaPorId() {

        // prepara uma entidade fictícia para representar os dados deste cenário
        Categoria categoria = new Categoria();
        categoria.setNome("Bebidas");
        categoria.setDescricao("Bebidas tradicionais do Nordeste");
        categoria.setAtiva(true);

        // define o resultado que o repositório simulado deve retornar nesta consulta
        when(categoriaRepository.findById(1L))
                .thenReturn(Optional.of(categoria));

        // executa o método real do serviço com as dependências simuladas
        var resposta = categoriaService.buscarPorId(1L);

        // confere os dados ou a condição esperada para este cenário
        assertEquals("Bebidas", resposta.nome());

        assertEquals(
                "Bebidas tradicionais do Nordeste",
                resposta.descricao()
        );

        assertTrue(resposta.ativa());

        // verifica a interação esperada com o repositório simulado
        verify(categoriaRepository).findById(1L);
    }

    // teste 4: verifica a exceção e a mensagem quando o ID não existe
    @Test
    void deveLancarExcecaoQuandoCategoriaNaoExiste() {

        // define o resultado que o repositório simulado deve retornar nesta consulta
        when(categoriaRepository.findById(999L))
                .thenReturn(Optional.empty());

        // executa o serviço e exige que a exceção esperada seja lançada
        NoSuchElementException excecao = assertThrows(
                NoSuchElementException.class,
                () -> categoriaService.buscarPorId(999L)
        );

        // confere os dados ou a condição esperada para este cenário
        assertEquals(
                "Categoria não encontrada: 999",
                excecao.getMessage()
        );

        // verifica a interação esperada com o repositório simulado
        verify(categoriaRepository).findById(999L);
    }

    // teste 5: confirma a listagem e a ordem dos dados fornecidos pelo mock
    @Test
    void deveListarTodasAsCategorias() {

        // prepara uma entidade fictícia para representar os dados deste cenário
        Categoria categoria1 = new Categoria();
        categoria1.setNome("Pratos típicos");
        categoria1.setDescricao("Pratos tradicionais do Nordeste");
        categoria1.setAtiva(true);

        Categoria categoria2 = new Categoria();
        categoria2.setNome("Sobremesas");
        categoria2.setDescricao("Doces tradicionais do Nordeste");
        categoria2.setAtiva(true);

        // define o resultado que o repositório simulado deve retornar nesta consulta
        when(categoriaRepository.findAll(PageRequest.of(0, 20, Sort.by("id").ascending())))
                .thenReturn(new PageImpl<>(List.of(categoria1, categoria2), PageRequest.of(0, 20, Sort.by("id").ascending()), 2));

        // executa o método real do serviço com as dependências simuladas.
        var resposta = categoriaService.listarTodas(0, 20);

        // confere os dados ou a condição esperada para este cenário
        assertEquals(2, resposta.getNumberOfElements());
        assertEquals(2L, resposta.getTotalElements());
        assertEquals(1, resposta.getTotalPages());
        assertEquals(20, resposta.getSize());

        assertEquals("Pratos típicos", resposta.getContent().get(0).nome());
        assertEquals("Sobremesas", resposta.getContent().get(1).nome());

        // verifica a interação esperada com o repositório simulado
        verify(categoriaRepository).findAll(PageRequest.of(0, 20, Sort.by("id").ascending()));
    }

    // teste 6: garante uma lista vazia, e não nula, quando não há categorias
    @Test
    void deveRetornarListaVaziaQuandoNaoExistemCategorias() {

        // define o resultado que o repositório simulado deve retornar nesta consulta
        when(categoriaRepository.findAll(PageRequest.of(0, 20, Sort.by("id").ascending())))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 20, Sort.by("id").ascending()), 0));

        // executa o método real do serviço com as dependências simuladas
        var resposta = categoriaService.listarTodas(0, 20);

        // confere os dados ou a condição esperada para este cenário
        assertNotNull(resposta);

        assertTrue(resposta.isEmpty());

        // verifica a interação esperada com o repositório simulado
        verify(categoriaRepository).findAll(PageRequest.of(0, 20, Sort.by("id").ascending()));
    }
    // rejeita parâmetros inválidos antes de consultar o banco de dados
    @Test
    void deveRejeitarPaginacaoInvalida() {
        assertThrows(DadosInvalidosException.class, () -> categoriaService.listarTodas(-1, 20));
        assertThrows(DadosInvalidosException.class, () -> categoriaService.listarTodas(0, 0));
        assertThrows(DadosInvalidosException.class, () -> categoriaService.listarTodas(0, 101));
        verifyNoInteractions(categoriaRepository);
    }
}
