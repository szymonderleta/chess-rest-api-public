package pl.derleta.chess.domain.model.game;

import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.dbenum.game.GameResult;
import pl.derleta.chess.domain.model.dbenum.game.GameScoreType;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

public record GameScore(
        UUID gameId,
        UUID playerId,
        Boolean isWhite,
        GameScoreType type,
        GameResult result,
        BigDecimal points,
        Timestamp createdAt
) implements ModelData {

    /**
     * A list of byte values representing scores that indicate a checkmate.
     * These values are used to determine if a score corresponds to a checkmate scenario.
     */
    private final static List<Byte> CHECKMATE_SCORES = List.of((byte) 1, (byte) 2);

    /**
     * Checks if the current score type corresponds to a checkmate score.
     *
     * @return {@code true} if the score type is a checkmate score, {@code false} otherwise
     */
    public boolean isCheckmateScore() {
        return CHECKMATE_SCORES.contains(type.id());
    }

    /**
     * Checks if the current game result indicates a win.
     *
     * @return {@code true} if the result is a win, {@code false} otherwise
     */
    public boolean isWinScore() {
        return result.IS_WIN();
    }

    /**
     * Checks if the current game result indicates a loss.
     *
     * @return {@code true} if the result is a loss, {@code false} otherwise
     */
    public boolean isLoseScore() {
        return result.IS_LOSE();
    }

    /**
     * Checks if the current game result indicates a draw.
     *
     * @return {@code true} if the result is a draw, {@code false} otherwise
     */
    public boolean isDrawScore() {
        return result.IS_DRAW();
    }
}
