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
 * A service that provides data related to monthly phases of a season tournament for
 * processing purposes. This implementation of the {@code DataProvider} interface
 * interacts with the {@code SeasonTournamentPhaseProvider} to retrieve specific data
 * about the phases of a tournament that start within a particular month.
 * <p>
 * This class is marked as a Spring {@code @Service} and uses constructor-based
 * dependency injection via the {@code @RequiredArgsConstructor} annotation.
 * It is designed to integrate with the application's context and manage data retrieval
 * specific to the game's safe state and processing requirements.
 * <p>
 * Responsibilities:
 * - Provide data about season tournament phases that start in a given month.
 * - Ensure data retrieval is properly scoped to the provided game save ID and relevant
 * season information.
 * <p>
 * Note: The method {@code getDataForProcessor(UUID gameSaveId)} is not supported in
 * this implementation and will throw {@code UnsupportedOperationException} if invoked.
 * <p>
 * Methods:
 * - {@code getDataForProcessor(UUID gameSaveId)}:
 * Not supported in this implementation.
 * <p>
 * - {@code getDataForProcessor(UUID gameSaveId, Object... args)}:
 * Retrieves data for the processor by leveraging the underlying
 * {@code SeasonTournamentPhaseProvider}. The relevant phases are fetched
 * for the specified game save ID, season ID, and month extracted from the provided arguments.
 */
@Service
@RequiredArgsConstructor
public class MonthlyPhaseProcessProvider implements DataProvider {

    @NonNull
    private final SeasonTournamentPhaseProvider provider;

    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves data for processing related to the monthly phases of a season tournament.
     * This method extracts relevant game save data from the provided arguments and queries
     * the underlying provider for phases starting in the specific month corresponding to the game save.
     *
     * @param gameSaveId the unique identifier of the game save for which data is being processed
     * @param args       additional parameters, where the first argument is expected to be
     *                   a {@link GameSave} object containing the game state details
     * @return a {@link StepDataResult} containing data about the phases starting in the specific month
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSave gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        var result = provider.findPhasesStartsInMonth(gameSaveId, gameSave.seasonId(), gameSave.gameStepMonth());
        return new StepDataResult<>(result);
    }

}
