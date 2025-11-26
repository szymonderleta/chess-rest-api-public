package pl.derleta.chess.repository.game.save;

import jakarta.annotation.Nonnull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingGlobalEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Repository
public interface GameSaveRankingGlobalRepository extends JpaRepository<GameSaveRankingGlobalEntity, UUID> {

    /**
     * Retrieves a paginated list of GameSaveRankingGlobalEntity objects for a specific game save ID.
     * The results are ordered by position in ascending order, and for entities with the same position,
     * by points in descending order.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param pageable   the pagination information (page number, size, sorting, etc.)
     * @return a Page containing the matching GameSaveRankingGlobalEntity objects
     */
    @Query("""
            SELECT gsrg FROM GameSaveRankingGlobalEntity gsrg
            WHERE gsrg.gameSaveId = :gameSaveId
            ORDER BY gsrg.position ASC, gsrg.points DESC
            """)
    Page<GameSaveRankingGlobalEntity> findPageByGameSaveId(
            @Param("gameSaveId") UUID gameSaveId,
            @Nonnull Pageable pageable
    );

    /**
     * Retrieves a specific GameSaveRankingGlobalEntity for a given game save ID and player ID.
     *
     * @param gameSaveId       the unique identifier of the game save
     * @param gameSavePlayerId the unique identifier of the player
     * @return an Optional containing the matching GameSaveRankingGlobalEntity, or empty if none found
     */
    @Query("""
            SELECT gsrg FROM GameSaveRankingGlobalEntity gsrg
            WHERE gsrg.gameSaveId = :gameSaveId
            AND gsrg.gameSavePlayer.id = :gameSavePlayerId
            """)
    Optional<GameSaveRankingGlobalEntity> findByGameSaveIdAndPlayerId(
            @Param("gameSaveId") UUID gameSaveId,
            @Param("gameSavePlayerId") UUID gameSavePlayerId
    );

    /**
     * Retrieves a list of GameSaveRankingGlobalEntity objects for a specific game save ID.
     * The results are ordered by position in ascending order, and for entities with the same position,
     * by points in descending order.
     *
     * @param gameSaveId the unique identifier of the game save
     * @return a list of matching GameSaveRankingGlobalEntity objects
     */
    @Query("""
            SELECT gsrg FROM GameSaveRankingGlobalEntity gsrg
            WHERE gsrg.gameSaveId = :gameSaveId
            ORDER BY gsrg.position ASC, gsrg.points DESC
            """)
    List<GameSaveRankingGlobalEntity> findAllByGameSaveId(@Param("gameSaveId") UUID gameSaveId);

}
