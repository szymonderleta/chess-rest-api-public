package pl.derleta.chess.step.service.updater.game;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.service.game.save.GameSaveRankingGlobalUpdater;
import pl.derleta.chess.step.base.service.updater.ADataUpdater;

@Component
public class GameSaveRankingGlobalProcessUpdater extends ADataUpdater {

    public GameSaveRankingGlobalProcessUpdater(@NonNull GameSaveRankingGlobalUpdater serviceUpdater) {
        super(serviceUpdater);
    }

}
