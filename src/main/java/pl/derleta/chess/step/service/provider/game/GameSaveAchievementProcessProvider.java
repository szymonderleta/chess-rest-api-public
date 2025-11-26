package pl.derleta.chess.step.service.provider.game;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.game.save.GameSaveAchievementProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;

import java.util.UUID;


/**
 * Service implementation of {@link DataProvider} that retrieves a list of achievement-related
 * data associated with a specific game save ID. This class uses it the {@link GameSaveAchievementProvider}
 * to fetch the relevant game save achievements and encapsulates the results in a {@link StepDataResult}.
 * <p>
 * The primary purpose of this class is to aid in the processing of achievement-related data by
 * providing a straightforward mechanism for retrieving and structuring the data associated
 * with a particular game save.
 */
@Service
@RequiredArgsConstructor
public class GameSaveAchievementProcessProvider implements DataProvider {

    @NonNull
    private final GameSaveAchievementProvider provider;

    /**
     * Retrieves the list of data associated with the provided game save ID using the provider
     * and encapsulates the result within a StepDataResult object. If no data is found,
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
