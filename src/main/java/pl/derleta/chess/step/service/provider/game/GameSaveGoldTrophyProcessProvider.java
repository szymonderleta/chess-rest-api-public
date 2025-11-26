package pl.derleta.chess.step.service.provider.game;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.game.save.GameSaveTrophyProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;

import java.util.UUID;


/**
 * Service provider for processing game save gold trophy data.
 * Implements the DataProvider interface to provide data for processors.
 */
@Service
@RequiredArgsConstructor
public class GameSaveGoldTrophyProcessProvider implements DataProvider {

    /**
     * The provider responsible for retrieving game save trophy data.
     */
    @NonNull
    private final GameSaveTrophyProvider provider;

    /**
     * Retrieves data for the processor based on the game save ID.
     * Fetches the unique trophy data associated with the given game save ID.
     *
     * @param gameSaveId the unique identifier of the game save
     * @return a StepDataResult containing the retrieved trophy data, or null if no data is found
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        var result = provider.findUniqueByGameSaveId(gameSaveId);
        return new StepDataResult<>(result);
    }

}
