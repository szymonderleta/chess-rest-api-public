package pl.derleta.chess.step.service.provider.season;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.season.SeasonTournamentProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;


/**
 * Provides data specifically related to season tournaments for processing purposes
 * within the game save context. This class implements the {@code DataProvider} interface
 * and uses a {@link SeasonTournamentProvider} to retrieve the relevant data.
 * <p>
 * This provider supports data retrieval scoped by both a game save identifier
 * and an additional season identifier argument.
 */
@Service
@RequiredArgsConstructor
public class SeasonTournamentProcessProvider implements DataProvider {

    private final SeasonTournamentProvider provider;

    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves data required for the processor based on the provided game save identifier
     * and additional arguments. The additional argument is expected to be a season identifier
     * of type {@link UUID}.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param args       a variable-length argument array, where the first element is expected to be the season identifier
     *                   of type {@link UUID}
     * @return a {@link StepDataResult} containing the retrieved data matching the specified criteria
     * @throws IllegalArgumentException if the arguments are invalid or the season identifier is not a {@link UUID}
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        UUID seasonId = DataForProcessorUtil.extractSingleUuidArg(args);
        var items = provider.findByGameSaveIdAndSeasonId(gameSaveId, seasonId);
        return new StepDataResult<>(items);
    }

}
