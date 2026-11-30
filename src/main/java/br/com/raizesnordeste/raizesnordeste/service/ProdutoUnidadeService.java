package br.com.raizesnordeste.raizesnordeste.service;

import br.com.raizesnordeste.raizesnordeste.dto.ProdutoUnidadeRequestDTO;
import br.com.raizesnordeste.raizesnordeste.dto.ProdutoUnidadeResponseDTO;
import br.com.raizesnordeste.raizesnordeste.entity.Produto;
import br.com.raizesnordeste.raizesnordeste.entity.Unidade;
import br.com.raizesnordeste.raizesnordeste.entity.ProdutoUnidade;
import br.com.raizesnordeste.raizesnordeste.repository.ProdutoRepository;
import br.com.raizesnordeste.raizesnordeste.repository.UnidadeRepository;
import br.com.raizesnordeste.raizesnordeste.repository.ProdutoUnidadeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

// componente Spring responsável pelas operações de ProdutoUnidade e pela aplicação das regras de negócio
@Service
public class ProdutoUnidadeService {

    private final ProdutoUnidadeRepository produtoUnidadeRepository;
    private final ProdutoRepository produtoRepository;
    private final UnidadeRepository unidadeRepository;

    // construtor utilizado para receber as dependências pelo Spring
    public ProdutoUnidadeService(
            ProdutoUnidadeRepository produtoUnidadeRepository,
            ProdutoRepository produtoRepository,
            UnidadeRepository unidadeRepository
    ) {
        this.produtoUnidadeRepository = produtoUnidadeRepository;
        this.produtoRepository = produtoRepository;
        this.unidadeRepository = unidadeRepository;
    }

    // delimita uma transação de consulta, sinalizada como somente leitura
    @Transactional(readOnly = true)
    // consulta todos os registros e retorna os DTOs correspondentes
    public List<ProdutoUnidadeResponseDTO> listarTodos() {

        return produtoUnidadeRepository.findAll()
                .stream()
                .map(ProdutoUnidadeResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    // busca pelo identificador informado; a ausência do registro é tratada como erro
    public ProdutoUnidadeResponseDTO buscarPorId(Long id) {

        ProdutoUnidade produtoUnidade = produtoUnidadeRepository
                .findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Associação de produto e unidade não encontrada: " + id
                ));

        return ProdutoUnidadeResponseDTO.fromEntity(produtoUnidade);
    }

    @Transactional(readOnly = true)
    // consulta o cardápio de uma unidade ativa, incluindo apenas associações disponíveis e produtos ativos
    public List<ProdutoUnidadeResponseDTO> listarCardapioPorUnidade(
            Long unidadeId
    ) {

        Unidade unidade = unidadeRepository.findById(unidadeId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Unidade não encontrada: " + unidadeId
                ));

        // valida se o registro relacionado está ativo antes de prosseguir
        if (!Boolean.TRUE.equals(unidade.getAtiva())) {
            throw new IllegalArgumentException(
                    "A unidade está inativa."
            );
        }

        // consulta as associações disponíveis e filtra produtos ativos; não filtra pelo saldo de estoque
        return produtoUnidadeRepository
                .findByUnidadeIdAndDisponivelTrue(unidadeId)
                .stream()
                .filter(item -> Boolean.TRUE.equals(
                        item.getProduto().getAtivo()
                ))
                .map(ProdutoUnidadeResponseDTO::fromEntity)
                .toList();
    }

    // delimita a transação; falhas não verificadas provocam rollback por padrão
    @Transactional
    // executa o cadastro, aplicando as regras de negócio antes da persistência
    public ProdutoUnidadeResponseDTO cadastrar(
            ProdutoUnidadeRequestDTO dto
    ) {

        Produto produto = produtoRepository.findById(dto.produtoId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Produto não encontrado: " + dto.produtoId()
                ));

        Unidade unidade = unidadeRepository.findById(dto.unidadeId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Unidade não encontrada: " + dto.unidadeId()
                ));

        // valida se o registro relacionado está ativo antes de prosseguir
        if (!Boolean.TRUE.equals(produto.getAtivo())) {
            throw new IllegalArgumentException(
                    "Não é possível associar um produto inativo."
            );
        }

        if (!Boolean.TRUE.equals(unidade.getAtiva())) {
            throw new IllegalArgumentException(
                    "Não é possível associar produtos a uma unidade inativa."
            );
        }

        // verifica duplicidade antes de criar o registro
        if (produtoUnidadeRepository.existsByProdutoIdAndUnidadeId(
                dto.produtoId(), dto.unidadeId()
        )) {
            throw new IllegalArgumentException(
                    "Este produto já está cadastrado nesta unidade."
            );
        }

        // instancia a entidade que receberá os dados do cadastro
        ProdutoUnidade produtoUnidade = new ProdutoUnidade();

        produtoUnidade.setProduto(produto);
        produtoUnidade.setUnidade(unidade);
        produtoUnidade.setPreco(dto.preco());
        produtoUnidade.setDisponivel(dto.disponivel());
        // inicia o estoque em zero; entradas posteriores são registradas por movimentações
        produtoUnidade.setEstoque(0);

        // persiste a entidade e utiliza o registro retornado pelo repositório
        ProdutoUnidade produtoUnidadeSalvo =
                produtoUnidadeRepository.save(produtoUnidade);

        return ProdutoUnidadeResponseDTO.fromEntity(
                produtoUnidadeSalvo
        );
    }
}