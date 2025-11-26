package pl.derleta.chess.step.service.raw.season;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.service.raw.RawSeasonTournamentUpdater;
import pl.derleta.chess.step.base.service.updater.ADataUpdater;

@Component
public class RawSeasonTournamentProcessUpdater extends ADataUpdater {

    public RawSeasonTournamentProcessUpdater(@NonNull RawSeasonTournamentUpdater serviceUpdater) {
        super(serviceUpdater);
    }

}
