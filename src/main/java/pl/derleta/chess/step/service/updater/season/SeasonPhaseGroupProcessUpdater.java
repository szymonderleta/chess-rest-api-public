package pl.derleta.chess.step.service.updater.season;

import org.springframework.stereotype.Component;
import pl.derleta.chess.service.season.SeasonPhaseGroupUpdater;
import pl.derleta.chess.step.base.service.updater.ADataUpdater;

@Component
public class SeasonPhaseGroupProcessUpdater extends ADataUpdater {

    protected SeasonPhaseGroupProcessUpdater(SeasonPhaseGroupUpdater serviceUpdater) {
        super(serviceUpdater);
    }

}
