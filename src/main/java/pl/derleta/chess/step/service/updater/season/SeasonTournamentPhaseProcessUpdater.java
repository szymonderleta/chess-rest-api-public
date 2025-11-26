package pl.derleta.chess.step.service.updater.season;

import org.springframework.stereotype.Component;
import pl.derleta.chess.service.season.SeasonTournamentPhaseUpdater;
import pl.derleta.chess.step.base.service.updater.ADataUpdater;

@Component
public class SeasonTournamentPhaseProcessUpdater extends ADataUpdater {

    protected SeasonTournamentPhaseProcessUpdater(SeasonTournamentPhaseUpdater serviceUpdater) {
        super(serviceUpdater);
    }

}
