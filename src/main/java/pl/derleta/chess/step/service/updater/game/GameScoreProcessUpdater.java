package pl.derleta.chess.step.service.updater.game;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.service.game.GameScoreUpdater;
import pl.derleta.chess.step.base.service.updater.ADataUpdater;

@Component
public class GameScoreProcessUpdater extends ADataUpdater {

    public GameScoreProcessUpdater(@NonNull GameScoreUpdater serviceUpdater) {
        super(serviceUpdater);
    }

}
