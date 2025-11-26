package pl.derleta.chess.exceptions;

/**
 * Exception thrown when an invalid request object is provided.
 * This exception is a subclass of {@link RuntimeException}.
 */
public class InvalidRequestObjectException extends RuntimeException {
    public static final String NULL_SETTINGS_REQUEST = "SettingsRequest cannot be null";
    public static final String NULL_SETTINGS_GENERAL_REQUEST = "SettingsGeneralRequest cannot be null";
    public static final String NULL_SETTINGS_DISPLAY_REQUEST = "SettingsDisplayRequest cannot be null";
    public static final String NULL_SETTINGS_SOUND_REQUEST = "SettingSoundRequest cannot be null";
    public static final String NULL_GAME_SAVE_REQUEST = "GameSaveRequest cannot be null";

    public InvalidRequestObjectException(String message) {
        super(message);
    }
}
