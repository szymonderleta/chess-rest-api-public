package pl.derleta.chess.step.service.updater.game;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.service.game.save.GameSaveRankingSeasonUpdater;
import pl.derleta.chess.step.base.service.updater.ADataUpdater;

@Component
public class GameSaveRankingSeasonProcessUpdater extends ADataUpdater {

    public GameSaveRankingSeasonProcessUpdater(@NonNull GameSaveRankingSeasonUpdater serviceUpdater) {
        super(serviceUpdater);
    }

}
