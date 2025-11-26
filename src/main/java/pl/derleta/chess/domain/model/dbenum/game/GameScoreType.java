package pl.derleta.chess.domain.model.dbenum.game;

import pl.derleta.chess.domain.model.ModelData;

import java.math.BigDecimal;
import java.sql.Timestamp;

public record GameScoreType(
        Byte id,
        String code,
        String name,
        String description,
        BigDecimal pointsWhite,
        BigDecimal pointsBlack,
        Byte sortOrder,
        Boolean isActive,
        Timestamp createdAt
) implements ModelData {
}
