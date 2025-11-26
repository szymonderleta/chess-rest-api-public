package pl.derleta.chess.repository.game.save;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingHistoryEntity;

import java.sql.Date;
import java.util.List;
import java.util.UUID;


/**
 * Repository interface for managing `GameSaveRankingHistoryEntity` entities.
 * Extends the `JpaRepository` to provide CRUD operations and custom query methods.
 */
@Repository
public interface GameSaveRankingHistoryRepository extends JpaRepository<GameSaveRankingHistoryEntity, UUID> {

    /**
     * Retrieves a list of `GameSaveRankingHistoryEntity` objects filtered by game save ID, player ID,
     * and a date greater than the specified value. The results are ordered in descending order by date.
     *
     * @param gameSaveId the UUID of the game save to filter the entities by.
     * @param playerId   the ID of the player to filter the entities by.
     * @param fromDate   the date to filter the entities by, retrieving only those with a date greater than this value.
     * @return a list of `GameSaveRankingHistoryEntity` objects matching the specified criteria.
     */
    @Query("""
            SELECT gsrh FROM GameSaveRankingHistoryEntity gsrh
                        WHERE gsrh.gameSaveId = :gameSaveId
                        AND gsrh.playerId = :playerId
                        AND gsrh.date > :fromDate
                        ORDER BY gsrh.date DESC
            """)
    List<GameSaveRankingHistoryEntity> findByGameSaveIdAndPlayerIdAndDateGreaterThan(
            @Param("gameSaveId") UUID gameSaveId,
            @Param("playerId") Long playerId,
            @Param("fromDate") Date fromDate
    );

}
