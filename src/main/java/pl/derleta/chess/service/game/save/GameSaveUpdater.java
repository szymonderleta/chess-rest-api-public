package pl.derleta.chess.service.game.save;

import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.request.game.save.GameSaveCreateDataRequest;
import pl.derleta.chess.domain.request.game.save.GameSaveRequest;

import java.util.UUID;


public interface GameSaveUpdater {

    GameSave create(GameSaveCreateDataRequest request);

    GameSave updateName(UUID gameSaveId, String name);

    Boolean delete(UUID gameSaveId);

    GameSave handleNextStep(GameSaveRequest request);

}
