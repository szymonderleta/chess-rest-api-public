package pl.derleta.chess.repository.reference;

import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.reference.NextStepEntity;

import java.util.List;

/**
 * Repository interface for managing persistence operations on NextStepEntity.
 * Provides methods for interacting with the database layer, using Spring Data JPA.
 * This repository is responsible for retrieving NextStepEntity instances and
 * supports caching for performance optimization.
 */
@Repository
public interface NextStepRepository extends JpaRepository<NextStepEntity, Integer> {

    /**
     * Retrieves all instances of NextStepEntity from the database.
     * The results are cached based on Hibernate configurations to enhance performance.
     *
     * @return a list of all NextStepEntity instances, or an empty list if no entities are found
     */
    @NonNull
    @QueryHints(@QueryHint(name = "org.hibernate.cacheable", value = "true"))
    List<NextStepEntity> findAll();

}
