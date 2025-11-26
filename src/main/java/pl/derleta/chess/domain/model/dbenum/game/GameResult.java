package pl.derleta.chess.domain.model.dbenum.game;

import pl.derleta.chess.domain.model.ModelData;

import java.math.BigDecimal;
import java.sql.Timestamp;


public record GameResult(
        Byte id,
        String code,
        String name,
        BigDecimal points,
        Byte sortOrder,
        Boolean isActive,
        Timestamp createdAt
) implements ModelData {

    /**
     * Checks if the game result corresponds to a win.
     *
     * @return {@code true} if the result ID is 1, indicating a win; {@code false} otherwise
     */
    public boolean IS_WIN() {
        return this.id == 1;
    }

    /**
     * Checks if the game result corresponds to a draw.
     *
     * @return {@code true} if the result ID is 2, indicating a draw; {@code false} otherwise
     */
    public boolean IS_DRAW() {
        return this.id == 2;
    }

    /**
     * Checks if the game result corresponds to a loss.
     *
     * @return {@code true} if the result ID is 3, indicating a loss; {@code false} otherwise
     */
    public boolean IS_LOSE() {
        return this.id == 3;
    }

}
