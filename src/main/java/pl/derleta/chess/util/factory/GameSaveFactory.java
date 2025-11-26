package pl.derleta.chess.util.factory;

import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.reference.NextStep;
import pl.derleta.chess.domain.model.reference.Status;
import pl.derleta.chess.domain.request.game.save.GameSaveCreateDataRequest;
import pl.derleta.chess.domain.request.game.save.UserDataRequest;
import pl.derleta.chess.step.base.factory.NextStepFactory;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.UUID;


/**
 * Factory class for creating instances of GameSave, GameSaveStep, and related objects.
 * This class provides utility methods to generate default or initial values for game saves.
 */
public final class GameSaveFactory {

    /**
     * The starting date used for initializing game saves.
     */
    public static final Date STARTING_DATE = Date.valueOf("2023-01-01");

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private GameSaveFactory() {
    }

    /**
     * Creates and returns the initial status for a game save.
     *
     * @return a Status object representing the "Not started" state.
     */
    public static Status getFirstGameSaveStatus() {
        return new Status(
                1,
                "Not started",
                "Used to mark not started items, tasks, games, tournament, phases etc."
        );
    }

    /**
     * Creates and returns the first GameSaveStep for a given game save ID.
     *
     * @param gameSaveId the unique identifier of the game save.
     * @return a GameSaveStep object representing the first step in the game save process.
     */
    public static GameSaveStep getFirstGameSaveNextStep(final UUID gameSaveId) {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        return new GameSaveStep(
                UUID.randomUUID(),
                getFirstNextStep(),
                gameSaveId,
                null,
                null,
                null,
                null,
                NextStepFactory.CREATE_SEASON.priority(),
                1,
                STARTING_DATE,
                false,
                now,
                now
        );
    }

    /**
     * Creates and returns the first NextStep object.
     *
     * @return a NextStep object representing the "CREATE_SEASON" step.
     */
    public static NextStep getFirstNextStep() {
        return new NextStep(
                1,
                "CREATE_SEASON",
                "Step used to create new season.",
                100
        );
    }

    /**
     * Creates a GameSave object from the provided request data and game save player ID.
     *
     * @param request          the request data containing information for creating the game save.
     * @param gameSavePlayerId the unique identifier of the game save player.
     * @return a GameSave object initialized with the provided data.
     */
    public static GameSave createFromRequest(GameSaveCreateDataRequest request, UUID gameSavePlayerId) {
        UUID id = UUID.randomUUID();
        UserDataRequest userData = request.getUserData();
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        return new GameSave(
                id,
                request.getName(),
                gameSavePlayerId,
                userData.getId(),
                getFirstGameSaveStatus(),
                STARTING_DATE,
                STARTING_DATE.toLocalDate().getYear(),
                STARTING_DATE.toLocalDate().getMonthValue(),
                getFirstGameSaveNextStep(id),
                0f,
                timestamp,
                timestamp
        );
    }

}
