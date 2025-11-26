package pl.derleta.chess.step.service.updater.game;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.service.game.save.GameSaveRankingHistoryUpdater;
import pl.derleta.chess.step.base.service.updater.ADataUpdater;

@Component
public class GameSaveRankingHistoryProcessUpdater extends ADataUpdater {

    public GameSaveRankingHistoryProcessUpdater(@NonNull GameSaveRankingHistoryUpdater serviceUpdater) {
        super(serviceUpdater);
    }

}
