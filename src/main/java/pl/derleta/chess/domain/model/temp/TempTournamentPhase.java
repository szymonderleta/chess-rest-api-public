package pl.derleta.chess.domain.model.temp;

import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.reference.tournament.PhaseType;
import pl.derleta.chess.domain.model.reference.tournament.Tournament;

public record TempTournamentPhase(
        Integer id,
        Tournament tournament,
        Integer phaseId,
        String name,
        String description,
        Integer groupsCount,
        Integer groupSize,
        PhaseType phaseType,
        Integer promotionPosition,
        Integer degradationPosition,
        Double pointsMultiplier,
        Integer startingMonth,
        Boolean updatedAtMonthStart
) implements ModelData {

    public Integer tournamentId() {
        return tournament.id();
    }

    public boolean matches(Integer phaseId, Integer tournamentId) {
        return this.phaseId().equals(phaseId) && this.tournamentId().equals(tournamentId);
    }

}
