package pl.derleta.chess.repository.season;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.season.SeasonGroupPlayerEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


/**
 * Repository interface for managing persistence operations on SeasonGroupPlayerEntity.
 * Extends JpaRepository to provide basic CRUD operations and custom query capabilities.
 * This repository is responsible for interacting with the database layer for season group player data.
 */
@Repository
public interface SeasonGroupPlayerRepository extends JpaRepository<SeasonGroupPlayerEntity, UUID> {

    /**
     * Finds all group players associated with a specific group.
     *
     * @param groupId the ID of the group
     * @return a list of SeasonGroupPlayerEntity objects
     */
    @Query("""
            SELECT sgp FROM SeasonGroupPlayerEntity sgp
            WHERE sgp.group.id = :groupId
            ORDER BY sgp.position ASC
            """)
    List<SeasonGroupPlayerEntity> findByGroupId(@Param("groupId") UUID groupId);

    /**
     * Retrieves all SeasonGroupPlayerEntity records associated with the specified game save, season, and tournament.
     * The results are ordered by phase ID, group ID, and position in descending order.
     *
     * @param gameSaveId   the unique identifier of the game save; must not be null
     * @param seasonId     the unique identifier of the season; must not be null
     * @param tournamentId the unique identifier of the tournament; must not be null
     * @return a list of SeasonGroupPlayerEntity objects matching the criteria
     */
    @Query("""
            SELECT sgp FROM SeasonGroupPlayerEntity sgp
            WHERE sgp.gameSave.id = :gameSaveId AND sgp.season.id = :seasonId AND sgp.tournament.tournament.id = :tournamentId
            ORDER BY sgp.phase.id, sgp.group.id, sgp.position DESC
            """)
    List<SeasonGroupPlayerEntity> findAllByGameSaveIdAndSeasonIdAndTournamentId(@Param("gameSaveId") UUID gameSaveId,
                                                                                @Param("seasonId") UUID seasonId,
                                                                                @Param("tournamentId") Integer tournamentId);

    /**
     * Retrieves all SeasonGroupPlayerEntity records associated with the specified game save, season, tournament,
     * and a list of phase IDs. The results are ordered by phase ID, group ID, and position in descending order.
     *
     * @param gameSaveId   the unique identifier of the game save; must not be null
     * @param seasonId     the unique identifier of the season; must not be null
     * @param tournamentId the unique identifier of the tournament; must not be null
     * @param phaseIds     a list of phase IDs to filter the results; must not be null or empty
     * @return a list of SeasonGroupPlayerEntity objects matching the criteria
     */
    @Query("""
            SELECT sgp FROM SeasonGroupPlayerEntity sgp
            WHERE sgp.gameSave.id = :gameSaveId
                        AND sgp.season.id = :seasonId
                        AND sgp.tournament.tournament.id = :tournamentId
                        AND sgp.phase.phaseId IN :phaseIds
            ORDER BY sgp.phase.id, sgp.group.id, sgp.position DESC
            """)
    List<SeasonGroupPlayerEntity> findAllByParamsWithPhaseIds(@Param("gameSaveId") UUID gameSaveId,
                                                              @Param("seasonId") UUID seasonId,
                                                              @Param("tournamentId") Integer tournamentId,
                                                              @Param("phaseIds") List<Integer> phaseIds);

    /**
     * Retrieves all SeasonGroupPlayerEntity records associated with the specified phase ID.
     * The results are ordered by group ID and position in descending order.
     *
     * @param phaseId the unique identifier of the phase; must not be null
     * @return a list of SeasonGroupPlayerEntity objects matching the criteria
     */
    @Query("""
            SELECT sgp FROM SeasonGroupPlayerEntity sgp
            WHERE sgp.phase.id = :phaseId
            ORDER BY sgp.group.id, sgp.position DESC
            """)
    List<SeasonGroupPlayerEntity> findAllByPhaseId(@Param("phaseId") UUID phaseId);

    /**
     * Retrieves a list of SeasonGroupPlayerEntity objects associated with a specific tournament ID
     * and filtered by a list of phase IDs. The results are ordered by phase ID, group ID, and position
     * in descending order.
     * <p>
     * This query joins the SeasonGroupPlayerEntity table with the SeasonTournamentPhaseEntity table
     * based on the tournament ID and ensures that the phase ID matches between the two entities.
     *
     * @param tournamentId the unique identifier of the tournament; must not be null
     * @param phaseIds     an array of phase IDs to filter the results; must not be null or empty
     * @return a list of SeasonGroupPlayerEntity objects matching the criteria
     */
    @Query("""
            SELECT sgp FROM SeasonGroupPlayerEntity sgp
            JOIN SeasonTournamentPhaseEntity stp ON stp.tournament.id = sgp.tournament.id
            WHERE sgp.tournament.id = :tournamentId
            AND sgp.phase.phaseId = stp.phaseId
            AND sgp.phase.phaseId IN :phaseIds
            ORDER BY sgp.phase.id, sgp.group.id, sgp.position DESC
            """)
    List<SeasonGroupPlayerEntity> findByTournamentIdAndContainsPhaseIds(@Param("tournamentId") UUID tournamentId, @Param("phaseIds") int[] phaseIds);

    /**
     * Retrieves the most recent SeasonGroupPlayerEntity for a specific tournament and player.
     * The result is determined by ordering the entities by phase ID in descending order.
     * <p>
     * Note: The `LIMIT 1` clause is not supported in JPQL and may cause runtime errors.
     * Consider removing it and relying on Spring Data JPA's `Optional` return type
     * to fetch the first result.
     *
     * @param seasonTournamentId the unique identifier of the tournament; must not be null
     * @param gameSavePlayerId   the unique identifier of the player; must not be null
     * @return an Optional containing the most recent SeasonGroupPlayerEntity for the given tournament and player,
     * or an empty Optional if no matching entity is found
     */
    @Query("""
            SELECT sgp FROM SeasonGroupPlayerEntity sgp
            WHERE sgp.tournament.id = :tournamentId
            AND sgp.gameSavePlayer.id = :playerId
            ORDER BY sgp.phase.id DESC
            LIMIT 1
            """)
    Optional<SeasonGroupPlayerEntity> findTournamentResultForPlayer(@Param("tournamentId") UUID seasonTournamentId, @Param("playerId") UUID gameSavePlayerId);

    /**
     * Retrieves all SeasonGroupPlayerEntity records associated with the specified tournament ID.
     *
     * @param seasonTournamentId the unique identifier of the tournament; must not be null
     * @return a list of SeasonGroupPlayerEntity objects matching the given tournament ID
     */
    @Query("""
            SELECT sgp FROM SeasonGroupPlayerEntity sgp
            WHERE sgp.tournament.id = :tournamentId
            """)
    List<SeasonGroupPlayerEntity> findAllByTournamentId(@Param("tournamentId") UUID seasonTournamentId);

    /**
     * Retrieves a list of SeasonGroupPlayerEntity objects associated with a specific tournament ID
     * where the player's position is equal to 1.
     *
     * @param seasonTournamentId the unique identifier of the tournament; must not be null
     * @return a list of SeasonGroupPlayerEntity objects with position 1 for the given tournament ID
     */
    @Query("""
            SELECT sgp FROM SeasonGroupPlayerEntity sgp
            WHERE sgp.tournament.id = :tournamentId
            AND sgp.position = 1
            """)
    List<SeasonGroupPlayerEntity> findSwissWinners(@Param("tournamentId") UUID seasonTournamentId);

    /**
     * Retrieves SeasonGroupPlayerEntity objects with position 1 and the highest phaseId for the given tournament.
     *
     * @param seasonTournamentId the unique identifier of the tournament; must not be null
     * @return a list of SeasonGroupPlayerEntity objects with the highest phaseId and position 1
     */
    @Query("""
            SELECT sgp FROM SeasonGroupPlayerEntity sgp
            WHERE sgp.tournament.id = :tournamentId
            AND sgp.position = 1
            AND sgp.phase.phaseId = (
                SELECT MAX(sgp2.phase.phaseId)
                FROM SeasonGroupPlayerEntity sgp2
                WHERE sgp2.tournament.id = :tournamentId
            )
            """)
    List<SeasonGroupPlayerEntity> findTopPlayerWithHighestPhase(@Param("tournamentId") UUID seasonTournamentId);
}
