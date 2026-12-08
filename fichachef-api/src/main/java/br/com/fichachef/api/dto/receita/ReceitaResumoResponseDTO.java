package br.com.fichachef.api.dto.receita;

import br.com.fichachef.model.Receita;

import java.math.BigDecimal;

/**
 * Resumo de receita exibido na listagem do Cardápio (espelhado pela interface ReceitaResumo no Angular).
 */
public record ReceitaResumoResponseDTO(
        Long id,
        String nome,
        BigDecimal precoVenda,
        int quantidadeIngredientes,
        boolean disponivelParaPreparo
) {
    public static ReceitaResumoResponseDTO fromEntity(Receita receita, boolean disponivelParaPreparo) {
        return new ReceitaResumoResponseDTO(
                receita.getId(),
                receita.getNome(),
                receita.getPrecoVenda(),
                receita.getItens().size(),
                disponivelParaPreparo
        );
    }
}
