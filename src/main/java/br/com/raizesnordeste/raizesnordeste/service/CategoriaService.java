package br.com.raizesnordeste.raizesnordeste.service;

import br.com.raizesnordeste.raizesnordeste.dto.CategoriaRequestDTO;
import br.com.raizesnordeste.raizesnordeste.dto.CategoriaResponseDTO;
import br.com.raizesnordeste.raizesnordeste.entity.Categoria;
import br.com.raizesnordeste.raizesnordeste.repository.CategoriaRepository;
import br.com.raizesnordeste.raizesnordeste.util.PaginacaoUtils;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

// componente Spring responsável pelas operações de Categoria e pela aplicação das regras de negócio
@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    // construtor utilizado para receber as dependências pelo Spring
    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    // consulta uma página diretamente no banco, com ordenação estável por ID
    @Transactional(readOnly = true)
    public Page<CategoriaResponseDTO> listarTodas(int pagina, int tamanho) {
        return categoriaRepository.findAll(
                PaginacaoUtils.criar(pagina, tamanho, Sort.by("id").ascending())
        ).map(CategoriaResponseDTO::fromEntity);
    }

    @Transactional(readOnly = true)
    // busca pelo identificador informado; a ausência do registro é tratada como erro
    public CategoriaResponseDTO buscarPorId(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Categoria não encontrada: " + id
                ));

        return CategoriaResponseDTO.fromEntity(categoria);
    }

    // delimita a transação; falhas não verificadas provocam rollback por padrão
    @Transactional
    // executa o cadastro, aplicando as regras de negócio antes da persistência
    public CategoriaResponseDTO cadastrar(CategoriaRequestDTO dto) {

        // verifica duplicidade antes de criar o registro
        if (categoriaRepository.existsByNome(dto.nome())) {
            throw new IllegalArgumentException(
                    "Já existe uma categoria cadastrada com este nome."
            );
        }

        // instancia a entidade que receberá os dados do cadastro
        Categoria categoria = new Categoria();
        categoria.setNome(dto.nome());
        categoria.setDescricao(dto.descricao());

        // persiste a entidade e utiliza o registro retornado pelo repositório
        Categoria categoriaSalva = categoriaRepository.save(categoria);

        return CategoriaResponseDTO.fromEntity(categoriaSalva);
    }
}
