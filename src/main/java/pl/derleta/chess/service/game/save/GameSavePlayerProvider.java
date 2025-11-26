package pl.derleta.chess.service.game.save;

import pl.derleta.chess.domain.model.game.save.GameSavePlayer;

import java.util.List;
import java.util.UUID;


public interface GameSavePlayerProvider {

    List<GameSavePlayer> findByGameSave(UUID gameSaveId);

    GameSavePlayer findByGameSaveAndPlayerId(UUID gameSaveId, UUID gameSavePlayerId);

}
