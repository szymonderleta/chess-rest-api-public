package pl.derleta.chess.service.season;

import pl.derleta.chess.domain.model.season.SeasonTournament;

import java.time.Month;
import java.util.List;
import java.util.UUID;


public interface SeasonTournamentProvider {

    List<SeasonTournament> findBySeasonId(UUID seasonId);

    List<SeasonTournament> findUnfinishedByGameSaveIdAndSeasonId(UUID gameSaveId, UUID seasonId);

    List<SeasonTournament> findByGameSaveIdAndSeasonId(UUID gameSaveId, UUID seasonId);

    List<SeasonTournament> findTournamentsStartsInMonth(UUID gameSaveId, UUID seasonId, Month month);

    SeasonTournament findById(UUID id);
}
