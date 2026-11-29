package br.com.fichachef.api.repository;

import br.com.fichachef.model.ItemReceita;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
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
}
