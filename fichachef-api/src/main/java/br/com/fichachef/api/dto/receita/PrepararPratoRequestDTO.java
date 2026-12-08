package br.com.fichachef.api.dto.receita;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Requisição para executar o preparo de uma ou mais porções de uma receita.
 */
public record PrepararPratoRequestDTO(
        @NotNull(message = "A quantidade de porções é obrigatória.")
        @Min(value = 1, message = "A quantidade de porções deve ser no mínimo 1.")
        Integer quantidadePorcoes
) {
}
