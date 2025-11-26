package pl.derleta.chess.repository.season;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.season.SeasonTournamentPhaseEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


/**
 * Repository interface for managing persistence operations on SeasonTournamentPhaseEntity.
 * Extends JpaRepository to provide basic CRUD operations and custom query capabilities.
 * This repository is responsible for interacting with the database layer for season tournament phase data.
 */
@Repository
public interface SeasonTournamentPhaseRepository extends JpaRepository<SeasonTournamentPhaseEntity, UUID> {

    /**
     * Finds a tournament phase by tournament ID
     *
     * @param tournamentId the ID of the tournament
     * @return the SeasonTournamentPhaseEntity if found
     */
    @Query("""
            
            SELECT stp FROM SeasonTournamentPhaseEntity stp
            WHERE stp.tournament.id = :tournamentId
            ORDER BY stp.phaseId ASC
            """)
    List<SeasonTournamentPhaseEntity> findByTournamentId(
            @Param("tournamentId") UUID tournamentId);

    /**
     * Retrieves a list of SeasonTournamentPhaseEntity objects filtered by the specified game save ID, season ID,
     * and an array of status IDs. The results are ordered by the update timestamp in descending order.
     *
     * @param gameSaveId the unique identifier of the game saves to filter the tournament phases
     * @param seasonId   the unique identifier of the season to filter the tournament phases
     * @param statusIds  an array of status IDs to filter the tournament phases
     * @return a list of SeasonTournamentPhaseEntity objects matching the specified criteria
     */
    @Query("""
            SELECT stp FROM SeasonTournamentPhaseEntity stp
            WHERE stp.gameSave.id = :gameSaveId
            AND stp.season.id = :seasonId
            AND stp.status.id IN :statusIds
            ORDER BY stp.updatedAt DESC
            """)
    List<SeasonTournamentPhaseEntity> findByGameSaveIdAndSeasonIdAndStatusContains(@Param("gameSaveId") UUID gameSaveId,
                                                                                   @Param("seasonId") UUID seasonId,
                                                                                   @Param("statusIds") int[] statusIds);

    /**
     * Finds a list of season tournament phases associated with a specific game save ID and season ID.
     *
     * @param gameSaveId the ID of the game save to filter the tournament phases
     * @param seasonId   the ID of the season to filter the tournament phases
     * @return a list of SeasonTournamentPhaseEntity objects that match the specified game save ID and season ID,
     * ordered by their update timestamp in descending order
     */
    @Query("""
            SELECT stp FROM SeasonTournamentPhaseEntity stp
            WHERE stp.gameSave.id = :gameSaveId
            AND stp.season.id = :seasonId
            ORDER BY stp.updatedAt DESC
            """)
    List<SeasonTournamentPhaseEntity> findByGameSaveIdAndSeasonId(@Param("gameSaveId") UUID gameSaveId,
                                                                  @Param("seasonId") UUID seasonId);

    /**
     * Finds all season tournament phases that start within a specified month.
     *
     * @param gameSaveId the ID of the game save to filter the phases
     * @param seasonId   the ID of the season to filter the phases
     * @param month      the month in which the phases start
     * @return a list of SeasonTournamentPhaseEntity objects that match the criteria
     */
    @Query(value = """
            SELECT stp.* FROM season_tournament_phase stp
            JOIN temp_tournament_phases ttp ON ttp.id = stp.phase_id
            JOIN season_tournament st ON st.id = stp.tournament_id
            WHERE stp.game_save_id = :gameSaveId
              AND stp.season_id = :seasonId
              AND ttp.starting_month = :month
              AND ttp.updated_at_month_start = true
              AND st.tournament_id = ttp.tournament_id
            ORDER BY stp.updated_at DESC
            """, nativeQuery = true)
    List<SeasonTournamentPhaseEntity> findPhasesStartsInMonth(@Param("gameSaveId") UUID gameSaveId,
                                                              @Param("seasonId") UUID seasonId,
                                                              @Param("month") int month);

    /**
     * Finds the previous phase (phaseId - 1) within the same game save, season, and tournament
     * as the phase identified by the given currentPhaseId.
     *
     * @param currentPhaseId UUID of the current phase
     * @return Optional with the previous phase or empty if not found
     */
    @Query("""
            SELECT prev
            FROM SeasonTournamentPhaseEntity prev, SeasonTournamentPhaseEntity curr
            WHERE curr.id = :currentPhaseId
              AND prev.gameSave.id = curr.gameSave.id
              AND prev.season.id = curr.season.id
              AND prev.tournament.id = curr.tournament.id
              AND prev.phaseId = curr.phaseId - 1
            """)
    Optional<SeasonTournamentPhaseEntity> findPreviousPhase(@Param("currentPhaseId") UUID currentPhaseId);

    /**
     * Retrieves a list of SeasonTournamentPhaseEntity objects that match the specified game save ID,
     * tournament ID, and a set of status IDs. The results are ordered by their update timestamps
     * in descending order.
     *
     * @param gameSaveId   the unique identifier of the game saves to filter the tournament phases
     * @param tournamentId the unique identifier of the tournament to filter the tournament phases
     * @param statusIds    an array of status IDs to filter the tournament phases
     * @return a list of SeasonTournamentPhaseEntity objects matching the specified criteria
     */
    @Query("""
            SELECT stp FROM SeasonTournamentPhaseEntity stp
            WHERE stp.gameSave.id = :gameSaveId
            AND stp.tournament.id = :tournamentId
            AND stp.status.id IN :statusIds
            ORDER BY stp.updatedAt DESC
            """)
    List<SeasonTournamentPhaseEntity> findByGameSaveIdAndTournamentIdAndStatusContains(@Param("gameSaveId") UUID gameSaveId,
                                                                                       @Param("tournamentId") UUID tournamentId,
                                                                                       @Param("statusIds") int[] statusIds);
}
