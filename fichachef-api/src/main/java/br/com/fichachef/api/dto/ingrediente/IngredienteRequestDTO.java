package br.com.fichachef.api.dto.ingrediente;

import br.com.fichachef.model.enums.UnidadeMedida;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Dados de entrada para cadastro e atualização cadastral de um ingrediente.
 */
public record IngredienteRequestDTO(
        @NotBlank(message = "O nome do ingrediente é obrigatório.")
        @Size(max = 120, message = "O nome do ingrediente deve ter no máximo 120 caracteres.")
        String nome,

        @NotNull(message = "A unidade de medida é obrigatória.")
        UnidadeMedida unidadeMedida,

        @DecimalMin(value = "0.0", inclusive = true, message = "O saldo inicial não pode ser negativo.")
        @Digits(integer = 9, fraction = 3, message = "O saldo inicial deve ter no máximo 9 dígitos inteiros e 3 casas decimais.")
        BigDecimal saldoInicial,

        @NotNull(message = "O estoque mínimo é obrigatório.")
        @DecimalMin(value = "0.0", inclusive = true, message = "O estoque mínimo não pode ser negativo.")
        @Digits(integer = 9, fraction = 3, message = "O estoque mínimo deve ter no máximo 9 dígitos inteiros e 3 casas decimais.")
        BigDecimal estoqueMinimo
) {
}
