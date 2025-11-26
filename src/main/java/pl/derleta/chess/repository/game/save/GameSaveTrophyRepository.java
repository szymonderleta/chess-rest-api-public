package pl.derleta.chess.repository.game.save;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.game.save.GameSaveTrophyEntity;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for managing `GameSaveTrophyEntity` entities.
 * Provides methods for querying game save trophies based on various criteria.
 */
@Repository
public interface GameSaveTrophyRepository extends JpaRepository<GameSaveTrophyEntity, UUID> {

    /**
     * Finds all `GameSaveTrophyEntity` records associated with a specific game save ID.
     *
     * @param gameSaveId the ID of the game save to filter by.
     * @return a list of `GameSaveTrophyEntity` objects ordered by trophy ID.
     */
    @Query("""
            SELECT gst FROM GameSaveTrophyEntity gst
            WHERE gst.gameSaveId = :gameSaveId
            ORDER BY gst.trophy.id
            """)
    List<GameSaveTrophyEntity> findByGameSaveId(@Param("gameSaveId") UUID gameSaveId);

    /**
     * Finds all `GameSaveTrophyEntity` records with the best place (gold) for a specific game save ID.
     *
     * @param gameSaveId the ID of the game save to filter by.
     * @return a collection of `GameSaveTrophyEntity` objects with the best place, ordered by trophy ID.
     */
    @Query("""
            SELECT gst FROM GameSaveTrophyEntity gst
            WHERE gst.gameSaveId = :gameSaveId
            AND gst.bestPlace = 1
            ORDER BY gst.trophy.id
            """)
    Collection<GameSaveTrophyEntity> findGoldsByGameSaveId(@Param("gameSaveId") UUID gameSaveId);

    /**
     * Finds a single `GameSaveTrophyEntity` record based on game save ID and season tournament ID.
     * This query matches trophies in the game save with tournaments in the season.
     *
     * @param gameSaveId         the ID of the game save to filter by.
     * @param seasonTournamentId the ID of the season tournament to filter by.
     * @return an `Optional` containing the matching `GameSaveTrophyEntity`, or empty if no match is found.
     */
    @Query("""
            SELECT gst FROM GameSaveTrophyEntity gst, SeasonTournamentEntity st
            WHERE gst.gameSaveId = :gameSaveId
            AND st.id = :seasonTournamentId
            AND gst.trophy.id = st.tournament.id
            """)
    Optional<GameSaveTrophyEntity> findByGameSaveIdAndSeasonTournamentId(@Param("gameSaveId") UUID gameSaveId,
                                                                         @Param("seasonTournamentId") UUID seasonTournamentId);
}
