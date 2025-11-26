package pl.derleta.chess.repository.season;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.season.SeasonPhaseGroupEntity;

import java.util.List;
import java.util.UUID;


/**
 * Repository interface for managing persistence operations on SeasonPhaseGroupEntity.
 * Extends JpaRepository to provide basic CRUD operations and custom query capabilities.
 * This repository is responsible for interacting with the database layer for season phase group data.
 */
@Repository
public interface SeasonPhaseGroupRepository extends JpaRepository<SeasonPhaseGroupEntity, UUID> {


    /**
     * Finds all phase groups associated with a specific phase.
     *
     * @param phaseId the ID of the phase
     * @return a list of SeasonPhaseGroupEntity objects
     */
    @Query("""
            SELECT spg FROM SeasonPhaseGroupEntity spg
            WHERE spg.phase.id = :phaseId
            ORDER BY spg.groupId ASC
            """)
    List<SeasonPhaseGroupEntity> findByPhaseId(@Param("phaseId") UUID phaseId);

    /**
     * Retrieves a list of SeasonPhaseGroupEntity objects that match the given game save ID,
     * season ID, and a set of status IDs, ordered by their update timestamps in descending order.
     *
     * @param gameSaveId the identifier of the game save
     * @param seasonId   the identifier of the season
     * @param statusIds  an array of status identifiers to filter the results
     * @return a list of SeasonPhaseGroupEntity objects matching the provided criteria
     */
    @Query("""
             SELECT spg FROM SeasonPhaseGroupEntity spg
             WHERE spg.gameSave.id = :gameSaveId
            AND spg.season.id = :seasonId
            AND spg.status.id IN :statusIds
            ORDER BY spg.updatedAt DESC
            """)
    List<SeasonPhaseGroupEntity> findByGameSaveIdAndSeasonIdAndStatusContains(@Param("gameSaveId") UUID gameSaveId,
                                                                              @Param("seasonId") UUID seasonId,
                                                                              @Param("statusIds") int[] statusIds);

    /**
     * Retrieves a list of SeasonPhaseGroup objects that are associated with a specific game save ID,
     * season ID, and start during a specified month. The results are filtered to only include entries
     * where the related tournament phase was updated at the start of that month and are ordered by
     * the update timestamps of the associated tournament phases in descending order.
     *
     * @param gameSaveId the identifier of the game save
     * @param seasonId   the identifier of the season
     * @param month      the numeric representation of the month to filter by (e.g., 1 for January, 12 for December)
     * @return a list of SeasonPhaseGroup objects that meet the provided criteria
     */
    @Query(value = """
            SELECT spg.* FROM season_phase_group spg
              JOIN season_tournament_phase stp ON stp.id = spg.phase_id
              JOIN season_tournament st ON st.id = spg.tournament_id
              JOIN temp_tournament_phases ttp ON ttp.tournament_id = st.tournament_id AND ttp.phase_id = stp.phase_id
            WHERE spg.game_save_id = :gameSaveId
              AND spg.season_id = :seasonId
              AND ttp.starting_month = :month
              AND ttp.updated_at_month_start = true
            ORDER BY stp.updated_at DESC
            """, nativeQuery = true)
    List<SeasonPhaseGroupEntity> findGroupsStartsInMonth(@Param("gameSaveId") UUID gameSaveId,
                                                         @Param("seasonId") UUID seasonId,
                                                         @Param("month") int month);

    /**
     * Retrieves a list of SeasonPhaseGroupEntity objects that match the given game save ID,
     * tournament ID, and a set of status IDs, ordered by their update timestamps in descending order.
     *
     * @param gameSaveId   the identifier of the game save
     * @param tournamentId the identifier of the tournament
     * @param statusIds    an array of status identifiers to filter the results
     * @return a list of SeasonPhaseGroupEntity objects matching the provided criteria
     */
    @Query("""
            SELECT spg FROM SeasonPhaseGroupEntity spg
            WHERE spg.gameSave.id = :gameSaveId
            AND spg.tournament.id = :tournamentId
            AND spg.status.id IN :statusIds
            ORDER BY spg.updatedAt DESC
            """)
    List<SeasonPhaseGroupEntity> findByGameSaveIdAndTournamentIdAndStatusContains(@Param("gameSaveId") UUID gameSaveId,
                                                                                  @Param("tournamentId") UUID tournamentId,
                                                                                  @Param("statusIds") int[] statusIds);
}
