package pl.derleta.chess.step.service.provider.game;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.game.save.GameSaveRankingSeasonProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;

import java.util.UUID;


/**
 * Service provider for processing game save ranking seasons.
 * <p>
 * This class implements the DataProvider interface and provides
 * data for processors by retrieving ranking season data for a specific game save.
 * </p>
 */
@Service
@RequiredArgsConstructor
public class GameSaveRankingSeasonProcessProvider implements DataProvider {

    /**
     * The provider responsible for retrieving game save ranking season data.
     */
    @NonNull
    private final GameSaveRankingSeasonProvider provider;

    /**
     * Retrieves data for the processor based on the provided game save ID.
     * <p>
     * This method validates the game save ID, retrieves the ranking season data
     * using the provider, and wraps the result in a StepDataResult object.
     * </p>
     *
     * @param gameSaveId the unique identifier of the game save
     * @return a StepDataResult containing the ranking season data for the specified game save
     * @throws NullPointerException if the provided game save ID is null
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(final UUID gameSaveId) {
        if (gameSaveId == null) {
            throw new NullPointerException("gameSaveId must not be null");
        }
        var model = provider.findAllByGameSaveId(gameSaveId);
        return new StepDataResult<>(model);
    }

}