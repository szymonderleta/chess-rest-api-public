package pl.derleta.chess.domain.model.reference;

import pl.derleta.chess.domain.model.ModelData;

public record Trophy(
        int id,
        String name,
        String description
) implements ModelData {
}
