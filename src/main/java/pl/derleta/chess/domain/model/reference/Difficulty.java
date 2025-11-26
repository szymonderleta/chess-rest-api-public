package pl.derleta.chess.domain.model.reference;

import pl.derleta.chess.domain.model.ModelData;

public record Difficulty(
        Integer id,
        String name,
        String description,
        Integer bestMoveRequests,
        Float statsMultiplier
) implements ModelData {
}
