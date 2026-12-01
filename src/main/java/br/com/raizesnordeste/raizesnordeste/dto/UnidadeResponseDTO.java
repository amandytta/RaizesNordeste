package br.com.raizesnordeste.raizesnordeste.dto;

import br.com.raizesnordeste.raizesnordeste.entity.Unidade;
import io.swagger.v3.oas.annotations.media.Schema;

// contrato imutável de resposta da API, sem expor diretamente a entidade JPA
public record UnidadeResponseDTO(
        // identificador único do registro
        @Schema(example = "1")
        Long id,
        // nome utilizado na identificação da unidade
        @Schema(example = "Raízes do Nordeste - Centro")
        String nome,
        // CNPJ da unidade, armazenado sem pontuação
        @Schema(example = "12345678000195")
        String cnpj,
        // telefone de contato
        @Schema(example = "21900000000")
        String telefone,
        // endereço de e-mail
        @Schema(example = "cliente@example.com")
        String email,
        // CEP do endereço, armazenado sem pontuação
        @Schema(example = "20040002")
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
        @Schema(example = "RJ")
        String estado,
        // indica se o registro está ativo
        @Schema(example = "true")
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
