package pl.derleta.chess.service.game.save;

import pl.derleta.chess.domain.model.game.save.GameSaveRankingHistory;

import java.util.List;
import java.util.UUID;


public interface GameSaveRankingHistoryProvider {

    List<GameSaveRankingHistory> findByGameSaveIdAndSeasonIdFromLastYear(UUID gameSaveId, Long playerId);

    List<GameSaveRankingHistory> findByGameSaveIdAndSeasonIdFromLastTenYears(UUID gameSaveId, Long playerId);

}
