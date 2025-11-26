package pl.derleta.chess.domain.model.reference;

import pl.derleta.chess.domain.model.ModelData;

public record Ranking(
        Integer id,
        String name
) implements ModelData {
}
