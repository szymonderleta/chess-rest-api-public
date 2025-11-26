package pl.derleta.chess.step.service.updater.season;

import org.springframework.stereotype.Component;
import pl.derleta.chess.service.season.SeasonGroupPlayerUpdater;
import pl.derleta.chess.step.base.service.updater.ADataUpdater;

@Component
public class SeasonGroupPlayerProcessUpdater extends ADataUpdater {

    protected SeasonGroupPlayerProcessUpdater(SeasonGroupPlayerUpdater serviceUpdater) {
        super(serviceUpdater);
    }

}
