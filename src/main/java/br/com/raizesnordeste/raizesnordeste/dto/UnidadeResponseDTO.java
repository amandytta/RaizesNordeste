package br.com.raizesnordeste.raizesnordeste.dto;

import br.com.raizesnordeste.raizesnordeste.entity.Unidade;

// contrato imutável de resposta da API, sem expor diretamente a entidade JPA
public record UnidadeResponseDTO(
        // identificador único do registro
        Long id,
        // nome utilizado na identificação do registro
        String nome,
        // CNPJ da unidade, armazenado sem pontuação
        String cnpj,
        // telefone de contato
        String telefone,
        // endereço de e-mail
        String email,
        // CEP do endereço, armazenado sem pontuação
        String cep,
        // logradouro do endereço
        String logradouro,
        // número do endereço
        String numero,
        // complemento opcional do endereço
        String complemento,
        // bairro do endereço
        String bairro,
        // cidade do endereço
        String cidade,
        // sigla do estado
        String estado,
        // indica se o registro está ativo
        Boolean ativa
) {

    // Converte a entidade persistida em um DTO, definindo os campos expostos pela API.
    public static UnidadeResponseDTO fromEntity(Unidade unidade) {
        return new UnidadeResponseDTO(
                unidade.getId(),
                unidade.getNome(),
                unidade.getCnpj(),
                unidade.getTelefone(),
                unidade.getEmail(),
                unidade.getCep(),
                unidade.getLogradouro(),
                unidade.getNumero(),
                unidade.getComplemento(),
                unidade.getBairro(),
                unidade.getCidade(),
                unidade.getEstado(),
                unidade.getAtiva()
        );
    }
}