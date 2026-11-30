package br.com.raizesnordeste.raizesnordeste.service;

import br.com.raizesnordeste.raizesnordeste.dto.CategoriaRequestDTO;
import br.com.raizesnordeste.raizesnordeste.dto.CategoriaResponseDTO;
import br.com.raizesnordeste.raizesnordeste.entity.Categoria;
import br.com.raizesnordeste.raizesnordeste.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

// componente Spring responsável pelas operações de Categoria e pela aplicação das regras de negócio
@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    // construtor utilizado para receber as dependências pelo Spring
    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    // delimita uma transação de consulta, sinalizada como somente leitura
    @Transactional(readOnly = true)
    // consulta todos os registros e retorna os DTOs correspondentes
    public List<CategoriaResponseDTO> listarTodas() {
        return categoriaRepository.findAll()
                .stream()
                .map(CategoriaResponseDTO::fromEntity)
                .toList();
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