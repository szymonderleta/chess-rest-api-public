package pl.derleta.chess.exceptions;

/**
 * Exception thrown when invalid query parameters are provided.
 * This exception is a subclass of {@link RuntimeException}.
 */
public class InvalidQueryParameterException extends RuntimeException {
    public static final String NULL_GAME_SAVE_ID = "gameSaveId cannot be null";
    public static final String NULL_SEASON_ID = "seasonId cannot be null";
    public static final String NULL_SEASON_TOURNAMENT_ID = "tournament id cannot be null";
    public static final String NULL_PHASE_ID = "phase id cannot be null";
    public static final String NULL_GROUP_ID = "group id cannot be null";
    public static final String NULL_RANKING_ID = "rankingId cannot be null";
    public static final String NULL_PLAYER_ID = "playerId cannot be null";
    public static final String NULL_GAME_SAVE_PLAYER_ID = "gameSavePlayerId cannot be null";
    public static final String NULL_ACHIEVEMENT_ID = "achievementId cannot be null";
    public static final String NULL_ACHIEVEMENT_TYPE_ID = "typeId cannot be null";
    public static final String NULL_DATE = "date cannot be null";
    public static final String NULL_YEAR = "year cannot be null";
    public static final String NULL_POSITION = "position cannot be null";
    public static final String INVALID_DATE_RANGE = "invalid date range: startDate cannot be after endDate";

    public InvalidQueryParameterException(String message) {
        super(message);
    }
}
