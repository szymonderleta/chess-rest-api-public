package pl.derleta.chess.repository.game.save;

import jakarta.annotation.Nonnull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingSeasonEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


/**
 * Repository interface for performing operations on the GameSaveRankingSeasonEntity.
 * This interface extends JpaRepository, providing standard CRUD and query methods.
 * Custom query methods are also defined for more specific use cases.
 */
@Repository
public interface GameSaveRankingSeasonRepository extends JpaRepository<GameSaveRankingSeasonEntity, UUID> {

    /**
     * Retrieves a paginated list of GameSaveRankingSeasonEntity objects based on the given game save ID and ranking ID.
     * The results are ordered first by position in ascending order, and then by points in descending order.
     *
     * @param gameSaveId the UUID of the game save for which the ranking season data is being retrieved
     * @param rankingId  the ID of the ranking associated with the game save
     * @param pageable   the pagination information specifying the page number, size, and sorting options
     * @return a Page of GameSaveRankingSeasonEntity objects that match the provided game save ID and ranking ID
     */
    @Query("""
            SELECT gsrs FROM GameSaveRankingSeasonEntity gsrs
            WHERE gsrs.gameSaveId = :gameSaveId
            AND gsrs.rankingId =:rankingId
            ORDER BY gsrs.position ASC, gsrs.points DESC
            """)
    Page<GameSaveRankingSeasonEntity> findPageByGameSaveIdAndRankingId(
            @Param("gameSaveId") UUID gameSaveId,
            @Param("rankingId") Integer rankingId,
            @Nonnull Pageable pageable
    );

    /**
     * Retrieves a paginated list of GameSaveRankingSeasonEntity objects based on the given game save ID and player ID.
     * The results are ordered by ranking ID in descending order.
     *
     * @param gameSaveId       the UUID of the game save for which the ranking season data is being retrieved
     * @param gameSavePlayerId the UUID of the player associated with the game save
     * @param pageable         the pagination information specifying the page number, size, and sorting options
     * @return a Page of GameSaveRankingSeasonEntity objects that match the provided game save ID and player ID
     */
    @Query("""
            SELECT gsrs FROM GameSaveRankingSeasonEntity gsrs
            WHERE gsrs.gameSaveId = :gameSaveId
            AND gsrs.gameSavePlayer.id =:gameSavePlayerId
            ORDER BY gsrs.rankingId DESC
            """)
    Page<GameSaveRankingSeasonEntity> findPageByGameSaveIdAndPlayerId(
            @Param("gameSaveId") UUID gameSaveId,
            @Param("gameSavePlayerId") UUID gameSavePlayerId,
            @Nonnull Pageable pageable
    );

    /**
     * Retrieves the most recent GameSaveRankingSeasonEntity for a given game save ID and player ID.
     * The results are filtered and ordered by ranking ID in descending order, position in ascending order,
     * and points in descending order. Only the top result is returned.
     *
     * @param gameSaveId       the UUID of the gameSave to filter by
     * @param gameSavePlayerId the UUID of the player associated with the game save
     * @return an Optional containing the most recent GameSaveRankingSeasonEntity that matches the criteria,
     * or an empty Optional if no entity matches
     */
    @Query("""
            SELECT gsrs FROM GameSaveRankingSeasonEntity gsrs
            WHERE gsrs.gameSaveId = :gameSaveId
            AND gsrs.gameSavePlayer.id =:gameSavePlayerId
            ORDER BY gsrs.rankingId DESC, gsrs.position ASC, gsrs.points DESC
            LIMIT 1
            """)
    Optional<GameSaveRankingSeasonEntity> findLastByGameSaveIdAndPlayerId(
            @Param("gameSaveId") UUID gameSaveId,
            @Param("gameSavePlayerId") UUID gameSavePlayerId
    );

    /**
     * Retrieves a list of GameSaveRankingSeasonEntity based on the provided game save ID, ranking ID, and minimum position.
     * The results are filtered to include entities where the position is less than or equal to the given position.
     * The list is ordered by position in ascending order and by points in descending order for entities with the same position.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param rankingId  the unique identifier of the ranking
     * @param position   the maximum position value to filter the results
     * @return a list of GameSaveRankingSeasonEntity objects matching the given criteria
     */
    @Query("""
            SELECT gsrs FROM GameSaveRankingSeasonEntity gsrs
            WHERE gsrs.gameSaveId = :gameSaveId
            AND gsrs.rankingId = :rankingId
            AND gsrs.position <= :position
            ORDER BY gsrs.position ASC, gsrs.points DESC
            """)
    List<GameSaveRankingSeasonEntity> findByGameSaveIdAndRankingIdAndMinPosition(@Param("gameSaveId") UUID gameSaveId,
                                                                                 @Param("rankingId") Integer rankingId,
                                                                                 @Param("position") Integer position);

    /**
     * Retrieves a player's ranking information based on the provided game save ID, ranking ID,
     * and game save player ID. The method filters the results to include rankings where the
     * player's ID is less than or equal to the provided player ID.
     *
     * @param gameSaveId       the unique identifier of the game save for which the ranking is being retrieved
     * @param rankingId        the unique identifier of the ranking associated with the game save
     * @param gameSavePlayerId the unique identifier of the player whose ranking information is being queried
     * @return an Optional containing the GameSaveRankingSeasonEntity matching the specified criteria,
     * or an empty Optional if no match is found
     */
    @Query("""
            SELECT gsrs FROM GameSaveRankingSeasonEntity gsrs
            WHERE gsrs.gameSaveId = :gameSaveId
            AND gsrs.rankingId = :rankingId
            AND gsrs.gameSavePlayer.id <= :gameSavePlayerId
            """)
    Optional<GameSaveRankingSeasonEntity> findPlayerRankingByGameSaveIdAndRankingId(@Param("gameSaveId") UUID gameSaveId,
                                                                                    @Param("rankingId") Integer rankingId,
                                                                                    @Param("gameSavePlayerId") UUID gameSavePlayerId);

    /**
     * Retrieves a list of GameSaveRankingSeasonEntity objects based on the given game save ID and ranking ID.
     * The results are ordered by the player's nationality ID in ascending order, position in ascending order,
     * and points in descending order.
     *
     * @param gameSaveId the unique identifier of the game save for which the ranking season data is being retrieved
     * @param rankingId  the unique identifier of the ranking associated with the game save
     * @return a list of GameSaveRankingSeasonEntity objects matching the specified game save ID and ranking ID,
     * ordered by nationality, position, and points
     */
    @Query("""
            SELECT gsrs FROM GameSaveRankingSeasonEntity gsrs
            WHERE gsrs.gameSaveId = :gameSaveId
              AND gsrs.rankingId = :rankingId
            ORDER BY gsrs.gameSavePlayer.nationality.id, gsrs.position ASC, gsrs.points DESC
            """)
    List<GameSaveRankingSeasonEntity> findAllByGameSaveIdAndRankingIdOrderByNationalityAndPosition(
            @Param("gameSaveId") UUID gameSaveId,
            @Param("rankingId") Integer rankingId
    );

    /**
     * Retrieves a list of GameSaveRankingSeasonEntity objects based on the provided game save ID.
     * The results are ordered by position in ascending order, and for entities with the same position,
     * by points in descending order.
     *
     * @param gameSaveId the unique identifier of the game save for which the ranking season data is being retrieved
     * @return a list of GameSaveRankingSeasonEntity objects matching the specified game save ID,
     * ordered by position (ascending) and points (descending)
     */
    @Query("""
            SELECT gsrs FROM GameSaveRankingSeasonEntity gsrs
            WHERE gsrs.gameSaveId = :gameSaveId
            ORDER BY gsrs.position ASC, gsrs.points DESC
            """)
    List<GameSaveRankingSeasonEntity> findAllByGameSaveId(@Param("gameSaveId") UUID gameSaveId);

}
