package pl.derleta.chess.repository.reference;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.reference.RankingEntity;

import java.util.Optional;


/**
 * Repository interface for managing `RankingEntity` entities.
 * Extends the `JpaRepository` to provide CRUD operations and custom query methods.
 */
@Repository
public interface RankingRepository extends JpaRepository<RankingEntity, Integer> {

    /**
     * Retrieves the first `RankingEntity` where the ID is greater than 1.
     * The results are ordered in ascending order by ID, and only the first result is returned.
     *
     * @return an `Optional` containing the first `RankingEntity` matching the criteria, or empty if none found.
     */
    @Query("""
            SELECT r from RankingEntity r
            WHERE r.id > 1
            ORDER BY r.id ASC
            LIMIT 1
            """)
    Optional<RankingEntity> findFirstSeason();

    /**
     * Retrieves a `RankingEntity` by the specified year.
     *
     * @param year the year to filter the `RankingEntity` by.
     * @return an `Optional` containing the `RankingEntity` for the specified year, or empty if none found.
     */
    @Query("""
            SELECT r from RankingEntity r
            WHERE r.id = :year
            """)
    Optional<RankingEntity> findByYear(@Param("year") Integer year);

}
