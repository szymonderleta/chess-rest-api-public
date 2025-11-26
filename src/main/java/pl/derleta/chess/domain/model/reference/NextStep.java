package pl.derleta.chess.domain.model.reference;

import pl.derleta.chess.domain.model.ModelData;

public record NextStep(
        int id,
        String name,
        String description,
        Integer priority
) implements ModelData {
}
