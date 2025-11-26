package pl.derleta.chess.step.service.provider.game;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.game.save.GameSavePlayerProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;


/**
 * Service provider for processing game save owner data.
 * Implements the DataProvider interface to provide data for processors.
 */
@Service
@RequiredArgsConstructor
public class GameSaveOwnerProcessProvider implements DataProvider {

    /**
     * The provider responsible for retrieving game save player data.
     */
    @NonNull
    private final GameSavePlayerProvider provider;

    /**
     * This method is not supported for this provider and will always throw an exception.
     *
     * @param gameSaveId the unique identifier of the game save
     * @throws UnsupportedOperationException always thrown as this method is not supported
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves data for the processor based on the game save ID and additional arguments.
     * Extracts the game save object from the arguments and fetches the corresponding player data.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param args       additional arguments, expected to contain a game save object
     * @return a StepDataResult containing the retrieved player data
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        var gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        var result = provider.findByGameSaveAndPlayerId(gameSave.id(), gameSave.gameSavePlayerId());
        return new StepDataResult<>(result);
    }

}
