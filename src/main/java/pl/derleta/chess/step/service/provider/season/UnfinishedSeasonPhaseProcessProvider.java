package pl.derleta.chess.step.service.provider.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.season.SeasonTournamentPhaseProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;


/**
 * The UnfinishedSeasonPhaseProcessorProvider is a service class responsible for retrieving
 * unfinished season tournament phase data required for processing. It implements the {@link DataProvider}
 * interface and delegates data retrieval to the {@link SeasonTournamentPhaseProvider}.
 * <p>
 * This provider specifically handles cases where unfinished phases for a given game save and season
 * are to be retrieved. The primary method for data retrieval requires a game save ID and a season ID
 * as inputs.
 */
@Service
@RequiredArgsConstructor
public class UnfinishedSeasonPhaseProcessProvider implements DataProvider {

    @NonNull
    private final SeasonTournamentPhaseProvider provider;

    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves the data required for the processor based on the given game save identifier
     * and any additional arguments.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param args       additional arguments required for the process; expects exactly one UUID representing the season ID
     * @return a StepDataResult containing the model data retrieved for the processor
     * @throws IllegalArgumentException if the arguments do not match the expected format or type
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        UUID seasonId = DataForProcessorUtil.extractSingleUuidArg(args);
        var result = provider.findUnfinishedByGameSaveIdAndSeasonId(gameSaveId, seasonId);
        return new StepDataResult<>(result);
    }

}
