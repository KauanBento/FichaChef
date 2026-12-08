package br.com.fichachef.api.dto.ingrediente;

import br.com.fichachef.model.Ingrediente;
import br.com.fichachef.model.ItemReceita;
import br.com.fichachef.model.enums.UnidadeMedida;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Representação detalhada de um ingrediente, incluindo as receitas que o utilizam.
 */
public record IngredienteDetalheResponseDTO(
        Long id,
        String nome,
        UnidadeMedida unidadeMedida,
        BigDecimal saldoEstoque,
        BigDecimal estoqueMinimo,
        boolean estoqueBaixo,
        LocalDateTime criadoEm,
        LocalDateTime atualizadoEm,
        List<ReceitaVinculadaDTO> receitasQueUtilizam
) {
    public record ReceitaVinculadaDTO(
            Long receitaId,
            String nomeReceita,
            BigDecimal quantidadeUtilizada
    ) {
    }

    public static IngredienteDetalheResponseDTO fromEntity(
            Ingrediente ingrediente,
            List<ItemReceita> itensVinculados
    ) {
        boolean baixo = ingrediente.getSaldoEstoque().compareTo(ingrediente.getEstoqueMinimo()) <= 0;
        List<ReceitaVinculadaDTO> receitas = itensVinculados.stream()
                .map(item -> new ReceitaVinculadaDTO(
                        item.getReceita().getId(),
                        item.getReceita().getNome(),
                        item.getQuantidade()
                ))
                .toList();

        return new IngredienteDetalheResponseDTO(
                ingrediente.getId(),
                ingrediente.getNome(),
                ingrediente.getUnidadeMedida(),
                ingrediente.getSaldoEstoque(),
                ingrediente.getEstoqueMinimo(),
                baixo,
                ingrediente.getCriadoEm(),
                ingrediente.getAtualizadoEm(),
                receitas
        );
    }
}
