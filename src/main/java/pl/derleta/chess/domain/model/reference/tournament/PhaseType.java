package pl.derleta.chess.domain.model.reference.tournament;

import pl.derleta.chess.domain.model.ModelData;

public record PhaseType(
        Integer id,
        String name,
        String description
) implements ModelData {
}
