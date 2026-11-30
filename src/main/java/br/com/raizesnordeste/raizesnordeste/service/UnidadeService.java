package br.com.raizesnordeste.raizesnordeste.service;

import br.com.raizesnordeste.raizesnordeste.dto.UnidadeRequestDTO;
import br.com.raizesnordeste.raizesnordeste.dto.UnidadeResponseDTO;
import br.com.raizesnordeste.raizesnordeste.entity.Unidade;
import br.com.raizesnordeste.raizesnordeste.repository.UnidadeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

// componente Spring responsável pelas operações de Unidade e pela aplicação das regras de negócio
@Service
public class UnidadeService {

    private final UnidadeRepository unidadeRepository;

    // construtor utilizado para receber as dependências pelo Spring
    public UnidadeService(UnidadeRepository unidadeRepository) {
        this.unidadeRepository = unidadeRepository;
    }

    // delimita uma transação de consulta, sinalizada como somente leitura
    @Transactional(readOnly = true)
    // consulta todos os registros e retorna os DTOs correspondentes
    public List<UnidadeResponseDTO> listarTodas() {
        return unidadeRepository.findAll()
                .stream()
                .map(UnidadeResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    // busca pelo identificador informado; a ausência do registro é tratada como erro
    public UnidadeResponseDTO buscarPorId(Long id) {
        Unidade unidade = unidadeRepository.findById(id)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "Unidade não encontrada: " + id
                        )
                );

        return UnidadeResponseDTO.fromEntity(unidade);
    }

    // delimita a transação; falhas não verificadas provocam rollback por padrão
    @Transactional
    // executa o cadastro, aplicando as regras de negócio antes da persistência
    public UnidadeResponseDTO cadastrar(UnidadeRequestDTO dto) {

        // verifica duplicidade antes de criar o registro
        if (unidadeRepository.existsByCnpj(dto.cnpj())) {
            throw new IllegalArgumentException(
                    "Já existe uma unidade cadastrada com este CNPJ."
            );
        }

        // instancia a entidade que receberá os dados do cadastro
        Unidade unidade = new Unidade();

        unidade.setNome(dto.nome());
        unidade.setCnpj(dto.cnpj());
        unidade.setTelefone(dto.telefone());
        unidade.setEmail(dto.email());
        unidade.setCep(dto.cep());
        unidade.setLogradouro(dto.logradouro());
        unidade.setNumero(dto.numero());
        unidade.setComplemento(dto.complemento());
        unidade.setBairro(dto.bairro());
        unidade.setCidade(dto.cidade());
        unidade.setEstado(dto.estado());

        // persiste a entidade e utiliza o registro retornado pelo repositório
        Unidade unidadeSalva = unidadeRepository.save(unidade);

        return UnidadeResponseDTO.fromEntity(unidadeSalva);
    }
}