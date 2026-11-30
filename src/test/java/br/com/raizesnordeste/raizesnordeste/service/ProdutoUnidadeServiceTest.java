package br.com.raizesnordeste.raizesnordeste.service;

import br.com.raizesnordeste.raizesnordeste.repository.ProdutoRepository;
import br.com.raizesnordeste.raizesnordeste.repository.ProdutoUnidadeRepository;
import br.com.raizesnordeste.raizesnordeste.repository.UnidadeRepository;
import br.com.raizesnordeste.raizesnordeste.dto.ProdutoUnidadeRequestDTO;
import br.com.raizesnordeste.raizesnordeste.dto.ProdutoUnidadeResponseDTO;
import br.com.raizesnordeste.raizesnordeste.entity.Produto;
import br.com.raizesnordeste.raizesnordeste.entity.ProdutoUnidade;
import br.com.raizesnordeste.raizesnordeste.entity.Unidade;
import br.com.raizesnordeste.raizesnordeste.exception.DadosInvalidosException;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

import java.util.List;
import java.util.Optional;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;


// testa a associação de produtos às unidades, incluindo preço, estoque inicial, disponibilidade e cardápio. A extensão inicializa os mocks a cada teste
@ExtendWith(MockitoExtension.class)
class ProdutoUnidadeServiceTest {

    // teste 1: confirma a associação válida, com preço informado e estoque inicial zero
    @Test
    void deveCadastrarProdutoUnidadeComSucesso() {

        // prepara uma entidade fictícia para representar os dados deste cenário
        Produto produto = new Produto();
        // define o identificador por reflexão, simulando o ID atribuído na persistência
        ReflectionTestUtils.setField(produto, "id", 1L);
        produto.setNome("Cuscuz nordestino");
        produto.setAtivo(true);

        Unidade unidade = new Unidade();
        ReflectionTestUtils.setField(unidade, "id", 1L);
        unidade.setNome("Raizes do Nordeste - Centro");
        unidade.setAtiva(true);

        // prepara os dados de entrada utilizados pelo cenário de teste
        ProdutoUnidadeRequestDTO dto =
                new ProdutoUnidadeRequestDTO(
                        1L,
                        1L,
                        new BigDecimal("12.90"),
                        true
                );

        // define o resultado que o repositório simulado deve retornar nesta consulta
        when(produtoRepository.findById(1L))
                .thenReturn(Optional.of(produto));

        when(unidadeRepository.findById(1L))
                .thenReturn(Optional.of(unidade));

        when(produtoUnidadeRepository
                .existsByProdutoIdAndUnidadeId(1L, 1L))
                .thenReturn(false);

        // simula a persistência retornando a entidade recebida, sem gravar no banco
        when(produtoUnidadeRepository.save(any(ProdutoUnidade.class)))
                .thenAnswer(invocation -> {
                    ProdutoUnidade associacao = invocation.getArgument(0);
                    ReflectionTestUtils.setField(associacao, "id", 1L);
                    return associacao;
                });

        // executa o método real do serviço com as dependências simuladas
        ProdutoUnidadeResponseDTO resposta =
                produtoUnidadeService.cadastrar(dto);

        // confere os dados ou a condição esperada para este cenário
        assertNotNull(resposta);
        assertEquals(1L, resposta.id());
        assertEquals(1L, resposta.produtoId());
        assertEquals("Cuscuz nordestino", resposta.produtoNome());
        assertEquals(1L, resposta.unidadeId());
        assertEquals("Raizes do Nordeste - Centro", resposta.unidadeNome());
        assertEquals(new BigDecimal("12.90"), resposta.preco());
        assertEquals(0, resposta.estoque());
        assertTrue(resposta.disponivel());

        // verifica a interação esperada com o repositório simulado
        verify(produtoUnidadeRepository, times(1))
                .save(any(ProdutoUnidade.class));
    }

    // simula o repositório, sem executar consultas reais ao banco
    @Mock
    private ProdutoUnidadeRepository produtoUnidadeRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private UnidadeRepository unidadeRepository;

    // instancia o serviço e injeta as dependências simuladas pelo Mockito
    @InjectMocks
    private ProdutoUnidadeService produtoUnidadeService;

    // teste 2: impede a repetição da mesma associação entre produto e unidade
    @Test
    void deveImpedirCadastroDeAssociacaoDuplicada() {

        // prepara uma entidade fictícia para representar os dados deste cenário
        Produto produto = new Produto();
        // define o identificador por reflexão, simulando o ID atribuído na persistência
        ReflectionTestUtils.setField(produto, "id", 1L);
        produto.setAtivo(true);

        Unidade unidade = new Unidade();
        ReflectionTestUtils.setField(unidade, "id", 1L);
        unidade.setAtiva(true);

        // prepara os dados de entrada utilizados pelo cenário de teste
        ProdutoUnidadeRequestDTO dto =
                new ProdutoUnidadeRequestDTO(
                        1L,
                        1L,
                        new BigDecimal("12.90"),
                        true
                );

        // define o resultado que o repositório simulado deve retornar nesta consulta
        when(produtoRepository.findById(1L))
                .thenReturn(Optional.of(produto));

        when(unidadeRepository.findById(1L))
                .thenReturn(Optional.of(unidade));

        when(produtoUnidadeRepository
                .existsByProdutoIdAndUnidadeId(1L, 1L))
                .thenReturn(true);

        // executa o serviço e exige que a exceção esperada seja lançada
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> produtoUnidadeService.cadastrar(dto)
        );

        // confere os dados ou a condição esperada para este cenário
        assertEquals(
                "Este produto já está cadastrado nesta unidade.",
                exception.getMessage()
        );

        // confirma que nenhuma gravação foi solicitada
        verify(produtoUnidadeRepository, never())
                .save(any(ProdutoUnidade.class));
    }

    // teste 3: interrompe o cadastro quando o produto não existe, sem consultar a unidade
    @Test
    void deveImpedirCadastroComProdutoInexistente() {

        // prepara os dados de entrada utilizados pelo cenário de teste
        ProdutoUnidadeRequestDTO dto =
                new ProdutoUnidadeRequestDTO(
                        99999L,
                        1L,
                        new BigDecimal("12.90"),
                        true
                );

        // define o resultado que o repositório simulado deve retornar nesta consulta
        when(produtoRepository.findById(99999L))
                .thenReturn(Optional.empty());

        // executa o serviço e exige que a exceção esperada seja lançada
        NoSuchElementException exception = assertThrows(
                NoSuchElementException.class,
                () -> produtoUnidadeService.cadastrar(dto)
        );

        // confere os dados ou a condição esperada para este cenário
        assertEquals(
                "Produto não encontrado: 99999",
                exception.getMessage()
        );

        // confirma que o fluxo foi interrompido antes de acessar este repositório
        verifyNoInteractions(unidadeRepository);

        // confirma que nenhuma gravação foi solicitada
        verify(produtoUnidadeRepository, never())
                .save(any(ProdutoUnidade.class));
    }

    // teste 4: interrompe o cadastro quando a unidade não existe
    @Test
    void deveImpedirCadastroComUnidadeInexistente() {

        // prepara uma entidade fictícia para representar os dados deste cenário
        Produto produto = new Produto();
        // define o identificador por reflexão, simulando o ID atribuído na persistência
        ReflectionTestUtils.setField(produto, "id", 1L);
        produto.setAtivo(true);

        // prepara os dados de entrada utilizados pelo cenário de teste
        ProdutoUnidadeRequestDTO dto =
                new ProdutoUnidadeRequestDTO(
                        1L,
                        99999L,
                        new BigDecimal("12.90"),
                        true
                );

        // define o resultado que o repositório simulado deve retornar nesta consulta
        when(produtoRepository.findById(1L))
                .thenReturn(Optional.of(produto));

        when(unidadeRepository.findById(99999L))
                .thenReturn(Optional.empty());

        // executa o serviço e exige que a exceção esperada seja lançada
        NoSuchElementException exception = assertThrows(
                NoSuchElementException.class,
                () -> produtoUnidadeService.cadastrar(dto)
        );

        // confere os dados ou a condição esperada para este cenário
        assertEquals(
                "Unidade não encontrada: 99999",
                exception.getMessage()
        );

        // confirma que o fluxo foi interrompido antes de acessar este repositório
        verifyNoInteractions(produtoUnidadeRepository);
    }

    // teste 5: impede a associação de produto inativo
    @Test
    void deveImpedirCadastroComProdutoInativo() {

        // prepara uma entidade fictícia para representar os dados deste cenário
        Produto produto = new Produto();
        // define o identificador por reflexão, simulando o ID atribuído na persistência
        ReflectionTestUtils.setField(produto, "id", 1L);
        produto.setAtivo(false);

        Unidade unidade = new Unidade();
        ReflectionTestUtils.setField(unidade, "id", 1L);
        unidade.setAtiva(true);

        // prepara os dados de entrada utilizados pelo cenário de teste
        ProdutoUnidadeRequestDTO dto =
                new ProdutoUnidadeRequestDTO(
                        1L,
                        1L,
                        new BigDecimal("12.90"),
                        true
                );

        // define o resultado que o repositório simulado deve retornar nesta consulta
        when(produtoRepository.findById(1L))
                .thenReturn(Optional.of(produto));

        when(unidadeRepository.findById(1L))
                .thenReturn(Optional.of(unidade));

        // executa o serviço e exige que a exceção esperada seja lançada
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> produtoUnidadeService.cadastrar(dto)
        );

        // confere os dados ou a condição esperada para este cenário
        assertEquals(
                "Não é possível associar um produto inativo.",
                exception.getMessage()
        );

        // confirma que o fluxo foi interrompido antes de acessar este repositório
        verifyNoInteractions(produtoUnidadeRepository);
    }

    // teste 6: impede a associação a uma unidade inativa
    @Test
    void deveImpedirCadastroComUnidadeInativa() {

        // prepara uma entidade fictícia para representar os dados deste cenário.
        Produto produto = new Produto();
        // define o identificador por reflexão, simulando o ID atribuído na persistência
        ReflectionTestUtils.setField(produto, "id", 1L);
        produto.setAtivo(true);

        Unidade unidade = new Unidade();
        ReflectionTestUtils.setField(unidade, "id", 1L);
        unidade.setAtiva(false);

        // prepara os dados de entrada utilizados pelo cenário de teste
        ProdutoUnidadeRequestDTO dto =
                new ProdutoUnidadeRequestDTO(
                        1L,
                        1L,
                        new BigDecimal("12.90"),
                        true
                );

        // define o resultado que o repositório simulado deve retornar nesta consulta
        when(produtoRepository.findById(1L))
                .thenReturn(Optional.of(produto));

        when(unidadeRepository.findById(1L))
                .thenReturn(Optional.of(unidade));

        // executa o serviço e exige que a exceção esperada seja lançada
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> produtoUnidadeService.cadastrar(dto)
        );

        // confere os dados ou a condição esperada para este cenário
        assertEquals(
                "Não é possível associar produtos a uma unidade inativa.",
                exception.getMessage()
        );

        // confirma que o fluxo foi interrompido antes de acessar este repositório
        verifyNoInteractions(produtoUnidadeRepository);
    }

    // teste 7: confirma os dados comerciais retornados na listagem de associações
    @Test
    void deveListarTodasAsAssociacoes() {

        // prepara uma entidade fictícia para representar os dados deste cenário
        Produto produto = new Produto();
        // define o identificador por reflexão, simulando o ID atribuído na persistência
        ReflectionTestUtils.setField(produto, "id", 1L);
        produto.setNome("Cuscuz nordestino");

        Unidade unidade = new Unidade();
        ReflectionTestUtils.setField(unidade, "id", 1L);
        unidade.setNome("Raizes do Nordeste - Centro");

        ProdutoUnidade associacao = new ProdutoUnidade();
        ReflectionTestUtils.setField(associacao, "id", 1L);
        associacao.setProduto(produto);
        associacao.setUnidade(unidade);
        associacao.setPreco(new BigDecimal("12.90"));
        associacao.setEstoque(10);
        associacao.setDisponivel(true);

        // define o resultado que o repositório simulado deve retornar nesta consulta
        when(produtoUnidadeRepository.findAll(PageRequest.of(0, 20, Sort.by("id").ascending())))
                .thenReturn(new PageImpl<>(List.of(associacao), PageRequest.of(0, 20, Sort.by("id").ascending()), 1));

        // executa o método real do serviço com as dependências simuladas
        Page<ProdutoUnidadeResponseDTO> resposta =
                produtoUnidadeService.listarTodos(0, 20);

        // confere os dados ou a condição esperada para este cenário
        assertNotNull(resposta);
        assertEquals(1, resposta.getNumberOfElements());
        assertEquals(1L, resposta.getContent().get(0).id());
        assertEquals("Cuscuz nordestino", resposta.getContent().get(0).produtoNome());
        assertEquals("Raizes do Nordeste - Centro", resposta.getContent().get(0).unidadeNome());
        assertEquals(new BigDecimal("12.90"), resposta.getContent().get(0).preco());
        assertEquals(10, resposta.getContent().get(0).estoque());
        assertTrue(resposta.getContent().get(0).disponivel());

        // verifica a interação esperada com o repositório simulado
        verify(produtoUnidadeRepository, times(1)).findAll(PageRequest.of(0, 20, Sort.by("id").ascending()));
    }

    // teste 8: confirma que o serviço delega o filtro de produtos ativos ao repositório
    @Test
    void deveConsultarCardapioComFiltroDeProdutosAtivos() {

        // prepara uma entidade fictícia para representar os dados deste cenário
        Unidade unidade = new Unidade();
        // define o identificador por reflexão, simulando o ID atribuído na persistência
        ReflectionTestUtils.setField(unidade, "id", 1L);
        unidade.setNome("Raizes do Nordeste - Centro");
        unidade.setAtiva(true);

        Produto produtoAtivo = new Produto();
        ReflectionTestUtils.setField(produtoAtivo, "id", 1L);
        produtoAtivo.setNome("Cuscuz nordestino");
        produtoAtivo.setAtivo(true);

        // prepara uma entidade fictícia para representar os dados deste cenário
        ProdutoUnidade associacaoAtiva = new ProdutoUnidade();
        ReflectionTestUtils.setField(associacaoAtiva, "id", 1L);
        associacaoAtiva.setProduto(produtoAtivo);
        associacaoAtiva.setUnidade(unidade);
        associacaoAtiva.setPreco(new BigDecimal("12.90"));
        associacaoAtiva.setEstoque(10);
        associacaoAtiva.setDisponivel(true);

        // define o resultado que o repositório simulado deve retornar nesta consulta
        when(unidadeRepository.findById(1L))
                .thenReturn(Optional.of(unidade));

        when(produtoUnidadeRepository
                .findByUnidadeIdAndDisponivelTrueAndProdutoAtivoTrue(1L, PageRequest.of(0, 20, Sort.by("id").ascending())))
                .thenReturn(new PageImpl<>(List.of(associacaoAtiva), PageRequest.of(0, 20, Sort.by("id").ascending()), 1));

        // executa o método real do serviço com as dependências simuladas
        Page<ProdutoUnidadeResponseDTO> resposta =
                produtoUnidadeService.listarCardapioPorUnidade(1L, 0, 20);

        // confere os dados ou a condição esperada para este cenário
        assertNotNull(resposta);
        assertEquals(1, resposta.getNumberOfElements());
        assertEquals(1L, resposta.getContent().get(0).produtoId());
        assertEquals("Cuscuz nordestino", resposta.getContent().get(0).produtoNome());
        assertEquals(1L, resposta.getContent().get(0).unidadeId());
        assertTrue(resposta.getContent().get(0).disponivel());

        // verifica a interação esperada com o repositório simulado
        verify(unidadeRepository, times(1)).findById(1L);
        verify(produtoUnidadeRepository, times(1))
                .findByUnidadeIdAndDisponivelTrueAndProdutoAtivoTrue(1L, PageRequest.of(0, 20, Sort.by("id").ascending()));
    }
    // rejeita parâmetros inválidos antes de consultar o banco de dados
    @Test
    void deveRejeitarPaginacaoInvalida() {
        assertThrows(DadosInvalidosException.class, () -> produtoUnidadeService.listarTodos(-1, 20));
        assertThrows(DadosInvalidosException.class, () -> produtoUnidadeService.listarTodos(0, 0));
        assertThrows(DadosInvalidosException.class, () -> produtoUnidadeService.listarTodos(0, 101));
        verifyNoInteractions(produtoUnidadeRepository);
    }
}
