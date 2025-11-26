package pl.derleta.chess.service.game.save;

import pl.derleta.chess.domain.model.game.save.GameSaveSeason;

import java.util.List;
import java.util.UUID;


public interface GameSaveSeasonProvider {

    List<GameSaveSeason> findLastTenByGameSaveId(UUID gameSaveId);

    GameSaveSeason findLastByGameSaveId(UUID id);

    GameSaveSeason findPreviousByGameSaveId(UUID id);

    int countFinishedByGameSaveId(UUID gameSaveId);

}
