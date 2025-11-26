package pl.derleta.chess.step.service.updater.game;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.service.game.save.GameSaveAchievementUpdater;
import pl.derleta.chess.step.base.service.updater.ADataUpdater;

@Component
public class GameSaveAchievementProcessUpdater extends ADataUpdater {

    public GameSaveAchievementProcessUpdater(@NonNull GameSaveAchievementUpdater serviceUpdater) {
        super(serviceUpdater);
    }

}
