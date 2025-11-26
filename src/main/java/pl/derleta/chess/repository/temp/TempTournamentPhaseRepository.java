package pl.derleta.chess.repository.temp;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.temp.TempTournamentPhaseEntity;

import java.util.Optional;
import java.util.UUID;


/**
 * Repository interface for managing persistence operations on TempTournamentPhaseEntity.
 * Extends JpaRepository to provide basic CRUD operations and custom query capabilities.
 * This repository is responsible for interacting with the database layer for temporary tournament phase data.
 */
@Repository
public interface TempTournamentPhaseRepository extends JpaRepository<TempTournamentPhaseEntity, Integer> {

    /**
     * Finds a tournament phase by the given tournament ID and phase ID.
     *
     * @param tournamentId the UUID of the tournament to search within.
     * @param phaseId      the UUID of the specific phase to find.
     * @return an Optional containing the found TempTournamentPhaseEntity, or empty if not found.
     */
    @Query("""
            SELECT tp FROM TempTournamentPhaseEntity tp
            JOIN SeasonTournamentEntity st ON tp.tournament.id = st.tournament.id
            JOIN SeasonTournamentPhaseEntity stp ON tp.phaseId = stp.phaseId
            WHERE st.id = :seasonTournamentId
            AND stp.id = :seasonTournamentPhaseId
            AND st.tournament.id = tp.tournament.id
            AND stp.phaseId = tp.phaseId
            AND stp.tournament.id = :seasonTournamentId
            """)
    Optional<TempTournamentPhaseEntity> findByTournamentIdAndPhaseId(@Param("seasonTournamentId") UUID tournamentId,
                                                                     @Param("seasonTournamentPhaseId") UUID phaseId);

    /**
     * Finds the previous tournament phase based on the given tournament ID and current phase ID.
     *
     * @param tournamentId   the UUID of the tournament to search within.
     * @param currentPhaseId the UUID of the current phase to find the previous phase for.
     * @return an Optional containing the previous TempTournamentPhaseEntity, or empty if not found.
     */
    @Query("""
            SELECT tp FROM TempTournamentPhaseEntity tp
            JOIN SeasonTournamentEntity st ON tp.tournament.id = st.tournament.id
            JOIN SeasonTournamentPhaseEntity stp ON stp.tournament.id = st.id
            WHERE st.id = :seasonTournamentId
            AND stp.id = :seasonTournamentPhaseId
            AND tp.tournament.id = st.tournament.id
            AND (stp.phaseId-1) = tp.phaseId
            """)
    Optional<TempTournamentPhaseEntity> findPreviousByTournamentIdAndPhaseId(@Param("seasonTournamentId") UUID tournamentId,
                                                                             @Param("seasonTournamentPhaseId") UUID currentPhaseId);
}
