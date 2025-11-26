package pl.derleta.chess.service.game.save;

import pl.derleta.chess.domain.entity.game.save.GameSaveChessTitleEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveChessTitle;
import pl.derleta.chess.service.ServiceUpdater;

import java.util.UUID;


public interface GameSaveChessTitleUpdater extends ServiceUpdater<GameSaveChessTitleEntity, GameSaveChessTitle> {

    boolean create(UUID gameSaveId);

}
