package pl.derleta.chess.step.service.updater.game;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.service.game.save.GameSaveMedalUpdater;
import pl.derleta.chess.step.base.service.updater.ADataUpdater;

@Component
public class GameSaveMedalProcessUpdater extends ADataUpdater {

    public GameSaveMedalProcessUpdater(@NonNull GameSaveMedalUpdater serviceUpdater) {
        super(serviceUpdater);
    }

}
