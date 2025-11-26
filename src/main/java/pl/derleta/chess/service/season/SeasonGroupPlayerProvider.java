package pl.derleta.chess.service.season;

import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;

import java.util.List;
import java.util.UUID;


public interface SeasonGroupPlayerProvider {

    List<SeasonGroupPlayer> findByGroupId(UUID groupId);

    List<SeasonGroupPlayer> findAllByGameSaveIdAndSeasonIdAndTournamentId(UUID gameSaveId, UUID gameSaveSeasonId, Integer tournamentId);

    List<SeasonGroupPlayer> findAllByParamsWithPhaseIds(UUID gameSaveId, UUID gameSaveSeasonId, Integer tournamentId, List<Integer> phaseIds);

    List<SeasonGroupPlayer> findAllByPhaseId(UUID phaseId);

    List<SeasonGroupPlayer> findByTournamentIdAndContainsPhases(UUID tournamentId, List<Integer> phaseIds);

    SeasonGroupPlayer findTournamentResultForPlayer(UUID seasonTournamentId, UUID gameSavePlayerId);

    List<SeasonGroupPlayer> findAllByTournamentId(UUID seasonTournamentId);

    List<SeasonGroupPlayer> findSwissWinners(UUID seasonTournamentId);

    List<SeasonGroupPlayer> findTopPlayer(UUID seasonTournamentId);
}
