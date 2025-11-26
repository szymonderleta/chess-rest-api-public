package pl.derleta.chess.domain.model.reference.nationality;

import pl.derleta.chess.domain.model.ModelData;

public record Region(
        Integer id,
        String name
) implements ModelData {
}
