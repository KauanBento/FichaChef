package br.com.fichachef.api.dto.receita;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

/**
 * Dados de entrada para cadastro e atualização de uma receita (ficha técnica).
 */
public record ReceitaRequestDTO(
        @NotBlank(message = "O nome da receita é obrigatório.")
        @Size(max = 150, message = "O nome da receita deve ter no máximo 150 caracteres.")
        String nome,

        @NotBlank(message = "O modo de preparo é obrigatório.")
        String modoPreparo,

        @NotNull(message = "O preço de venda é obrigatório.")
        @DecimalMin(value = "0.01", message = "O preço de venda deve ser maior que zero.")
        @Digits(integer = 8, fraction = 2, message = "O preço de venda deve ter no máximo 8 dígitos inteiros e 2 casas decimais.")
        BigDecimal precoVenda,

        @NotEmpty(message = "A receita deve conter pelo menos um ingrediente.")
        @Valid
        List<ItemReceitaRequestDTO> itens
) {
}
