package pl.derleta.chess.service.season;

import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;

import java.time.Month;
import java.util.List;
import java.util.UUID;


public interface SeasonTournamentPhaseProvider {

    List<SeasonTournamentPhase> findByTournamentId(UUID tournamentId);

    List<SeasonTournamentPhase> findUnfinishedByGameSaveIdAndSeasonId(UUID gameSaveId, UUID seasonId);

    List<SeasonTournamentPhase> findByGameSaveIdAndSeasonId(UUID gameSaveId, UUID seasonId);

    List<SeasonTournamentPhase> findPhasesStartsInMonth(UUID gameSaveId, UUID seasonId, Month month);

    SeasonTournamentPhase findById(UUID id);

    SeasonTournamentPhase findPreviousPhase(UUID currentPhaseId);

    List<SeasonTournamentPhase> findUnfinishedByGameSaveIdAndTournamentId(UUID gameSaveId, UUID tournamentId);
}
