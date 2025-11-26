package pl.derleta.chess.exceptions;

/**
 * Exception thrown when there is a failure during the creation of a GameSave entity
 * or its associated components such as achievements, players, chess titles, rankings, or settings.
 */
public class GameSaveCreateOperationException extends RuntimeException {
    public static final String GAME_SAVE_ERROR = "Game Save table creation failed";
    public static final String ACHIEVEMENTS_ERROR = "Achievements creation failed for GameSave";
    public static final String PLAYERS_ERROR = "Players creation failed for GameSave";
    public static final String CHESS_TITLES_ERROR = "Chess titles creation failed for GameSave";
    public static final String RANKING_GLOBAL_ERROR = "Global ranking creation failed for GameSave";
    public static final String RANKING_HISTORY_ERROR = "History for player ranking creation failed for GameSave";
    public static final String SETTINGS_ERROR = "Settings creation failed for GameSave";

    public GameSaveCreateOperationException(String message) {
        super(message);
    }
}
