package pl.derleta.chess.step.base.util;

import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;

import java.util.UUID;


/**
 * Utility class for extracting specific argument types from a variable-length list of
 * arguments. This class provides methods to extract single arguments of types such as
 * UUID, Integer, GameSave, or GameSaveSeason. It ensures type safety and validates
 * the number of arguments provided, throwing an {@link IllegalArgumentException} when
 * conditions are not met.
 * <p>
 * The utility methods are designed to streamline argument handling in scenarios where
 * specific argument validation and extraction are required.
 * <p>
 * This class is not meant to be instantiated.
 */
public final class DataForProcessorUtil {

    private DataForProcessorUtil() {
    }

    /**
     * Extracts a single UUID argument from a variable-length list of arguments.
     * The method ensures there is exactly one argument of type UUID. If the
     * condition is not met, an {@link IllegalArgumentException} is thrown.
     *
     * @param args a variable-length list of arguments to extract the UUID from
     * @return the single UUID argument
     * @throws IllegalArgumentException if the number of arguments is not exactly one, or if the argument is not of type UUID
     */
    public static UUID extractSingleUuidArg(Object... args) {
        if (args == null || args.length != 1 || !(args[0] instanceof UUID)) {
            throw new IllegalArgumentException("Exactly one argument of type UUID is required");
        }
        return (UUID) args[0];
    }

    /**
     * Extracts a single Integer argument from a variable-length list of arguments.
     * The method ensures there is exactly one argument of type Integer. If the
     * condition is not met, an {@link IllegalArgumentException} is thrown.
     *
     * @param args a variable-length list of arguments to extract the Integer from
     * @return the single Integer argument
     * @throws IllegalArgumentException if the number of arguments is not exactly one, or if the argument is not of type Integer
     */
    public static Integer extractSingleIntegerArg(Object... args) {
        if (args == null || args.length != 1 || !(args[0] instanceof Integer)) {
            throw new IllegalArgumentException("Exactly one argument of type Integer is required");
        }
        return (Integer) args[0];
    }

    public static GameSave extractSingleGameSaveArg(Object[] args) {
        if (args == null || args.length != 1 || !(args[0] instanceof GameSave)) {
            throw new IllegalArgumentException("Exactly one argument of type %s is required".formatted(GameSave.class.getSimpleName()));
        }
        return (GameSave) args[0];
    }

    /**
     * Extracts a single GameSaveSeason argument from the provided array of arguments.
     * The method ensures there is exactly one argument of type GameSaveSeason.
     * If this condition is not met, an {@link IllegalArgumentException} is thrown.
     *
     * @param args an array of arguments to extract the GameSaveSeason from
     * @return the single GameSaveSeason argument
     * @throws IllegalArgumentException if the array is null, the number of arguments is not exactly one,
     *                                  or the argument is not of type GameSaveSeason
     */
    public static GameSaveSeason extractSingleGameSaveSeasonArg(Object[] args) {
        if (args == null || args.length != 1 || !(args[0] instanceof GameSaveSeason)) {
            throw new IllegalArgumentException("Exactly one argument of type %s is required".formatted(GameSaveSeason.class.getSimpleName()));
        }
        return (GameSaveSeason) args[0];
    }

}
