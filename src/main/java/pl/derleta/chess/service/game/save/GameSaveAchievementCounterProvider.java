package pl.derleta.chess.service.game.save;

import pl.derleta.chess.domain.model.game.save.GameSaveAchievementCounter;

import java.util.List;
import java.util.UUID;


public interface GameSaveAchievementCounterProvider {

    List<GameSaveAchievementCounter> findByGameSaveId(UUID gameSaveId);

    GameSaveAchievementCounter findByGameSaveIdAndAchievementId(UUID gameSaveId, Integer achievementId);

}
