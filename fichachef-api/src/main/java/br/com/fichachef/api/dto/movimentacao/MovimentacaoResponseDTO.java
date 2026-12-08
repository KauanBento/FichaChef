package br.com.fichachef.api.dto.movimentacao;

import br.com.fichachef.model.MovimentacaoEstoque;
import br.com.fichachef.model.enums.TipoMovimentacao;
import br.com.fichachef.model.enums.UnidadeMedida;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Registro de auditoria de uma movimentação de estoque retornado no histórico.
 */
public record MovimentacaoResponseDTO(
        Long id,
        Long ingredienteId,
        String nomeIngrediente,
        UnidadeMedida unidadeMedida,
        Long receitaId,
        String nomeReceita,
        TipoMovimentacao tipo,
        BigDecimal quantidade,
        BigDecimal saldoAnterior,
        BigDecimal saldoPosterior,
        String observacao,
        LocalDateTime dataMovimentacao
) {
    public static MovimentacaoResponseDTO fromEntity(MovimentacaoEstoque movimentacao) {
        Long receitaId = movimentacao.getReceita() != null ? movimentacao.getReceita().getId() : null;
        String nomeReceita = movimentacao.getReceita() != null ? movimentacao.getReceita().getNome() : null;

        return new MovimentacaoResponseDTO(
                movimentacao.getId(),
                movimentacao.getIngrediente().getId(),
                movimentacao.getIngrediente().getNome(),
                movimentacao.getIngrediente().getUnidadeMedida(),
                receitaId,
                nomeReceita,
                movimentacao.getTipo(),
                movimentacao.getQuantidade(),
                movimentacao.getSaldoAnterior(),
                movimentacao.getSaldoPosterior(),
                movimentacao.getObservacao(),
                movimentacao.getDataMovimentacao()
        );
    }
}
