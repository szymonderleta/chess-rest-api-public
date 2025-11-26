package pl.derleta.chess.repository.season;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.season.SeasonTournamentEntity;

import java.util.List;
import java.util.UUID;


/**
 * Repository interface for managing persistence operations on SeasonTournamentEntity.
 * Extends JpaRepository to provide basic CRUD operations and custom query capabilities.
 * This repository is responsible for interacting with the database layer for season tournament data.
 */
@Repository
public interface SeasonTournamentRepository extends JpaRepository<SeasonTournamentEntity, UUID> {
    /**
     * Finds all tournaments associated with a specific season.
     *
     * @param seasonId the ID of the season
     * @return a list of SeasonTournamentEntity objects
     */
    @Query("""
            SELECT st FROM SeasonTournamentEntity st
            WHERE st.season.id = :seasonId
            ORDER BY st.tournament.id ASC
            """)
    List<SeasonTournamentEntity> findBySeasonId(@Param("seasonId") UUID seasonId);

    /**
     * Retrieves a list of SeasonTournamentEntity objects based on the provided game save ID, season ID,
     * and an array of status IDs. The results are ordered by the most recently updated records.
     *
     * @param gameSaveId the ID of the game save
     * @param seasonId   the ID of the season
     * @param statusIds  the array of status IDs to filter by
     * @return a list of SeasonTournamentEntity objects matching the criteria
     */
    @Query("""
            SELECT st FROM SeasonTournamentEntity st
            WHERE st.gameSave.id = :gameSaveId
            AND st.season.id = :seasonId
            AND st.status.id IN :statusIds
            ORDER BY st.updatedAt DESC
            """)
    List<SeasonTournamentEntity> findByGameSaveIdAndSeasonIdAndStatusContains(@Param("gameSaveId") UUID gameSaveId,
                                                                              @Param("seasonId") UUID seasonId,
                                                                              @Param("statusIds") int[] statusIds);

    /**
     * Retrieves a list of SeasonTournamentEntity objects associated with a specific game save ID
     * and season ID. The results are ordered by the most recently updated records.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param seasonId   the unique identifier of the season
     * @return a list of SeasonTournamentEntity objects that match the specified game save ID and season ID
     */
    @Query("""
            SELECT st FROM SeasonTournamentEntity st
            WHERE st.gameSave.id = :gameSaveId
            AND st.season.id = :seasonId
            ORDER BY st.updatedAt DESC
            """)
    List<SeasonTournamentEntity> findByGameSaveIdAndSeasonId(@Param("gameSaveId") UUID gameSaveId,
                                                             @Param("seasonId") UUID seasonId);

    /**
     * Retrieves a list of SeasonTournamentEntity objects based on the provided game save ID,
     * season ID, and an array of tournament IDs. The results are ordered by the most
     * recently updated records.
     *
     * @param gameSaveId    the unique identifier of the game save
     * @param seasonId      the unique identifier of the season
     * @param tournamentIds an array of tournament IDs to filter by
     * @return a list of SeasonTournamentEntity objects matching the specified criteria
     */
    @Query("""
            SELECT st FROM SeasonTournamentEntity st
            WHERE st.gameSave.id = :gameSaveId
            AND st.season.id = :seasonId
            AND st.tournament.id IN :tournamentIds
            ORDER BY st.updatedAt DESC
            """)
    List<SeasonTournamentEntity> findBySeasonIdAndTournamentId(@Param("gameSaveId") UUID gameSaveId,
                                                               @Param("seasonId") UUID seasonId,
                                                               @Param("tournamentIds") int[] tournamentIds);

}
