package pl.derleta.chess.domain.model.game.save;

import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.reference.ChessTitle;

import java.sql.Timestamp;
import java.util.UUID;

public record GameSaveChessTitle(
        UUID id,
        UUID gameSaveId,
        Long playerId,
        ChessTitle chessTitle,
        Timestamp createdAt,
        Timestamp updatedAt
) implements ModelData {
}
