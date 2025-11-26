package pl.derleta.chess.step.service.provider.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.service.season.SeasonPhaseGroupProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;


/**
 * Provides monthly group data for processing steps using a game save reference and additional contextual arguments.
 * This service relies on {@code SeasonPhaseGroupProvider} to retrieve season-specific information based on the
 * season and month derived from the provided game save.
 * Implements {@code DataProvider} to integrate with the broader data processing framework.
 */
@Service
@RequiredArgsConstructor
public class MonthlyGroupProcessProvider implements DataProvider {

    @NonNull
    private final SeasonPhaseGroupProvider provider;

    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves step data for a processor based on the provided game save identifier and additional arguments.
     * This method uses the extracted game save information to determine the season and month and fetches
     * relevant data using the associated provider.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param args       additional arguments, where the first argument must be a {@code GameSave} instance
     * @return a {@code StepDataResult} containing the result of the data retrieval, which could either be
     *         a single instance or a list of instances of type {@code ModelData}
     * @throws IllegalArgumentException if the additional arguments do not meet the expected requirements
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSave gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        var seasonId = gameSave.seasonId();
        var month = gameSave.gameStepMonth();
        var result = provider.findGroupsStartsInMonth(gameSaveId, seasonId, month);
        return new StepDataResult<>(result);
    }

}
