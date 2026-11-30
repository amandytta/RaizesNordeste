package br.com.raizesnordeste.raizesnordeste.service;

import br.com.raizesnordeste.raizesnordeste.dto.ProdutoRequestDTO;
import br.com.raizesnordeste.raizesnordeste.dto.ProdutoResponseDTO;
import br.com.raizesnordeste.raizesnordeste.entity.Categoria;
import br.com.raizesnordeste.raizesnordeste.entity.Produto;
import br.com.raizesnordeste.raizesnordeste.repository.CategoriaRepository;
import br.com.raizesnordeste.raizesnordeste.repository.ProdutoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

// componente Spring responsável pelas operações de Produto e pela aplicação das regras de negócio
@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;

    // construtor utilizado para receber as dependências pelo Spring
    public ProdutoService(
            ProdutoRepository produtoRepository,
            CategoriaRepository categoriaRepository
    ) {
        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    // delimita uma transação de consulta, sinalizada como somente leitura
    @Transactional(readOnly = true)
    // consulta todos os registros e retorna os DTOs correspondentes
    public List<ProdutoResponseDTO> listarTodos() {
        return produtoRepository.findAll()
                .stream()
                .map(ProdutoResponseDTO::fromEntity)
                .toList();
    }

    // delimita uma transação de consulta, sinalizada como somente leitura
    @Transactional(readOnly = true)
    // busca pelo identificador informado; a ausência do registro é tratada como erro
    public ProdutoResponseDTO buscarPorId(Long id) {

        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Produto não encontrado: " + id
                ));

        return ProdutoResponseDTO.fromEntity(produto);
    }

    // delimita a transação; falhas não verificadas provocam rollback por padrão
    @Transactional
    // executa o cadastro, aplicando as regras de negócio antes da persistência
    public ProdutoResponseDTO cadastrar(ProdutoRequestDTO dto) {

        Categoria categoria = categoriaRepository
                .findById(dto.categoriaId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Categoria não encontrada: " + dto.categoriaId()
                ));

        // verifica duplicidade antes de criar o registro
        if (produtoRepository.existsByNomeAndCategoriaId(
                dto.nome(), dto.categoriaId())) {

            throw new IllegalArgumentException(
                    "Já existe um produto com este nome nesta categoria."
            );
        }

        // instancia a entidade que receberá os dados do cadastro
        Produto produto = new Produto();

        produto.setCategoria(categoria);
        produto.setNome(dto.nome());
        produto.setDescricao(dto.descricao());
        produto.setImagemUrl(dto.imagemUrl());

        // persiste a entidade e utiliza o registro retornado pelo repositório
        Produto produtoSalvo = produtoRepository.save(produto);

        return ProdutoResponseDTO.fromEntity(produtoSalvo);
    }
}