package br.com.fichachef.api.dto.receita;

import br.com.fichachef.model.ItemReceita;
import br.com.fichachef.model.enums.UnidadeMedida;

import java.math.BigDecimal;

/**
 * Detalhe de cada ingrediente que compõe a ficha técnica de uma receita.
 */
public record ItemReceitaDetalheResponseDTO(
        Long itemId,
        Long ingredienteId,
        String nomeIngrediente,
        UnidadeMedida unidadeMedida,
        BigDecimal quantidadeNecessaria,
        BigDecimal saldoEstoqueAtual,
        boolean disponivel
) {
    public static ItemReceitaDetalheResponseDTO fromEntity(ItemReceita item) {
        BigDecimal saldoAtual = item.getIngrediente().getSaldoEstoque();
        boolean disponivel = saldoAtual.compareTo(item.getQuantidade()) >= 0;

        return new ItemReceitaDetalheResponseDTO(
                item.getId(),
                item.getIngrediente().getId(),
                item.getIngrediente().getNome(),
                item.getIngrediente().getUnidadeMedida(),
                item.getQuantidade(),
                saldoAtual,
                disponivel
        );
    }
}
