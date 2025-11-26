package pl.derleta.chess.service.game.save;

import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievement;
import pl.derleta.chess.service.ServiceUpdater;

import java.util.UUID;


public interface GameSaveAchievementUpdater extends ServiceUpdater<GameSaveAchievementEntity, GameSaveAchievement> {

    boolean createFromGameSaveId(UUID gameSaveId);

}
