package pl.derleta.chess.repository.reference;

import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.reference.AwardEntity;

import java.util.List;


/**
 * Repository interface for managing persistence operations on {@link AwardEntity}.
 * Extends {@link JpaRepository} to provide basic CRUD operations and additional
 * method customizations for database interactions.
 * This repository is responsible for retrieving, saving, and managing {@link AwardEntity}
 * instances. It uses caching for enhanced performance.
 */
@Repository
public interface AwardRepository extends JpaRepository<AwardEntity, Integer> {

    /**
     * Retrieves all instances of {@link AwardEntity} from the database.
     * The query is cached for better performance.
     *
     * @return a list of all {@link AwardEntity} objects.
     */
    @NonNull
    @QueryHints(@QueryHint(name = "org.hibernate.cacheable", value = "true"))
    List<AwardEntity> findAll();

}
