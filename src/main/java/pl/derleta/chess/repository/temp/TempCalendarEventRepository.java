package pl.derleta.chess.repository.temp;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.temp.TempCalendarEventEntity;

import java.util.List;
import java.util.UUID;


@Repository
public interface TempCalendarEventRepository extends JpaRepository<TempCalendarEventEntity, Integer> {

    /**
     * Finds a list of TempCalendarEventEntity objects based on the provided tournament and phase UUIDs.
     * <p>
     * This query joins the TempCalendarEventEntity with SeasonTournamentEntity and SeasonTournamentPhaseEntity
     * to filter events that belong to the specified tournament and phase.
     * </p>
     *
     * @param tournamentId the UUID of the tournament to filter by
     * @param phaseId      the UUID of the phase to filter by
     * @return a list of TempCalendarEventEntity objects matching the specified tournament and phase
     */
    @Query("""
            SELECT tce FROM TempCalendarEventEntity tce
            JOIN SeasonTournamentEntity st ON st.tournament.id = tce.tournamentId
            JOIN SeasonTournamentPhaseEntity stp ON stp.phaseId = tce.phaseId AND stp.tournament.id = st.id
            WHERE st.id = :tournamentId
            AND stp.id = :phaseId
            """)
    List<TempCalendarEventEntity> findByUUIDs(@Param("tournamentId") UUID tournamentId, @Param("phaseId") UUID phaseId);

}
