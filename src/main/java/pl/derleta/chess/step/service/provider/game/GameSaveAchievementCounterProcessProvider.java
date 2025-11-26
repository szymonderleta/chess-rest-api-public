package pl.derleta.chess.step.service.provider.game;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.game.save.GameSaveAchievementCounterProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;

import java.util.UUID;


/**
 * Service implementation of {@link DataProvider} that retrieves achievement-related
 * data associated with a specific game save ID. This class uses the {@link GameSaveAchievementCounterProvider}
 * to fetch the achievements and encapsulates the data within a {@link StepDataResult} object
 * as a list.
 * <p>
 * The service simplifies the process of collecting achievement-related information for
 * a given game save by delegating data retrieval tasks to the underlying provider.
 */
@Service
@RequiredArgsConstructor
public class GameSaveAchievementCounterProcessProvider implements DataProvider {

    @NonNull
    private final GameSaveAchievementCounterProvider provider;

    /**
     * Retrieves a list of achievement-related data associated with the specified game save ID
     * and encapsulates it in a StepDataResult object. If no data is found,
     * an IllegalArgumentException is thrown.
     *
     * @param gameSaveId the unique identifier of the game save
     * @return a StepDataResult containing the retrieved list of data
     * @throws IllegalArgumentException if no data is found for the provided gameSaveId
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        var modelDataList = provider.findByGameSaveId(gameSaveId);
        if (modelDataList == null || modelDataList.isEmpty()) {
            String message = String.format("Game save achievements not found for gameSaveId: %s", gameSaveId);
            throw new IllegalArgumentException(message);
        }
        return new StepDataResult<>(modelDataList);
    }

}
