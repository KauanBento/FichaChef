package br.com.fichachef.api.repository;

import br.com.fichachef.model.MovimentacaoEstoque;
import br.com.fichachef.model.enums.TipoMovimentacao;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovimentacaoEstoqueRepository extends JpaRepository<MovimentacaoEstoque, Long> {

    // Verifica se o ingrediente já possui histórico de movimentações (alinhado ao ON DELETE RESTRICT do SQL)
    boolean existsByIngredienteId(Long ingredienteId);

    // Lista o histórico completo de movimentações da mais recente para a mais antiga
    @EntityGraph(attributePaths = {"ingrediente", "receita"})
    List<MovimentacaoEstoque> findAllByOrderByDataMovimentacaoDesc();

    // Lista o histórico de movimentações de um ingrediente específico (mais recentes primeiro)
    @EntityGraph(attributePaths = {"ingrediente", "receita"})
    List<MovimentacaoEstoque> findByIngredienteIdOrderByDataMovimentacaoDesc(Long ingredienteId);

    // Filtra o histórico por tipo de movimentação (ENTRADA, SAIDA, PREPARO, AJUSTE)
    @EntityGraph(attributePaths = {"ingrediente", "receita"})
    List<MovimentacaoEstoque> findByTipoOrderByDataMovimentacaoDesc(TipoMovimentacao tipo);

    // Lista as movimentações geradas pelo preparo de uma receita específica
    @EntityGraph(attributePaths = {"ingrediente", "receita"})
    List<MovimentacaoEstoque> findByReceitaIdOrderByDataMovimentacaoDesc(Long receitaId);
}
