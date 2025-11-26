package pl.derleta.chess.domain.model.reference.nationality;

import pl.derleta.chess.domain.model.ModelData;

public record Nationality(
        Integer id,
        String name,
        String code,
        Region region
) implements ModelData {
}
