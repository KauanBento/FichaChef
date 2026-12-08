package br.com.fichachef.api.repository;

import br.com.fichachef.model.ItemReceita;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemReceitaRepository extends JpaRepository<ItemReceita, Long> {

    // Verifica rapidamente se o ingrediente está vinculado a alguma receita (trava de exclusão)
    boolean existsByIngredienteId(Long ingredienteId);

    // Impede cadastrar o mesmo ingrediente duas vezes na mesma receita
    boolean existsByReceitaIdAndIngredienteId(Long receitaId, Long ingredienteId);

    // Lista os vínculos de um ingrediente já carregando as receitas dependentes em uma única consulta
    @EntityGraph(attributePaths = {"receita"})
    List<ItemReceita> findByIngredienteId(Long ingredienteId);

    // Lista os itens de uma receita já carregando os dados de cada ingrediente
    @EntityGraph(attributePaths = {"ingrediente"})
    List<ItemReceita> findByReceitaId(Long receitaId);

    // Consulta leve que retorna apenas os IDs dos ingredientes da receita em ordem crescente
    // para adquirir locks pessimistas antes de carregar as entidades no contexto de persistência
    @Query("SELECT ir.ingrediente.id FROM ItemReceita ir WHERE ir.receita.id = :receitaId ORDER BY ir.ingrediente.id ASC")
    List<Long> findIngredienteIdsByReceitaIdOrderByIngredienteIdAsc(@Param("receitaId") Long receitaId);
}
