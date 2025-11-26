package pl.derleta.chess.domain.model.reference;

import pl.derleta.chess.domain.model.ModelData;

public record ChessTitle(
        Integer id,
        String name,
        String code,
        String description
) implements ModelData {
}
