package br.com.fichachef.api.repository;

import br.com.fichachef.model.Ingrediente;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface IngredienteRepository extends JpaRepository<Ingrediente, Long> {

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);

    List<Ingrediente> findAllByOrderByNomeAsc();

    List<Ingrediente> findByNomeContainingIgnoreCaseOrderByNomeAsc(String nome);

    // Bloqueia o registro do ingrediente (SELECT ... FOR UPDATE) para evitar lost update em movimentações concorrentes
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Ingrediente i WHERE i.id = :id")
    Optional<Ingrediente> findByIdForUpdate(@Param("id") Long id);

    // Bloqueia múltiplos ingredientes sempre em ordem crescente de ID para evitar deadlocks no preparo simultâneo
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Ingrediente i WHERE i.id IN :ids ORDER BY i.id ASC")
    List<Ingrediente> findAllByIdInForUpdate(@Param("ids") Collection<Long> ids);
}
