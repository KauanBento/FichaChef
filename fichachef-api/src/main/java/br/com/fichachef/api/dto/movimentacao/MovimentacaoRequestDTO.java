package br.com.fichachef.api.dto.movimentacao;

import br.com.fichachef.model.enums.TipoMovimentacao;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Dados de entrada para registro manual de movimentações (ENTRADA, SAIDA ou AJUSTE).
 * A validação do sinal da quantidade é feita na camada de serviço conforme o tipo.
 */
public record MovimentacaoRequestDTO(
        @NotNull(message = "O ID do ingrediente é obrigatório.")
        Long ingredienteId,

        @NotNull(message = "O tipo de movimentação é obrigatório.")
        TipoMovimentacao tipo,

        @NotNull(message = "A quantidade é obrigatória.")
        BigDecimal quantidade,

        @Size(max = 255, message = "A observação deve ter no máximo 255 caracteres.")
        String observacao
) {
}
