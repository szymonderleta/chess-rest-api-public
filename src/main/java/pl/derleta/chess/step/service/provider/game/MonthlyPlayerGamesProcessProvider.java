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
 * Service provider for processing monthly player games data.
 * <p>
 * This class implements the `DataProvider` interface and provides functionality
 * to retrieve player games for a specific month based on the game save ID and additional arguments.
 * </p>
 */
@Service
@RequiredArgsConstructor
public class MonthlyPlayerGamesProcessProvider implements DataProvider {

    /**
     * The game provider used to fetch player games.
     */
    @NonNull
    private final GameProvider provider;

    /**
     * Unsupported operation for this provider.
     * <p>
     * This method is not implemented and will throw an exception if called.
     * </p>
     *
     * @param gameSaveId the UUID of the game save
     * @return nothing, as this method is unsupported
     * @throws UnsupportedOperationException always thrown when this method is called
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves player games for a specific month based on the game save ID and additional arguments.
     * <p>
     * This method extracts the `GameSave` object from the provided arguments, retrieves the date
     * and player ID, and uses the `GameProvider` to fetch the games for the specified month.
     * </p>
     *
     * @param gameSaveId the UUID of the game save
     * @param args       additional arguments, expected to contain a `GameSave` object
     * @return a `StepDataResult` containing the list of games for the specified player and month
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSave gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        var date = gameSave.gameSaveStep().date();
        var playerId = gameSave.gameSavePlayerId();
        var result = provider.findPlayerGamesInYearMonthFromDate(gameSaveId, date, playerId);
        return new StepDataResult<>(result);
    }

}
