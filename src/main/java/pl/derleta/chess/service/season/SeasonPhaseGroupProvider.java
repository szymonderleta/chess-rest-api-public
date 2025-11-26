package pl.derleta.chess.service.season;

import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;

import java.time.Month;
import java.util.List;
import java.util.UUID;


public interface SeasonPhaseGroupProvider {

    List<SeasonPhaseGroup> findByPhaseId(UUID phaseId);

    List<SeasonPhaseGroup> findUnfinishedByGameSaveIdAndSeasonId(UUID gameSaveId, UUID seasonId);

    List<SeasonPhaseGroup> findGroupsStartsInMonth(UUID gameSaveId, UUID seasonId, Month month);

    List<SeasonPhaseGroup> findUnfinishedByGameSaveIdAndTournamentId(UUID gameSaveId, UUID tournamentId);
}
