package pl.derleta.chess.domain.model.dbenum;

import pl.derleta.chess.domain.model.ModelData;

import java.math.BigDecimal;

public record PieceType(
        Byte id,
        Character code,
        String name,
        BigDecimal value,
        Byte sortOrder
) implements ModelData {
}
