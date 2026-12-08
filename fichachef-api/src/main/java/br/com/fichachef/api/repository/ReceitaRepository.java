package br.com.fichachef.api.repository;

import br.com.fichachef.model.Receita;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReceitaRepository extends JpaRepository<Receita, Long> {

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);

    // Lista todas as receitas ordenadas de A a Z já trazendo itens e ingredientes (evita N+1)
    @EntityGraph(attributePaths = {"itens", "itens.ingrediente"})
    List<Receita> findAllByOrderByNomeAsc();

    // Filtra receitas pelo nome na barra de pesquisa do Cardápio e ordena de A a Z
    @EntityGraph(attributePaths = {"itens", "itens.ingrediente"})
    List<Receita> findByNomeContainingIgnoreCaseOrderByNomeAsc(String nome);

    // @EntityGraph instrui o JPA a trazer a receita, seus itens e os ingredientes em uma única consulta SQL,
    // evitando múltiplas idas ao banco ao abrir a Ficha Técnica Completa ou preparar o prato
    @EntityGraph(attributePaths = {"itens", "itens.ingrediente"})
    Optional<Receita> findWithItensById(Long id);
}
