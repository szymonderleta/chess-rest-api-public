package pl.derleta.chess.domain.model.dbenum;

import pl.derleta.chess.domain.model.ModelData;

import java.sql.Timestamp;

public record Keypass(
        Byte id,
        String code,
        String name,
        String description,
        Timestamp createdAt
) implements ModelData {
}
