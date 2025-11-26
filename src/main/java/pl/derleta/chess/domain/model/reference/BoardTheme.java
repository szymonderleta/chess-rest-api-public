package pl.derleta.chess.domain.model.reference;

import pl.derleta.chess.domain.model.ModelData;

public record BoardTheme(
        Integer id,
        String name,
        String whiteField,
        String whiteFieldSelected,
        String whiteFieldPossible,
        String whiteFieldLastMove,
        String whiteFieldBestMove,
        String blackField,
        String blackFieldSelected,
        String blackFieldPossible,
        String blackFieldLastMove,
        String blackFieldBestMove,
        String borderColor,
        String iconsCatalog
) implements ModelData {
}
