package br.com.fichachef.api.dto.receita;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Item de composição (ingrediente + quantidade positiva) enviado no cadastro/edição de receita.
 */
public record ItemReceitaRequestDTO(
        @NotNull(message = "O ID do ingrediente é obrigatório.")
        Long ingredienteId,

        @NotNull(message = "A quantidade utilizada é obrigatória.")
        @DecimalMin(value = "0.001", message = "A quantidade do ingrediente deve ser maior que zero.")
        @Digits(integer = 9, fraction = 3, message = "A quantidade deve ter no máximo 9 dígitos inteiros e 3 casas decimais.")
        BigDecimal quantidade
) {
}
