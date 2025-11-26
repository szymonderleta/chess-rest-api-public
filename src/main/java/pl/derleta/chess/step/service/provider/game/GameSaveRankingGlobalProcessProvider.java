package pl.derleta.chess.step.service.provider.game;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.game.save.GameSaveRankingGlobalProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;

import java.util.UUID;


/**
 * Service provider for processing global game save rankings.
 * <p>
 * This class implements the `DataProvider` interface and provides functionality
 * to retrieve ranking data for a specific game save. It uses the
 * `GameSaveRankingGlobalProvider` service to fetch the data.
 */
@Service
@RequiredArgsConstructor
public class GameSaveRankingGlobalProcessProvider implements DataProvider {

    /**
     * The provider service used to fetch global ranking data for game saves.
     * This dependency is required and injected via constructor.
     */
    @NonNull
    private final GameSaveRankingGlobalProvider provider;

    /**
     * Retrieves global ranking data for a specific game save.
     * <p>
     * This method validates the input `gameSaveId` to ensure it is not null,
     * then uses the `GameSaveRankingGlobalProvider` to fetch the data. The
     * result is wrapped in a `StepDataResult` object.
     *
     * @param gameSaveId the UUID of the game save (must not be null)
     * @return a `StepDataResult` containing the global ranking data for the game save
     * @throws NullPointerException if the `gameSaveId` is null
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