package pl.derleta.chess.repository.game.save;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.game.save.GameSaveAwardEntity;

import java.util.Collection;
import java.util.List;
import java.util.UUID;


/**
 * Repository interface for managing persistence operations on GameSaveAwardEntity.
 * Extends JpaRepository to provide basic CRUD operations, as well as custom query capabilities.
 * This repository is responsible for interacting with the database layer to manage
 * playerAwards associated with game saves within specific seasons.
 */
@Repository
public interface GameSaveAwardRepository extends JpaRepository<GameSaveAwardEntity, UUID> {

    /**
     * Retrieves a list of GameSaveAwardEntity objects filtered by the specified game save ID and season ID.
     * The query ensures that the associated best player belongs to the same game save or is null.
     * The results are ordered by the award ID in ascending order.
     *
     * @param gameSaveId the UUID of the game save to filter the playerAwards; must not be null
     * @param seasonId   the UUID of the season to filter the playerAwards; must not be null
     * @return a list of GameSaveAwardEntity instances matching the provided game save ID and season ID,
     * or an empty list if no records are found
     */
    @Query("""
             SELECT gsa FROM GameSaveAwardEntity gsa
             LEFT JOIN FETCH gsa.bestPlayer bp
             LEFT JOIN FETCH bp.rankingGlobal gr
             WHERE gsa.gameSaveId = :gameSaveId
             AND gsa.seasonId = :seasonId
             AND (bp IS NULL OR bp.gameSaveId = gsa.gameSaveId)
             ORDER BY gsa.award.id ASC
            """)
    List<GameSaveAwardEntity> findByGameSaveIdAndSeasonId(
            @Param("gameSaveId") UUID gameSaveId,
            @Param("seasonId") UUID seasonId
    );

    /**
     * Retrieves a collection of unique `GameSaveAwardEntity` objects for a specific game save ID and player ID.
     * The query ensures that the `bestScore` is the maximum score for the given game save ID, player ID, and award ID.
     * The results are ordered by award ID in ascending order and then by `bestScore` in descending order.
     *
     * @param gameSaveId the UUID of the game save to filter the awards by; must not be null.
     * @param playerId   the UUID of the player to filter the awards by; must not be null.
     * @return a collection of `GameSaveAwardEntity` objects matching the criteria.
     */
    @Query("""
                SELECT gsa
                FROM GameSaveAwardEntity gsa
                WHERE gsa.gameSaveId = :gameSaveId
                  AND gsa.bestPlayer.id = :playerId
                  AND gsa.bestScore = (
                    SELECT MAX(gsa2.bestScore)
                    FROM GameSaveAwardEntity gsa2
                    WHERE gsa2.gameSaveId = :gameSaveId
                      AND gsa2.bestPlayer.id = :playerId
                      AND gsa2.award.id = gsa.award.id
                  )
                ORDER BY gsa.award.id ASC, gsa.bestScore DESC
            """)
    Collection<GameSaveAwardEntity> findUniqueByGameSaveIdAndPlayerId(@Param("gameSaveId") UUID gameSaveId,
                                                                      @Param("playerId") UUID playerId);

    /**
     * Counts the number of distinct award IDs for a specific game save ID and player ID.
     *
     * @param gameSaveId the UUID of the game save to filter the awards by; must not be null.
     * @param playerId   the UUID of the player to filter the awards by; must not be null.
     * @return the count of distinct award IDs matching the criteria.
     */
    @Query("""
            SELECT COUNT(DISTINCT gsa.award.id) FROM GameSaveAwardEntity gsa
            WHERE gsa.gameSaveId = :gameSaveId
            AND gsa.bestPlayer.id = :playerId
            """)
    int countDistinctAwardId(@Param("gameSaveId") UUID gameSaveId,
                             @Param("playerId") UUID playerId);

    /**
     * Retrieves a list of `GameSaveAwardEntity` objects filtered by game save ID, season ID, and game save player ID.
     *
     * @param gameSaveId       the UUID of the game save to filter the awards by; must not be null.
     * @param seasonId         the UUID of the season to filter the awards by; must not be null.
     * @param gameSavePlayerId the UUID of the game save player to filter the awards by; must not be null.
     * @return a list of `GameSaveAwardEntity` objects matching the criteria.
     */
    @Query("""
            SELECT gsa FROM GameSaveAwardEntity gsa
            WHERE gsa.gameSaveId = :gameSaveId
            AND gsa.seasonId = :seasonId
            AND gsa.bestPlayer.id = :gameSavePlayerId
            """)
    List<GameSaveAwardEntity> findByGameSaveIdAndSeasonIdAndGameSavePlayerId(@Param("gameSaveId") UUID gameSaveId,
                                                                             @Param("seasonId") UUID seasonId,
                                                                             @Param("gameSavePlayerId") UUID gameSavePlayerId);
}
