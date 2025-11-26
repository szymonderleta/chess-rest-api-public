package pl.derleta.chess.repository.game.save;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementEntity;
import pl.derleta.chess.domain.entity.game.save.id.GameSaveAchievementId;
import pl.derleta.chess.domain.entity.view.VAchievementProgressEntity;

import java.util.List;
import java.util.UUID;


/**
 * Repository interface for managing persistence operations on GameSaveAchievement entities.
 * Extends JpaRepository to provide CRUD operations and query execution capabilities.
 * This repository focuses on the association between game save data and achievements.
 */
@Repository
public interface GameSaveAchievementRepository extends JpaRepository<GameSaveAchievementEntity, GameSaveAchievementId> {

    /**
     * Retrieves a list of GameSaveAchievementEntity records based on the specified game save ID and achievement type ID.
     *
     * @param gameSaveId the ID of the game save for which the achievements are being retrieved; must not be null
     * @param typeId     the ID of the achievement type for filtering the achievements; must not be null
     * @return a list of GameSaveAchievementEntity instances that match the provided game save ID and achievement type ID, or an empty list if no matches are found
     */
    @Query("""
            SELECT gsa FROM GameSaveAchievementEntity gsa
            WHERE gsa.id.gameSaveId = :gameSaveId
            AND gsa.achievement.type.id = :typeId
            """)
    List<GameSaveAchievementEntity> findByGameSaveIdAndTypeId(
            @Param("gameSaveId") UUID gameSaveId,
            @Param("typeId") Integer typeId
    );

    /**
     * Retrieves the achievement progress for a specific game save ID.
     *
     * @param gameSaveId the UUID of the game save for which the achievement progress is being retrieved must not be null.
     * @return a `VAchievementProgressEntity` instance representing the achievement progress for the specified game save ID,
     * or null if no progress is found.
     */
    @Query("""
            SELECT vap FROM VAchievementProgressEntity vap
            WHERE vap.gameSaveId = :gameSaveId
            """)
    VAchievementProgressEntity findProgressByGameSaveId(
            @Param("gameSaveId") UUID gameSaveId
    );

    /**
     * Retrieves all achievement records for a specific game save ID, ordered by achievement ID.
     *
     * @param gameSaveId the UUID of the game save for which the achievements are being retrieved must not be null.
     * @return a list of `GameSaveAchievementEntity` instances representing all achievements for the specified game save ID,
     * ordered by their achievement ID.
     */
    @Query("""
            SELECT gsa FROM GameSaveAchievementEntity gsa
            WHERE gsa.id.gameSaveId = :gameSaveId
            ORDER BY gsa.achievement.id
            """)
    List<GameSaveAchievementEntity> findAllByGameSaveId(@Param("gameSaveId") UUID gameSaveId);

}
