package pl.derleta.chess.domain.model.reference;

import pl.derleta.chess.domain.model.ModelData;

public record GameType(
        Integer id,
        String name,
        BoardTheme boardTheme
) implements ModelData {
}
