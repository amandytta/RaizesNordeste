package br.com.raizesnordeste.raizesnordeste.service;

import br.com.raizesnordeste.raizesnordeste.repository.CategoriaRepository;
import br.com.raizesnordeste.raizesnordeste.repository.ProdutoRepository;
import br.com.raizesnordeste.raizesnordeste.dto.ProdutoRequestDTO;
import br.com.raizesnordeste.raizesnordeste.entity.Categoria;
import br.com.raizesnordeste.raizesnordeste.dto.ProdutoResponseDTO;
import br.com.raizesnordeste.raizesnordeste.entity.Produto;
import br.com.raizesnordeste.raizesnordeste.exception.DadosInvalidosException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.Optional;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// testa cadastro e consultas de produtos com repositórios simulados pelo Mockito. A extensão inicializa os mocks a cada teste
@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    // simula o repositório, sem executar consultas reais ao banco
    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    // instancia o serviço e injeta as dependências simuladas pelo Mockito
    @InjectMocks
    private ProdutoService produtoService;

    // método de preparação executado antes de cada teste; atualmente não realiza configuração adicional
    @BeforeEach
    void preparar() {
        // preparação dos testes
    }

    // teste 1: impede nomes duplicados dentro da mesma categoria
    @Test
    void deveImpedirCadastroDeProdutoDuplicado() {

        // arrange: preparar os dados do teste
        ProdutoRequestDTO dto = new ProdutoRequestDTO(
                1L,
                "Cuscuz nordestino",
                "Cuscuz de milho tradicional",
                null
        );

        // prepara uma entidade fictícia para representar os dados deste cenário
        Categoria categoria = new Categoria();

        // define o resultado que o repositório simulado deve retornar nesta consulta
        when(categoriaRepository.findById(1L))
                .thenReturn(Optional.of(categoria));

        // configura a resposta simulada da consulta de duplicidade
        when(produtoRepository.existsByNomeAndCategoriaId(
                "Cuscuz nordestino", 1L
        )).thenReturn(true);

        // act e assert: executar e verificar a exceção
        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> produtoService.cadastrar(dto)
        );

        // confere os dados ou a condição esperada para este cenário
        assertEquals(
                "Já existe um produto com este nome nesta categoria.",
                excecao.getMessage()
        );

        // verifica se o produto não foi salvo
        verify(produtoRepository, never()).save(any());
    }

    // teste 2: confirma o cadastro e a associação do produto à categoria correta
    @Test
    void deveCadastrarProdutoComSucesso() {

        // arrange: preparar os dados
        ProdutoRequestDTO dto = new ProdutoRequestDTO(
                1L,
                "Tapioca nordestina",
                "Tapioca tradicional recheada",
                null
        );

        Categoria categoria = new Categoria();

        when(categoriaRepository.findById(1L))
                .thenReturn(Optional.of(categoria));

        when(produtoRepository.existsByNomeAndCategoriaId(
                "Tapioca nordestina", 1L
        )).thenReturn(false);

        // simula a persistência retornando a entidade recebida, sem gravar no banco
        when(produtoRepository.save(any(Produto.class)))
                .thenAnswer(invocacao ->
                        invocacao.getArgument(0)
                );

        // act: executar o cadastro
        ProdutoResponseDTO resposta = produtoService.cadastrar(dto);

        assertNotNull(resposta);

        // confere os dados ou a condição esperada para este cenário
        assertEquals("Tapioca nordestina", resposta.nome());
        assertEquals(
                "Tapioca tradicional recheada",
                resposta.descricao()
        );
        assertTrue(resposta.ativo());

        // captura a entidade enviada ao repositório para conferir seus dados
        ArgumentCaptor<Produto> captor =
                ArgumentCaptor.forClass(Produto.class);

        // verifica a interação esperada com o repositório simulado
        verify(produtoRepository).save(captor.capture());

        Produto produtoSalvo = captor.getValue();

        assertEquals("Tapioca nordestina", produtoSalvo.getNome());
        assertEquals(categoria, produtoSalvo.getCategoria());
    }

    // teste 3: confirma os dados do produto e da categoria na consulta por ID
    @Test
    void deveBuscarProdutoPorIdComSucesso() {

        // arrange: preparar uma categoria
        Categoria categoria = new Categoria();

        // simular o ID da categoria
        org.springframework.test.util.ReflectionTestUtils.setField(
                categoria, "id", 1L
        );

        // preparar um produto existente
        Produto produto = new Produto();

        // define o identificador por reflexão, simulando o ID atribuído na persistência
        org.springframework.test.util.ReflectionTestUtils.setField(
                produto, "id", 10L
        );

        produto.setCategoria(categoria);
        produto.setNome("Baião de dois");
        produto.setDescricao("Prato típico nordestino");

        // simular a consulta ao Repository
        when(produtoRepository.findById(10L))
                .thenReturn(Optional.of(produto));

        // act: buscar o produto
        ProdutoResponseDTO resposta = produtoService.buscarPorId(10L);

        // assert: verificar os dados retornados
        assertNotNull(resposta);
        assertEquals(10L, resposta.id());
        assertEquals(1L, resposta.categoriaId());
        assertEquals("Baião de dois", resposta.nome());
        assertEquals("Prato típico nordestino", resposta.descricao());
        assertTrue(resposta.ativo());

        // confirmar que o Repository foi consultado
        verify(produtoRepository).findById(10L);
    }

    // teste 4: verifica a exceção esperada para um produto inexistente
    @Test
    void deveLancarExcecaoQuandoProdutoNaoExiste() {

        // arrange: simular um produto inexistente
        when(produtoRepository.findById(999L))
                .thenReturn(Optional.empty());

        // act e assert: verificar a exceção
        NoSuchElementException excecao = assertThrows(
                NoSuchElementException.class,
                () -> produtoService.buscarPorId(999L)
        );

        // confere os dados ou a condição esperada para este cenário
        assertEquals(
                "Produto não encontrado: 999",
                excecao.getMessage()
        );

        verify(produtoRepository).findById(999L);
    }

    // teste 5: confirma o mapeamento dos produtos e suas categorias na listagem
    @Test
    void deveListarProdutosCadastrados() {

        // arrange: preparar a categoria
        Categoria categoria = new Categoria();

        // define o identificador por reflexão, simulando o ID atribuído na persistência
        org.springframework.test.util.ReflectionTestUtils.setField(
                categoria, "id", 1L
        );

        // preparar o primeiro produto
        Produto produto1 = new Produto();

        org.springframework.test.util.ReflectionTestUtils.setField(
                produto1, "id", 1L
        );

        produto1.setCategoria(categoria);
        produto1.setNome("Cuscuz nordestino");
        produto1.setDescricao("Cuscuz de milho tradicional");

        // preparar o segundo produto
        Produto produto2 = new Produto();

        org.springframework.test.util.ReflectionTestUtils.setField(
                produto2, "id", 2L
        );

        produto2.setCategoria(categoria);
        produto2.setNome("Tapioca nordestina");
        produto2.setDescricao("Tapioca tradicional recheada");

        // simular os produtos encontrados
        when(produtoRepository.findAll(PageRequest.of(0, 20, Sort.by("id").ascending())))
                .thenReturn(new PageImpl<>(List.of(produto1, produto2), PageRequest.of(0, 20, Sort.by("id").ascending()), 2));

        Page<ProdutoResponseDTO> resposta =
                produtoService.listarTodos(0, 20);

        // assert: verificar os resultados
        assertNotNull(resposta);
        assertEquals(2, resposta.getNumberOfElements());
        assertEquals(2L, resposta.getTotalElements());
        assertEquals(1, resposta.getTotalPages());
        assertEquals(20, resposta.getSize());

        // confere os dados ou a condição esperada para este cenário
        assertEquals("Cuscuz nordestino", resposta.getContent().get(0).nome());
        assertEquals("Tapioca nordestina", resposta.getContent().get(1).nome());
        assertEquals(1L, resposta.getContent().get(0).categoriaId());
        assertEquals(1L, resposta.getContent().get(1).categoriaId());

        // confirmar a consulta ao Repository
        verify(produtoRepository).findAll(PageRequest.of(0, 20, Sort.by("id").ascending()));
    }

    // teste 6: confirma que a ausência de produtos resulta em uma lista vazia
    @Test
    void deveRetornarListaVaziaQuandoNaoExistemProdutos() {

        // arrange: simular um banco sem produtos
        when(produtoRepository.findAll(PageRequest.of(0, 20, Sort.by("id").ascending())))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 20, Sort.by("id").ascending()), 0));

        // act: executar a listagem
        Page<ProdutoResponseDTO> resposta =
                produtoService.listarTodos(0, 20);

        // assert: verificar o resultado
        assertNotNull(resposta);
        assertTrue(resposta.isEmpty());
        assertEquals(0, resposta.getNumberOfElements());

        verify(produtoRepository).findAll(PageRequest.of(0, 20, Sort.by("id").ascending()));
    }
    // rejeita parâmetros inválidos antes de consultar o banco de dados
    @Test
    void deveRejeitarPaginacaoInvalida() {
        assertThrows(DadosInvalidosException.class, () -> produtoService.listarTodos(-1, 20));
        assertThrows(DadosInvalidosException.class, () -> produtoService.listarTodos(0, 0));
        assertThrows(DadosInvalidosException.class, () -> produtoService.listarTodos(0, 101));
        verifyNoInteractions(produtoRepository);
    }
}
