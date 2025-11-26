package pl.derleta.chess.step.service.raw.game;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.service.raw.RawGameSaveSeasonUpdater;
import pl.derleta.chess.step.base.service.updater.ADataUpdater;

@Component
public class RawGameSaveSeasonProcessUpdater extends ADataUpdater {

    public RawGameSaveSeasonProcessUpdater(@NonNull RawGameSaveSeasonUpdater serviceUpdater) {
        super(serviceUpdater);
    }

}
