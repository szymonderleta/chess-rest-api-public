package pl.derleta.chess.domain.model.reference.tournament;

import pl.derleta.chess.domain.model.ModelData;

public record TournamentGroup(
        int id,
        String name
) implements ModelData {
}
