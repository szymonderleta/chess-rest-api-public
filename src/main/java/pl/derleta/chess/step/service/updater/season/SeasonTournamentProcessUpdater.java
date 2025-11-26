package pl.derleta.chess.step.service.updater.season;

import org.springframework.stereotype.Component;
import pl.derleta.chess.service.season.SeasonTournamentUpdater;
import pl.derleta.chess.step.base.service.updater.ADataUpdater;

@Component
public class SeasonTournamentProcessUpdater extends ADataUpdater {

    protected SeasonTournamentProcessUpdater(SeasonTournamentUpdater serviceUpdater) {
        super(serviceUpdater);
    }

}
