package pl.derleta.chess.step.service.provider.game;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.service.game.GameProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;


/**
 * Service provider for processing event games.
 * <p>
 * This class implements the `DataProvider` interface and provides methods
 * to retrieve data for processors based on game save information.
 * </p>
 */
@Service
@RequiredArgsConstructor
public class EventGamesProcessProvider implements DataProvider {

    /**
     * The game provider used to fetch event games.
     * This dependency is required and injected via constructor.
     */
    @NonNull
    private final GameProvider provider;

    /**
     * Unsupported operation for this provider.
     * <p>
     * This method is not implemented and will always throw an
     * `UnsupportedOperationException` when called.
     * </p>
     *
     * @param gameSaveId the UUID of the game save
     * @return nothing, as this method always throws an exception
     * @throws UnsupportedOperationException always thrown when this method is called
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves event games for the specified game save ID and additional arguments.
     * <p>
     * This method extracts the `GameSave` object from the provided arguments,
     * retrieves the associated date, and fetches the event games using the `GameProvider`.
     * The result is wrapped in a `StepDataResult` and returned.
     * </p>
     *
     * @param gameSaveId the UUID of the game save
     * @param args       additional arguments, expected to contain a single `GameSave` object
     * @return a `StepDataResult` containing the list of event games
     * @throws IllegalArgumentException if the arguments are invalid or do not contain a `GameSave`
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSave gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        var date = gameSave.gameSaveStep().date();
        var result = provider.findEventGames(gameSaveId, date);
        return new StepDataResult<>(result);
    }

}
