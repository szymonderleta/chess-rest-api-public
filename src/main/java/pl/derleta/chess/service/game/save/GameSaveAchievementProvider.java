package pl.derleta.chess.service.game.save;

import pl.derleta.chess.domain.model.game.save.GameSaveAchievement;
import pl.derleta.chess.domain.model.view.VAchievementProgress;

import java.util.List;
import java.util.UUID;


public interface GameSaveAchievementProvider {

    List<GameSaveAchievement> findByGameSaveIdAndTypeId(UUID gameSaveId, Integer typeId);

    VAchievementProgress findProgressByGameSaveId(UUID gameSaveId);

    List<GameSaveAchievement> findByGameSaveId(UUID gameSaveId);

}
