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
 * Service provider for processing monthly games data.
 * <p>
 * This class implements the `DataProvider` interface and provides functionality
 * to retrieve game data for a specific game save within a given month.
 * It uses the `GameProvider` service to fetch the data.
 */
@Service
@RequiredArgsConstructor
public class MonthlyGamesProcessProvider implements DataProvider {

    /**
     * The game provider service used to fetch game data.
     * This dependency is required and injected via constructor.
     */
    @NonNull
    private final GameProvider provider;

    /**
     * Throws an `UnsupportedOperationException` as this method is not supported
     * for this provider.
     *
     * @param gameSaveId the UUID of the game save (not null)
     * @throws UnsupportedOperationException always thrown when this method is called
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves game data for a specific game save within the month of the provided date.
     * <p>
     * This method extracts the `GameSave` object from the provided arguments, retrieves
     * the date from the `GameSaveStep`, and uses the `GameProvider` to fetch the games
     * for the corresponding year and month. The result is wrapped in a `StepDataResult`.
     *
     * @param gameSaveId the UUID of the game save (not null)
     * @param args       additional arguments, expected to contain a single `GameSave` object
     * @return a `StepDataResult` containing the list of games for the specified month
     * @throws IllegalArgumentException if the arguments are invalid or do not contain a `GameSave`
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSave gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        var date = gameSave.gameSaveStep().date();
        var result = provider.findGamesInYearMonthFromDate(gameSaveId, date);
        return new StepDataResult<>(result);
    }

}
