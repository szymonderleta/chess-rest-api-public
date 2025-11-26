package pl.derleta.chess.step.service.provider.game;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.game.GameScoreTypeProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;

import java.util.UUID;


/**
 * Service implementation for processing game score types.
 * This class provides data for processors by fetching all game score types
 * and wrapping them in a {@link StepDataResult}.
 * <p>
 * It is annotated with {@code @Service} to indicate that it is a Spring service
 * and {@code @RequiredArgsConstructor} to automatically generate a constructor
 * for the final fields.
 */
@Service
@RequiredArgsConstructor
public class GameScoreTypesProcessProvider implements DataProvider {

    /**
     * Provider for accessing game score types.
     * This is a required dependency and is injected via constructor.
     */
    @NonNull
    private final GameScoreTypeProvider provider;

    /**
     * Retrieves all game score types and wraps them in a {@link StepDataResult}.
     *
     * @param gameSaveId the unique identifier of the game save (currently unused).
     * @return a {@link StepDataResult} containing a list of game score types.
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        var result = provider.findAll();
        return new StepDataResult<>(result);
    }
}