package pl.derleta.chess.step.service.provider.game;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.game.save.GameSaveProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;

import java.util.UUID;


/**
 * Service implementation of {@link DataProvider} that retrieves data associated with a
 * specific game save ID and wraps it into a {@link StepDataResult} object as a single entity.
 * <p>
 * This class uses the {@link GameSaveProvider} to fetch the game save data, ensuring
 * a simplified retrieval process for data processors.
 */
@Service
@RequiredArgsConstructor
public class GameSaveProcessProvider implements DataProvider {

    @NonNull
    private final GameSaveProvider provider;

    /**
     * Retrieves the data associated with the specified game save ID and wraps it
     * into a {@link StepDataResult} object as a single entity.
     *
     * @param gameSaveId the unique identifier of the game save
     * @return a StepDataResult containing the retrieved data as a single entity
     */
    @Override
    public StepDataResult<ModelData> getDataForProcessor(UUID gameSaveId) {
        var model = provider.getById(gameSaveId);
        return new StepDataResult<>(model);
    }

}
