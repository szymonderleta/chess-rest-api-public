package pl.derleta.chess.repository.game.save;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementCounterEntity;
import pl.derleta.chess.domain.entity.game.save.id.GameSaveAchievementCounterId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Repository
public interface GameSaveAchievementCounterRepository extends JpaRepository<GameSaveAchievementCounterEntity, GameSaveAchievementCounterId> {

    /**
     * Retrieves a specific `GameSaveAchievementCounterEntity` based on the game save ID and achievement ID.
     *
     * @param gameSaveId    the UUID of the game save to filter the entity by; must not be null.
     * @param achievementId the ID of the achievement to filter the entity by; must not be null.
     * @return an `Optional` containing the `GameSaveAchievementCounterEntity` if found, or empty if not found.
     */
    @Query("""
            SELECT gsac FROM GameSaveAchievementCounterEntity gsac
            WHERE gsac.id.gameSaveId = :gameSaveId
            AND gsac.id.achievementId = :achievementId
            """)
    Optional<GameSaveAchievementCounterEntity> findByGameSaveIdAndTypeId(
            @Param("gameSaveId") UUID gameSaveId,
            @Param("achievementId") Integer achievementId
    );

    /**
     * Retrieves a list of `GameSaveAchievementCounterEntity` objects for a specific game save ID.
     * The results are ordered by the achievement ID in ascending order.
     *
     * @param gameSaveId the UUID of the game save to filter the entities by; must not be null.
     * @return a list of `GameSaveAchievementCounterEntity` objects matching the specified game save ID.
     */
    @Query("""
            SELECT gsac FROM GameSaveAchievementCounterEntity gsac
            WHERE gsac.id.gameSaveId = :gameSaveId
            ORDER BY gsac.id.achievementId ASC
            """)
    List<GameSaveAchievementCounterEntity> findByGameSaveId(@Param("gameSaveId") UUID gameSaveId);

}
