package pl.derleta.chess.step.service.provider.game;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.service.game.save.GameSaveMedalProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;


/**
 * Service provider for retrieving previous medals associated with a game save.
 * This class implements the DataProvider interface and provides methods to fetch
 * data for processors based on the game save ID and additional arguments.
 */
@Service
@RequiredArgsConstructor
public class GameSavePreviousMedalsProcessProvider implements DataProvider {

    /**
     * The provider responsible for fetching game save medal data.
     */
    @NonNull
    private final GameSaveMedalProvider provider;

    /**
     * Unsupported operation for this provider. This method is not implemented
     * and will throw an UnsupportedOperationException if called.
     *
     * @param gameSaveId the unique identifier of the game save
     * @return nothing, as this method always throws an exception
     * @throws UnsupportedOperationException always thrown to indicate the method is not supported
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves the previous medals for a given game save. This method extracts
     * the game save details from the provided arguments, calculates the year of interest,
     * and fetches the medals for the specified game save ID, player ID, and year.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param args       additional arguments, expected to contain a single GameSave object
     * @return a StepDataResult containing the list of previous medals
     * @throws IllegalArgumentException if the arguments are invalid or do not contain a GameSave object
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSave gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        var year = gameSave.currentGameYear() - 1;
        var playerId = gameSave.gameSavePlayerId();
        var result = provider.findByGameSaveIdAndPlayerIdAndYear(gameSaveId, playerId, year);
        return new StepDataResult<>(result);
    }

}
