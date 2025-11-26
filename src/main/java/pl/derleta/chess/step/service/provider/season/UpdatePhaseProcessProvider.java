package pl.derleta.chess.step.service.provider.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.service.season.SeasonTournamentPhaseProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;


/**
 * The UpdatePhaseProcessorProvider class provides tournament phase data for a given game save
 * identifier and additional parameters. It leverages the SeasonTournamentPhaseProvider for
 * retrieving tournament phase details and implements the DataProvider interface to serve as a
 * data provider in processing workflows.
 * <p>
 * This class supports retrieving specific tournament phases that start in the month of the provided
 * game save's date. It uses additional arguments, expecting a GameSave object, to extract the
 * necessary information for data retrieval.
 * <p>
 * Note: The overloaded getDataForProcessor method that takes only the gameSaveId parameter is not
 * supported in this class and will throw an UnsupportedOperationException.
 */
@Service
@RequiredArgsConstructor
public class UpdatePhaseProcessProvider implements DataProvider {

    @NonNull
    private final SeasonTournamentPhaseProvider provider;

    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves the tournament phases that start in the month of the provided game save's date.
     *
     * @param gameSaveId the ID of the game save
     * @param args       additional arguments, expected to include a {@link GameSave} object
     * @return a {@link StepDataResult} containing the tournament phases starting in the specified month
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSave gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        var result = provider.findById(gameSave.phaseId());
        return new StepDataResult<>(result);
    }

}
