package pl.derleta.chess.step.service.provider.game;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.service.game.save.GameSaveAwardProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;


/**
 * Service provider for processing and retrieving awards associated with a game save.
 * <p>
 * This class implements the `DataProvider` interface and provides methods to retrieve
 * data for processors based on game save and season information. It uses a
 * `GameSaveAwardProvider` to fetch the relevant award data.
 */
@Service
@RequiredArgsConstructor
public class SeasonGameSaveAwardProcessProvider implements DataProvider {

    /**
     * The provider used to fetch game save award data.
     * This dependency is required and injected via constructor.
     */
    @NonNull
    private final GameSaveAwardProvider provider;

    /**
     * Unsupported method for retrieving data for a processor using only a game save ID.
     *
     * @param gameSaveId the UUID of the game save
     * @throws UnsupportedOperationException always thrown as this method is not supported
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves data for a processor using a game save ID and additional arguments.
     * <p>
     * This method extracts a single `GameSave` argument from the provided arguments,
     * retrieves the season ID from the game save, and fetches the awards associated
     * with the specified game save and season.
     *
     * @param gameSaveId the UUID of the game save
     * @param args       additional arguments, one of which must be a `GameSave`
     * @return a `StepDataResult` containing the list of awards
     * @throws IllegalArgumentException if the arguments do not contain exactly one `GameSave`
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSave gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        var seasonId = gameSave.seasonId();
        var result = provider.findByGameSaveIdAndSeasonId(gameSaveId, seasonId);
        return new StepDataResult<>(result);
    }

}
