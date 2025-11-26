package pl.derleta.chess.repository.game;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.game.GameEntity;

import java.sql.Date;
import java.util.List;
import java.util.UUID;


@Repository
public interface GameRepository extends JpaRepository<GameEntity, UUID> {

    /**
     * Finds games by game save ID, player ID, and status ID.
     *
     * @param gameSaveId the UUID of the game save
     * @param playerId   the UUID of the player (either black or white)
     * @param statusId   the ID of the game status
     * @param pageable   the pagination information
     * @return a paginated list of `GameEntity` objects matching the criteria, ordered by date in descending order
     */
    @Query("""
            SELECT g FROM GameEntity g
            WHERE g.gameSaveId = :gameSaveId
            AND (g.blackPlayer.id = :playerId OR g.whitePlayer.id = :playerId)
            AND g.status.id = :statusId
            ORDER BY g.date DESC
            """)
    Page<GameEntity> findGamesByGameSaveIdAndPlayerIdAndStatus(@Param("gameSaveId") UUID gameSaveId,
                                                               @Param("playerId") UUID playerId,
                                                               @Param("statusId") Integer statusId,
                                                               Pageable pageable);

    /**
     * Finds games by game save ID, player ID, and a date range.
     *
     * @param gameSaveId the UUID of the game save
     * @param playerId   the UUID of the player (either black or white)
     * @param startDate  the start date of the range
     * @param endDate    the end date of the range
     * @return a list of `GameEntity` objects matching the criteria, ordered by date in ascending order
     */
    @Query("""
            SELECT g FROM GameEntity g
            WHERE g.gameSaveId = :gameSaveId
            AND (g.blackPlayer.id = :playerId OR g.whitePlayer.id = :playerId)
            AND g.date BETWEEN :startDate AND :endDate
            ORDER BY g.date ASC
            """)
    List<GameEntity> findByGameSaveIdAndPlayerIdAndDateBetween(@Param("gameSaveId") UUID gameSaveId,
                                                               @Param("playerId") UUID playerId,
                                                               @Param("startDate") Date startDate,
                                                               @Param("endDate") Date endDate);

    /**
     * Finds games by game save ID, season ID, and a list of status IDs.
     *
     * @param gameSaveId the UUID of the game save
     * @param seasonId   the UUID of the season
     * @param statusIds  an array of status IDs to filter by
     * @return a list of `GameEntity` objects matching the criteria, ordered by date in descending order
     */
    @Query("""
            SELECT g FROM GameEntity g
            WHERE g.gameSaveId = :gameSaveId
            AND g.seasonId = :seasonId
            AND g.status.id IN :statusIds
            ORDER BY g.date DESC
            """)
    List<GameEntity> findByGameSaveIdAndSeasonIdAndStatusContains(@Param("gameSaveId") UUID gameSaveId,
                                                                  @Param("seasonId") UUID seasonId,
                                                                  @Param("statusIds") int[] statusIds);

    /**
     * Counts the number of games against players with specific chess titles in a season.
     *
     * @param gameSaveId       the UUID of the game save
     * @param seasonId         the UUID of the season
     * @param gameSavePlayerId the UUID of the player in the game save
     * @param chessTitles      a list of chess title IDs to filter by
     * @return the count of games matching the criteria
     */
    @Query("""
            SELECT count(DISTINCT g) FROM GameEntity g
            JOIN g.whitePlayer.titles wt
            JOIN g.blackPlayer.titles bt
            WHERE g.gameSaveId = :gameSaveId
            AND g.seasonId = :seasonId
            AND (
                (g.blackPlayer.id = :gameSavePlayerId AND wt.id IN :chessTitles)
                OR
                (g.whitePlayer.id = :gameSavePlayerId AND bt.id IN :chessTitles)
            )
            """)
    int countGamesAgainstChessTitlesOwnersInSeason(@Param("gameSaveId") UUID gameSaveId,
                                                   @Param("seasonId") UUID seasonId,
                                                   @Param("gameSavePlayerId") UUID gameSavePlayerId,
                                                   @Param("chessTitles") List<Integer> chessTitles
    );

    /**
     * Counts the number of tournament wins in a season for a specific player.
     *
     * @param gameSaveId       the UUID of the game save
     * @param seasonId         the UUID of the season
     * @param gameSavePlayerId the UUID of the player in the game save
     * @param tournamentsIds   a list of tournament IDs to filter by
     * @return the count of tournament wins matching the criteria
     */
    @Query("""
            SELECT count(DISTINCT g) FROM GameEntity g
            JOIN g.blackPlayerScore bps
            JOIN g.whitePlayerScore wps
            WHERE g.gameSaveId = :gameSaveId
            AND g.seasonId = :seasonId
            AND g.tournament.id IN :tournamentsIds
            AND (
                (g.blackPlayer.id = :gameSavePlayerId AND bps.result.id = 1)
                OR
                (g.whitePlayer.id = :gameSavePlayerId AND wps.result.id = 1)
            )
            """)
    int countTournamentsWinsInSeason(UUID gameSaveId, UUID seasonId, UUID gameSavePlayerId, List<Integer> tournamentsIds);

    /**
     * Finds games by game save ID, season tournament ID, and status IDs.
     * The tournamentId parameter refers to a SeasonTournamentEntity ID.
     *
     * @param gameSaveId   the UUID of the game save
     * @param tournamentId the UUID of the season tournament (SeasonTournamentEntity)
     * @param statusIds    array of status IDs to filter by
     * @return list of GameEntity objects matching the criteria, ordered by date DESC
     */
    @Query("""
            SELECT g FROM GameEntity g
            JOIN SeasonTournamentEntity st ON st.id = :tournamentId
            WHERE g.gameSaveId = :gameSaveId
            AND g.tournament.id = st.tournament.id
            AND g.status.id IN :statusIds
            ORDER BY g.date DESC
            """)
    List<GameEntity> findByGameSaveIdAndTournamentIdAndStatusContains(@Param("gameSaveId") UUID gameSaveId,
                                                                      @Param("tournamentId") UUID tournamentId,
                                                                      @Param("statusIds") int[] statusIds);

    /**
     * Finds games by game save ID and a date range.
     * <p>
     * This method retrieves a list of `GameEntity` objects that belong to the specified game save
     * and fall within the given date range. The results are ordered by the game date in ascending order.
     *
     * @param gameSaveId the UUID of the game save to filter by (not null)
     * @param startDate  the start date of the range (inclusive, not null)
     * @param endDate    the end date of the range (inclusive, not null)
     * @return a list of `GameEntity` objects matching the criteria, ordered by date in ascending order
     */
    @Query("""
            SELECT g FROM GameEntity g
            WHERE g.gameSaveId = :gameSaveId
            AND g.date BETWEEN :startDate AND :endDate
            ORDER BY g.date ASC
            """)
    List<GameEntity> findByGameSaveIdAndDateBetween(@Param("gameSaveId") UUID gameSaveId,
                                                    @NonNull @Param("startDate") Date startDate,
                                                    @NonNull @Param("endDate") Date endDate);

    /**
     * Finds all games won by black players who have the most black wins in a specific season.
     * <p>
     * This query identifies the player(s) with the maximum number of black wins in a given game save
     * and season, and retrieves all their winning games as black players. The results are ordered
     * by the game date in ascending order.
     * <p>
     * Query Details:
     * - Filters games by `gameSaveId` and `seasonId`.
     * - Considers only games where the black player has won (`blackPlayerScore.result.id = 1`).
     * - Uses a subquery to find the player(s) with the maximum number of black wins.
     * - Returns all games for the identified player(s), ordered by date.
     *
     * @param gameSaveId the UUID of the gameSave to filter by
     * @param seasonId   the UUID of the season to filter by
     * @return a list of `GameEntity` objects representing all games won by the black player(s)
     * with the most wins, ordered by date in ascending order
     */
    @Query("""
            SELECT g FROM GameEntity g
            WHERE g.gameSaveId = :gameSaveId
            AND g.seasonId = :seasonId
            AND g.blackPlayerScore.result.id = 1
            AND g.blackPlayer.id IN (
                SELECT g2.blackPlayer.id
                FROM GameEntity g2
                WHERE g2.gameSaveId = :gameSaveId
                AND g2.seasonId = :seasonId
                AND g2.blackPlayerScore.result.id = 1
                GROUP BY g2.blackPlayer.id
                HAVING COUNT(g2) = (
                    SELECT MAX(winCounts.cnt)
                    FROM (
                        SELECT COUNT(g3) as cnt
                        FROM GameEntity g3
                        WHERE g3.gameSaveId = :gameSaveId
                        AND g3.seasonId = :seasonId
                        AND g3.blackPlayerScore.result.id = 1
                        GROUP BY g3.blackPlayer.id
                    ) winCounts
                )
            )
            ORDER BY g.date ASC
            """)
    List<GameEntity> findMostBlackWinsGamesPlayers(@Param("gameSaveId") UUID gameSaveId,
                                                   @Param("seasonId") UUID seasonId);


    /**
     * Finds all games with checkmate wins in a specific game save and season.
     * <p>
     * This query retrieves games where either the white player won by checkmate
     * (type ID = 1) or the black player won by checkmate (type ID = 2).
     * The results are filtered by the provided game save ID and season ID
     * and are ordered by the game date in ascending order.
     *
     * @param gameSaveId the UUID of the game save to filter by (not null)
     * @param seasonId   the UUID of the season to filter by (not null)
     * @return a list of `GameEntity` objects representing games with checkmate wins,
     * ordered by date in ascending order
     */
    @Query("""
            SELECT g FROM GameEntity g
            WHERE g.gameSaveId = :gameSaveId
            AND g.seasonId = :seasonId
            AND (g.whitePlayerScore.type.id = 1 OR g.blackPlayerScore.type.id = 2)
            ORDER BY g.date ASC
            """)
    List<GameEntity> findCheckmateWinsGames(@Param("gameSaveId") UUID gameSaveId,
                                            @Param("seasonId") UUID seasonId);

    /**
     * Finds all winning games in specific tournaments for a given game save and season.
     * <p>
     * This query retrieves games where either the white player or the black player has won
     * (indicated by `whitePlayerScore.result.id = 1` or `blackPlayerScore.result.id = 1`).
     * The results are filtered by the provided game save ID, season ID, and a list of tournament IDs.
     * The games are ordered by their date in ascending order.
     *
     * @param gameSaveId    the UUID of the game save to filter by (not null)
     * @param seasonId      the UUID of the season to filter by (not null)
     * @param tournamentIds a list of tournament IDs to filter by (not null)
     * @return a list of `GameEntity` objects representing the winning games, ordered by date in ascending order
     */
    @Query("""
            SELECT g FROM GameEntity g
            WHERE g.gameSaveId = :gameSaveId
            AND g.seasonId = :seasonId
            AND g.tournament.id IN :tournamentIds
            AND (g.whitePlayerScore.result.id = 1 OR g.blackPlayerScore.result.id = 1)
            ORDER BY g.date ASC
            """)
    List<GameEntity> findAllWinningGamesInTournaments(@Param("gameSaveId") UUID gameSaveId,
                                                      @Param("seasonId") UUID seasonId,
                                                      @Param("tournamentIds") List<Integer> tournamentIds);


    /**
     * Finds all games in which a specific player has won, either as a white or black player,
     * within a given game save and season. The results are ordered by the game date in ascending order.
     *
     * @param gameSaveId       the UUID of the game save to filter by (not null)
     * @param seasonId         the UUID of the season to filter by (not null)
     * @param gameSavePlayerId the UUID of the player whose wins are being queried (not null)
     * @param winResultId      the ID representing a win result (e.g., 1 for a win) (not null)
     * @return a list of `GameEntity` objects representing the games where the specified player won,
     * ordered by date in ascending order
     */
    @Query("""
            SELECT g FROM GameEntity g
            WHERE g.gameSaveId = :gameSaveId
            AND g.seasonId = :seasonId
            AND (
               (g.whitePlayer.id = :gameSavePlayerId AND g.whitePlayerScore.result.id = :winResultId)
               OR
               (g.blackPlayer.id = :gameSavePlayerId AND g.blackPlayerScore.result.id = :winResultId)
            )
            ORDER BY g.date ASC
            """)
    List<GameEntity> findPlayerWinsGames(@Param("gameSaveId") UUID gameSaveId,
                                         @Param("seasonId") UUID seasonId,
                                         @Param("gameSavePlayerId") UUID gameSavePlayerId,
                                         @Param("winResultId") int winResultId);

    /**
     * Finds all games where a specific player won by checkmate in a given game save and season.
     * <p>
     * This query retrieves games where the specified player achieved a checkmate win,
     * either as white (type ID = 1) or as black (type ID = 2).
     * The results are filtered by the provided game save ID and season ID,
     * and are ordered by the game date in ascending order.
     *
     * @param gameSaveId       the UUID of the game save to filter by (not null)
     * @param seasonId         the UUID of the season to filter by (not null)
     * @param gameSavePlayerId the UUID of the player whose checkmate wins are being queried (not null)
     * @return a list of `GameEntity` objects representing the games where the player won by checkmate,
     * ordered by date in ascending order
     */
    @Query("""
            SELECT g FROM GameEntity g
            WHERE g.gameSaveId = :gameSaveId
            AND g.seasonId = :seasonId
            AND (
               (g.whitePlayer.id = :gameSavePlayerId AND g.whitePlayerScore.type.id = 1)
               OR
               (g.blackPlayer.id = :gameSavePlayerId AND g.blackPlayerScore.type.id = 2)
            )
            ORDER BY g.date ASC
            """)
    List<GameEntity> findPlayerCheckmateWinsGames(@Param("gameSaveId") UUID gameSaveId,
                                                  @Param("seasonId") UUID seasonId,
                                                  @Param("gameSavePlayerId") UUID gameSavePlayerId);

    /**
     * Finds all games where a specific player won in given tournaments within a game save and season.
     * <p>
     * This query retrieves games where the specified player achieved a win, either as a white or black player,
     * in specific tournaments. The results are filtered by game save ID, season ID, tournament IDs, and win result ID.
     * The games are ordered by their date in ascending order.
     * </p>
     *
     * @param gameSaveId       the UUID of the game save to filter by (not null)
     * @param seasonId         the UUID of the season to filter by (not null)
     * @param gameSavePlayerId the UUID of the player whose tournament wins are being queried (not null)
     * @param tournamentIds    a list of tournament IDs to filter by (not null)
     * @param winResultId      the ID representing a win result (e.g., 1 for a win) (not null)
     * @return a list of `GameEntity` objects representing the games where the player won in tournaments,
     * ordered by date in ascending order
     */
    @Query("""
            SELECT g FROM GameEntity g
            WHERE g.gameSaveId = :gameSaveId
            AND g.seasonId = :seasonId
            AND g.tournament.id IN :tournamentIds
            AND (
               (g.whitePlayer.id = :gameSavePlayerId AND g.whitePlayerScore.result.id = :winResultId)
               OR
               (g.blackPlayer.id = :gameSavePlayerId AND g.blackPlayerScore.result.id = :winResultId)
            )
            ORDER BY g.date ASC
            """)
    List<GameEntity> findPlayerTournamentsWinsGames(@Param("gameSaveId") UUID gameSaveId,
                                                    @Param("seasonId") UUID seasonId,
                                                    @Param("gameSavePlayerId") UUID gameSavePlayerId,
                                                    @Param("tournamentIds") List<Integer> tournamentIds,
                                                    @Param("winResultId") int winResultId);

    /**
     * Finds all games for a specific player within a game save and date range.
     * <p>
     * This query retrieves games where the specified player participated either as a white or black player,
     * filtered by game save ID and a date range. The results are ordered by game date in ascending order.
     * </p>
     *
     * @param gameSaveId       the UUID of the game save to filter by (not null)
     * @param gameSavePlayerId the UUID of the player whose games are being queried (not null)
     * @param startDate        the start date of the date range (inclusive) (not null)
     * @param endDate          the end date of the date range (inclusive) (not null)
     * @return a list of `GameEntity` objects representing the player's games within the specified date range,
     * ordered by date in ascending order
     */
    @Query("""
            SELECT g FROM GameEntity g
            WHERE g.gameSaveId = :gameSaveId
            AND (g.whitePlayer.id = :gameSavePlayerId OR g.blackPlayer.id = :gameSavePlayerId)
            AND g.date BETWEEN :startDate AND :endDate
            ORDER BY g.date ASC
            """)
    List<GameEntity> findByPlayerAndGameSaveIdAndDateBetween(@Param("gameSaveId") UUID gameSaveId,
                                                             @Param("gameSavePlayerId") UUID gameSavePlayerId,
                                                             @Param("startDate") Date startDate,
                                                             @Param("endDate") Date endDate);

    /**
     * Finds a list of games by the specified game save ID and date.
     * <p>
     * This method retrieves all `GameEntity` objects that match the given `gameSaveId`
     * and `date`. The query is executed using JPQL (Java Persistence Query Language).
     *
     * @param gameSaveId the UUID of the game save to filter by (not null)
     * @param date       the specific date to filter games by (not null)
     * @return a list of `GameEntity` objects that match the specified criteria
     */
    @Query("""
            SELECT g FROM GameEntity g
            WHERE g.gameSaveId = :gameSaveId
            AND g.date = :date
            """)
    List<GameEntity> findGamesByGameSaveIdAndDate(@Param("gameSaveId") UUID gameSaveId,
                                                  @Param("date") Date date);

    /**
     * Counts the number of wins for a specific player in a tournament.
     * <p>
     * This query counts games where the player (identified by gameSavePlayerId) has won,
     * either as white or black, in a specific tournament. The tournament is identified
     * by both the SeasonTournamentEntity ID and the corresponding GameSave ID.
     *
     * @param gameSaveId       the UUID of the game save
     * @param gameSavePlayerId the UUID of the player whose wins are being counted
     * @param tournamentId     the UUID of the season tournament (SeasonTournamentEntity)
     * @param winResultId      the ID representing a win result (typically 1)
     * @return the number of wins for the player in the specified tournament
     */
    @Query("""
            SELECT COUNT(g) FROM GameEntity g
            JOIN SeasonTournamentEntity st ON st.tournament.id = g.tournament.id
            WHERE st.gameSave.id = :gameSaveId
            AND st.id = :tournamentId
            AND g.gameSaveId = :gameSaveId
            AND (
                (g.whitePlayer.id = :gameSavePlayerId AND g.whitePlayerScore.result.id = :winResultId)
                OR
                (g.blackPlayer.id = :gameSavePlayerId AND g.blackPlayerScore.result.id = :winResultId)
            )
            """)
    Integer countPlayerWinGamesInTournament(@Param("gameSaveId") UUID gameSaveId,
                                            @Param("gameSavePlayerId") UUID gameSavePlayerId,
                                            @Param("tournamentId") UUID tournamentId,
                                            @Param("winResultId") int winResultId);

    /**
     * Finds games by game save ID, player ID, and a specific date.
     * <p>
     * This method retrieves all `GameEntity` objects that match the given `gameSaveId`,
     * `gameSavePlayerId` (as either black or white player), and `date`.
     * </p>
     *
     * @param gameSaveId       the UUID of the game save to filter by (not null)
     * @param gameSavePlayerId the UUID of the player (either black or white) to filter by (not null)
     * @param date             the specific date to filter games by (not null)
     * @return a list of `GameEntity` objects that match the specified criteria
     */
    @Query("""
            SELECT g FROM GameEntity g
            WHERE g.gameSaveId = :gameSaveId
            AND (g.blackPlayer.id = :gameSavePlayerId OR g.whitePlayer.id = :gameSavePlayerId)
            AND g.date = :date
            """)
    List<GameEntity> findGamesByDateAndPlayer(@Param("gameSaveId") UUID gameSaveId,
                                              @Param("gameSavePlayerId") UUID gameSavePlayerId,
                                              @Param("date") Date date);
}
