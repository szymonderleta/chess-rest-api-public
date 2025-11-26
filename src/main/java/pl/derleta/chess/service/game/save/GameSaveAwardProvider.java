package pl.derleta.chess.service.game.save;

import pl.derleta.chess.domain.model.game.save.GameSaveAward;

import java.util.List;
import java.util.UUID;


public interface GameSaveAwardProvider {

    List<GameSaveAward> findByGameSaveIdAndSeasonId(UUID gameSaveId, UUID seasonId);

    List<GameSaveAward> findUniqueByGameSaveIdAndPlayerId(UUID gameSaveId, UUID playerId);

    int countDistinctAwardId(UUID gameSaveId, UUID playerId);

    List<GameSaveAward> findByGameSaveIdAndSeasonIdAndGameSavePlayerId(UUID gameSaveId, UUID seasonId, UUID gameSavePlayerId);

}
