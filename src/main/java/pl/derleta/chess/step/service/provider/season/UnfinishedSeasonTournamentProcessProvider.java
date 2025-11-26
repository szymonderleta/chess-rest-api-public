package pl.derleta.chess.step.service.provider.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.season.SeasonTournamentProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;


/**
 * A service-specific implementation of the {@link DataProvider} interface, responsible for providing
 * data related to unfinished season tournaments for processing. Uses a {@link SeasonTournamentProvider}
 * to retrieve the data based on a game save ID and season ID provided as arguments.
 * <p>
 * This class defines a specialized implementation of the {@code getDataForProcessor}
 * method with support for additional arguments, while delegating data access
 * to the underlying {@link SeasonTournamentProvider}.
 */
@Service
@RequiredArgsConstructor
public class UnfinishedSeasonTournamentProcessProvider implements DataProvider {

    @NonNull
    private final SeasonTournamentProvider provider;

    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves data required for processing, based on the given game save ID and additional arguments.
     * This implementation specifically extracts a season ID from the provided arguments and uses it
     * to query for unfinished season tournaments associated with the game save ID and season ID.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param args       additional arguments, where one argument of type UUID is expected, representing the season ID
     * @return a {@link StepDataResult} containing either a single result or a list of results
     * related to the unfinished season tournaments
     * @throws IllegalArgumentException if the additional arguments do not contain exactly one UUID
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        UUID seasonId = DataForProcessorUtil.extractSingleUuidArg(args);
        var result = provider.findUnfinishedByGameSaveIdAndSeasonId(gameSaveId, seasonId);
        return new StepDataResult<>(result);
    }

}
