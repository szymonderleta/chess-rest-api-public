package pl.derleta.chess.repository.game.save;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.game.save.GameSaveMedalEntity;

import java.util.Collection;
import java.util.List;
import java.util.UUID;


/**
 * Repository interface for managing GameSaveMedalEntity entities.
 * Provides methods to query game save medal data based on specific criteria.
 */
@Repository
public interface GameSaveMedalRepository extends JpaRepository<GameSaveMedalEntity, UUID> {

    /**
     * Retrieves a list of GameSaveMedalEntity objects that match the specified gameSaveId, seasonId,
     * and gameSavePlayerId. The results are ordered by the trophy ID in ascending order.
     *
     * @param gameSaveId       the unique identifier of the game save
     * @param seasonId         the unique identifier of the season
     * @param gameSavePlayerId the unique identifier of the game save player
     * @return a list of GameSaveMedalEntity objects that match the specified criteria
     */
    @Query("""
            SELECT gsm FROM GameSaveMedalEntity gsm
            WHERE gsm.gameSaveId = :gameSaveId
            AND gsm.seasonId = :seasonId
            AND gsm.gameSavePlayer.id = :gameSavePlayerId
            ORDER BY gsm.trophy.id ASC
            """)
    List<GameSaveMedalEntity> findByGameSaveIdAndSeasonIdAndPlayerId(@Param("gameSaveId") UUID gameSaveId,
                                                                     @Param("seasonId") UUID seasonId,
                                                                     @Param("gameSavePlayerId") UUID gameSavePlayerId);

    /**
     * Retrieves a list of GameSaveMedalEntity objects that match the specified gameSaveId, seasonId, and a collection of tournament IDs.
     * The results are ordered by trophy ID in ascending order.
     *
     * @param gameSaveId    the unique identifier of the game save
     * @param seasonId      the unique identifier of the season
     * @param tournamentIds the collection of trophy IDs to filter the results
     * @return a list of GameSaveMedalEntity that matches the specified criteria
     */
    @Query("""
            SELECT gsm FROM GameSaveMedalEntity gsm
            WHERE gsm.gameSaveId = :gameSaveId
            AND gsm.seasonId = :seasonId
            AND gsm.trophy.id IN :tournamentIds
            ORDER BY gsm.trophy.id ASC
            """)
    List<GameSaveMedalEntity> findByGameSaveIdAndSeasonIdAndTournamentIds(@Param("gameSaveId") UUID gameSaveId,
                                                                          @Param("seasonId") UUID seasonId,
                                                                          @Param("tournamentIds") Collection<Integer> tournamentIds);

    /**
     * Retrieves a list of GameSaveMedalEntity objects based on the specified game save ID, player ID, and year.
     * This query joins the GameSaveMedalEntity and GameSaveSeasonEntity tables to filter results.
     * The results are ordered by the trophy ID in ascending order.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param playerId   the unique identifier of the player
     * @param year       the year associated with the game save season
     * @return a list of GameSaveMedalEntity objects that match the specified criteria
     */
    @Query("""
            SELECT gsm FROM GameSaveMedalEntity gsm, GameSaveSeasonEntity gss
            WHERE gsm.gameSaveId = :gameSaveId
            AND gsm.gameSavePlayer.id = :playerId
            AND gss.gameSave.id = :gameSaveId
            AND gss.year= :year
            AND gsm.seasonId = gss.id
            ORDER BY gsm.trophy.id ASC
            """)
    List<GameSaveMedalEntity> findByGameSaveIdAndPlayerIdAndYear(@Param("gameSaveId") UUID gameSaveId,
                                                                 @Param("playerId") UUID playerId,
                                                                 @Param("year") int year);
    /**
     * Retrieves all medals for players who have the maximum number of gold trophies in a specific game save and season.
     * The query identifies players with the highest count of gold trophies and fetches all their medals, ordered by trophy ID.
     *
     * @param gameSaveId   the unique identifier of the game save
     * @param seasonId     the unique identifier of the season
     * @param goldTrophyId the identifier of the gold trophy
     * @return a list of GameSaveMedalEntity objects representing all medals of the top gold medal owners
     */
    @Query(value = """
            SELECT gsm.* FROM game_save_medal gsm
            WHERE gsm.game_save_id = :gameSaveId
              AND gsm.season_id = :seasonId
              AND gsm.game_save_player_id IN (
                /* players with the maximal count of gold trophies */
                SELECT player_id FROM (
                  SELECT game_save_player_id AS player_id, COUNT(*) AS cnt
                  FROM game_save_medal
                  WHERE game_save_id = :gameSaveId
                    AND season_id = :seasonId
                    AND trophy_id = :goldTrophyId
                  GROUP BY game_save_player_id
                ) t
                WHERE cnt = (
                  /* the maximum gold count among players in this gameSave+season */
                  SELECT MAX(cnt) FROM (
                    SELECT COUNT(*) AS cnt
                    FROM game_save_medal
                    WHERE game_save_id = :gameSaveId
                      AND season_id = :seasonId
                      AND trophy_id = :goldTrophyId
                    GROUP BY game_save_player_id
                  ) t2
                )
              )
            ORDER BY gsm.trophy_id
            """, nativeQuery = true)
    List<GameSaveMedalEntity> findAllMedalsFromTopMedalOwnersInSeason(@Param("gameSaveId") UUID gameSaveId,
                                                                      @Param("seasonId") UUID seasonId,
                                                                      @Param("goldTrophyId") Integer goldTrophyId);
}
