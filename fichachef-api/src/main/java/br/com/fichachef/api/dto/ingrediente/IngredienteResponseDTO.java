package br.com.fichachef.api.dto.ingrediente;

import br.com.fichachef.model.Ingrediente;
import br.com.fichachef.model.enums.UnidadeMedida;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representação resumida de um ingrediente retornada na listagem e após salvar/atualizar.
 */
public record IngredienteResponseDTO(
        Long id,
        String nome,
        UnidadeMedida unidadeMedida,
        BigDecimal saldoEstoque,
        BigDecimal estoqueMinimo,
        boolean estoqueBaixo,
        LocalDateTime criadoEm,
        LocalDateTime atualizadoEm
) {
    public static IngredienteResponseDTO fromEntity(Ingrediente ingrediente) {
        boolean baixo = ingrediente.getSaldoEstoque().compareTo(ingrediente.getEstoqueMinimo()) <= 0;
        return new IngredienteResponseDTO(
                ingrediente.getId(),
                ingrediente.getNome(),
                ingrediente.getUnidadeMedida(),
                ingrediente.getSaldoEstoque(),
                ingrediente.getEstoqueMinimo(),
                baixo,
                ingrediente.getCriadoEm(),
                ingrediente.getAtualizadoEm()
        );
    }
}
