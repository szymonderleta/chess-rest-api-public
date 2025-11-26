package pl.derleta.chess.step.service.raw.game;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.service.raw.RawGameSaveRankingSeasonUpdater;
import pl.derleta.chess.step.base.service.updater.ADataUpdater;

@Component
public class RawRankingSeasonProcessUpdater extends ADataUpdater {

    public RawRankingSeasonProcessUpdater(@NonNull RawGameSaveRankingSeasonUpdater serviceUpdater) {
        super(serviceUpdater);
    }

}
