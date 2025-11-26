package pl.derleta.chess.step.service.provider.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.season.SeasonPhaseGroupProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;


/**
 * Provides an implementation of the {@link DataProvider} interface for processing
 * unfinished season phase groups within a specific game save and season. This class
 * relies on {@link SeasonPhaseGroupProvider} to retrieve the required data and builds
 * the result using {@link StepDataResult}.
 * <p>
 * The provider supports retrieving data for processing only when additional arguments
 * including a season ID are supplied. Direct processing using the game save ID alone
 * is not supported and will result in an {@link UnsupportedOperationException}.
 */
@Service
@RequiredArgsConstructor
public class UnfinishedSeasonGroupProcessProvider implements DataProvider {

    @NonNull
    private final SeasonPhaseGroupProvider provider;

    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves data required for processing unfinished season phase groups based on the given game save ID
     * and additional arguments containing a season ID.
     * <p>
     * This method extracts a season ID from the variable-length arguments, uses it along with the provided
     * game save ID to query for unfinished data, and wraps the result in a {@link StepDataResult}.
     *
     * @param gameSaveId the UUID identifying the game save
     * @param args       variable-length arguments where the first argument is expected to be a UUID representing the season ID
     * @return a {@link StepDataResult} containing the unfinished season phase groups found for the specified game save ID and season ID
     * @throws IllegalArgumentException if the arguments do not contain exactly one UUID representing the season ID
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        UUID seasonId = DataForProcessorUtil.extractSingleUuidArg(args);
        var result = provider.findUnfinishedByGameSaveIdAndSeasonId(gameSaveId, seasonId);
        return new StepDataResult<>(result);
    }

}
