package pl.derleta.chess.step.service.provider.game;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.game.save.GameSavePlayerProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;

import java.util.UUID;


/**
 * Service implementation of {@link DataProvider} that retrieves player-related
 * data associated with a specific game save ID. This data is fetched using
 * {@link GameSavePlayerProvider} and encapsulated within a {@link StepDataResult}
 * object as a list.
 * <p>
 * This class simplifies the data retrieval process for player-related information
 * by delegating the handling of game-save-specific lookups to the underlying provider.
 */
@Service
@RequiredArgsConstructor
public class GameSavePlayerProcessProvider implements DataProvider {

    @NonNull
    private final GameSavePlayerProvider provider;

    /**
     * Retrieves the list of data associated with the provided game save ID and encapsulates it
     * in a {@link StepDataResult} object as a list.
     *
     * @param gameSaveId the unique identifier of the game save
     * @return a StepDataResult containing the retrieved list of data
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        var result = provider.findByGameSave(gameSaveId);
        return new StepDataResult<>(result);
    }

}
