package pl.derleta.chess.step.service.provider.game;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.game.GameResultProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;

import java.util.UUID;


/**
 * Service provider for processing game results.
 * This class implements the DataProvider interface and provides data
 * for processors by fetching game results.
 */
@Service
@RequiredArgsConstructor
public class GameResultsProcessProvider implements DataProvider {

    /**
     * The provider responsible for fetching game results.
     */
    @NonNull
    private final GameResultProvider provider;

    /**
     * Retrieves game result data for a given game save ID.
     *
     * @param gameSaveId the unique identifier of the game save (can be null).
     * @return a {@link StepDataResult} containing a list of game results.
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        var result = provider.findAll();
        return new StepDataResult<>(result);
    }

}
