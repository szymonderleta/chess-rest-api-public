package pl.derleta.chess.domain.model.reference;

import pl.derleta.chess.domain.model.ModelData;

public record Rules(
        Integer id,
        String name,
        Integer totalTime,
        Integer timePerMove
) implements ModelData {
}
