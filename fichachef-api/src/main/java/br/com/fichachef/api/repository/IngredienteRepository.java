package br.com.fichachef.api.repository;

import br.com.fichachef.model.Ingrediente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IngredienteRepository extends JpaRepository<Ingrediente, Long> {

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);

    List<Ingrediente> findAllByOrderByNomeAsc();

    List<Ingrediente> findByNomeContainingIgnoreCaseOrderByNomeAsc(String nome);
}
