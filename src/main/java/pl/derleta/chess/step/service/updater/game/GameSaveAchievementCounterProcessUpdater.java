package pl.derleta.chess.step.service.updater.game;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.service.game.save.GameSaveAchievementCounterUpdater;
import pl.derleta.chess.step.base.service.updater.ADataUpdater;

@Component
public class GameSaveAchievementCounterProcessUpdater extends ADataUpdater {

    public GameSaveAchievementCounterProcessUpdater(@NonNull GameSaveAchievementCounterUpdater serviceUpdater) {
        super(serviceUpdater);
    }

}
