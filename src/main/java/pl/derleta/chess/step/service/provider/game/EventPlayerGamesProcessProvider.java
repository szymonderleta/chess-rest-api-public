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
 * Service provider for processing event player games.
 * <p>
 * This class implements the `DataProvider` interface and provides methods to retrieve
 * data for processing event player games. It uses a `GameProvider` to fetch the required
 * game data based on the provided parameters.
 * </p>
 */
@Service
@RequiredArgsConstructor
public class EventPlayerGamesProcessProvider implements DataProvider {

    /**
     * The game provider used to fetch game data.
     * This dependency is required and injected via constructor.
     */
    @NonNull
    private final GameProvider provider;

    /**
     * Unsupported operation for this provider.
     * <p>
     * This method is not implemented and will throw an `UnsupportedOperationException`
     * if called.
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
     * Retrieves data for processing event player games.
     * <p>
     * This method extracts a `GameSave` object from the provided arguments, retrieves
     * the associated date and player ID, and uses the `GameProvider` to fetch the games
     * for the specified game save ID, player ID, and date. The result is wrapped in a
     * `StepDataResult` and returned.
     * </p>
     *
     * @param gameSaveId the UUID of the game save
     * @param args       the arguments, expected to contain exactly one `GameSave` object
     * @return a `StepDataResult` containing the list of games for the specified parameters
     * @throws IllegalArgumentException if the arguments are invalid or do not contain a `GameSave`
     * @throws NullPointerException     if the `GameSave` or its required fields are null
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSave gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        var date = gameSave.gameSaveStep().date();
        var playerId = gameSave.gameSavePlayerId();
        var result = provider.findEventGamesForPlayer(gameSaveId, playerId, date);
        return new StepDataResult<>(result);
    }

}
