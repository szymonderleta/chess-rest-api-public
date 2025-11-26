package pl.derleta.chess.service.temp;

import pl.derleta.chess.domain.model.temp.TempTournamentPhase;

import java.util.List;
import java.util.UUID;


public interface TempTournamentPhaseProvider {

    List<TempTournamentPhase> getAll();

    TempTournamentPhase findByParams(UUID tournamentId, UUID phaseId);

    TempTournamentPhase findPrevious(UUID tournamentId, UUID currentPhaseId);

}
