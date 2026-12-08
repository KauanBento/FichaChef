package br.com.fichachef.api.dto.receita;

import br.com.fichachef.model.Receita;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Ficha técnica completa de uma receita, incluindo disponibilidade e saldos atuais de cada insumo.
 */
public record ReceitaDetalheResponseDTO(
        Long id,
        String nome,
        String modoPreparo,
        BigDecimal precoVenda,
        boolean disponivelParaPreparo,
        LocalDateTime criadoEm,
        LocalDateTime atualizadoEm,
        List<ItemReceitaDetalheResponseDTO> itens
) {
    public static ReceitaDetalheResponseDTO fromEntity(Receita receita) {
        List<ItemReceitaDetalheResponseDTO> itensDetalhados = receita.getItens().stream()
                .map(ItemReceitaDetalheResponseDTO::fromEntity)
                .toList();

        boolean disponivel = !itensDetalhados.isEmpty()
                && itensDetalhados.stream().allMatch(ItemReceitaDetalheResponseDTO::disponivel);

        return new ReceitaDetalheResponseDTO(
                receita.getId(),
                receita.getNome(),
                receita.getModoPreparo(),
                receita.getPrecoVenda(),
                disponivel,
                receita.getCriadoEm(),
                receita.getAtualizadoEm(),
                itensDetalhados
        );
    }
}
