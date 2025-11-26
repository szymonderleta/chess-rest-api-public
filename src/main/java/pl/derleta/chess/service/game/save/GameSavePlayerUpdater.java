package pl.derleta.chess.service.game.save;

import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.request.game.save.UserDataRequest;

import java.util.List;
import java.util.UUID;


public interface GameSavePlayerUpdater {

    List<GameSavePlayer> create(UUID gameSaveId, UserDataRequest request, UUID gameSavePlayerId);

}
