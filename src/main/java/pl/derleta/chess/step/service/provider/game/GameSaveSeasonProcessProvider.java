package pl.derleta.chess.step.service.provider.game;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.game.save.GameSaveSeasonProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;

import java.util.UUID;


/**
 * Service implementation of {@link DataProvider} that retrieves the most recent
 * game save season associated with a given game save ID. This class leverages
 * {@link GameSaveSeasonProvider} to fetch the game save season data.
 * <p>
 * The returned data is encapsulated within a {@link StepDataResult} object,
 * which holds the most recent game save season as a single entity.
 */
@Service
@RequiredArgsConstructor
public class GameSaveSeasonProcessProvider implements DataProvider {

    @NonNull
    private final GameSaveSeasonProvider provider;

    /**
     * Retrieves the most recent game save season associated with the given game save ID
     * and wraps it into a StepDataResult object.
     *
     * @param gameSaveId the unique identifier of the game save
     * @return a StepDataResult containing the most recent game save season as a single entity
     */
    @Override
    public StepDataResult<ModelData> getDataForProcessor(UUID gameSaveId) {
        var entity = provider.findLastByGameSaveId(gameSaveId);
        return new StepDataResult<>(entity);
    }

}
