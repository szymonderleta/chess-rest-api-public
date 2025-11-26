package pl.derleta.chess.step.service.provider.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.game.GameProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;


/**
 * Provides functionality to process data for unfinished games within a specified game save and season context.
 * This service is designed to retrieve step data required by processors by filtering games meeting the specified
 * criteria of being unfinished and associated with a particular game save and season.
 * <p>
 * This class acts as a bridge to fetch relevant data through the underlying {@link GameProvider}.
 */
@Service
@RequiredArgsConstructor
public class UnfinishedSeasonGameProcessProvider implements DataProvider {

    @NonNull
    private final GameProvider provider;

    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves step data required for the processor by filtering unfinished games based on the given game save
     * identifier and season identifier. The season identifier is extracted from the provided arguments.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param args       a variable-length argument array, where the first element is expected to be the season identifier
     *                   of type {@link UUID}
     * @return a {@link StepDataResult} containing a list of unfinished games matching the specified criteria
     * @throws IllegalArgumentException if the arguments are invalid or the season identifier is not a {@link UUID}
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        UUID seasonId = DataForProcessorUtil.extractSingleUuidArg(args);
        var result = provider.findUnfinishedByGameSaveIdAndSeasonId(gameSaveId, seasonId);
        return new StepDataResult<>(result);
    }

}
