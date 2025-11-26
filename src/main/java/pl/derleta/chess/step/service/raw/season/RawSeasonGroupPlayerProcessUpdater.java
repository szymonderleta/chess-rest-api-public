package pl.derleta.chess.step.service.raw.season;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.service.raw.RawSeasonGroupPlayerUpdater;
import pl.derleta.chess.step.base.service.updater.ADataUpdater;

@Component
public class RawSeasonGroupPlayerProcessUpdater extends ADataUpdater {

    public RawSeasonGroupPlayerProcessUpdater(@NonNull RawSeasonGroupPlayerUpdater serviceUpdater) {
        super(serviceUpdater);
    }

}
