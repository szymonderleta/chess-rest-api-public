package pl.derleta.chess.service.game.save;

import pl.derleta.chess.domain.model.game.save.GameSaveMedal;

import java.util.List;
import java.util.UUID;


public interface GameSaveMedalProvider {

    List<GameSaveMedal> findByGameSaveIdAndSeasonIdAndGameSavePlayerId(UUID gameSaveId, UUID id, UUID gameSavePlayerId);

    List<GameSaveMedal> findByGameSaveIdAndSeasonIdAndTournamentIds(UUID gameSaveId, UUID seasonId, List<Integer> tournamentIds);

    List<GameSaveMedal> findByGameSaveIdAndPlayerIdAndYear(UUID gameSaveId, UUID playerId, int year);

    List<GameSaveMedal> getAchievementCandidates(UUID gameSaveId, UUID seasonId);

}
