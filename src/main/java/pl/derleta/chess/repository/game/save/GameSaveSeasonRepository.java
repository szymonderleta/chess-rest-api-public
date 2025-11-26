package pl.derleta.chess.repository.game.save;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.game.save.GameSaveSeasonEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


/**
 * Repository interface for managing `GameSaveSeasonEntity` entities.
 * Extends the `JpaRepository` to provide CRUD operations and custom query methods.
 */
@Repository
public interface GameSaveSeasonRepository extends JpaRepository<GameSaveSeasonEntity, UUID> {

    /**
     * Retrieves the last 10 `GameSaveSeasonEntity` objects associated with the specified game save ID.
     * The results are ordered in descending order by the year.
     *
     * @param gameSaveId the UUID of the game save to filter the entities by.
     * @return a list of up to 10 `GameSaveSeasonEntity` objects matching the specified game save ID.
     */
    @Query("""
             SELECT gss FROM GameSaveSeasonEntity gss
             WHERE gss.gameSave.id = :gameSaveId
             ORDER BY gss.year DESC
             LIMIT 10
            """)
    List<GameSaveSeasonEntity> findLastTenByGameSaveId(
            @Param("gameSaveId") UUID gameSaveId
    );

    /**
     * Retrieves the most recent `GameSaveSeasonEntity` associated with the specified game save ID.
     * The result is ordered in descending order by the year.
     *
     * @param gameSaveId the UUID of the game save to filter the entity by.
     * @return an `Optional` containing the most recent `GameSaveSeasonEntity`, or empty if none found.
     */
    @Query(""" 
            SELECT gs from GameSaveSeasonEntity gs
            WHERE gs.gameSave.id = :gameSaveId
            ORDER BY gs.year DESC
            LIMIT 1
            """)
    Optional<GameSaveSeasonEntity> findLastByGameSaveId(@Param("gameSaveId") UUID gameSaveId);

    /**
     * Retrieves the most recent `GameSaveSeasonEntity` associated with the specified game save ID and status ID.
     * The result is ordered in descending order by the year.
     *
     * @param gameSaveId the UUID of the game save to filter the entity by.
     * @param statusId   the status ID to filter the entity by.
     * @return an `Optional` containing the most recent `GameSaveSeasonEntity` matching the criteria, or empty if none found.
     */
    @Query("""
            SELECT gss from GameSaveSeasonEntity gss
            WHERE gss.gameSave.id = :gameSaveId AND gss.status.id = :statusId
            ORDER BY gss.year DESC
            LIMIT 1
            """)
    Optional<GameSaveSeasonEntity> findLastByGameSaveIdAndStatus(@Param("gameSaveId") UUID gameSaveId, @Param("statusId") int statusId);

    /**
     * Retrieves the season ID of a `GameSaveSeasonEntity` associated with the specified game save ID and ranking ID.
     *
     * @param gameSaveId the UUID of the game save to filter the entity by.
     * @param rankingId  the ranking ID to filter the entity by.
     * @return the UUID of the season matching the specified game save ID and ranking ID.
     */
    @Query("""
            SELECT gss.id FROM GameSaveSeasonEntity gss
            WHERE gss.gameSave.id = :gameSaveId AND gss.ranking.id = :rankingId
            """)
    UUID findSeasonIdByGameSaveIdAndRankingId(@Param("gameSaveId") UUID gameSaveId, @Param("rankingId") Integer rankingId);

    /**
     * Counts the number of `GameSaveSeasonEntity` objects associated with the specified game save ID and status ID.
     *
     * @param gameSaveId the UUID of the game save to filter the entities by.
     * @param statusId   the status ID to filter the entities by.
     * @return the count of `GameSaveSeasonEntity` objects matching the specified criteria.
     */
    @Query("""
            SELECT count(gss) FROM GameSaveSeasonEntity gss
            WHERE gss.gameSave.id = :gameSaveId AND gss.status.id = :statusId
            """)
    int countByGameSaveIdAndStatus(@Param("gameSaveId") UUID gameSaveId, @Param("statusId") int statusId);

}
