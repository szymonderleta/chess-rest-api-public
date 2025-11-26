package pl.derleta.chess.service.game.save;

import pl.derleta.chess.domain.model.game.save.GameSave;

import java.util.List;
import java.util.UUID;


public interface GameSaveProvider {

    GameSave getLatest(Long playerId);

    GameSave getById(UUID gameSaveId);

    List<GameSave> findAllByUserId(Long userId);

    GameSave findById(UUID uuid);

}
